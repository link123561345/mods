package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Орбитальная станция «Заря»: её собирают на стапеле, запускают к разрушенной Земле и там достраивают модулями. */
@EventBusSubscriber(modid = "pocketsun")
public final class Outpost {
    /** Модули; нулевой запускают со стапеля, остальные заказывают с пульта на самой станции. */
    public static final int CORE = 0, ENERGY = 1, GARDEN = 2, LAB = 3, QUARTERS = 4, CUPOLA = 5, HANGAR = 6;
    public static final List<String> MODULES = List.of("core", "energy", "garden", "lab", "quarters", "cupola", "hangar");

    /** Четыре этапа на стапеле. */
    public static final List<List<Rocket.Need>> STAGES = List.of(
            List.of(Rocket.need(Mars.GALILEAN_PLATE, 24), Rocket.need(Mars.TITANIUM_PLATE, 64), Rocket.need(Mars.HULL_GLASS, 32)),
            List.of(Rocket.need(Mars.SOLAR_3, 8), Rocket.need(Mars.BATTERY, 2), Rocket.need(Mars.HARNESS, 16)),
            List.of(Rocket.need(Mars.GENERATOR, 2), Rocket.need(Mars.FILTER_4, 4), Rocket.need(Mars.CONTROLS.get(4), 2)),
            List.of(Rocket.need(Mars.ENGINE_4, 2), Rocket.need(Mars.GYRO, 4), Rocket.need(Mars.PLASMA_ROD, 6)));
    /** Что нужно на каждый модуль, начиная с энергоблока. */
    public static final List<List<Rocket.Need>> COSTS = List.of(
            List.of(Rocket.need(Mars.SOLAR_3, 12), Rocket.need(Mars.SUPERCONDUCTOR, 8), Rocket.need(Mars.GALILEAN_PLATE, 16)),
            List.of(Rocket.need(Mars.HYDROPONIC, 8), Rocket.need(Mars.GROW_LAMP, 4), Rocket.need(Mars.HULL_GLASS, 48)),
            List.of(Rocket.need(Mars.LITHOGRAPH, 1), Rocket.need(Mars.CONTROLS.get(4), 2), Rocket.need(Mars.DIAMOND_GLASS, 8)),
            List.of(Rocket.need(Mars.TITANIUM_PLATE, 48), Rocket.need(Mars.GENERATOR, 1), Rocket.need(Mars.HEAT_EXCHANGER, 2)),
            List.of(Rocket.need(Mars.DIAMOND_GLASS, 24), Rocket.need(Mars.TITANIUM_PLATE, 24), Rocket.need(Mars.SERVO, 8)),
            List.of(Rocket.need(Mars.GALILEAN_PLATE, 24), Rocket.need(Mars.CONTROLS.get(4), 1), Rocket.need(Mars.HAZARD, 24)));

    public static boolean here(Level level) {
        return level.dimension() == Space.STATION;
    }

    public static boolean has(MarsData data, int module) {
        return (data.outpost & 1 << module) != 0;
    }

    // ------------------------------------------------------------------ форма

    /** Габариты всей станции относительно площадки ракеты. */
    public static final int X0 = -60, X1 = 9, Y0 = -7, Y1 = 14, Z0 = -31, Z1 = 31;
    /** Где вдоль коридора стоят боковые модули. */
    private static final int FIRST = -20, SECOND = -34, MAST = -27, NEAR = -13, FAR = -41;

    private static BlockState of(java.util.function.Supplier<? extends Block> block) {
        return block.get().defaultBlockState();
    }

    /** Восьмигранная труба: 2 - стенка, 1 - воздух внутри, 0 - снаружи. a - поперёк, y - высота над площадкой. */
    private static int tube(int a, int y) {
        int p = Math.abs(a), b = Math.abs(y - 2);
        return p <= 3 && b <= 2 && p + b < 5 ? 1 : p <= 4 && b <= 3 && p + b <= 6 ? 2 : 0;
    }

    /** Обшивка трубы: пол, светильники в потолке, цветные пояса и окна. along - вдоль, view - большие окна на эту сторону. */
    private static BlockState skin(int along, int a, int y, int wide, boolean view) {
        int step = Math.floorMod(along, 7);
        if (y == 5 && a == 0 && step % 3 == 1) return of(Mars.HULL_LIGHT);
        if (y == -1) return Math.abs(a) <= 1 ? of(Mars.PANEL) : of(Mars.HULL);
        if (step == 0) return y > 3 || Math.abs(a) == 4 ? of(Mars.SHELL) : of(Mars.HULL);
        if (Math.abs(a) == 4 && (y == 2 || y == 3 || view && y == 1) && Math.abs(step - 3.5) < wide) return of(Mars.HULL_GLASS);
        return of(Mars.PLATING);
    }

    /** Блок модуля в точке относительно площадки ракеты; null - модуля здесь нет. mask - какие модули уже стоят: от этого зависят двери. */
    public static BlockState part(int module, int mask, int x, int y, int z) {
        BlockState air = Blocks.AIR.defaultBlockState();
        switch (module) {
            case CORE -> {
                // площадка для ракеты: диск с разметкой и ферма под ним
                double d = Math.hypot(x, z);
                if (y == -1 && d <= 8.6) return d > 7.6 ? of(Mars.HAZARD) : Math.abs(d - 5) < 0.5 && (x == 0 || z == 0 || Math.abs(x) == Math.abs(z)) ? of(Mars.HULL_LIGHT) : (x + z & 1) == 0 && d > 4 ? of(Mars.PANEL) : of(Mars.HULL);
                if (y == -2 && d <= 8.6 && (Math.abs(x) == Math.abs(z) || d < 2)) return of(Mars.HULL);
                if (y < -1 && y > -6 && d < 1.2) return of(Mars.SHELL);
                // шлюз: дверь на площадку, дверь в коридор
                if (x <= -9 && x >= NEAR + 1 && Math.abs(z) <= 2 && y >= -1 && y <= 3) {
                    boolean in = Math.abs(z) <= 1 && y >= 0 && y <= 2;
                    if (x == -9) return z == 0 && y >= 0 && y <= 1 ? air : in && y == 2 ? of(Mars.HULL_GLASS) : of(Mars.HAZARD);
                    return in ? air : y == 3 && z == 0 && x == -11 ? of(Mars.HULL_LIGHT) : y == -1 ? of(Mars.HULL) : y == 1 && x == -11 ? of(Mars.HULL_GLASS) : of(Mars.PLATING);
                }
                // стартовые крылья: на них станция живёт, пока не построен энергоблок
                if (x == -15 && z == 0 && y >= 6 && y <= 8) return of(Mars.SHELL);
                if (y == 8 && x >= -17 && x <= -13 && Math.abs(z) <= 15) return x == -15 ? Math.abs(z) == 15 ? of(Mars.HULL_LIGHT) : of(Mars.HULL) : Math.abs(z) < 3 || Math.abs(z) == 15 || Math.abs(z) % 6 == 2 ? null : of(Mars.STATION_SOLAR);
                if (x > NEAR || x < FAR) return null;
                int at = tube(z, y);
                if (y == -1 && Math.abs(z) == 4 && (Math.abs(x - FIRST) <= 2 || Math.abs(x - SECOND) <= 2)) return of(Mars.HULL);
                if (at == 0) {
                    // внешние кольца, на которых держатся модули
                    int p = Math.abs(z), b = Math.abs(y - 2);
                    return (x == NEAR || x == FAR || x == MAST) && p <= 5 && b <= 4 && p + b <= 7 ? of(Mars.SHELL) : null;
                }
                if (x == NEAR || x == FAR) {
                    if (at == 2) return of(Mars.HULL);
                    // торцы: в ближнем проход из шлюза, в дальнем дверь на палубу
                    boolean open = x == NEAR ? Math.abs(z) <= 1 && y >= 0 && y <= 2 : z == 0 && y >= 0 && y <= 1 && (mask & 1 << HANGAR) != 0;
                    return open ? air : x == FAR && Math.abs(z) <= 1 && y <= 2 && y >= 0 ? of(Mars.HAZARD) : of(Mars.PLATING);
                }
                if (at == 1) return air;
                // проходы в боковые модули; пока модуля нет, стоит заглушка
                for (int k = 0; k < 4; k++) {
                    int side = k % 2 == 0 ? -1 : 1, mid = k < 2 ? FIRST : SECOND, kind = new int[]{GARDEN, LAB, QUARTERS, CUPOLA}[k];
                    if (Integer.signum(z) == side && Math.abs(z) >= 3 && Math.abs(x - mid) <= 2 && y >= 0 && y <= 3) {
                        boolean gate = Math.abs(x - mid) <= 1 && y <= 2;
                        return gate ? (mask & 1 << kind) != 0 ? air : of(Mars.HAZARD) : of(Mars.SHELL);
                    }
                }
                return skin(x, z, y, 2, z > 0);
            }
            case ENERGY -> {
                // мачта, поперечная ферма и четыре пары крыльев
                if (x == MAST && z == 0 && y >= 6 && y <= 9) return of(Mars.SHELL);
                if (y == 10 && x == MAST && Math.abs(z) <= 30) return Math.abs(z) % 6 == 0 ? of(Mars.HULL_LIGHT) : of(Mars.HULL);
                if (y == 9 && x == MAST && Math.abs(z) <= 30 && z % 2 == 0) return of(Mars.HULL);
                int p = Math.abs(z), far = Math.abs(x - MAST);
                if (y == 10 && far >= 1 && far <= 11 && p >= 7 && p <= 29) {
                    int row = (p - 7) % 8;
                    if (row == 7) return null;
                    return row == 3 ? of(Mars.PLATING) : far == 1 && row != 3 ? null : of(Mars.STATION_SOLAR);
                }
                return null;
            }
            case GARDEN, LAB, QUARTERS -> {
                boolean north = module != LAB;
                int mid = module == QUARTERS ? SECOND : FIRST, a = x - mid, n = north ? -z : z;
                if (n < 5 || n > 19) return null;
                int at = tube(a, y);
                if (at == 0) return n == 19 && Math.abs(a) <= 5 && Math.abs(y - 2) <= 4 && Math.abs(a) + Math.abs(y - 2) <= 7 ? of(Mars.SHELL) : null;
                if (n == 19) return at == 2 || module != LAB && !(Math.abs(a) <= 1 && y >= 1 && y <= 3) ? of(Mars.HULL) : of(Mars.HULL_GLASS);
                if (at == 2) return module == GARDEN && y > 2 && n % 4 != 0 ? of(Mars.HULL_GLASS) : skin(n, a, y, module == LAB ? 3 : 1, module == LAB);
                return furniture(module, a, y, n);
            }
            case CUPOLA -> {
                // короткий переход и стеклянный шар: Земля прямо под ногами
                int a = x - SECOND;
                double r = Math.sqrt(a * a + (y - 1.5) * (y - 1.5) + (z - 14) * (z - 14));
                if (y == -1 && r <= 6.5) return of(Mars.DIAMOND_GLASS);
                if (r < 5.4) return y < -1 ? null : air;
                if (z >= 5 && z < 10 && tube(a, y) == 1) return air;
                if (r <= 6.5 && y >= -1) return y == 1 && Math.abs(a) != 6 && Math.abs(z - 14) != 6 ? of(Mars.SHELL) : (a == 0 || z == 14) && y > 5 ? of(Mars.SHELL) : of(Mars.HULL_GLASS);
                if (r <= 6.5) return null;
                return z >= 5 && z < 10 && tube(a, y) == 2 ? skin(z, a, y, 1, false) : null;
            }
            case HANGAR -> {
                // открытая палуба с дугами: над ней должно быть небо
                if (x >= FAR || x < FAR - 17 || Math.abs(z) > 9) return null;
                int n = FAR - x;
                boolean rim = n == 17 || Math.abs(z) == 9;
                if (y == -1) return rim ? of(Mars.HAZARD) : n % 5 == 3 && Math.abs(z) == 4 ? of(Mars.HULL_LIGHT) : n % 5 == 0 || z % 4 == 0 ? of(Mars.PANEL) : of(Mars.HULL);
                if (y == -2 && (n % 5 == 0 || Math.abs(z) == 8)) return of(Mars.HULL);
                double d = Math.hypot(z, y + 1);
                if (n % 6 == 2 && y >= 0 && d > 8.5 && d <= 9.5 && Math.abs(z) > 3) return of(y > 6 ? Mars.HULL_LIGHT : Mars.SHELL);
                return y >= 0 && y <= 3 ? air : null;
            }
        }
        return null;
    }

    private static BlockState furniture(int module, int a, int y, int n) {
        BlockState air = Blocks.AIR.defaultBlockState();
        if (module == GARDEN) {
            // грядки по бокам, вода не нужна: корни висят в растворе
            boolean bed = Math.abs(a) == 2 && n >= 7 && n <= 17;
            if (bed && y == 0) return of(Mars.HYDROPONIC);
            if (bed && y == 1) return (n < 11 ? Blocks.WHEAT : n < 14 ? Blocks.CARROTS : Blocks.POTATOES).defaultBlockState().setValue(BlockStateProperties.AGE_7, 7);
            return air;
        }
        if (module == LAB) {
            if (y == 0 && n == 17 && a == 0) return of(Mars.ORBITAL_LAB);
            if (y == 0 && Math.abs(a) == 2 && n >= 8 && n <= 16) return n % 3 == 0 ? Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP) : of(Mars.PANEL);
            return air;
        }
        // каюты: четыре койки, шкафы и ковёр
        if (y == 0 && Math.abs(a) == 2 && (n == 8 || n == 9 || n == 13 || n == 14)) {
            boolean head = n == 9 || n == 14;
            return Blocks.ORANGE_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(BlockStateProperties.BED_PART, head ? net.minecraft.world.level.block.state.properties.BedPart.HEAD : net.minecraft.world.level.block.state.properties.BedPart.FOOT);
        }
        if (y == 0 && Math.abs(a) == 2 && (n == 11 || n == 16 || n == 17)) return Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
        if (y == 0 && Math.abs(a) <= 1 && n > 5 && n < 18) return Blocks.WHITE_CARPET.defaultBlockState();
        return air;
    }

    // ------------------------------------------------------------------ сборка из блоков

    /** Ставит модуль. Второй раз не ставится: внутри уже могло что-то быть. */
    static void build(ServerLevel level, BlockPos pad, int module, int mask) {
        for (int cx = pad.getX() + X0 >> 4; cx <= pad.getX() + X1 >> 4; cx++) for (int cz = pad.getZ() + Z0 >> 4; cz <= pad.getZ() + Z1 >> 4; cz++) level.getChunk(cx, cz);
        for (int pass = 0; pass < 2; pass++) for (int y = Y0; y <= Y1; y++) for (int x = X0; x <= X1; x++) for (int z = Z0; z <= Z1; z++) {
            BlockState state = part(module, mask, x, y, z);
            if (state == null) continue;
            // сперва стены и пол, потом всё, что на них стоит
            boolean loose = !state.isAir() && !state.isSolidRender(level, pad) && !state.is(Mars.HULL_GLASS.get()) && !state.is(Mars.DIAMOND_GLASS.get());
            if (loose != (pass == 1)) continue;
            BlockPos at = pad.offset(x, y, z);
            if (state.isAir() && level.isEmptyBlock(at)) continue;
            level.setBlock(at, state, 2 | 16);
        }
        if (module == CORE) {
            door(level, pad.offset(-9, 0, 0), Direction.WEST);
            level.setBlock(pad.offset(MAST, 0, 2), of(Mars.STATION_CONSOLE).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH), 2);
            level.setBlock(pad.offset(MAST, 0, -2), of(Mars.POWER_NODE).setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), 2);
        } else {
            // заглушка в коридоре открывается, заодно выравниваются кромки
            for (int y = 0; y <= 3; y++) for (int x = FAR; x <= NEAR; x++) for (int z = -4; z <= 4; z++) {
                BlockState now = part(CORE, mask, x, y, z), was = part(CORE, mask & ~(1 << module), x, y, z);
                if (now != null && !now.equals(was)) level.setBlock(pad.offset(x, y, z), now, 2);
            }
            if (module == HANGAR) door(level, pad.offset(FAR, 0, 0), Direction.WEST);
        }
    }

    private static void door(ServerLevel level, BlockPos at, Direction facing) {
        BlockState door = Mars.PRESSURE_DOOR.get().defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, facing);
        level.setBlock(at, door, 18);
        level.setBlock(at.above(), door.setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 18);
    }

    /** Первая посадка: станция разворачивается со всем, что уже заказано. */
    static void unfold(ServerLevel level, BlockPos pad) {
        MarsData data = MarsData.get(level.getServer());
        data.outpost |= 1;
        for (int m = 0; m < MODULES.size(); m++) if (has(data, m)) build(level, pad, m, data.outpost);
        data.setDirty();
    }

    // ------------------------------------------------------------------ воздух и трос

    private static int counted = -1;
    private static LongOpenHashSet cells;

    static void clear() {
        counted = -1;
    }

    /** Внутри станции воздух есть всегда: систему держат её собственные баки. */
    private static LongOpenHashSet inside(BlockPos pad, int mask) {
        if (counted == mask) return cells;
        cells = new LongOpenHashSet();
        for (int m = 0; m < HANGAR; m++) if ((mask & 1 << m) != 0) for (int x = X0; x <= X1; x++) for (int y = 0; y <= 8; y++) for (int z = Z0; z <= Z1; z++) {
            if (x > -10) continue;
            BlockState state = part(m, mask, x, y, z);
            if (state != null && !state.isSolid()) cells.add(pad.offset(x, y, z).asLong());
            else if (state != null && (y < 4 && y > -1) && (state.is(Mars.ORBITAL_LAB.get()) || state.is(Blocks.BARREL) || state.is(Mars.HYDROPONIC.get()))) cells.add(pad.offset(x, y, z).asLong());
        }
        counted = mask;
        return cells;
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        BlockPos pad = data.pads[Flight.STATION];
        if (pad == null || data.outpost == 0) return;
        if (level.getGameTime() % 40 == 0) Oxygen.put(level, pad.offset(MAST, 2, 0), new Oxygen.Room(inside(pad, data.outpost), true, level.getGameTime() + 100, new LongOpenHashSet()));
        // кто сорвался с палубы, того возвращает страховочный трос
        for (ServerPlayer player : List.copyOf(level.players())) if (player.getY() < pad.getY() - 48 && player.isAlive() && !player.isSpectator()) {
            if (player.isPassenger()) player.stopRiding();
            player.teleportTo(level, pad.getX() - 6.5, pad.getY() + 0.2, pad.getZ() + 0.5, 90, 0);
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            player.setData(Mars.AIR.get(), Math.max(200, player.getData(Mars.AIR.get()) - 1200));
            player.displayClientMessage(Component.translatable("pocketsun.belt.tether"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1, 0.6f);
        }
    }

    /** Сколько тока даёт силовой узел: крылья энергоблока ловят Солнце круглые сутки. */
    static int power(MarsData data) {
        return has(data, ENERGY) ? 2400 : 160;
    }

    // ------------------------------------------------------------------ окно стапеля и пульта

    private static CompoundTag state(ServerPlayer player, BlockPos pos, boolean yard) {
        MarsData data = MarsData.get(player.server);
        CompoundTag tag = new CompoundTag();
        tag.putLong("pos", pos.asLong());
        tag.putBoolean("yard", yard);
        tag.putInt("stage", data.yard);
        tag.putIntArray("given", data.yardGiven);
        tag.putInt("mask", data.outpost);
        tag.putBoolean("sky", player.level().canSeeSky(pos.above()));
        tag.putBoolean("mars", player.level().dimension() == Mars.LEVEL);
        ListTag have = new ListTag();
        for (List<Rocket.Need> needs : yard ? STAGES : COSTS) {
            int[] row = new int[3];
            for (int i = 0; i < 3; i++) row[i] = player.isCreative() ? needs.get(i).count() : Rocket.count(player, needs.get(i));
            have.add(new net.minecraft.nbt.IntArrayTag(row));
        }
        tag.put("have", have);
        return tag;
    }

    static void open(ServerPlayer player, BlockPos pos, boolean yard) {
        PacketDistributor.sendToPlayer(player, new MarsNetwork.OutpostState(true, state(player, pos, yard)));
    }

    /** Кнопки окна: 0 - обновить, 1 - внести детали на стапель, 2 - запуск, 10 и дальше - построить модуль. */
    static void act(ServerPlayer player, BlockPos pos, int kind) {
        if (!player.blockPosition().closerThan(pos, 8)) return;
        BlockState block = player.level().getBlockState(pos);
        boolean yard = block.is(Mars.STATION_YARD.get());
        if (!yard && !block.is(Mars.STATION_CONSOLE.get())) return;
        MarsData data = MarsData.get(player.server);
        ServerLevel level = player.serverLevel();
        if (yard && kind == 1 && data.yard < STAGES.size() && data.outpost == 0) {
            List<Rocket.Need> needs = STAGES.get(data.yard);
            boolean full = true, any = false;
            for (int i = 0; i < 3; i++) {
                int left = Math.max(0, needs.get(i).count() - data.yardGiven[i]), taken = player.isCreative() ? left : Rocket.take(player, needs.get(i), left);
                data.yardGiven[i] += taken;
                any |= taken > 0;
                full &= data.yardGiven[i] >= needs.get(i).count();
            }
            if (any) level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1);
            if (full) {
                data.yard++;
                data.yardGiven = new int[3];
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8f, 0.7f);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 2.2, pos.getZ() + 0.5, 60, 0.7, 1.2, 0.7, 0.3);
            }
            refresh(level, pos);
            data.setDirty();
        } else if (yard && kind == 2 && data.yard >= STAGES.size() && data.outpost == 0 && level.dimension() == Mars.LEVEL && level.canSeeSky(pos.above())) {
            data.outpost = 1;
            data.yard = 0;
            data.setDirty();
            refresh(level, pos);
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4, 0.5f);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 140, 3, 0.4, 3, 0.04);
            for (ServerPlayer near : level.players()) {
                MarsEvents.award(near, "station_launch");
                MarsNetwork.guard(near, 640);
                PacketDistributor.sendToPlayer(near, new MarsNetwork.Cut(12, pos, 1, ""));
            }
            return;
        } else if (!yard && kind >= 10 && kind < 9 + MODULES.size() && !has(data, kind - 9)) {
            int module = kind - 9;
            List<Rocket.Need> needs = COSTS.get(module - 1);
            boolean ready = player.isCreative();
            if (!ready) {
                ready = true;
                for (Rocket.Need need : needs) ready &= Rocket.count(player, need) >= need.count();
                if (ready) for (Rocket.Need need : needs) Rocket.take(player, need, need.count());
            }
            if (ready && data.pads[Flight.STATION] != null) {
                data.outpost |= 1 << module;
                data.setDirty();
                build(level, data.pads[Flight.STATION], module, data.outpost);
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2, 0.7f);
                level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.7f, 0.5f);
                for (ServerPlayer near : level.players()) {
                    MarsEvents.title(near, "pocketsun.outpost.module." + MODULES.get(module), "pocketsun.outpost.done");
                    if (data.outpost == (1 << MODULES.size()) - 1) MarsEvents.award(near, "station_full");
                }
            }
        }
        PacketDistributor.sendToPlayer(player, new MarsNetwork.OutpostState(false, state(player, pos, yard)));
    }

    private static void refresh(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof YardEntity entity) entity.show();
    }

    // ------------------------------------------------------------------ стапель и пульт

    /** Стапель: на нём растёт станция, пока не наберётся на запуск. */
    public static class Yard extends BaseEntityBlock {
        public Yard(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BaseEntityBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new YardEntity(pos, state);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                if (level.getBlockEntity(pos) instanceof YardEntity entity) entity.show();
                open(server, pos, true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class YardEntity extends BlockEntity {
        /** Сколько этапов готово: по нему рисуется то, что стоит на стапеле. */
        public int stage;

        public YardEntity(BlockPos pos, BlockState state) {
            super(Mars.YARD_ENTITY.get(), pos, state);
        }

        void show() {
            if (!(level instanceof ServerLevel server)) return;
            stage = MarsData.get(server.getServer()).yard;
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("stage", stage);
            return tag;
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("stage", stage);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            stage = tag.getInt("stage");
        }
    }

    /** Пульт станции: отсюда заказывают новые модули. */
    public static class Console extends HorizontalDirectionalBlock {
        public Console(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                if (here(level)) open(server, pos, false);
                else player.displayClientMessage(Component.translatable("pocketsun.outpost.elsewhere"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    private Outpost() {
    }
}
