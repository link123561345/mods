package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Небесные тела, куда летает ракета, и рельеф спутников. */
public final class Space {
    public static final ResourceKey<Level> PHOBOS = key("phobos"), DEIMOS = key("deimos"), VENUS = key("venus"), MERCURY = key("mercury"), BELT = key("belt"), JUPITER = key("jupiter"),
            CERES = key("ceres"), IO = key("io"), EUROPA = key("europa"), GANYMEDE = key("ganymede"), CALLISTO = key("callisto"), SATURN = key("saturn"), TITAN = key("titan"), RHEA = key("rhea"), IAPETUS = key("iapetus"),
            ENCELADUS = key("enceladus"), URANUS = key("uranus"), MIRANDA = key("miranda"), TITANIA = key("titania"), NEPTUNE = key("neptune"), TRITON = key("triton"), PROTEUS = key("proteus"),
            PLUTO = key("pluto"), CHARON = key("charon"), HAUMEA = key("haumea"), MAKEMAKE = key("makemake"), ERIS = key("eris"), STATION = key("station"), EARTH = key("earth");
    /** Места посадки по номерам. */
    public static final List<ResourceKey<Level>> PLACES = List.of(Mars.LEVEL, PHOBOS, DEIMOS, VENUS, MERCURY, BELT, JUPITER, CERES, IO, EUROPA, GANYMEDE, CALLISTO, SATURN, TITAN, RHEA, IAPETUS, ENCELADUS, URANUS, MIRANDA, TITANIA, NEPTUNE, TRITON, PROTEUS, PLUTO, CHARON, HAUMEA, MAKEMAKE, ERIS, STATION, EARTH);
    public static final List<String> NAMES = List.of("mars", "phobos", "deimos", "venus", "mercury", "belt", "jupiter", "ceres", "io", "europa", "ganymede", "callisto", "saturn", "titan", "rhea", "iapetus", "enceladus", "uranus", "miranda", "titania", "neptune", "triton", "proteus", "pluto", "charon", "haumea", "makemake", "eris", "station", "earth");

    private static ResourceKey<Level> key(String name) {
        return ResourceKey.create(Registries.DIMENSION, Mars.id(name));
    }

    /** Мир без пригодного воздуха: здесь нужен скафандр. */
    public static boolean harsh(Level level) {
        return PLACES.contains(level.dimension());
    }

    public static boolean moon(Level level) {
        return level.dimension() == PHOBOS || level.dimension() == DEIMOS;
    }

    /** Любое место, откуда домой, на Марс, можно попасть только ракетой. */
    public static boolean away(Level level) {
        return level.dimension() != Mars.LEVEL && harsh(level);
    }

    /** На сколько слабее земного притяжение. Настоящее на спутниках почти нулевое, но тогда ходить было бы нельзя. */
    static double gravity(Level level) {
        var at = level.dimension();
        return at == STATION ? -0.78 : at == EARTH ? -0.55 : at == Mars.LEVEL || at == MERCURY ? -0.45 : at == PHOBOS ? -0.80 : at == DEIMOS ? -0.85 : at == BELT ? -0.92 : at == VENUS ? -0.08 : at == JUPITER ? 0.18 : at == CERES ? -0.82 : at == SATURN ? 0.05 : at == URANUS || at == NEPTUNE ? 0 : at == ENCELADUS || at == MIRANDA || at == PROTEUS ? -0.80 : at == PLUTO || at == ERIS ? -0.76 : at == CHARON || at == HAUMEA || at == MAKEMAKE ? -0.80 : at == TITANIA || at == TRITON ? -0.74 : at == RHEA || at == IAPETUS ? -0.76 : harsh(level) ? -0.62 : 0;
    }

    /** Рельеф спутника: высота поверхности в долях 160 блоков от уровня 96. */
    public record Relief(NoiseHolder noise, boolean phobos) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise), Codec.BOOL.fieldOf("phobos").forGetter(Relief::phobos)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        private static double smooth(double v) {
            v = Mth.clamp(v, 0, 1);
            return v * v * (3 - 2 * v);
        }

        private double hash(int x, int z, int salt) {
            long bits = Double.doubleToLongBits(noise.getValue(x * 137.31 + salt * 11.7, salt * 3.3, z * 151.77 - salt * 7.1)) * 0x9E3779B97F4A7C15L;
            bits ^= bits >>> 31;
            return (bits >>> 9 & 0xFFFF) / 65535.0;
        }

        /** Кратеры одной величины: чаша, вал и осыпь. */
        private double craters(int x, int z, int cell, double small, double large, double depth, double often, int salt) {
            double sum = 0;
            int cx = Math.floorDiv(x, cell), cz = Math.floorDiv(z, cell);
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
                int gx = cx + i, gz = cz + k;
                if (hash(gx, gz, salt) > often) continue;
                double r = Mth.lerp(hash(gx, gz, salt + 1), small, large), d = Math.hypot(x - (gx + 0.25 + 0.5 * hash(gx, gz, salt + 2)) * cell, z - (gz + 0.25 + 0.5 * hash(gx, gz, salt + 3)) * cell) / r;
                if (d > 1.7) continue;
                sum += d < 1 ? depth * r * (d * d * 1.18 - 1) : depth * r * 0.18 * smooth((1.7 - d) / 0.7);
            }
            return sum;
        }

        @Override
        public double compute(FunctionContext context) {
            int x = context.blockX(), z = context.blockZ();
            double h = 74;
            if (phobos) {
                h += 7 * noise.getValue(x * 0.6, 0, z * 0.6) + craters(x, z, 190, 38, 66, 0.26, 0.55, 10) + craters(x, z, 72, 11, 24, 0.34, 0.62, 20) + craters(x, z, 27, 4, 8, 0.42, 0.55, 30);
                // борозды, которые расходятся от большого кратера
                double line = x * 0.83 + z * 0.56 + 9 * noise.getValue(x * 0.8 + 400, 0, z * 0.8), band = smooth((noise.getValue(x * 0.35 - 900, 0, z * 0.35) + 0.1) * 3);
                h -= 4.5 * band * smooth(1 - Math.abs(Math.floorMod((long) Math.floor(line), 34L) + line - Math.floor(line) - 17) / 5);
            } else {
                // Деймос засыпан пылью: пологие седловины и заплывшие кратеры
                h += 15 * noise.getValue(x * 0.45, 0, z * 0.45) + 0.45 * (craters(x, z, 170, 30, 52, 0.24, 0.45, 40) + craters(x, z, 60, 8, 18, 0.34, 0.40, 50));
            }
            return (Mth.clamp(h, 30, 150) - 96) / 160;
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Relief(visitor.visitNoise(noise), phobos));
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
}
