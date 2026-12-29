package dev.holyalt.pocketsun.mars;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Сеть баз: что происходит на каждой планете, рейсы грузовых ракет, контракты программы и правила экспедиции. */
@EventBusSubscriber(modid = "pocketsun")
public final class Hub {
    // ------------------------------------------------------------------ базы

    /** База известна сети по своему пульту. Показания снимаются, пока рядом кто-то есть; потом помнятся последние. */
    static final class Site {
        final int place;
        final BlockPos pos;
        String name = "";
        long seen = -1;
        boolean sealed;
        int air, charge, flow, heat, alarm;

        Site(int place, BlockPos pos) {
            this.place = place;
            this.pos = pos;
        }
    }

    /** Тревоги: 0 - порядок, 1 - нет герметичности, 2 - кончается воздух, 3 - кончился ток. */
    private static int alarm(Site site, boolean was) {
        return was && !site.sealed ? 1 : site.sealed && site.air < 120 ? 2 : site.sealed && site.charge == 0 && site.flow < 0 ? 3 : 0;
    }

    static void add(ServerLevel level, BlockPos pos) {
        int place = Space.PLACES.indexOf(level.dimension());
        if (place >= 0 && find(level, pos) == null) {
            MarsData data = MarsData.get(level.getServer());
            data.sites.add(new Site(place, pos.immutable()));
            data.setDirty();
        }
    }

    static void remove(ServerLevel level, BlockPos pos) {
        MarsData data = MarsData.get(level.getServer());
        if (data.sites.remove(find(level, pos))) data.setDirty();
    }

    static Site find(ServerLevel level, BlockPos pos) {
        int place = Space.PLACES.indexOf(level.dimension());
        for (Site site : MarsData.get(level.getServer()).sites) if (site.place == place && site.pos.equals(pos)) return site;
        return null;
    }

    private static Component title(MarsData data, Site site) {
        if (!site.name.isEmpty()) return Component.literal(site.name);
        int n = 1;
        for (Site other : data.sites) {
            if (other == site) break;
            if (other.place == site.place) n++;
        }
        return Component.translatable("pocketsun.hub.base", Component.translatable("pocketsun.body." + Space.NAMES.get(site.place)), n);
    }

    private static void look(MinecraftServer server, MarsData data, Site site) {
        ServerLevel level = Flight.level(server, site.place);
        if (level == null || !level.isLoaded(site.pos)) return;
        if (!level.getBlockState(site.pos).is(Mars.MONITOR.get())) {
            data.sites.remove(site);
            return;
        }
        boolean was = site.sealed;
        int[] power = Base.power(level, site.pos);
        site.sealed = Oxygen.near(level, site.pos, 40).stream().anyMatch(Oxygen.Room::sealed);
        site.air = power[5];
        site.charge = power[1] == 0 ? 0 : Math.round(power[0] * 100f / power[1]);
        site.flow = power[2] - power[3];
        site.heat = Heat.ambient(level, site.pos);
        site.seen = level.getGameTime();
        int alarm = alarm(site, was || site.alarm == 1);
        if (alarm > 0 && site.alarm == 0) {
            Component text = Component.translatable("pocketsun.hub.alarm", title(data, site), Component.translatable("pocketsun.hub.alarm." + alarm)).withStyle(style -> style.withColor(0xFF8060));
            for (ServerPlayer player : server.getPlayerList().getPlayers()) if (Space.harsh(player.level())) {
                player.sendSystemMessage(text);
                player.playNotifySound(Venus.sound("air_alarm"), SoundSource.MASTER, 0.5f, 1);
            }
        }
        site.alarm = alarm;
    }

    // ------------------------------------------------------------------ контракты

    /** Виды: привезти вещи, починить маяк, пережить стихию под открытым небом, перевезти груз ракетой. */
    static final int BRING = 0, BEACON = 1, ENDURE = 2, FREIGHT = 3;
    private static final int OFFERS = 5, TAKEN = 3, FRESH = 24000;

    static final class Contract {
        int id, kind, place, need, have, count;
        /** Что принести и что дадут. */
        String item = "", prize = "";
        BlockPos at;
        boolean taken, done, built;
    }

    private record Lot(String item, int count) {
    }

    private static Lot lot(String item, int count) {
        return new Lot(item, count);
    }

    /** Что просят на каждой планете: Марс, Фобос, Деймос, Венера, Меркурий, пояс. На Юпитере добывать пока нечего. */
    private static final List<List<Lot>> WANTED = List.of(
            List.of(lot("pocketsun:titanium_ingot", 24), lot("pocketsun:mars_ice", 32), lot("pocketsun:sulfur", 16), lot("pocketsun:helium_crystal", 8), lot("pocketsun:nickel_ingot", 14), lot("minecraft:iron_ingot", 48), lot("pocketsun:oxyfruit", 16)),
            List.of(lot("pocketsun:phobosite_ingot", 12)),
            List.of(lot("pocketsun:deimos_crystal", 12)),
            List.of(lot("pocketsun:tungsten_ingot", 14), lot("pocketsun:bismuth_ingot", 16), lot("pocketsun:acid_flask", 6), lot("pocketsun:rhenium_ingot", 6)),
            List.of(lot("pocketsun:magnesium_ingot", 18), lot("pocketsun:chromium_ingot", 12), lot("pocketsun:graphite", 28), lot("pocketsun:raw_core", 5), lot("pocketsun:ancient_ice", 24)),
            List.of(lot("pocketsun:platinum_ingot", 8), lot("pocketsun:raw_nickel", 24)),
            List.of(lot("pocketsun:helium3_cell", 6), lot("pocketsun:metallic_hydrogen", 5), lot("pocketsun:ammonia_cell", 8)),
            List.of(lot("pocketsun:bright_salt", 32)),
            List.of(lot("pocketsun:osmium_ingot", 10), lot("pocketsun:sulfur_frost", 32)),
            List.of(lot("pocketsun:rhodium_ingot", 10)),
            List.of(lot("pocketsun:neodymium_ingot", 10), lot("pocketsun:cryo_sprout", 24)),
            List.of(lot("pocketsun:palladium_ingot", 10), lot("pocketsun:spore_bulb", 8)),
            List.of(lot("pocketsun:deuterium_cell", 6), lot("pocketsun:ring_dust_b", 24), lot("pocketsun:saturnite_ingot", 10)),
            List.of(lot("pocketsun:tantalum_ingot", 10), lot("pocketsun:liquid_methane_cell", 8), lot("pocketsun:lumen_jelly", 6)),
            List.of(lot("pocketsun:hafnium_ingot", 10)),
            List.of(lot("pocketsun:ruthenium_ingot", 10)),
            List.of(lot("pocketsun:germanium_ingot", 10), lot("pocketsun:geyser_brine", 8), lot("pocketsun:sea_nodule", 16)),
            List.of(lot("pocketsun:storm_diamond", 8), lot("pocketsun:superionic_ice", 10)),
            List.of(lot("pocketsun:niobium_ingot", 10)),
            List.of(lot("pocketsun:yttrium_ingot", 10)),
            List.of(lot("pocketsun:storm_diamond", 12), lot("pocketsun:superionic_ice", 14)),
            List.of(lot("pocketsun:scandium_ingot", 10), lot("pocketsun:liquid_nitrogen_cell", 8)),
            List.of(lot("pocketsun:vanadium_ingot", 10)),
            List.of(lot("pocketsun:plutonium_ingot", 10), lot("pocketsun:pluto_sample", 3)),
            List.of(lot("pocketsun:cesium_ingot", 10), lot("pocketsun:charon_sample", 3)),
            List.of(lot("pocketsun:lutetium_ingot", 10), lot("pocketsun:haumea_sample", 3)),
            List.of(lot("pocketsun:selenium_ingot", 10), lot("pocketsun:makemake_sample", 3)),
            List.of(lot("pocketsun:holmium_ingot", 10), lot("pocketsun:eris_sample", 3)));
    /** Награды по ступеням: чем дальше планета, тем ценнее. */
    private static final List<List<Lot>> PRIZES = List.of(
            List.of(lot("pocketsun:star_shard", 2), lot("pocketsun:fuel_cell", 10), lot("pocketsun:oxygen_canister", 10), lot("minecraft:diamond", 5), lot("pocketsun:copper_plate", 20), lot("pocketsun:superconductor", 3), lot("minecraft:golden_carrot", 24)),
            List.of(lot("pocketsun:deimos_fuel_rod", 3), lot("pocketsun:superconductor", 6), lot("pocketsun:iridium_ingot", 4), lot("pocketsun:star_shard", 4), lot("pocketsun:phobosite_plate", 8)),
            List.of(lot("pocketsun:ember_fuel_rod", 3), lot("pocketsun:refractory_ingot", 4), lot("pocketsun:coolant_cell", 6), lot("pocketsun:rhenium_ingot", 5), lot("minecraft:diamond", 14)),
            List.of(lot("pocketsun:magnesium_fuel_rod", 3), lot("pocketsun:solar_steel_ingot", 4), lot("pocketsun:refractory_plate", 10), lot("pocketsun:raw_core", 4)),
            List.of(lot("pocketsun:stellar_alloy", 2), lot("pocketsun:solar_steel_plate", 10), lot("pocketsun:living_iron", 2), lot("pocketsun:magnesium_fuel_rod", 6)),
            List.of(lot("pocketsun:plasma_rod", 2), lot("pocketsun:galilean_ingot", 5), lot("pocketsun:cryofluid_cell", 8), lot("pocketsun:core_fragment", 2)),
            List.of(lot("pocketsun:fusion_rod", 2), lot("pocketsun:saturn_crystal", 3), lot("pocketsun:liquid_helium_cell", 6), lot("pocketsun:kronium_fragment", 1), lot("pocketsun:jovium_ingot", 3)),
            List.of(lot("pocketsun:helion_rod", 2), lot("pocketsun:cryoconductor_ingot", 5), lot("pocketsun:caelium_fragment", 1), lot("pocketsun:kronium_ingot", 2)),
            List.of(lot("pocketsun:superionic_rod", 2), lot("pocketsun:skysteel_plate", 8), lot("pocketsun:neptunium_fragment", 1), lot("pocketsun:caelium_ingot", 2)),
            List.of(lot("pocketsun:antimatter_rod", 1), lot("pocketsun:abyssal_plate", 10), lot("pocketsun:neptunium_ingot", 2), lot("pocketsun:dawnsteel_ingot", 3)));

    private static int grade(int place) {
        return new int[]{0, 1, 1, 2, 3, 4, 4, 4, 5, 5, 5, 5, 6, 6, 6, 6, 6, 7, 7, 7, 8, 8, 8, 9, 9, 9, 9, 9}[place];
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    /** Экспедиция уже бывала в этом мире. */
    private static boolean known(MarsData data, int place) {
        return place == 0 || data.pads[place] != null;
    }

    private static Contract offer(MarsData data, RandomSource random) {
        List<Integer> places = new ArrayList<>();
        for (int p = 0; p < Space.PLACES.size(); p++) if (known(data, p)) places.add(p);
        // дальние миры предлагаются чаще: на Марсе игрок всё уже видел
        int place = places.get(Math.max(random.nextInt(places.size()), random.nextInt(places.size())));
        Contract made = new Contract();
        made.id = ++data.lastContract;
        made.place = place;
        boolean storms = place == 0 || place == Flight.VENUS || place == Flight.MERCURY, land = place != Flight.BELT && !Flight.giant(place);
        int roll = random.nextInt(100);
        made.kind = roll < 48 && !WANTED.get(place).isEmpty() ? BRING : roll < 72 && land ? BEACON : roll < 88 && storms ? ENDURE : data.docks.size() > 1 ? FREIGHT : !WANTED.get(place).isEmpty() ? BRING : FREIGHT;
        if (made.kind == BRING) {
            Lot lot = WANTED.get(place).get(random.nextInt(WANTED.get(place).size()));
            made.item = lot.item;
            made.need = Math.max(1, Math.round(lot.count * (0.75f + 0.6f * random.nextFloat())));
        } else if (made.kind == BEACON) {
            BlockPos from = place == 0 ? data.crash : data.pads[place];
            double a = random.nextDouble() * Math.PI * 2, far = 170 + random.nextInt(230);
            made.at = new BlockPos(from.getX() + (int) (Math.cos(a) * far), 0, from.getZ() + (int) (Math.sin(a) * far));
            made.need = 1;
        } else if (made.kind == ENDURE) made.need = place == Flight.MERCURY ? 20 : 60;
        else made.need = 12 + random.nextInt(4) * 6;
        List<Lot> prizes = PRIZES.get(grade(place));
        Lot prize = prizes.get(random.nextInt(prizes.size()));
        if (prize.item.equals(made.item)) prize = prizes.get((prizes.indexOf(prize) + 1) % prizes.size());
        // доверие программы растёт с каждым контрактом: до половины сверху
        made.prize = prize.item;
        made.count = Math.max(1, Math.round(prize.count * (1 + Math.min(10, data.trust) * 0.05f)));
        return made;
    }

    private static void contracts(MinecraftServer server, MarsData data) {
        RandomSource random = server.overworld().random;
        if (--data.contractsNext <= 0) {
            data.contractsNext = FRESH / 20;
            data.contracts.removeIf(c -> !c.taken);
        }
        while (data.contracts.size() < OFFERS) {
            Contract made = offer(data, random);
            // двух одинаковых поручений сразу не бывает
            for (int i = 0; i < 6 && twin(data, made); i++) made = offer(data, random);
            data.contracts.add(made);
        }
        for (Contract contract : data.contracts) {
            if (!contract.taken || contract.done) continue;
            ServerLevel level = Flight.level(server, contract.place);
            if (level == null) continue;
            if (contract.kind == ENDURE) {
                boolean rough = contract.place == 0 ? data.storm > 0 : contract.place == Flight.VENUS ? data.venusWeather > Venus.CALM : data.mercuryWeather == Mercury.FLARE;
                if (rough && level.players().stream().anyMatch(p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && level.canSeeSky(p.blockPosition().above())) && ++contract.have >= contract.need) finish(server, data, contract);
            } else if (contract.kind == BEACON) beacon(level, contract);
        }
    }

    private static boolean twin(MarsData data, Contract made) {
        return data.contracts.stream().anyMatch(c -> c.kind == made.kind && c.place == made.place && c.item.equals(made.item));
    }

    /** Маяк появляется, когда к нему подходят; издали его выдаёт столб искр. */
    private static void beacon(ServerLevel level, Contract contract) {
        BlockPos at = contract.at;
        for (ServerPlayer player : level.players()) {
            double far = Math.hypot(player.getX() - at.getX(), player.getZ() - at.getZ());
            if (far > 200 || !level.hasChunk(at.getX() >> 4, at.getZ() >> 4)) continue;
            if (!contract.built) {
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
                contract.at = at = top.above(3);
                contract.built = true;
                level.setBlock(top.below(), Mars.HULL.get().defaultBlockState(), 3);
                for (int k = 0; k < 3; k++) level.setBlock(top.above(k), (k == 0 ? Mars.HAZARD.get() : Mars.HULL.get()).defaultBlockState(), 3);
                level.setBlock(at, Mars.BEACON.get().defaultBlockState(), 3);
                MarsData.get(level.getServer()).setDirty();
            }
            for (int k = 0; k < 14; k++) level.sendParticles(player, ParticleTypes.END_ROD, true, at.getX() + 0.5, at.getY() + 2 + k * 3, at.getZ() + 0.5, 2, 0.1, 1.2, 0.1, 0.005);
        }
    }

    private static void finish(MinecraftServer server, MarsData data, Contract contract) {
        contract.have = contract.need;
        contract.done = true;
        data.setDirty();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) if (Space.harsh(player.level())) {
            player.sendSystemMessage(Component.translatable("pocketsun.contract.done").withStyle(style -> style.withColor(0x80F0A0)));
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.MASTER, 0.6f, 1.4f);
        }
    }

    /** Грузовая ракета долетела: столько занятых ячеек она привезла. */
    static void freight(MinecraftServer server, MarsData data, int to, int boxes) {
        for (Contract contract : data.contracts) if (contract.taken && !contract.done && contract.kind == FREIGHT && contract.place == to) {
            contract.have = Math.min(contract.need, contract.have + boxes);
            if (contract.have >= contract.need) finish(server, data, contract);
        }
    }

    private static Contract contract(MarsData data, int id) {
        for (Contract contract : data.contracts) if (contract.id == id) return contract;
        return null;
    }

    /** Главная кнопка контракта: взять, сдать вещи или забрать награду. */
    private static void press(ServerPlayer player, MarsData data, int id) {
        Contract contract = contract(data, id);
        if (contract == null) return;
        if (!contract.taken) {
            if (data.contracts.stream().filter(c -> c.taken).count() >= TAKEN) player.displayClientMessage(Component.translatable("pocketsun.contract.many"), true);
            else contract.taken = true;
            return;
        }
        if (contract.kind == BRING && !contract.done) {
            Item wanted = item(contract.item);
            int left = contract.need - contract.have;
            if (player.isCreative()) left = 0;
            else for (ItemStack stack : player.getInventory().items) if (left > 0 && stack.is(wanted)) {
                int part = Math.min(left, stack.getCount());
                stack.shrink(part);
                left -= part;
            }
            contract.have = contract.need - left;
            contract.done = left == 0;
            if (!contract.done) player.displayClientMessage(Component.translatable("pocketsun.contract.left", left), true);
        }
        if (!contract.done) return;
        data.contracts.remove(contract);
        data.trust++;
        ItemStack prize = new ItemStack(item(contract.prize));
        for (int left = contract.count; left > 0; ) {
            ItemStack part = prize.copyWithCount(Math.min(left, prize.getMaxStackSize()));
            left -= part.getCount();
            if (!player.addItem(part)) player.drop(part, false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 0.8f);
        MarsEvents.award(player, "contract");
        if (data.trust >= 10) MarsEvents.award(player, "trusted");
    }

    // ------------------------------------------------------------------ экран

    private static final Map<UUID, BlockPos> OPEN = new HashMap<>();

    static void clear() {
        OPEN.clear();
    }

    static void open(ServerPlayer player, BlockPos pos) {
        OPEN.put(player.getUUID(), pos.immutable());
        send(player, true);
        MarsEvents.award(player, "network");
    }

    private static boolean near(ServerPlayer player) {
        BlockPos pos = OPEN.get(player.getUUID());
        return pos != null && pos.closerThan(player.blockPosition(), 10) && (player.level().getBlockState(pos).is(Mars.MONITOR.get()) || player.level().getBlockState(pos).is(Mars.TERMINAL.get()));
    }

    static boolean master(ServerPlayer player) {
        return player.hasPermissions(2) || player.server.isSingleplayer();
    }

    static void send(ServerPlayer player, boolean open) {
        MarsData data = MarsData.get(player.server);
        CompoundTag tag = new CompoundTag();
        ListTag sites = new ListTag(), docks = new ListTag(), contracts = new ListTag();
        for (Site site : data.sites) {
            CompoundTag t = save(site);
            t.putString("title", Component.Serializer.toJson(title(data, site), player.registryAccess()));
            ServerLevel level = Flight.level(player.server, site.place);
            t.putBoolean("live", level != null && level.isLoaded(site.pos));
            t.putInt("ago", site.seen < 0 || level == null ? -1 : (int) ((level.getGameTime() - site.seen) / 20));
            sites.add(t);
        }
        for (Cargo.Dock dock : data.docks) docks.add(Cargo.row(data, dock));
        for (Contract contract : data.contracts) contracts.add(save(contract));
        tag.put("sites", sites);
        tag.put("docks", docks);
        tag.put("contracts", contracts);
        tag.putInt("trust", data.trust);
        tag.putInt("fresh", data.contractsNext);
        tag.putBoolean("master", master(player));
        PacketDistributor.sendToPlayer(player, new MarsNetwork.HubState(open, tag));
    }

    /** Кнопки экрана: 0 - обновить, 1 - следующая цель площадки, 2 - расписание, 3 - отправить, 4 - контракт, 5 - отказ, 6 - набор правил, 7 - одно правило, 8 - открыть с пульта базы. */
    static void act(ServerPlayer player, int kind, int a, int b) {
        if (kind == 30) {
            Observatory.observe(player, a);
            return;
        }
        if (kind == 8) {
            BlockPos pos = Base.watching(player);
            if (pos != null) open(player, pos);
            return;
        }
        if (!near(player)) return;
        MarsData data = MarsData.get(player.server);
        if (kind >= 1 && kind <= 3) Cargo.remote(player, a, kind);
        else if (kind == 4) press(player, data, a);
        else if (kind == 5) data.contracts.removeIf(c -> c.id == a && c.taken && !c.done);
        else if (kind == 6 && master(player) && a >= 0 && a < Rules.VALUES.length) Rules.set(player.server, Rules.VALUES[a]);
        else if (kind == 7 && master(player) && a >= 0 && a < Rules.NAMES.size()) {
            int[] values = data.rules.clone();
            values[a] = Math.max(0, Math.min(Rules.MOST, values[a] + Math.max(-25, Math.min(25, b))));
            Rules.set(player.server, values);
        }
        data.setDirty();
        send(player, false);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 3) return;
        MarsData data = MarsData.get(server);
        if (!data.touched) return;
        if (server.getTickCount() % 100 == 3) for (Site site : List.copyOf(data.sites)) look(server, data, site);
        contracts(server, data);
        data.setDirty();
    }

    // ------------------------------------------------------------------ сохранение

    private static CompoundTag save(Site site) {
        CompoundTag t = new CompoundTag();
        t.putInt("place", site.place);
        t.putLong("pos", site.pos.asLong());
        t.putString("name", site.name);
        t.putLong("seen", site.seen);
        t.putBoolean("sealed", site.sealed);
        t.putIntArray("now", new int[]{site.air, site.charge, site.flow, site.heat, site.alarm});
        return t;
    }

    private static CompoundTag save(Contract c) {
        CompoundTag t = new CompoundTag();
        t.putInt("id", c.id);
        t.putIntArray("is", new int[]{c.kind, c.place, c.need, c.have, c.count});
        t.putString("item", c.item);
        t.putString("prize", c.prize);
        if (c.at != null) t.putLong("at", c.at.asLong());
        t.putBoolean("taken", c.taken);
        t.putBoolean("done", c.done);
        t.putBoolean("built", c.built);
        return t;
    }

    static CompoundTag save(MarsData data) {
        CompoundTag tag = new CompoundTag();
        ListTag sites = new ListTag(), contracts = new ListTag();
        for (Site site : data.sites) sites.add(save(site));
        for (Contract contract : data.contracts) contracts.add(save(contract));
        tag.put("sites", sites);
        tag.put("contracts", contracts);
        tag.putInt("trust", data.trust);
        tag.putInt("last", data.lastContract);
        tag.putInt("next", data.contractsNext);
        return tag;
    }

    static void load(MarsData data, CompoundTag tag) {
        for (Tag each : tag.getList("sites", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            Site site = new Site(t.getInt("place"), BlockPos.of(t.getLong("pos")));
            site.name = t.getString("name");
            site.seen = t.getLong("seen");
            site.sealed = t.getBoolean("sealed");
            int[] now = t.getIntArray("now");
            if (now.length == 5) {
                site.air = now[0];
                site.charge = now[1];
                site.flow = now[2];
                site.heat = now[3];
                site.alarm = now[4];
            }
            data.sites.add(site);
        }
        for (Tag each : tag.getList("contracts", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            int[] is = t.getIntArray("is");
            if (is.length != 5) continue;
            Contract c = new Contract();
            c.id = t.getInt("id");
            c.kind = is[0];
            c.place = is[1];
            c.need = is[2];
            c.have = is[3];
            c.count = is[4];
            c.item = t.getString("item");
            c.prize = t.getString("prize");
            if (t.contains("at")) c.at = BlockPos.of(t.getLong("at"));
            c.taken = t.getBoolean("taken");
            c.done = t.getBoolean("done");
            c.built = t.getBoolean("built");
            data.contracts.add(c);
        }
        data.trust = tag.getInt("trust");
        data.lastContract = tag.getInt("last");
        data.contractsNext = tag.getInt("next");
    }

    // ------------------------------------------------------------------ блоки

    /** Терминал связи: открывает сеть, даже если на базе нет пульта. */
    public static class Terminal extends HorizontalDirectionalBlock {
        public Terminal(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return com.mojang.serialization.MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5f, 1.2f);
                open(server, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** Погасший маяк из контракта: четыре медные пластины возвращают его к жизни. */
    public static class Beacon extends Block {
        public static final BooleanProperty LIT = BlockStateProperties.LIT;
        static final int PLATES = 4;

        public Beacon(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LIT, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (state.getValue(LIT)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!stack.is(Mars.COPPER_PLATE.get()) || stack.getCount() < PLATES && !player.isCreative()) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("pocketsun.contract.plates", PLATES), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (level instanceof ServerLevel server) {
                stack.consume(PLATES, player);
                server.setBlock(pos, state.setValue(LIT, true), 3);
                server.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 1.3f);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.1);
                MarsData data = MarsData.get(server.getServer());
                for (Contract contract : List.copyOf(data.contracts)) if (contract.kind == BEACON && contract.taken && !contract.done && pos.equals(contract.at)) finish(server.getServer(), data, contract);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** Имя базы даёт бирка, как и грузовой площадке. */
    static boolean label(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!stack.is(Items.NAME_TAG) || !stack.has(DataComponents.CUSTOM_NAME)) return false;
        add(level, pos);
        Site site = find(level, pos);
        if (site == null) return false;
        site.name = stack.getHoverName().getString(24);
        stack.consume(1, player);
        MarsData.get(player.server).setDirty();
        level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1, 1.6f);
        return true;
    }

    private Hub() {
    }
}
