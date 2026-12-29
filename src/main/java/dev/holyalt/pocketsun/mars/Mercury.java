package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Меркурий: воздуха нет, днём плавится свинец, ночью минус сто восемьдесят, а граница между ними ползёт по поверхности. */
@EventBusSubscriber(modid = "pocketsun")
public final class Mercury {
    /** Сколько блоков в одном обороте планеты и сколько тиков он длится: рассвет идёт на запад со скоростью блок в секунду. */
    public static final int ROUND = 6000, PERIOD = 120000;
    /** Коды погоды: спокойно, на Солнце видна вспышка, частицы дошли. */
    public static final int CALM = 20, WARNING = 21, FLARE = 22;
    public static final List<String> NAMES = List.of("mercury_calm", "mercury_warning", "mercury_flare");
    static final int NOTICE = 1200, LASTS = 900;
    public static final ResourceKey<Biome> SHADOW = ResourceKey.create(Registries.BIOME, Mars.id("eternal_shadow"));
    /** Пределы, в которых скафандр ничего не тратит. */
    public static final int HOT = 90, COLD = -120;

    public static boolean here(Level level) {
        return level.dimension() == Space.MERCURY;
    }

    // ------------------------------------------------------------------ солнце

    /** Угол Солнца над этим местом: 0 - восход на востоке, четверть круга - полдень. */
    public static double angle(double x, double time, int shift) {
        double k = x / ROUND + (time + shift) / PERIOD;
        return (k - Math.floor(k)) * Math.PI * 2;
    }

    /** Широта: к полюсам Солнце поднимается всё ниже. */
    public static double latitude(double z) {
        return Math.min(80, Math.abs(z) / 1650 * 80) * Math.PI / 180;
    }

    /** Высота Солнца от -1 до 1. */
    public static double sun(double x, double z, double time, int shift) {
        return Math.sin(angle(x, time, shift)) * Math.cos(latitude(z));
    }

    /** Сколько блоков до ближайшей границы дня и ночи и в какую сторону: плюс - на восток. */
    public static double twilight(double x, double time, int shift) {
        double a = angle(x, time, shift) / Math.PI / 2, best = 9;
        for (double at : new double[]{0, 0.5, 1}) if (Math.abs(at - a) < Math.abs(best)) best = at - a;
        return best * ROUND;
    }

    private static double open(double sun) {
        return -180 + 310 * VenusShape.smooth((sun + 0.22) / 0.44) + 300 * Math.max(0, sun - 0.12) / 0.88;
    }

    /** Жилой слой: выше камень прогревает и выстужает поверхность, ниже греет ядро. */
    public static final int SHALLOW = 10, DEEP = 36;

    /** Сколько камня над этим местом. Высоту берём вокруг, поэтому дно ямы или колодца тоже считается глубиной. */
    public static int depth(Level level, BlockPos pos) {
        int sum = 0, n = 0;
        for (int[] d : new int[][]{{12, 0}, {-12, 0}, {0, 12}, {0, -12}, {0, 0}}) {
            // незагруженный кусок отдаёт нулевую высоту; середину берём, только если больше нечего
            if (d[0] == 0 && d[1] == 0 && n > 0 || !level.hasChunk(pos.getX() + d[0] >> 4, pos.getZ() + d[1] >> 4)) continue;
            sum += level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX() + d[0], pos.getZ() + d[1]);
            n++;
        }
        return n == 0 ? 0 : sum / n - pos.getY();
    }

    /** Температура в точке: снаружи солнце или ночь, в жилом слое почти ровно, у ядра под четыреста градусов. */
    public static int celsius(Level level, BlockPos pos, int shift) {
        int depth = depth(level, pos);
        double rock = depth < DEEP ? -25 + (depth - SHALLOW) * 2.2 : 32 + (depth - DEEP) * 9, near = Math.max(VenusShape.smooth((SHALLOW - depth) / 6.0), level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) > 12 ? 1 : 0);
        if (near <= 0) return (int) Math.round(Math.min(rock, 640));
        double out = level.getBiome(pos).is(SHADOW) ? -185 : open(sun(pos.getX(), pos.getZ(), level.getGameTime(), shift));
        return (int) Math.round(rock + (out - rock) * near);
    }

    /** Глубина, на которой климат-модуль справляется. */
    public static boolean habitable(int depth) {
        return depth >= SHALLOW && depth <= DEEP;
    }

    /** Подготовленная комната: жилой слой, воздух за герметичными стенами и работающий климат-модуль. */
    static boolean equipped(Level level, BlockPos eye) {
        return Oxygen.sealed(level, eye) && habitable(depth(level, eye)) && Heat.conditioned(level, eye);
    }

    static int celsius(ServerLevel level, BlockPos pos) {
        return celsius(level, pos, MarsData.get(level.getServer()).mercuryShift);
    }

    /** Прибор у ядра врёт: металл вокруг намагничен. */
    public static boolean magnetic(Level level, double y) {
        return here(level) && y < MercuryShape.CORE + 4;
    }

    /** Свет для солнечных панелей: у Солнца втрое ярче, чем на Марсе. */
    static double light(ServerLevel level, BlockPos pos) {
        if (level.getBiome(pos).is(SHADOW)) return 0;
        MarsData data = MarsData.get(level.getServer());
        double e = sun(pos.getX(), pos.getZ(), level.getGameTime(), data.mercuryShift);
        return e <= 0 ? 0 : Math.min(1, Math.sqrt(e) * 1.25) * 3 * (data.mercuryWeather == FLARE ? 4 : 1);
    }

    /** Первая посадка: подвинуть солнце так, чтобы ракета села перед самым рассветом. */
    static void arrive(ServerLevel level, MarsData data, BlockPos pad) {
        double k = -0.022 - pad.getX() / (double) ROUND - level.getGameTime() / (double) PERIOD;
        data.mercuryShift = (int) ((k - Math.floor(k)) * PERIOD);
        data.mercuryLit = true;
    }

    // ------------------------------------------------------------------ скафандр

    /** Во сколько раз быстрее обычного уходит защита; 0 - здесь терпимо. Вне полосы сумерек и лучший скафандр держится минуты. */
    static double drain(ServerPlayer player, BlockPos eye, int celsius) {
        if (equipped(player.level(), eye)) return 0;
        double k = celsius > HOT ? 3 + 5.0 * Math.min(1, (celsius - HOT) / 340.0) : celsius < COLD ? 3 + (COLD - celsius) / 12.0 : 0;
        if (exposed(player)) k += 9;
        // в глубине без скафандра холодно и там, где есть воздух: тепло даёт только климат-модуль
        if (k == 0 && !Radiation.shielded(player)) return 1;
        return k * (Radiation.tier(player) >= 3 ? 0.35 : 1) * (player.getVehicle() instanceof Rover rover && rover.cools() ? 0.4 : 1);
    }

    /** Под потоком частиц: вспышка идёт, а над головой небо. */
    static boolean exposed(ServerPlayer player) {
        return MarsData.get(player.server).mercuryWeather == FLARE && player.level().canSeeSky(player.blockPosition().above());
    }

    // ------------------------------------------------------------------ вспышки

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        data.setDirty();
        Base.tick(level);
        if (data.mercuryWeather == FLARE) {
            if (--data.mercuryLeft <= 0) {
                data.mercuryWeather = CALM;
                data.mercuryNext = 7000 + level.random.nextInt(6000);
                say(level, "pocketsun.weather.mercury_flare.over");
                for (ServerPlayer player : level.players()) if (player.isAlive()) MarsEvents.award(player, "flare");
            }
            return;
        }
        data.mercuryNext--;
        if (data.mercuryNext <= NOTICE && data.mercuryWeather == CALM) {
            data.mercuryWeather = WARNING;
            say(level, "pocketsun.weather.mercury_warning");
            for (ServerPlayer player : level.players()) player.playNotifySound(Venus.sound("flare_alarm"), SoundSource.WEATHER, 0.8f, 1);
        }
        if (data.mercuryNext <= 0) {
            data.mercuryWeather = FLARE;
            data.mercuryLeft = LASTS;
            say(level, "pocketsun.weather.mercury_flare");
            for (ServerPlayer player : level.players()) player.playNotifySound(Venus.sound("flare_hit"), SoundSource.WEATHER, 1, 1);
        }
    }

    private static void say(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key), true);
    }

    /** Команда: имя погоды и через сколько секунд ей начаться. */
    static boolean set(ServerLevel level, String name, int seconds) {
        int kind = NAMES.indexOf(name);
        if (kind < 0) return false;
        MarsData data = MarsData.get(level.getServer());
        data.mercuryWeather = CALM;
        data.mercuryLeft = 0;
        data.mercuryNext = kind == 0 ? 9000 : kind == 1 ? NOTICE + seconds * 20 : Math.max(1, seconds * 20);
        return true;
    }

    // ------------------------------------------------------------------ рельеф

    public record Relief(NoiseHolder noise, String part) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise), Codec.STRING.fieldOf("part").forGetter(Relief::part)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            VenusShape.Field field = (x, y, z) -> noise.getValue(x, y, z) * 0.8;
            if (part.equals("zone")) return -0.8 + 0.4 * MercuryShape.zone(field, context.blockX(), context.blockZ());
            return (MercuryShape.height(field, context.blockX(), context.blockZ()) - 128) / 160;
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Relief(visitor.visitNoise(noise), part));
        }

        @Override
        public double minValue() {
            return -1;
        }

        @Override
        public double maxValue() {
            return 1;
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return DISPATCH;
        }
    }

    static VenusShape.Field field(ServerLevel level) {
        NormalNoise noise = level.getChunkSource().randomState().getOrCreateNoise(ResourceKey.create(Registries.NOISE, Mars.id("mercury")));
        return (x, y, z) -> noise.getValue(x, y, z) * 0.8;
    }

    /** Колодцы и ходы ядра, лёд на дне вечной тени: по одному разу на чанк. */
    static boolean carve(WorldGenLevel level, RandomSource random, BlockPos pos) {
        VenusShape.Field field = field(level.getLevel());
        int x0 = pos.getX() >> 4 << 4, z0 = pos.getZ() >> 4 << 4;
        double[] well = MercuryShape.nearest(field, x0 + 8, z0 + 8, 44);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState(), step = Mars.MERCURY_BASALT.get().defaultBlockState(), hot = Mars.HOT_CORE.get().defaultBlockState(), ore = Mars.CORE_ORE.get().defaultBlockState();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int[] gap = MercuryShape.hollow(field, x, z, well);
            if (gap != null) {
                for (int y = gap[0]; y <= gap[1]; y++) level.setBlock(p.set(x, y, z), air, 2);
                // пол местами раскалён, из стен и потолка торчит руда
                int roll = random.nextInt(100);
                if (roll < 9) level.setBlock(p.set(x, gap[0] - 1, z), hot, 2);
                else if (roll < 15) level.setBlock(p.set(x, gap[0] - 1, z), ore, 2);
                if (random.nextInt(22) == 0) level.setBlock(p.set(x, gap[1] + 1, z), ore, 2);
            }
            if (well != null) {
                double d = Math.hypot(x - well[0], z - well[1]), turn = Math.atan2(z - well[1], x - well[0]) / Math.PI / 2 + 0.5;
                if (d < well[2] + 0.4) {
                    int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                    for (int y = top; y > 24; y--) {
                        // вдоль стены вьётся карниз в два блока: по нему можно и спуститься, и выйти
                        double up = y / 18.0 - turn;
                        boolean ledge = d > well[2] - 2.6 && (up - Math.floor(up)) * 18 < 1.2 && y < top - 1 && y > 28;
                        level.setBlock(p.set(x, y, z), ledge ? step : air, 2);
                    }
                }
            }
            if (MercuryShape.polar(field, x, z) < 0.6) {
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                double n = field.at(x * 2.6, 71, z * 2.6);
                if (n > 0.02) for (int k = 1; k <= (n > 0.16 ? 4 : 2); k++) level.setBlock(p.set(x, y - k, z), Mars.ANCIENT_ICE.get().defaultBlockState(), 2);
                if (n > 0.30 && random.nextInt(3) == 0) for (int k = 0; k < 1 + random.nextInt(4); k++) level.setBlock(p.set(x, y + k, z), Mars.ANCIENT_ICE.get().defaultBlockState(), 2);
            }
        }
        return true;
    }

    /** Глыбы, выбитые из кратеров. */
    static boolean boulder(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!MarsFeatures.ground(level.getBlockState(pos.below()))) return false;
        BlockState rock = (random.nextInt(3) == 0 ? Mars.MERCURY_BASALT : Mars.MERCURY_ROCK).get().defaultBlockState();
        double r = 1 + random.nextDouble() * 2.4;
        int n = (int) Math.ceil(r);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-n, -n, -n), pos.offset(n, n, n))) {
            double d = Math.hypot(Math.hypot(p.getX() - pos.getX(), (p.getY() - pos.getY()) * 1.3), p.getZ() - pos.getZ());
            if (d < r - 0.3 * random.nextDouble() && !level.getBlockState(p).isSolid()) level.setBlock(p, rock, 2);
        }
        return true;
    }

    private Mercury() {
    }
}
