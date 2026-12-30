package dev.holyalt.pocketsun.mars;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Журнал экспедиции: открытые места, рекорды и полёты. Заполняется сам, снимки делает клиент. */
@EventBusSubscriber(modid = "pocketsun")
public final class Journal {
    /** Разделы и что в них бывает. */
    public static final List<String> TABS = List.of("mars", "under", "moons", "venus", "mercury", "far", "jovian", "saturn", "ice", "kuiper", "sky");
    public static final List<List<String>> PLACES = List.of(
            List.of("landing", "home", "rust_plains", "dune_sea", "valles_canyon", "tharsis_highlands", "olympus_plateau", "table_mountains", "salt_flats", "polar_cap", "rift", "village"),
            List.of("frozen_caves", "lichen_caves", "aurorite_caves", "ancient_base", "mine", "sun_temple", "ark", "catacombs", "observatory", "frost_crypt", "citadel"),
            List.of("phobos_plains", "deimos_plains"),
            List.of("lava_plains", "volcanic_domes", "folded_plateau", "deep_chasm", "metal_peaks", "crater", "lava_tube"),
            List.of("crater_plains", "caloris_basin", "fault_scarps", "bright_hollows", "eternal_shadow", "core_well", "iron_core"),
            List.of("belt_stone", "belt_carbon", "belt_metal", "belt_ice", "ceres_plains", "occator", "ahuna_mons", "jupiter_clouds"),
            List.of("io_plains", "io_rings", "io_frost", "io_patera", "europa_plains", "europa_lineae", "europa_chaos", "europa_rift", "europa_ocean", "ganymede_dark", "ganymede_grooves", "ganymede_peaks", "callisto_plains", "callisto_spires", "valhalla", "ice_grotto"),
            List.of("saturn_clouds", "titan_dunes", "titan_highlands", "titan_lakes", "titan_glow", "titan_reef", "titan_garden", "rhea_plains", "rhea_cliffs", "rhea_basin", "iapetus_bright", "iapetus_dark", "iapetus_ridge", "enceladus_snow", "enceladus_stripes", "enceladus_craters", "enceladus_ocean"),
            List.of("uranus_clouds", "miranda_plains", "miranda_corona", "miranda_verona", "titania_plains", "titania_canyon", "titania_basin", "neptune_clouds", "triton_rind", "triton_cap", "triton_lakes", "proteus_plains", "proteus_pharos", "proteus_edges", "aerostat"),
            List.of("pluto_highlands", "pluto_sputnik", "pluto_blades", "charon_plains", "charon_serenity", "charon_mordor", "haumea_plains", "haumea_spot", "haumea_shards", "makemake_plains", "makemake_tholin", "makemake_warm", "eris_plains", "eris_ridges", "eris_rift"),
            List.of("dust_storm", "discharge", "meteor_shower", "aurora", "dry_snow", "ice_fog", "quake", "acid_rain", "thunder", "gale", "eruption", "solar_flare", "core_storm", "red_storm", "helium_rain", "methane_rain", "diamond_rain", "dark_spot", "nitrogen_wind", "air_fall"));
    public static final List<String> RECORDS = List.of("days", "walk", "drive", "flights", "fly", "cargo", "outside", "ores", "high", "low", "hot", "cold", "storms", "quakes", "deaths");
    private static final List<String> RUINS = List.of("ancient_base", "mine", "sun_temple", "ark", "catacombs", "observatory", "frost_crypt", "citadel");
    private static final List<String> MARS_SKY = List.of("dry_snow", "ice_fog", "aurora", "meteor_shower", "discharge"), VENUS_SKY = List.of("acid_rain", "thunder", "gale", "eruption");
    private static final int TOTAL = PLACES.stream().mapToInt(List::size).sum();

    /** Где игрок был секунду назад, сколько он уже снаружи и что было в небе. */
    private static final class Trace {
        Vec3 at;
        Level level;
        int outside;
        boolean storm, quake;
    }

    private static final Map<UUID, Trace> TRACES = new HashMap<>();

    static void clear() {
        TRACES.clear();
    }

    private static CompoundTag tag(Player player) {
        return player.getData(Mars.JOURNAL.get());
    }

    private static CompoundTag part(CompoundTag tag, String name) {
        if (!tag.contains(name, Tag.TAG_COMPOUND)) tag.put(name, new CompoundTag());
        return tag.getCompound(name);
    }

    static void count(Player player, String key, double n) {
        CompoundTag num = part(tag(player), "num");
        num.putDouble(key, num.getDouble(key) + n);
    }

    private static void best(CompoundTag num, String key, double value, boolean max) {
        if (!num.contains(key) || (max ? value > num.getDouble(key) : value < num.getDouble(key))) num.putDouble(key, value);
    }

    private static int day(ServerPlayer player) {
        return (int) ((player.level().getGameTime() - tag(player).getLong("start")) / 24000) + 1;
    }

    /** Имя папки со снимками: у каждого мира своё. */
    private static String expedition(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        if (data.expedition.isEmpty()) {
            data.expedition = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            data.setDirty();
        }
        return data.expedition;
    }

    // ------------------------------------------------------------------ наблюдение

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || !Space.harsh(player.level()) || !player.isAlive() || player.isSpectator()) return;
        CompoundTag tag = tag(player), num = part(tag, "num");
        ServerLevel level = player.serverLevel();
        MarsData data = MarsData.get(player.server);
        if (!tag.contains("start")) tag.putLong("start", level.getGameTime());
        if (!tag.getBoolean("given") && data.touched && !player.isPassenger()) {
            tag.putBoolean("given", true);
            ItemStack book = new ItemStack(Mars.EXPEDITION_JOURNAL.get());
            if (!player.addItem(book)) player.drop(book, false);
        }
        Trace trace = TRACES.computeIfAbsent(player.getUUID(), id -> new Trace());
        BlockPos pos = player.blockPosition();
        // путь считаем шагами, а прыжки между мирами и телепорты отбрасываем
        if (trace.at != null && trace.level == level && !player.getAbilities().flying && !(player.getVehicle() instanceof Flight.Ship)) {
            double d = Math.hypot(player.getX() - trace.at.x, player.getZ() - trace.at.z);
            if (d > 0.3 && d < 32) num.putDouble(player.isPassenger() ? "drive" : "walk", num.getDouble(player.isPassenger() ? "drive" : "walk") + d);
        }
        trace.at = player.position();
        trace.level = level;
        if (player.getVehicle() instanceof Flight.Ship) return;
        best(num, "high", pos.getY(), true);
        best(num, "low", pos.getY(), false);
        int heat = Heat.ambient(level, pos);
        best(num, "hot", heat, true);
        best(num, "cold", heat, false);
        boolean air = Oxygen.breathable(level, BlockPos.containing(player.getEyePosition())) || player.getVehicle() instanceof Rover rover && rover.givesAir();
        trace.outside = air ? 0 : trace.outside + 1;
        best(num, "outside", trace.outside, true);
        List<String> here = here(player, data);
        boolean storm = here.contains("dust_storm") || here.contains("thunder") || here.contains("gale") || here.contains("acid_rain") || here.contains("eruption") || here.contains("solar_flare"), quake = here.contains("quake");
        if (storm && !trace.storm) count(player, "storms", 1);
        if (quake && !trace.quake) count(player, "quakes", 1);
        trace.storm = storm;
        trace.quake = quake;
        for (String key : here) discover(player, key);
    }

    /** Всё, что игрок видит сейчас. */
    private static List<String> here(ServerPlayer player, MarsData data) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        List<String> found = new ArrayList<>();
        level.getBiome(pos).unwrapKey().filter(key -> key.location().getNamespace().equals("pocketsun")).ifPresent(key -> found.add(key.location().getPath()));
        boolean sky = level.canSeeSky(pos.above());
        if (level.dimension() == Mars.LEVEL) {
            if (data.touched && data.crash.closerThan(pos, 32)) found.add("landing");
            if (data.village != null && data.villageStage > 0 && data.village.closerThan(pos, 40)) found.add("village");
            if (data.rift != null && data.riftSeen && data.rift.closerThan(pos, 30)) found.add("rift");
            var all = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            for (String name : RUINS) {
                var structure = all.get(Mars.id(name));
                if (structure != null && level.structureManager().getStructureWithPieceAt(pos, structure).isValid()) found.add(name);
            }
            if (sky && data.storm > 0) found.add("dust_storm");
            if (sky && data.weather > 0 && data.weather <= MARS_SKY.size()) found.add(MARS_SKY.get(data.weather - 1));
            if (data.quake > 0) found.add("quake");
        } else if (Venus.here(level)) {
            if (Tubes.here(player)) found.add("lava_tube");
            double[] cone = VenusShape.nearest(Venus.field(level), pos.getX(), pos.getZ(), 400);
            if (cone != null && Math.hypot(pos.getX() - cone[0], pos.getZ() - cone[1]) < 42 && pos.getY() > cone[3] - 24) found.add("crater");
            int kind = data.venusWeather - Venus.CALM - 1;
            if (sky && kind >= 0 && kind < VENUS_SKY.size()) found.add(VENUS_SKY.get(kind));
        }
        if (Mercury.here(level)) {
            if (pos.getY() < MercuryShape.CORE - 2) found.add("iron_core");
            double[] well = MercuryShape.nearest(Mercury.field(level), pos.getX(), pos.getZ(), 14);
            if (well != null && pos.getY() < 90) found.add("core_well");
            if (sky && data.mercuryWeather == Mercury.FLARE) found.add("solar_flare");
            if (data.coreLeft > 0 && Mercury.magnetic(level, pos.getY())) found.add("core_storm");
        }
        if (Jupiter.here(level) && data.jupiterLeft > 0) found.add("red_storm");
        if (Galilean.world(level) == MoonShape.EUROPA && player.isInWater() && pos.getY() < 58) found.add("europa_ocean");
        if (Saturn.here(level) && data.saturnLeft > 0) found.add("helium_rain");
        if (Tide.raining(level)) found.add("methane_rain");
        if (Dwarfs.rough(level)) found.add(Dwarfs.sky(level) == 0 ? "nitrogen_wind" : "air_fall");
        if (IceGiant.here(level) && pos.closerThan(new BlockPos(168, Jupiter.DECK + 6, -2), 14)) found.add("aerostat");
        if (IceGiant.here(level) && IceGiant.rough(level)) found.add(IceGiant.neptune(level) ? "dark_spot" : "diamond_rain");
        if (Galilean.world(level) == IceShape.ENCELADUS && player.isInWater() && pos.getY() < 56) found.add("enceladus_ocean");
        if (Galilean.world(level) == MoonShape.TITAN && pos.getY() < TitanLife.CRUST) found.add(TitanLife.region(Galilean.field(level), pos.getX(), pos.getZ()));
        if ((Galilean.world(level) == MoonShape.GANYMEDE || Galilean.world(level) == MoonShape.CALLISTO) && !sky) for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) if (level.getBlockState(p).is(Mars.CRYO_MOSS.get())) {
            found.add("ice_grotto");
            break;
        }
        if (Oxygen.sealed(level, BlockPos.containing(player.getEyePosition())) && !found.contains("ancient_base")) found.add("home");
        return found;
    }

    private static void discover(ServerPlayer player, String key) {
        CompoundTag places = part(tag(player), "places");
        if (places.contains(key) || PLACES.stream().noneMatch(list -> list.contains(key))) return;
        CompoundTag entry = new CompoundTag();
        entry.putInt("day", day(player));
        entry.putIntArray("at", new int[]{player.blockPosition().getX(), player.blockPosition().getY(), player.blockPosition().getZ()});
        entry.putInt("place", Math.max(0, Space.PLACES.indexOf(player.level().dimension())));
        places.put(key, entry);
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Snap(expedition(player), key));
        player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.7f, 1);
        player.displayClientMessage(Component.translatable("pocketsun.journal.new", Component.translatable("pocketsun.journal." + key)), true);
        if (places.size() >= 12) MarsEvents.award(player, "chronicler");
        if (places.size() >= TOTAL) MarsEvents.award(player, "atlas");
    }

    /** Полёт завершён: строка в журнале у каждого, кто был внутри. */
    static void flight(List<ServerPlayer> crew, int from, int to) {
        String names = String.join(", ", crew.stream().map(p -> p.getGameProfile().getName()).toList());
        for (ServerPlayer player : crew) {
            CompoundTag tag = tag(player), row = new CompoundTag();
            row.putInt("day", day(player));
            row.putInt("from", from);
            row.putInt("to", to);
            row.putString("crew", names);
            ListTag list = tag.getList("flights", Tag.TAG_COMPOUND);
            list.add(0, row);
            while (list.size() > 40) list.remove(list.size() - 1);
            tag.put("flights", list);
            count(player, "flights", 1);
            // миллионы километров: до спутников рукой подать, до Венеры в тысячи раз дальше
            count(player, "fly", Flight.orbit(from) || Flight.orbit(to) || Flight.ringed(from) || Flight.ringed(to) ? 1.2 : Math.max(Flight.system(from), Flight.system(to)) > 2 ? Math.abs(new double[]{228, 414, 778, 1433, 2870, 4500, 6200}[Flight.system(from)] - new double[]{228, 414, 778, 1433, 2870, 4500, 6200}[Flight.system(to)]) : Flight.asteroid(from) && Flight.asteroid(to) ? 14 : from == Flight.JUPITER || to == Flight.JUPITER ? 370 : Flight.asteroid(from) || Flight.asteroid(to) ? 180 : from == Flight.MERCURY || to == Flight.MERCURY ? 50.3 : from == Flight.VENUS || to == Flight.VENUS ? 119.7 : from == 2 || to == 2 ? 0.0235 : 0.0094);
        }
    }

    @SubscribeEvent
    public static void mined(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && !player.isCreative() && Space.harsh(player.level()) && BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).getPath().endsWith("_ore")) count(player, "ores", 1);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && Space.harsh(player.level())) count(player, "deaths", 1);
    }

    static void open(ServerPlayer player) {
        CompoundTag tag = tag(player).copy();
        tag.putString("id", expedition(player));
        if (!tag.contains("start")) tag.putLong("start", player.level().getGameTime());
        part(tag, "num").putDouble("days", tag(player).contains("start") ? day(player) : 1);
        ListTag now = new ListTag();
        if (Space.harsh(player.level())) for (String key : here(player, MarsData.get(player.server))) now.add(StringTag.valueOf(key));
        tag.put("now", now);
        PacketDistributor.sendToPlayer(player, new MarsNetwork.JournalState(tag));
    }

    /** Сама книга. Записи хранит игрок, поэтому потерянный журнал можно собрать заново. */
    public static class Book extends Item {
        public Book(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            // крадучись - записи первой экспедиции
            if (player instanceof ServerPlayer server) if (player.isSecondaryUseActive()) Story.open(server); else open(server);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.expedition_journal.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    private Journal() {
    }
}
