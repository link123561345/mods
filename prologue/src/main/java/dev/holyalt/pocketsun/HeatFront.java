package dev.holyalt.pocketsun;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Жар перед фронтом разрушения. Сначала закипает и испаряется вода, потом поверхность обугливается, трескается,
 * раскаляется добела, и только после этого блок рассыпается в пепел.
 */
final class HeatFront {
    /** На сколько блоков каждая ступень опережает фронт: вода, уголь, тление, белый жар. */
    private static final float[] LEAD = {11, 8, 4.5f, 1.9f};
    private static final int CHECKS = 24000, CHANGES = 800, WATER_CHANGES = 2600;
    /** Самый дальний блок, которого касается жар за пределами радиуса. */
    static final int MARGIN = 9;

    private static final int[] cursors = new int[LEAD.length];
    private static BlockPos owner;
    private static int steam, ash, sweep;

    /** Начинает отсчёт частиц заново: за тик их отправляется не больше нескольких десятков. */
    static void begin(BlockPos pos, int cursor) {
        steam = 16;
        ash = 26;
        if (pos.equals(owner) && cursors[LEAD.length - 1] >= cursor) return;
        // новое солнце или перезапуск мира
        owner = pos;
        java.util.Arrays.fill(cursors, cursor);
    }

    static void spread(ServerLevel level, BlockPos center, int[] offsets, int[] ends, float front) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(), side = new BlockPos.MutableBlockPos();
        for (int k = 0; k < LEAD.length; k++) {
            int allowed = ends[Math.max(0, Math.min(ends.length - 1, (int) ((front + LEAD[k]) * 4)))], checks = 0, changes = 0;
            while (cursors[k] < allowed && checks++ < CHECKS && changes < (k == 0 ? WATER_CHANGES : CHANGES)) {
                Countdown.locate(at, center, offsets[cursors[k]++]);
                if (level.isOutsideBuildHeight(at) || !level.isLoaded(at)) continue;
                BlockState state = level.getBlockState(at);
                if (state.isAir() || state.is(PocketSun.SUN.get())) continue;
                if (k == 0 ? evaporate(level, center, at, state) : scorch(level, center, at, side, state, k - 1)) changes++;
            }
        }
        // вода затекает обратно в кратер, поэтому пройденное место всё время просматривается заново
        // радиус могли уменьшить в настройках прямо во время события
        int passed = Math.min(cursors[0], offsets.length);
        for (int i = 0; i < 12000 && passed > 0; i++) {
            if (++sweep >= passed) sweep = 0;
            Countdown.locate(at, center, offsets[sweep]);
            if (level.isOutsideBuildHeight(at) || !level.isLoaded(at)) continue;
            BlockState state = level.getBlockState(at);
            if (!state.getFluidState().isEmpty()) evaporate(level, center, at, state);
        }
        boil(level, center, at, offsets, ends, front);
    }

    static void send(ServerLevel level, SimpleParticleType type, double x, double y, double z, double dx, double dy, double dz) {
        // count = 0: последние числа становятся скоростью
        for (var player : level.players()) level.sendParticles(player, type, true, x, y, z, 0, dx, dy, dz, 1);
    }

    /** Вода, лёд и снег уходят паром. Возвращает true, если блок изменился. */
    static boolean evaporate(ServerLevel level, BlockPos center, BlockPos at, BlockState state) {
        boolean ice = state.is(BlockTags.ICE) || state.is(BlockTags.SNOW) || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.WET_SPONGE);
        boolean wet = state.getFluidState().is(net.minecraft.tags.FluidTags.WATER);
        if (!ice && !wet) return false;
        BlockState next = Blocks.AIR.defaultBlockState();
        // у затопленных ступеней и плит исчезает только вода; водоросли сгорают вместе с ней
        if (wet && !(state.getBlock() instanceof LiquidBlock) && state.hasProperty(BlockStateProperties.WATERLOGGED)) next = state.setValue(BlockStateProperties.WATERLOGGED, false);
        level.setBlock(at, next, 18);
        RandomSource random = level.random;
        boolean open = level.getBlockState(at.above()).isAir();
        if (steam > 0 && (open || random.nextInt(12) == 0)) {
            steam--;
            Vec3 out = Vec3.atCenterOf(at).subtract(Vec3.atCenterOf(center)).normalize();
            for (int i = 0; i < 2; i++) send(level, PocketSun.STEAM.get(), at.getX() + random.nextDouble(), at.getY() + 0.6 + random.nextDouble(), at.getZ() + random.nextDouble(),
                    out.x * 0.05 + random.nextGaussian() * 0.02, 0.10 + random.nextDouble() * 0.12, out.z * 0.05 + random.nextGaussian() * 0.02);
            if (random.nextInt(14) == 0) level.playSound(null, at, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.6f, 0.5f + random.nextFloat() * 0.4f);
        }
        return true;
    }

    private static boolean scorch(ServerLevel level, BlockPos center, BlockPos at, BlockPos.MutableBlockPos side, BlockState state, int heat) {
        if (state.is(PocketSun.SCORCHED.get())) {
            if (state.getValue(ScorchedBlock.HEAT) >= heat) return false;
            level.setBlock(at, state.setValue(ScorchedBlock.HEAT, heat), 18);
            return true;
        }
        // горит только то, до чего дошёл свет
        boolean exposed = false;
        for (Direction d : Direction.values()) {
            side.setWithOffset(at, d);
            if (level.isLoaded(side) && !level.getBlockState(side).isSolidRender(level, side)) {
                exposed = true;
                break;
            }
        }
        if (!exposed) return false;
        if (state.isSolidRender(level, at) && !state.hasBlockEntity()) {
            BlockState next = heat < 2 && state.is(BlockTags.SAND) && Countdown.hash(at.getX(), at.getY(), at.getZ()) % 3 == 0 ? Blocks.GLASS.defaultBlockState()
                    : PocketSun.SCORCHED.get().defaultBlockState().setValue(ScorchedBlock.HEAT, heat);
            level.setBlock(at, next, 18);
            if (heat > 0) crumble(level, center, at, 0.25f);
            return true;
        }
        // листва, трава, двери и всё тонкое вспыхивает и сгорает сразу
        boolean plant = state.is(BlockTags.LEAVES) || state.getCollisionShape(level, at).isEmpty();
        if (state.is(Blocks.FIRE) || !plant && heat < 1 || state.is(Blocks.GLASS) && heat < 2) return false;
        BlockPos below = at.below();
        boolean fire = level.random.nextInt(5) == 0 && level.getBlockState(below).isSolidRender(level, below);
        level.setBlock(at, (fire ? Blocks.FIRE : Blocks.AIR).defaultBlockState(), 18);
        crumble(level, center, at, 0.5f);
        return true;
    }

    /** Блок рассыпается: хлопья пепла уносит вверх и прочь от звезды. */
    static void crumble(ServerLevel level, BlockPos center, BlockPos at, float share) {
        RandomSource random = level.random;
        if (ash <= 0 || random.nextFloat() > share) return;
        ash--;
        Vec3 out = Vec3.atCenterOf(at).subtract(Vec3.atCenterOf(center)).normalize();
        for (int i = 0; i < 3; i++) {
            double push = 0.05 + random.nextDouble() * 0.12;
            send(level, PocketSun.EMBER.get(), at.getX() + random.nextDouble(), at.getY() + random.nextDouble(), at.getZ() + random.nextDouble(), out.x * push, 0.05 + random.nextDouble() * 0.10, out.z * push);
        }
        if (random.nextInt(6) == 0) send(level, ParticleTypes.LARGE_SMOKE, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, out.x * 0.04, 0.06, out.z * 0.04);
        if (random.nextInt(24) == 0) level.playSound(null, at, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.4f, 0.6f + random.nextFloat() * 0.5f);
    }

    /** Чуть дальше границы испарения вода уже кипит. */
    private static void boil(ServerLevel level, BlockPos center, BlockPos.MutableBlockPos at, int[] offsets, int[] ends, float front) {
        int from = ends[Math.min(ends.length - 1, (int) ((front + LEAD[0]) * 4))], to = ends[Math.min(ends.length - 1, (int) ((front + LEAD[0] + 8) * 4))];
        if (to <= from) return;
        for (int i = 0; i < 70; i++) {
            Countdown.locate(at, center, offsets[from + level.random.nextInt(to - from)]);
            if (level.isOutsideBuildHeight(at) || !level.isLoaded(at) || !level.getBlockState(at).is(Blocks.WATER) || !level.getBlockState(at.above()).isAir()) continue;
            double x = at.getX() + level.random.nextDouble(), z = at.getZ() + level.random.nextDouble();
            send(level, ParticleTypes.BUBBLE_POP, x, at.getY() + 0.95, z, 0, 0.05, 0);
            send(level, ParticleTypes.SPLASH, x, at.getY() + 1, z, 0, 0.1, 0);
            if (level.random.nextInt(3) == 0) send(level, PocketSun.STEAM.get(), x, at.getY() + 1.1, z, 0, 0.06, 0);
        }
    }
}
