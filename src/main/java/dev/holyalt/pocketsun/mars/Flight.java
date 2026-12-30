package dev.holyalt.pocketsun.mars;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Полёты. Ракета из блоков превращается в сущность, взлетает, переносит экипаж к другому телу и снова становится блоками.
 * Всё, что стояло внутри, летит вместе с ней.
 */
@EventBusSubscriber(modid = "pocketsun")
public final class Flight {
    /** Длина взлёта, перелёта и посадки в тиках. */
    public static final int UP = 176, DOWN = 170, VENUS = 3, MERCURY = 4, BELT = 5, JUPITER = 6, CERES = 7, IO = 8, EUROPA = 9, GANYMEDE = 10, CALLISTO = 11, SATURN = 12, TITAN = 13, RHEA = 14, IAPETUS = 15, ENCELADUS = 16,
            URANUS = 17, MIRANDA = 18, TITANIA = 19, NEPTUNE = 20, TRITON = 21, PROTEUS = 22,
            PLUTO = 23, CHARON = 24, HAUMEA = 25, MAKEMAKE = 26, ERIS = 27,
            /** Орбитальная станция у разрушенной Земли. Номер последний, но это ближний космос. */
            STATION = 28;
    /** Номер системы Урана и всего пояса Койпера. */
    public static final int ICE = 4, KUIPER = 6;

    /** К какой планете относится место: 0 - Марс и всё ближе, 1 - пояс, 2 - Юпитер, 3 - Сатурн, 4 - Уран, 5 - Нептун, 6 - карлики пояса Койпера. */
    public static int system(int place) {
        return place == STATION ? 0 : place >= PLUTO ? KUIPER : place >= NEPTUNE ? 5 : place >= URANUS ? 4 : place >= SATURN ? 3 : asteroid(place) ? 1 : place >= JUPITER ? 2 : 0;
    }

    /** Газовые и ледяные гиганты: там садятся на платформу. */
    public static boolean giant(int place) {
        return place == JUPITER || place == SATURN || place == URANUS || place == NEPTUNE;
    }

    /** Какая ракета нужна, чтобы попасть в эту систему. */
    private static int fit(int system) {
        return system >= KUIPER ? Rocket.EIGHTH : system >= 5 ? Rocket.SEVENTH : system == ICE ? Rocket.SIXTH : system == 3 ? Rocket.FIFTH : Rocket.FOURTH;
    }
    private static final int IGNITE = 46, HIGH = 130;

    /** Сколько тиков длится перелёт: до Венеры дорога дольше. */
    public static int way(int from, int to) {
        if (from == STATION || to == STATION) return Math.max(system(from), system(to)) > 0 ? 780 : 460;
        int a = system(from), b = system(to);
        if (a == b && a > 0) return apart(from, to) ? 620 : 360;
        // седьмая ракета летит напрямик через несколько систем
        if (Math.abs(a - b) > 1 && Math.max(a, b) > 2) return 940;
        if (Math.max(a, b) > 2) return 580 + 60 * Math.max(a, b);
        return from == JUPITER || to == JUPITER ? 640 : asteroid(from) || asteroid(to) ? 560 : from >= VENUS || to >= VENUS ? 430 : 230;
    }

    /** Два разных карлика: между ними миллиарды километров. Плутон и Харон кружат рядом. */
    private static boolean apart(int from, int to) {
        return from >= PLUTO && to >= PLUTO && Math.max(from, to) > CHARON;
    }

    /** Спутники Юпитера: туда летают только с платформы и друг с друга. */
    public static boolean orbit(int place) {
        return place >= IO && place <= CALLISTO;
    }

    /** Спутники Сатурна и всех, кто дальше. */
    public static boolean ringed(int place) {
        return place > SATURN && place < PLUTO && !giant(place);
    }

    /** Камень в поясе или Церера, самый большой из них. */
    public static boolean asteroid(int place) {
        return place == BELT || place == CERES;
    }

    /** Дорога через пояс: пилот сам уводит ракету от камней. */
    public static boolean rocks(int from, int to) {
        return asteroid(from) || asteroid(to);
    }

    /**
     * Есть ли такой маршрут: на Венеру летают с Марса на ракете второго уровня, на Меркурий только с Венеры и на ракете третьего.
     * Четвёртая ходит с Марса в пояс астероидов, а из пояса к Юпитеру.
     */
    public static boolean route(int from, int to, int stage) {
        if (from == to) return false;
        // на станцию ходят с Марса на четвёртой ракете, а на седьмой и из дальних миров
        if (from == STATION || to == STATION) {
            int other = from == STATION ? to : from;
            return stage >= Rocket.FOURTH && other == 0 || stage >= Rocket.SEVENTH && other >= BELT && (other < PLUTO || stage >= Rocket.EIGHTH);
        }
        if (from >= BELT || to >= BELT) {
            if (stage < Rocket.FOURTH) return false;
            // за Нептун пробивается только ракета на антиматерии
            if ((from >= PLUTO || to >= PLUTO) && stage < Rocket.EIGHTH) return false;
            // седьмой ракете пересадки не нужны: с Марса и из-за него она летит сразу куда угодно
            if (stage >= Rocket.SEVENTH && (from == 0 || from >= BELT) && (to == 0 || to >= BELT)) return true;
            // от планеты к соседней планете, внутри одной системы - куда угодно
            if (from >= SATURN || to >= SATURN) return stage >= fit(Math.max(system(from), system(to))) && (system(from) == system(to) || giant(from) && giant(to) && Math.abs(system(from) - system(to)) == 1);
            // спутники и платформа - одна система, из неё домой ведёт только пояс
            if (from >= JUPITER && from != CERES && to >= JUPITER && to != CERES) return true;
            if (orbit(from) || orbit(to)) return false;
            if (from == JUPITER || to == JUPITER) return asteroid(from) || asteroid(to);
            return (from == 0 || asteroid(from)) && (to == 0 || asteroid(to));
        }
        if (from == MERCURY || to == MERCURY) return from == VENUS && stage >= Rocket.THIRD || to == VENUS;
        return from != to && (to == VENUS ? from == 0 && stage >= Rocket.SECOND : from != VENUS || to == 0);
    }

    /** Дорога в одну сторону в десятых процента. */
    public static int cost(int place) {
        return place == 1 ? 100 : place == 2 ? 150 : place == VENUS ? 350 : 0;
    }

    /** Сколько уйдёт на перелёт. Ракета третьего уровня тратит на треть меньше. */
    public static int spend(int from, int to, int stage) {
        if (from == STATION || to == STATION) return spare(300 + ROAD[Math.max(system(from), system(to))], stage);
        // от Юпитера сразу на Марс летит только пустая ракета по вызову: дорога из двух частей
        int a = system(from), b = system(to);
        if (from >= SATURN || to >= SATURN || a != b && Math.min(from, to) == 0 && Math.max(a, b) > 1 && to != 0) return a == b ? spare(apart(from, to) ? 1100 : NEAR, stage) : spare(Math.abs(ROAD[a] - ROAD[b]), stage) + (to == 0 && !giant(from) ? spare(NEAR, stage) : 0);
        if (orbit(from) || orbit(to)) return spare(NEAR, stage) + (to == 0 ? spare(HOP, stage) * 2 : 0);
        if (asteroid(from) && asteroid(to)) return spare(NEAR, stage);
        if (from >= BELT || to >= BELT) return spare(HOP, stage) * (from == JUPITER && to == 0 ? 2 : 1);
        if (from == MERCURY || to == MERCURY) return spare(300, stage) + (from == 0 || to == 0 ? spare(cost(VENUS), stage) : 0);
        return spare(to == 0 ? cost(from) : cost(to), stage);
    }

    /** Дорога от Марса до пояса и от пояса до Юпитера. */
    private static final int HOP = 400;
    /** Между камнями пояса и между спутниками Юпитера рукой подать. */
    private static final int NEAR = 120;
    /** Дорога от Марса до каждой системы: от Юпитера до Сатурна дальше, чем от Солнца до Юпитера, а потом ещё дальше. */
    private static final int[] ROAD = {0, 400, 800, 1700, 2800, 4100, 5800};

    private static int spare(int cost, int stage) {
        return stage >= Rocket.NINTH ? cost / 16 / 10 * 10 : stage >= Rocket.EIGHTH ? cost / 9 / 10 * 10 : stage >= Rocket.SEVENTH ? cost / 6 / 10 * 10 : stage >= Rocket.SIXTH ? cost / 4 / 10 * 10 : stage >= Rocket.FIFTH ? cost / 3 / 10 * 10 : stage >= Rocket.FOURTH ? cost / 2 / 10 * 10 : stage >= Rocket.THIRD ? cost * 2 / 3 / 10 * 10 : cost;
    }

    /** С каким запасом пульт выпускает: туда и обратно на Марс. */
    public static int need(int from, int to, int stage) {
        if (from == STATION || to == STATION) return Math.min(900, spend(from, to, stage) * (to == STATION ? 2 : 1));
        // к Юпитеру берут запас на обратную дорогу через пояс до самого Марса
        int a = system(from), b = system(to);
        if (from >= SATURN || to >= SATURN || Math.abs(a - b) > 1) return a == b ? apart(from, to) ? spend(from, to, stage) * 2 : ringed(to) ? spare(NEAR, stage) * 2 : spare(NEAR, stage) : Math.min(900, spend(from, to, stage) * (b > a ? 2 : 1));
        if (orbit(from) || orbit(to)) return orbit(to) ? spare(NEAR, stage) * 2 : spare(NEAR, stage);
        if (asteroid(from) && asteroid(to)) return spare(NEAR, stage) + spare(HOP, stage);
        if (to == JUPITER) return spare(HOP, stage) * 3;
        if (from >= BELT) return spare(HOP, stage);
        if (asteroid(to)) return spare(HOP, stage) * 2;
        return spend(from, to, stage) + (from == MERCURY ? 0 : to == MERCURY ? spend(MERCURY, 0, stage) : spare(cost(to), stage));
    }

    private static Ship ship;

    static void clear() {
        Outpost.clear();
        ship = null;
        warned = -1000;
    }

    // ------------------------------------------------------------------ где ракета

    static ServerLevel level(MinecraftServer server, int place) {
        return server.getLevel(Space.PLACES.get(place));
    }

    /** Основание ракеты там, где она стоит, или null. */
    static BlockPos base(MarsData data) {
        return data.place == 0 ? data.built ? Rocket.base(data.crash) : null : data.pads[data.place];
    }

    private static boolean room(int x, int h, int z) {
        double d = Math.sqrt(x * x + z * z), r = h < 17 ? 3.2 : 3.2 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 17) / 7.0, 2)));
        return h >= 3 && h < 23 && d <= r - 0.9;
    }

    /** Место внутри корпуса ракеты. */
    public static boolean aboard(Level level, BlockPos pos) {
        if (level.getServer() == null) return false;
        MarsData data = MarsData.get(level.getServer());
        if (!data.touched || data.flight > 0 || level.dimension() != Space.PLACES.get(data.place)) return false;
        BlockPos base = base(data);
        return base != null && room(pos.getX() - base.getX(), pos.getY() - base.getY(), pos.getZ() - base.getZ());
    }

    /** Ставит в готовую ракету пульт управления и лестницы. */
    static void fit(ServerLevel level, BlockPos base, int stage) {
        if (stage >= 2) for (int h = 3; h < 16; h++) {
            BlockPos at = base.offset(0, h, 2);
            BlockState old = level.getBlockState(at);
            if ((old.isAir() || old.is(Mars.HULL.get())) && level.getBlockState(at.south()).isSolid()) level.setBlock(at, Blocks.LADDER.defaultBlockState(), 18);
        }
        BlockPos panel = base.offset(2, 3, 0);
        if (stage >= 4 && !level.getBlockState(panel).is(Mars.COCKPIT.get())) {
            if (!level.getBlockState(panel).isAir()) level.destroyBlock(panel, true);
            level.setBlock(panel, Mars.COCKPIT.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.WEST), 3);
        }
    }

    // ------------------------------------------------------------------ груз

    /** Запоминает всё, что игроки поставили внутри, и убирает ракету. */
    private static ListTag lift(ServerLevel level, BlockPos base, int stage) {
        ListTag cargo = new ListTag();
        for (int h = Rocket.HEIGHT - 1; h >= 0; h--) for (int x = -6; x <= 5; x++) for (int z = -5; z <= 5; z++) {
            BlockPos at = base.offset(x, h, z);
            BlockState state = level.getBlockState(at);
            if (room(x, h, z) && !state.isAir() && !state.is(Mars.HULL_LIGHT.get()) && !state.is(Blocks.LADDER) && !state.is(Mars.COCKPIT.get()) && !state.is(Mars.HULL.get())) {
                CompoundTag tag = new CompoundTag();
                tag.put("state", NbtUtils.writeBlockState(state));
                tag.putIntArray("at", new int[]{x, h, z});
                BlockEntity entity = level.getBlockEntity(at);
                if (entity != null) {
                    tag.put("data", entity.saveWithoutMetadata(level.registryAccess()));
                    Clearable.tryClear(entity);
                    level.removeBlockEntity(at);
                }
                cargo.add(tag);
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 18);
            } else if (Rocket.part(stage, x, h, z, true) != null) level.setBlock(at, Blocks.AIR.defaultBlockState(), 18);
        }
        // лестница и пульт убраны, выпавших предметов быть не должно
        return cargo;
    }

    private static void unload(ServerLevel level, BlockPos base, ListTag cargo) {
        for (int i = 0; i < cargo.size(); i++) {
            CompoundTag tag = cargo.getCompound(i);
            int[] p = tag.getIntArray("at");
            BlockPos at = base.offset(p[0], p[1], p[2]);
            BlockState state = NbtUtils.readBlockState(level.holderLookup(net.minecraft.core.registries.Registries.BLOCK), tag.getCompound("state"));
            level.setBlock(at, state, 18);
            BlockEntity entity = level.getBlockEntity(at);
            if (entity != null && tag.contains("data")) {
                entity.loadWithComponents(tag.getCompound("data"), level.registryAccess());
                entity.setChanged();
                level.sendBlockUpdated(at, state, state, 2);
            }
        }
    }

    // ------------------------------------------------------------------ команды с пульта

    static void send(ServerPlayer player, boolean open) {
        MarsData data = MarsData.get(player.server);
        // ракета второго уровня готова, а рассказ о дальних планетах игрок ещё не видел
        int tier = Rocket.tier(data.stage);
        if (open && tier > 1 && player.addTag(tier > 2 ? "pocketsun_beyond" + tier : "pocketsun_beyond")) {
            if (tier == 4) player.addTag("pocketsun_beyond3");
            player.addTag("pocketsun_beyond");
            PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(9, player.blockPosition(), tier, ""));
            return;
        }
        PacketDistributor.sendToPlayer(player, new MarsNetwork.ShipState(open, new int[]{data.stage, data.place, data.air, data.food, data.fuel, Math.round(data.terra * 10), Math.round(data.warmth * 10), data.shielded ? 1 : 0, data.outpost}));
    }

    /** Пополняет запасы из инвентаря: 0 - воздух, 1 - пища, 2 - топливо. */
    static void refill(ServerPlayer player, int kind) {
        MarsData data = MarsData.get(player.server);
        if (data.stage < 4 || data.flight > 0 || !aboard(player.level(), player.blockPosition().above())) return;
        boolean second = kind == 2 && data.stage >= Rocket.SECOND;
        int have = kind == 0 ? data.air : kind == 1 ? data.food : data.fuel, worth = kind == 1 ? 16 : second ? 125 : 63, taken = 0;
        // жар-кристаллы вдвое сытнее, но подходят только двигателям третьего уровня
        if (kind == 2 && data.stage >= Rocket.THIRD && !player.isCreative()) {
            taken = Rocket.take(player, data.stage >= Rocket.FOURTH ? STRONG : EMBERS, (1000 - have + 249) / 250);
            have = Math.min(1000, have + taken * 250);
            // стержни Юпитера ещё сытнее
            if (data.stage >= Rocket.FOURTH && have < 1000) {
                int plasma = Rocket.take(player, PLASMA, (1000 - have + 499) / 500);
                have = Math.min(1000, have + plasma * 500);
                taken += plasma;
            }
            // а одного аннигиляционного хватает на полный бак
            if (data.stage >= Rocket.EIGHTH && have <= 700) {
                int anti = Rocket.take(player, ANTI, 1);
                if (anti > 0) have = 1000;
                taken += anti;
            }
        }
        int limit = (1000 - have + worth - 1) / worth, more = player.isCreative() ? limit : Rocket.take(player, second ? RODS : SUPPLIES.get(kind), limit);
        have = Math.min(1000, have + more * worth);
        if (taken + more > 0) {
            if (kind == 0) data.air = have;
            else if (kind == 1) data.food = have;
            else data.fuel = have;
            data.setDirty();
            player.level().playSound(null, player.blockPosition(), kind == 1 ? SoundEvents.ITEM_PICKUP : SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 0.8f);
        } else player.level().playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6f, 1.2f);
        send(player, false);
    }

    /** Топливо второго уровня для ракеты второго уровня. */
    private static final Rocket.Need RODS = Rocket.need(Mars.CRYSTAL_ROD, 1), EMBERS = Rocket.need(Mars.EMBER_ROD, 1),
            ANTI = Rocket.need(Mars.ANTIMATTER_ROD, 1), PLASMA = new Rocket.Need(null, () -> new net.minecraft.world.item.ItemStack(Mars.PLASMA_ROD.get()), s -> s.is(Mars.PLASMA_ROD.get()) || s.is(Mars.FUSION_ROD.get()) || s.is(Mars.HELION_ROD.get()) || s.is(Mars.SUPERIONIC_ROD.get()), 1),
            STRONG = new Rocket.Need(null, () -> new net.minecraft.world.item.ItemStack(Mars.MAGNESIUM_ROD.get()), s -> s.is(Mars.MAGNESIUM_ROD.get()) || s.is(Mars.EMBER_ROD.get()), 1);

    /** Баллоны, любая еда, топливо первого уровня. */
    public static final List<Rocket.Need> SUPPLIES = List.of(Rocket.need(Mars.CANISTER, 1), new Rocket.Need("pocketsun.rocket.rations", () -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BAKED_POTATO), s -> s.is(Mars.RATIONS), 1),
            new Rocket.Need("pocketsun.rocket.fuel", () -> new net.minecraft.world.item.ItemStack(Mars.METHANE_CELL.get()), s -> s.is(Mars.METHANE_CELL.get()) || s.is(Mars.FUEL_CELL.get()), 1));

    static void launch(ServerPlayer pilot, int to) {
        MinecraftServer server = pilot.server;
        MarsData data = MarsData.get(server);
        if (to < 0 || to >= Space.PLACES.size() || !route(data.place, to, data.stage) || data.stage < 4 || data.flight > 0 || data.raising > 0 || !aboard(pilot.level(), pilot.blockPosition().above())) return;
        // не бросаем тех, кто снаружи: первый раз только предупреждаем
        if (data.place > 0) {
            List<String> left = new ArrayList<>();
            for (ServerPlayer other : level(server, data.place).players()) if (other.isAlive() && !other.isSpectator() && !aboard(other.level(), other.blockPosition().above())) left.add(other.getGameProfile().getName());
            if (!left.isEmpty() && server.getTickCount() - warned > 200) {
                warned = server.getTickCount();
                pilot.sendSystemMessage(Component.translatable("pocketsun.flight.left", String.join(", ", left)));
                return;
            }
        }
        if (to == STATION && data.outpost == 0) return;
        if (to == JUPITER && !data.shielded) {
            pilot.displayClientMessage(Component.translatable("pocketsun.flight.noshield"), true);
            return;
        }
        int need = need(data.place, to, data.stage), spend = spend(data.place, to, data.stage);
        if (Math.min(data.air, Math.min(data.food, data.fuel)) < need) {
            pilot.displayClientMessage(Component.translatable("pocketsun.flight.short"), true);
            return;
        }
        ServerLevel from = level(server, data.place), target = level(server, to);
        if (from == null || target == null) return;
        List<ServerPlayer> crew = new ArrayList<>();
        for (ServerPlayer player : from.players()) if (player.isAlive() && !player.isSpectator() && aboard(from, player.blockPosition().above())) crew.add(player);
        depart(server, data, crew, to, spend);
        // оставшимся объясняем, как вернуться
        if (data.place > 0) for (ServerPlayer other : from.players()) if (!crew.contains(other)) stranded(other);
    }

    private static int hits, hit;

    /** Камень задел обшивку: из баков утекает немного запасов, но дорога домой остаётся. */
    static void scrape(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        int now = player.server.getTickCount();
        if (data.flight < UP || data.flight > UP + way(data.place, data.flightTo) || !rocks(data.place, data.flightTo) || !data.riders.contains(player.getUUID())) return;
        if (hits >= 6 || now - hit < 12) return;
        hit = now;
        hits++;
        data.air = Math.max(0, data.air - 12);
        data.fuel = Math.max(0, data.fuel - 12);
        data.setDirty();
    }

    private static int warned = -1000;

    /** Ракета уходит. Экипажа может и не быть: тогда её ведёт автопилот. */
    private static void depart(MinecraftServer server, MarsData data, List<ServerPlayer> crew, int to, int spend) {
        ServerLevel from = level(server, data.place), target = level(server, to);
        BlockPos base = base(data);
        data.air -= spend;
        data.food -= spend;
        data.fuel -= spend;
        data.flightTo = to;
        data.riders.clear();
        for (ServerPlayer player : crew) data.riders.add(player.getUUID());
        if (data.pads[to] == null && to > 0) data.pads[to] = site(target);
        ship = spawn(from, base, 0, data.stage);
        for (ServerPlayer player : crew) board(player, ship);
        data.cargo = lift(from, base, data.stage);
        data.flight = 1;
        hits = 0;
        data.setDirty();
        BlockPos pad = to == 0 ? Rocket.base(data.crash) : data.pads[to];
        target.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(pad), 4, pad);
        for (ServerPlayer player : crew) Safe.hold(player, UP + way(data.place, to) + DOWN + 100);
        for (ServerPlayer player : crew) PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(7, base, ship.getId() * 100 + to, data.place + " " + data.stage + " " + data.terra));
    }

    /** Вызов с Марса: пустая ракета возвращается сама. */
    static void recall(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        if (data.place == 0 || data.flight > 0) return;
        Component where = Component.translatable("pocketsun.body." + Space.NAMES.get(data.place));
        if (!level(player.server, data.place).players().isEmpty()) player.displayClientMessage(Component.translatable("pocketsun.recall.busy", where), true);
        else if (!player.isSecondaryUseActive()) player.displayClientMessage(Component.translatable("pocketsun.recall.hint", where), true);
        else {
            level(player.server, data.place).getChunk(base(data));
            int spend = Math.min(spend(data.place, 0, data.stage), Math.min(data.air, Math.min(data.food, data.fuel)));
            depart(player.server, data, List.of(), 0, spend);
            player.displayClientMessage(Component.translatable("pocketsun.recall.go", where), true);
        }
    }

    /** Игрок на спутнике без ракеты: в чат приходит кнопка, которая возвращает на Марс. */
    private static void stranded(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("pocketsun.rescue.offer").withStyle(style -> style.withColor(0xF8B456).withUnderlined(true)
                .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/pocketsun rescue"))));
    }

    /** Спасательная капсула: только со спутника, где нет ракеты. Доступна всем, а не одним операторам. */
    public static boolean rescue(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        ServerLevel mars = level(player.server, 0);
        if (!Space.away(player.level()) || mars == null || !data.built) return false;
        if (data.flight > 0 && data.riders.contains(player.getUUID()) || data.flight == 0 && player.level().dimension() == Space.PLACES.get(data.place)) return false;
        Landing.arrive(player, mars, data.crash);
        player.setData(Mars.AIR.get(), Oxygen.BASE);
        player.fallDistance = 0;
        return true;
    }

    /** Для проверки: ракета сразу стоит на нужной планете, игрок внутри. Сцен и расхода запасов нет. */
    public static int jump(ServerPlayer player, int to) {
        MarsData data = MarsData.get(player.server);
        ServerLevel from = level(player.server, data.place), target = to < 0 ? null : level(player.server, to);
        if (!data.built || !data.touched || data.flight > 0 || from == null || target == null) return 0;
        if (data.stage < 4) data.stage = 4;
        from.getChunk(base(data));
        data.cargo = lift(from, base(data), data.stage);
        if (data.pads[to] == null && to > 0) data.pads[to] = site(target);
        data.place = to;
        BlockPos pad = base(data);
        target.getChunk(pad);
        pave(target, pad, to);
        if (to == MERCURY && !data.mercuryLit) Mercury.arrive(target, data, pad);
        Rocket.raise(target, pad, data.stage, true);
        unload(target, pad, data.cargo);
        data.cargo = new ListTag();
        fit(target, pad, data.stage);
        seat(player, target, pad);
        data.setDirty();
        return 1;
    }

    /** Для проверки: ракета, скафандр и инструменты нужного уровня. */
    public static int kit(ServerPlayer player, int tier) {
        MarsData data = MarsData.get(player.server);
        if (!data.built || !data.touched || data.flight > 0) return 0;
        ServerLevel level = level(player.server, data.place);
        level.getChunk(base(data));
        data.stage = tier * Rocket.FIRST;
        data.air = data.food = data.fuel = 1000;
        data.shielded |= tier >= 4;
        if (tier >= 5) data.saturn = Observatory.ALL;
        Rocket.raise(level, data, false);
        String suit = new String[]{"spacesuit", "phobosite_suit", "refractory_suit", "stellar_suit", "jovian_suit", "kronian_suit", "kronian_suit", "abyssal_suit", "abyssal_suit"}[tier - 1], tool = new String[]{"titanium", "phobosite", "refractory", "solar", "jovian", "kronian", "caelian", "abyssal", "abyssal"}[tier - 1];
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] parts = {"helmet", "chestplate", "leggings", "boots"};
        for (int i = 0; i < 4; i++) {
            var old = player.getItemBySlot(slots[i]).copy();
            player.setItemSlot(slots[i], new net.minecraft.world.item.ItemStack(items.get(Mars.id(suit + "_" + parts[i]))));
            if (!old.isEmpty()) player.getInventory().placeItemBackInInventory(old);
        }
        for (String kind : new String[]{"pickaxe", "axe", "shovel", "sword"}) {
            var made = items.get(Mars.id(tool + "_" + kind));
            if (made != net.minecraft.world.item.Items.AIR) player.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(made));
        }
        player.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(Mars.CANISTER.get(), 16));
        player.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BAKED_POTATO, 64));
        player.setData(Mars.AIR.get(), Oxygen.capacity(player));
        data.setDirty();
        return tier;
    }

    private static Ship spawn(ServerLevel level, BlockPos base, double up, int stage) {
        Ship made = Mars.SHIP.get().create(level);
        made.moveTo(base.getX() + 0.5, base.getY() + up, base.getZ() + 0.5, 0, 0);
        made.getEntityData().set(Ship.STAGE, stage);
        level.addFreshEntity(made);
        return made;
    }

    private static void board(ServerPlayer player, Ship to) {
        // закрытие окна гасит и экран перелёта, поэтому только если открыт сундук или станок
        if (player.containerMenu != player.inventoryMenu) player.closeContainer();
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, UP + way(0, NEPTUNE) + DOWN + 60, 4, false, false));
        player.startRiding(to, true);
    }

    // ------------------------------------------------------------------ полёт

    /** Высота ракеты над площадкой. */
    private static double height(int t, int way) {
        if (t < UP) return t < IGNITE ? 0 : HIGH * 1.25 * Math.pow((t - IGNITE) / (double) (UP - IGNITE), 2.3);
        double left = Math.max(0, 1 - (t - UP - way) / (double) (DOWN - 6));
        return t < UP + way ? HIGH : HIGH * Math.pow(left, 2.2);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        MarsData data = MarsData.get(server);
        if (data.raising > 0 && --data.raising == 0) Rocket.complete(level(server, data.place), data);
        if (data.flight <= 0) {
            // ракеты из прежних версий получают пульт, когда рядом есть игрок
            if (data.stage >= 4 && data.touched && data.raising == 0 && server.getTickCount() % 60 == 0) {
                ServerLevel level = level(server, data.place);
                BlockPos base = base(data);
                if (level != null && base != null && level.isLoaded(base) && !level.getBlockState(base.offset(2, 3, 0)).is(Mars.COCKPIT.get()) && level.getBlockState(base.offset(2, 2, 0)).is(Mars.HULL.get())) fit(level, base, data.stage);
            }
            return;
        }
        int t = data.flight++, way = way(data.place, data.flightTo);
        data.setDirty();
        boolean leaving = t < UP;
        ServerLevel level = level(server, leaving ? data.place : data.flightTo);
        BlockPos pad = leaving ? base(data) : data.flightTo == 0 ? Rocket.base(data.crash) : data.pads[data.flightTo];
        if (t == UP) {
            if (ship != null) ship.done();
            ship = null;
            pave(level, pad, data.flightTo);
        }
        if (ship == null || ship.isRemoved() || ship.level() != level) {
            level.getChunk(pad);
            ship = spawn(level, pad, height(t, way), data.stage);
        }
        ship.setPos(pad.getX() + 0.5, pad.getY() + height(t, way), pad.getZ() + 0.5);
        ship.getEntityData().set(Ship.BURN, leaving ? t > IGNITE - 14 : t > UP + way + 24);
        // кто отстал или только что вошёл в игру, садится снова
        if (t == UP || t % 20 == 0) for (ServerPlayer player : crew(server, data)) if (player.getVehicle() != ship) {
            if (player.getVehicle() != null) player.stopRiding();
            if (player.level() != level || player.distanceToSqr(ship) > 40 * 40) player.teleportTo(level, ship.getX(), ship.getY() + 3, ship.getZ(), 90, 0);
            board(player, ship);
        }
        if (t == UP + way) for (ServerPlayer player : crew(server, data)) PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(8, pad, ship.getId() * 100 + data.flightTo, ""));
        if (leaving && t == IGNITE - 14) level.playSound(null, pad, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 4, 0.5f);
        if (leaving && t == IGNITE) level.playSound(null, pad, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4, 0.5f);
        if (t >= UP + way + DOWN) land(server, data, level, pad);
    }

    private static List<ServerPlayer> crew(MinecraftServer server, MarsData data) {
        List<ServerPlayer> found = new ArrayList<>();
        for (UUID id : data.riders) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null && player.isAlive()) found.add(player);
        }
        return found;
    }

    private static void land(MinecraftServer server, MarsData data, ServerLevel level, BlockPos pad) {
        int to = data.flightTo;
        List<ServerPlayer> crew = crew(server, data);
        Journal.flight(crew, data.place, to);
        if (to == MERCURY && !data.mercuryLit) Mercury.arrive(level, data, pad);
        int from = data.place;
        data.place = to;
        data.flight = 0;
        Rocket.raise(level, pad, data.stage, true);
        unload(level, pad, data.cargo);
        data.cargo = new ListTag();
        fit(level, pad, data.stage);
        ship.done();
        ship = null;
        for (ServerPlayer player : crew) {
            seat(player, level, pad);
            data.riders.remove(player.getUUID());
            if (to == VENUS && !player.getTags().contains("pocketsun_venus")) {
                player.addTag("pocketsun_venus");
                MarsEvents.title(player, "pocketsun.venus.title", "pocketsun.venus.title.sub");
            }
            if (to == MERCURY && player.addTag("pocketsun_mercury")) MarsEvents.title(player, "pocketsun.mercury.title", "pocketsun.mercury.title.sub");
            if (to == BELT && player.addTag("pocketsun_belt")) MarsEvents.title(player, "pocketsun.belt.title", "pocketsun.belt.title.sub");
            if (to == JUPITER && player.addTag("pocketsun_jupiter")) MarsEvents.title(player, "pocketsun.jupiter.title", "pocketsun.jupiter.title.sub");
            if (to >= CERES && player.addTag("pocketsun_" + Space.NAMES.get(to))) MarsEvents.title(player, "pocketsun." + Space.NAMES.get(to) + ".title", "pocketsun." + Space.NAMES.get(to) + ".title.sub");
            if (rocks(data.place, from) && hits == 0) MarsEvents.award(player, "clean_flight");
            if (to > 0) MarsEvents.award(player, Space.NAMES.get(to));
        }
        data.setDirty();
        level.playSound(null, pad, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2, 0.5f);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pad.getX() + 0.5, pad.getY() + 0.5, pad.getZ() + 0.5, 90, 4, 0.3, 4, 0.03);
    }

    /** Ставит игрока внутрь ракеты. */
    private static void seat(ServerPlayer player, ServerLevel level, BlockPos pad) {
        if (player.isPassenger()) player.stopRiding();
        BlockPos spot = pad.offset(-1, 3, 0);
        for (int[] p : new int[][]{{-1, 0}, {0, 0}, {-1, -1}, {-1, 1}, {0, -1}, {0, 1}, {1, 0}, {1, 1}, {1, -1}}) {
            BlockPos at = pad.offset(p[0], 3, p[1]);
            if (level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir()) {
                spot = at;
                break;
            }
        }
        player.teleportTo(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90, 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        MarsEvents.gravity(player);
    }

    /**
     * Возрождение: игрок остаётся на той планете, где погиб. Своя кровать на ней важнее всего, дальше ракета,
     * а если она уже улетела - площадка, с которой она взлетела, и кнопка спасательной капсулы.
     */
    static boolean home(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        int place = player.getLastDeathLocation().map(at -> Space.PLACES.indexOf(at.dimension())).orElse(-1);
        if (place <= 0 || data.pads[place] == null) return false;
        ServerLevel level = level(player.server, place);
        if (level == null) return false;
        Landing.helmet(player);
        if (player.level() == level && player.getRespawnDimension() == level.dimension() && player.getRespawnPosition() != null) return true;
        BlockPos pad = data.pads[place];
        level.getChunk(pad);
        if (data.flight == 0 && data.place == place) {
            seat(player, level, pad);
            return true;
        }
        BlockPos spot = pad;
        for (int i = 0; i < 40; i++) {
            BlockPos at = pad.offset(i % 5 - 2, i / 25, i / 5 % 5 - 2);
            if (level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir() && level.getBlockState(at.below()).isSolid()) {
                spot = at;
                break;
            }
        }
        player.teleportTo(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90, 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        MarsEvents.gravity(player);
        stranded(player);
        return true;
    }

    @SubscribeEvent
    public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MarsData data = MarsData.get(player.server);
        // пока игрока не было, ракета долетела
        if (data.flight == 0 && data.riders.remove(player.getUUID()) && base(data) != null) {
            ServerLevel level = level(player.server, data.place);
            level.getChunk(base(data));
            seat(player, level, base(data));
            data.setDirty();
        } else if (Space.away(player.level()) && !data.riders.contains(player.getUUID()) && (data.flight > 0 || player.level().dimension() != Space.PLACES.get(data.place))) stranded(player);
    }

    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof Ship seat && !seat.level().isClientSide && seat.busy && !seat.isRemoved()) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ площадка

    private static final int[][] PROBES = {{0, 0}, {-7, 0}, {7, 0}, {0, 7}, {0, -7}};

    /** Ровное место недалеко от начала координат. */
    private static BlockPos site(ServerLevel level) {
        if (Belt.here(level)) return new BlockPos(0, Belt.TOP, 0);
        if (Outpost.here(level)) return new BlockPos(0, 120, 0);
        if (Jupiter.here(level) || Saturn.here(level) || IceGiant.here(level)) return new BlockPos(0, Jupiter.DECK, 0);
        var generator = level.getChunkSource().getGenerator();
        BlockPos best = new BlockPos(0, 80, 0);
        int score = Integer.MAX_VALUE;
        VenusShape.Field stone = Mercury.here(level) ? Mercury.field(level) : null;
        VenusShape.Field shape = Venus.here(level) ? Venus.field(level) : null;
        boolean galilean = Galilean.here(level);
        for (int i = 0; i < 90 && score > 1; i++) {
            int x = (int) (Math.cos(i * 2.4) * i * 9), z = (int) (Math.sin(i * 2.4) * i * 9), low = 999, high = -999;
            // на Венере садимся только на равнину, подальше от разломов
            if (shape != null && (VenusShape.zone(shape, x, z) != VenusShape.PLAINS || VenusShape.zone(shape, x + 40, z) == VenusShape.CHASM || VenusShape.zone(shape, x - 40, z) == VenusShape.CHASM || VenusShape.zone(shape, x, z + 40) == VenusShape.CHASM || VenusShape.zone(shape, x, z - 40) == VenusShape.CHASM)) continue;
            if (stone != null && MercuryShape.zone(stone, x, z) > MercuryShape.CALORIS) continue;
            if (galilean && !Galilean.fit(level, x, z)) continue;
            for (int[] d : PROBES) {
                int y = generator.getBaseHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (high - low < score) {
                score = high - low;
                best = new BlockPos(x, (low + high + 1) / 2, z);
            }
        }
        return best;
    }

    /** Первая посадка выравнивает круг под ракетой, следующие находят его готовым. */
    private static void pave(ServerLevel level, BlockPos pad, int place) {
        MarsData data = MarsData.get(level.getServer());
        if (place == 0 || (data.paved & 1 << place) != 0) return;
        data.paved |= 1 << place;
        data.setDirty();
        if (place == STATION) {
            Outpost.unfold(level, pad);
            return;
        }
        if (place == JUPITER) {
            Jupiter.unfold(level, pad);
            return;
        }
        if (place == SATURN) {
            Saturn.unfold(level, pad);
            return;
        }
        if (place == URANUS || place == NEPTUNE) {
            IceGiant.unfold(level, pad);
            return;
        }
        // гейзер под самой ракетой никому не нужен
        if (place == ENCELADUS || place == TRITON) for (BlockPos p : BlockPos.betweenClosed(pad.offset(-13, -9, -13), pad.offset(13, 12, 13))) if (level.getBlockState(p).getBlock() instanceof Geyser) level.setBlock(p, (place == TRITON ? Mars.NITROGEN_SNOW : Mars.TIGER_ICE).get().defaultBlockState(), 2);
        BlockState soil = (place == PLUTO ? Mars.PLUTO_ICE : place == CHARON ? Mars.CHARON_ICE : place == HAUMEA ? Mars.HAUMEA_ICE : place == MAKEMAKE ? Mars.MAKEMAKE_ICE : place == ERIS ? Mars.ERIS_ICE : place == ENCELADUS ? Mars.ENCELADUS_ICE : place == MIRANDA ? Mars.MIRANDA_ICE : place == TITANIA ? Mars.TITANIA_ROCK : place == TRITON ? Mars.TRITON_ICE : place == PROTEUS ? Mars.PROTEUS_ROCK : place == 1 ? Mars.PHOBOS_REGOLITH : place == VENUS ? Mars.VENUS_ROCK : place == MERCURY ? Mars.MERCURY_ROCK : place == BELT ? Mars.ASTEROID_STONE : place == CERES ? Mars.CERES_ROCK : place == IO ? Mars.IO_ROCK : place == EUROPA ? Mars.EUROPA_ICE : place == GANYMEDE ? Mars.GANYMEDE_ROCK : place == CALLISTO ? Mars.CALLISTO_ROCK : place == TITAN ? Mars.TITAN_ICE : place == RHEA ? Mars.RHEA_ICE : place == IAPETUS ? Mars.IAPETUS_ICE : Mars.DEIMOS_REGOLITH).get().defaultBlockState();
        for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > 9) continue;
            int slope = (int) Math.max(0, d - 6.5);
            level.getChunk((pad.getX() + x) >> 4, (pad.getZ() + z) >> 4);
            for (int h = slope; h < 26; h++) if (!level.isEmptyBlock(pad.offset(x, h, z)) && MarsFeatures.ground(level.getBlockState(pad.offset(x, h, z)))) level.setBlock(pad.offset(x, h, z), Blocks.AIR.defaultBlockState(), 2);
            for (int h = -1; h > -9; h--) {
                BlockPos at = pad.offset(x, h, z);
                if (level.getBlockState(at).isSolid()) break;
                if (d < 7.2) level.setBlock(at, soil, 2);
            }
        }
        if (place >= PLUTO) Dwarfs.camp(level, pad, place);
    }

    // ------------------------------------------------------------------ ракета в полёте

    /** Ракета, пока она не стоит на земле. Рисуется теми же блоками. */
    public static class Ship extends Entity {
        public static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(Ship.class, EntityDataSerializers.INT);
        public static final EntityDataAccessor<Boolean> BURN = SynchedEntityData.defineId(Ship.class, EntityDataSerializers.BOOLEAN);
        private boolean busy = true;
        private int steps;
        private double lx, ly, lz;

        public Ship(EntityType<?> type, Level level) {
            super(type, level);
            noPhysics = true;
            noCulling = true;
            setNoGravity(true);
        }

        void done() {
            busy = false;
            ejectPassengers();
            discard();
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(STAGE, 4);
            builder.define(BURN, false);
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide && steps > 0) {
                double k = 1.0 / steps--;
                setPos(getX() + (lx - getX()) * k, getY() + (ly - getY()) * k, getZ() + (lz - getZ()) * k);
            }
            // брошенная после сбоя ракета исчезает сама
            if (!level().isClientSide && ship != this && tickCount > 5) done();
        }

        @Override
        public void lerpTo(double x, double y, double z, float yaw, float pitch, int count) {
            lx = x;
            ly = y;
            lz = z;
            steps = 3;
        }

        @Override
        protected boolean canAddPassenger(Entity passenger) {
            return true;
        }

        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions size, float scale) {
            return new Vec3(0, 3, 0);
        }

        @Override
        public boolean isPickable() {
            return false;
        }

        @Override
        public boolean shouldRenderAtSqrDistance(double distance) {
            return true;
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
        }
    }

    /** Пульт управления внутри ракеты. */
    public static class Cockpit extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
        public static final com.mojang.serialization.MapCodec<Cockpit> CODEC = simpleCodec(Cockpit::new);

        public Cockpit(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        /** Магнитный экран ставят прямо на пульт: он нужен один раз и остаётся в ракете. */
        @Override
        protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
            if (!stack.is(Mars.MAGNET_SHIELD.get())) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (player instanceof ServerPlayer server && aboard(level, pos)) {
                MarsData data = MarsData.get(server.server);
                boolean fits = !data.shielded && data.stage >= Rocket.FOURTH;
                server.displayClientMessage(Component.translatable(data.shielded ? "pocketsun.shield.has" : fits ? "pocketsun.shield.done" : "pocketsun.shield.early"), true);
                if (fits) {
                    data.shielded = true;
                    data.setDirty();
                    stack.consume(1, server);
                    MarsEvents.award(server, "shield");
                    level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.2f, 0.7f);
                }
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                if (aboard(level, pos)) send(server, true);
                else server.displayClientMessage(Component.translatable("pocketsun.flight.outside"), true);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
