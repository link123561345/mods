package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.phys.Vec3;

/** Главный пояс: камни в пустоте. Ракета садится на самый большой, остальные разбросаны вокруг на разной высоте. */
public final class Belt {
    /** Верх камня с площадкой: он срезан старым столкновением. */
    public static final int TOP = 120;
    private static final int CELL = 64;
    /** Породы: углеродная, каменная, железная, ледяная. */
    private static final double[] SHARES = {0.40, 0.70, 0.86, 1};

    public static boolean here(Level level) {
        return level.dimension() == Space.BELT;
    }

    private static long mix(long a, int x, int y, int z, int salt) {
        long h = a ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L ^ salt * 0x27D4EB2F165667C5L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    private static double part(long seed, int x, int y, int z, int salt) {
        return (mix(seed, x, y, z, salt) >>> 11) / (double) (1L << 53);
    }

    private static final double[][] NEAR = {{88, 126, -34, 15, 2}, {-80, 112, 52, 13, 3}};

    /** Насколько точка внутри ближайшего камня (больше нуля - внутри) и какой он породы. */
    static double[] rock(VenusShape.Field f, int x, int y, int z) {
        long seed = Double.doubleToLongBits(f.at(137.3, 11.7, 151.9));
        double rough = 0.30 * f.at(x * 4.5, y * 4.5, z * 4.5) + 0.12 * f.at(x * 13 + 900, y * 13, z * 13);
        // камень с площадкой: широкий, плоский сверху
        double dy = (y - (TOP - 34)) / 40.0, d = Math.sqrt((x * x + z * z) / (54.0 * 54) + dy * dy);
        double best = Math.min((1 + rough * 0.7 - d) * 40, (TOP - y) * 0.8);
        int kind = 1;
        // железный и ледяной камни всегда видны с площадки: без платины и льда дальше не уйти
        for (double[] near : NEAR) {
            double in = (1 + rough - Math.sqrt(Math.pow(x - near[0], 2) + Math.pow((y - near[1]) * 1.25, 2) + Math.pow(z - near[2], 2)) / near[3]) * near[3];
            if (in > best) {
                best = in;
                kind = (int) near[4];
            }
        }
        int cx = Math.floorDiv(x, CELL), cy = Math.floorDiv(y, CELL), cz = Math.floorDiv(z, CELL);
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = -1; k <= 1; k++) {
            int gx = cx + i, gy = cy + j, gz = cz + k;
            if (part(seed, gx, gy, gz, 1) > 0.60) continue;
            double px = (gx + 0.2 + 0.6 * part(seed, gx, gy, gz, 2)) * CELL, py = (gy + 0.2 + 0.6 * part(seed, gx, gy, gz, 3)) * CELL, pz = (gz + 0.2 + 0.6 * part(seed, gx, gy, gz, 4)) * CELL;
            double r = 5 + 20 * Math.pow(part(seed, gx, gy, gz, 5), 2.4);
            // над площадкой небо свободно, а у границ мира камни не срезаны
            if (Math.hypot(px, pz) < 70 + r || py - r < 14 || py + r > 236) continue;
            double ex = 0.8 + 0.5 * part(seed, gx, gy, gz, 6), ey = 0.7 + 0.5 * part(seed, gx, gy, gz, 7), ez = 0.8 + 0.5 * part(seed, gx, gy, gz, 8);
            double in = (1 + rough - Math.sqrt(Math.pow((x - px) / ex, 2) + Math.pow((y - py) / ey, 2) + Math.pow((z - pz) / ez, 2)) / r) * r;
            if (in <= best) continue;
            best = in;
            double roll = part(seed, gx, gy, gz, 9);
            kind = roll < SHARES[0] ? 0 : roll < SHARES[1] ? 1 : roll < SHARES[2] ? 2 : 3;
        }
        return new double[]{best, kind};
    }

    /** part: rock - сам камень, kind - порода для выбора биома. */
    public record Relief(NoiseHolder noise, String part) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise), Codec.STRING.fieldOf("part").forGetter(Relief::part)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            double[] rock = rock((x, y, z) -> noise.getValue(x, y, z), context.blockX(), context.blockY(), context.blockZ());
            return part.equals("kind") ? -0.8 + 0.4 * rock[1] : Math.max(-1, Math.min(1, rock[0] / 12));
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

    /** Кто сорвался с камня, того возвращает аварийный трос. */
    static void player(ServerPlayer player) {
        if (player.getY() > -24 || !player.isAlive() || player.isSpectator()) return;
        MarsData data = MarsData.get(player.server);
        ServerLevel level = player.serverLevel();
        BlockPos pad = data.pads[Flight.BELT] == null ? new BlockPos(0, TOP, 0) : data.pads[Flight.BELT];
        if (player.isPassenger()) player.stopRiding();
        player.teleportTo(level, pad.getX() - 7.5, pad.getY() + 1, pad.getZ() + 0.5, 90, 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        // на подтягивание уходит две минуты воздуха
        player.setData(Mars.AIR.get(), Math.max(200, player.getData(Mars.AIR.get()) - 2400));
        player.displayClientMessage(Component.translatable("pocketsun.belt.tether"), true);
        level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1, 0.6f);
    }

    private Belt() {
    }
}
