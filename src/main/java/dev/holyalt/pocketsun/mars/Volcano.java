package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * Потухшие щитовые вулканы: пологий конус до трёхсот блоков в радиусе, уступ по краю, двойная кальдера, жерло,
 * пустая магматическая камера и лавовые трубки, которые выходят на склоны. Сетка редкая, рядом с местом посадки вулканов нет.
 */
public record Volcano(DensityFunction.NoiseHolder noise, String part) implements DensityFunction.SimpleFunction {
    public static final MapCodec<Volcano> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(Volcano::noise), Codec.STRING.fieldOf("part").forGetter(Volcano::part)).apply(i, Volcano::new));
    private static final KeyDispatchDataCodec<Volcano> DISPATCH = KeyDispatchDataCodec.of(CODEC);
    private static final int CELL = 1500, RADIUS = 310, BASE = 68, CHAMBER = 58;

    private interface Field {
        double at(double x, double y, double z);
    }

    /** Середина вулкана в клетке сетки; null - клетка пуста. Место зависит от зерна мира через шум. */
    private static double[] center(Field field, int cx, int cz) {
        long bits = Double.doubleToLongBits(field.at(cx * 317.7 + 0.5, 3.3, cz * 291.3 + 0.5)) * 0x9E3779B97F4A7C15L;
        bits ^= bits >>> 29;
        double a = (bits >>> 8 & 0xFFFF) / 65535.0, b = (bits >>> 24 & 0xFFFF) / 65535.0, c = (bits >>> 40 & 0xFFFF) / 65535.0;
        double x = (cx + 0.24 + 0.52 * a) * CELL, z = (cz + 0.24 + 0.52 * b) * CELL;
        return c > 0.7 || x * x + z * z < 1000.0 * 1000 ? null : new double[]{x, z, c * 9};
    }

    private static double smooth(double v) {
        v = Mth.clamp(v, 0, 1);
        return v * v * (3 - 2 * v);
    }

    /** Высота склона над уровнем моря на расстоянии r от середины. */
    private static double height(double r, double rough) {
        double t = r / RADIUS;
        if (t > 1.05) return -64;
        double h = BASE - 34 + 148 * Math.pow(Math.max(0, 1 - t), 1.15) + 16 * smooth((0.93 - t) / 0.05) + rough * smooth((r - 70) / 40);
        // вал и две чаши одна в другой
        h += 6 * Math.exp(-Math.pow((r - 70) / 9, 2));
        double rim = BASE - 34 + 148 * Math.pow(1 - 64.0 / RADIUS, 1.15) + 16;
        double pit = rim - 27 - 17 * smooth((36 - r) / 5);
        return Mth.lerp(smooth((r - 58) / 9), pit, h);
    }

    @Override
    public double compute(FunctionContext context) {
        int x = context.blockX(), z = context.blockZ();
        double[] c = center(noise::getValue, Math.floorDiv(x, CELL), Math.floorDiv(z, CELL));
        double none = part.equals("height") ? -1 : part.equals("mask") ? 0 : 8;
        if (c == null) return none;
        double dx = x - c[0], dz = z - c[1], r = Math.sqrt(dx * dx + dz * dz);
        if (r > RADIUS * 1.12) return none;
        // контур неровный, по склонам тянутся языки застывшей лавы
        double turn = Math.atan2(dz, dx), wide = r * (1 + 0.05 * Math.sin(turn * 3 + c[2]) + 0.03 * Math.sin(turn * 7 + c[2] * 2));
        double rough = 5 * Math.abs(Math.sin(turn * 21 + Math.sin(r / 31) * 0.6 + c[2])) * Math.sin(Math.min(1, r / RADIUS) * Math.PI);
        if (part.equals("mask")) return wide < RADIUS * 0.985 ? 1 : 0;
        if (part.equals("height")) return (height(wide, rough) - 96) / 160;
        return hollow(dx, context.blockY(), dz, r, wide, c[2]);
    }

    /** Пустоты внутри: отрицательное значение - воздух. */
    private static double hollow(double dx, int y, double dz, double r, double wide, double seed) {
        if (r > RADIUS * 0.9 || y < CHAMBER - 30) return 8;
        double top = height(wide, 0), open = 8;
        if (r < 14 && y > CHAMBER) open = Math.min(open, (r / 7.5 - 1) * 1.4);
        double cy = (y - CHAMBER) / 17.0, cr = r / 44;
        open = Math.min(open, (Math.sqrt(cr * cr + cy * cy) - 1) * 2.2);
        if (r < 34) return open;
        for (int k = 0; k < 4; k++) {
            double a = seed + k * Math.PI / 2 + 0.35 * Math.sin(seed * 3 + k * 2), along = dx * Math.cos(a) + dz * Math.sin(a);
            if (along < 30) continue;
            double side = -dx * Math.sin(a) + dz * Math.cos(a) + 9 * Math.sin(along / 23 + k * 2) + 3 * Math.sin(along / 9 + k);
            // из камеры трубка поднимается под самый склон и у подножия открывается наружу
            double level = Mth.lerp(smooth((along - 36) / 95), CHAMBER - 4, top - 17);
            level += 17 * smooth((along - 218) / 22);
            double size = 5 + 1.4 * Math.sin(along / 13 + k), up = (y - level) * 1.2;
            open = Math.min(open, (Math.sqrt(side * side + up * up) / size - 1) * 1.6 + (along > 262 ? 6 : 0));
        }
        return open;
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new Volcano(visitor.visitNoise(noise), part));
    }

    @Override
    public double minValue() {
        return -2.5;
    }

    @Override
    public double maxValue() {
        return 8;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return DISPATCH;
    }

    /** Ближайший вулкан для сканера. */
    static BlockPos nearest(ServerLevel level, BlockPos from) {
        var noise = level.getChunkSource().randomState().getOrCreateNoise(ResourceKey.create(Registries.NOISE, Mars.id("volcano")));
        BlockPos best = null;
        int cx = Math.floorDiv(from.getX(), CELL), cz = Math.floorDiv(from.getZ(), CELL);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            double[] c = center(noise::getValue, cx + dx, cz + dz);
            if (c == null) continue;
            BlockPos at = BlockPos.containing(c[0], from.getY(), c[1]);
            if (best == null || at.distSqr(from) < best.distSqr(from)) best = at;
        }
        return best;
    }
}
