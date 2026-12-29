package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Летучие острова Урана и Нептуна: смёрзшиеся облака, которые держит тёплый восходящий поток.
 * К ним ведёт полуразрушенный мост, а на последнем стоит заброшенная станция. Растут они по одному, чтобы сервер не вставал.
 */
final class Isles {
    /** x, y, z середины относительно площадки и радиус. */
    private static final int[][] ISLES = {{54, -1, 4, 11}, {82, 5, 26, 8}, {110, 2, 6, 14}, {138, 9, -22, 8}, {168, 4, -2, 17}, {92, -9, -34, 9}, {126, 16, 40, 10}};
    static final int ALL = ISLES.length;

    static void tick(ServerLevel level) {
        MarsData data = MarsData.get(level.getServer());
        int k = IceGiant.neptune(level) ? 1 : 0;
        BlockPos pad = data.pads[k == 0 ? Flight.URANUS : Flight.NEPTUNE];
        if (pad == null || level.getGameTime() % 20 != 0) return;
        if (data.isles[k] < ALL) {
            grow(level, pad, data.isles[k]++, k == 1);
            data.setDirty();
        } else for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(pad.offset(168, 6, -2), 9)) MarsEvents.award(player, "aerostat");
    }

    private static void put(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.isEmptyBlock(pos)) level.setBlock(pos, state, 2);
    }

    private static void grow(ServerLevel level, BlockPos pad, int n, boolean neptune) {
        int[] isle = ISLES[n];
        int r = isle[3];
        BlockPos mid = pad.offset(isle[0], isle[1], isle[2]);
        RandomSource random = RandomSource.create(pad.asLong() * 31 + n * 7919L + (neptune ? 1 : 0));
        for (int cx = mid.getX() - r - 34 >> 4; cx <= mid.getX() + r + 4 >> 4; cx++) for (int cz = mid.getZ() - r - 34 >> 4; cz <= mid.getZ() + r + 34 >> 4; cz++) level.getChunk(cx, cz);
        BlockState ice = (neptune ? Mars.WIND_ICE : Mars.CLATHRATE_ICE).get().defaultBlockState(), deep = (neptune ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState(), snow = Blocks.SNOW_BLOCK.defaultBlockState();
        double lean = random.nextDouble() * 6.28, wave = random.nextDouble() * 6.28;
        // нептунианские острова ветер вытянул, уранианские круглые
        double long_ = neptune ? 1.35 : 1.05;
        for (int x = -r - 6; x <= r + 6; x++) for (int z = -r - 3; z <= r + 3; z++) {
            double a = Math.atan2(z, x), edge = r * (1 + 0.13 * Math.sin(a * 3 + lean) + 0.07 * Math.sin(a * 7 + wave)), d = Math.hypot(x / long_, z * long_) / edge;
            if (d >= 1) continue;
            int top = (int) Math.round(1.3 * Math.sin(x * 0.27 + lean) + 1.1 * Math.cos(z * 0.31 + wave) - 2 * Math.pow(d, 6));
            if (n == ISLES.length - 3) top = d < 0.75 ? 0 : top;
            double root = Math.pow(1 - d, 0.62) * r * 1.05 + 2.4 * Math.sin(x * 0.9) * Math.cos(z * 0.8) * (1 - d);
            // снизу сосульки
            if (random.nextInt(9) == 0) root += 1 + random.nextInt(5) * (1 - d);
            for (int y = top; y > top - 1 - root; y--) put(level, mid.offset(x, y - 1, z), y == top && Math.sin(x * 0.4 + z * 0.23 + lean) > (neptune ? 0.25 : -0.2) ? snow : y < top - 3 && random.nextInt(4) > 0 ? deep : ice);
            if (d < 0.86 && random.nextInt(n == ISLES.length - 3 ? 60 : 17) == 0) put(level, mid.offset(x, top, z), Mars.STORM_CRYSTAL.get().defaultBlockState().setValue(Crystal.AGE, 1 + random.nextInt(3)));
        }
        // выветренная арка
        if (n == 2 || n == 6) for (int t = 0; t <= 60; t++) {
            double a = Math.PI * t / 60, w = 1.7 + 0.8 * Math.abs(Math.cos(a));
            for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) for (int h = -2; h <= 2; h++) if (Math.sqrt(i * i + k * k + h * h) <= w)
                put(level, mid.offset((int) Math.round(Math.cos(a) * r * 0.62) + i, (int) Math.round(Math.sin(a) * r * 0.95) + h, (int) Math.round(Math.sin(a * 2) * 2) + k), h > 0 && t > 14 && t < 46 ? snow : ice);
        }
        if (n < 5) {
            int[] from = n == 0 ? new int[]{29, 0, 0, 0} : ISLES[n - 1];
            bridge(level, pad.offset(from[0], from[1], from[2]), mid, n == 0 ? 0 : from[3] * 0.8, r * 0.8, random, neptune);
        }
        if (n == 4) station(level, mid, random, neptune);
    }

    /** Подвесной мост в два блока. Местами настил сорвало: придётся прыгать. */
    private static void bridge(ServerLevel level, BlockPos from, BlockPos to, double skip, double stop, RandomSource random, boolean neptune) {
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ(), len = Math.hypot(dx, dz);
        BlockState deck = (neptune ? Mars.SKYSTEEL_PLATING : Mars.KRONIAN_PLATING).get().defaultBlockState();
        int gap = 0;
        for (double s = skip; s < len - stop; s += 0.5) {
            double k = s / len, sag = -3.2 * Math.sin(Math.PI * k) + (to.getY() - from.getY()) * k;
            BlockPos at = from.offset((int) Math.round(dx * k), (int) Math.floor(sag) - 1, (int) Math.round(dz * k));
            // первые шаги от площадки: снять ограду у причала
            if (skip == 0 && s < 4) for (int w = -1; w <= 1; w++) for (int h = 1; h <= 2; h++) {
                BlockPos wall = at.offset(0, h, w);
                if (level.getBlockState(wall).getBlock() instanceof net.minecraft.world.level.block.WallBlock) level.setBlock(wall, Blocks.AIR.defaultBlockState(), 2);
            }
            if (gap > 0) {
                gap--;
                continue;
            }
            if (s > skip + 6 && s < len - stop - 6 && random.nextInt(16) == 0) gap = 3;
            for (int w = -1; w <= 1; w++) {
                BlockPos p = at.offset((int) Math.round(-dz / len * w), 0, (int) Math.round(dx / len * w));
                if (random.nextInt(12) > 0) put(level, p, deck);
            }
            if (((int) (s * 2)) % 14 == 0) for (int w = -2; w <= 2; w += 4) {
                BlockPos p = at.offset((int) Math.round(-dz / len * w), 0, (int) Math.round(dx / len * w));
                put(level, p, deck);
                put(level, p.above(), Blocks.CHAIN.defaultBlockState());
                put(level, p.above(2), Mars.HULL_LIGHT.get().defaultBlockState());
            }
        }
    }

    /** Станция первой экспедиции: пробитый модуль, мачта и сдувшийся баллон на тросах. */
    private static void station(ServerLevel level, BlockPos mid, RandomSource random, boolean neptune) {
        BlockState hull = Mars.HULL.get().defaultBlockState(), glass = Mars.HULL_GLASS.get().defaultBlockState(), light = Mars.HULL_LIGHT.get().defaultBlockState(), skin = (neptune ? Mars.CAELIUM_BLOCK : Mars.RING_CERAMIC_BLOCK).get().defaultBlockState();
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (int y = 0; y <= 6; y++) {
            double d = Math.hypot(x, z);
            BlockPos at = mid.offset(x, y, z);
            boolean dome = y > 3 && Math.sqrt(d * d + (y - 3) * (y - 3) * 2.2) <= 5.6, shell = y <= 3 ? d <= 5.6 && d > 4.5 : dome && Math.sqrt(d * d + (y - 2) * (y - 2) * 2.2) > 5.2;
            if (d > 5.6) continue;
            level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
            if (y == 0) level.setBlock(at.below(), (d > 4.5 ? Mars.HAZARD.get() : Mars.HULL.get()).defaultBlockState(), 2);
            boolean door = x < -3 && Math.abs(z) < 2 && y < 3, hole = Math.hypot(Math.hypot(x - 3, z - 4), y - 3) < 2.8 && random.nextInt(5) > 0;
            if (shell && !door && !hole) level.setBlock(at, y == 2 && (Math.abs(x) < 2 || Math.abs(z) < 2) ? glass : hull, 2);
        }
        level.setBlock(mid.offset(0, 0, -3), Blocks.CHEST.defaultBlockState(), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, mid.offset(0, 0, -3), ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/aerostat")));
        level.setBlock(mid.offset(2, 0, -3), Mars.BATTERY.get().defaultBlockState(), 2);
        level.setBlock(mid.offset(-2, 0, -3), Mars.HULL_LIGHT.get().defaultBlockState(), 2);
        // мачта с огнём видна с самой площадки
        for (int y = 0; y < 22; y++) put(level, mid.offset(9, y, 5), y % 7 == 6 ? light : Mars.GLOW_PILLAR.get().defaultBlockState());
        put(level, mid.offset(9, 22, 5), light);
        // баллон наверху ещё держит часть острова
        for (int x = -9; x <= 9; x++) for (int z = -7; z <= 7; z++) for (int y = -5; y <= 5; y++) {
            double d = Math.sqrt(x * x / 72.0 + z * z / 42.0 + y * y / 22.0);
            if (d <= 1 && d > 0.84 && !(z > 2 && y < 1 && random.nextInt(4) > 0)) put(level, mid.offset(x, 27 + y, z), y == 0 ? Mars.HAZARD.get().defaultBlockState() : skin);
        }
        for (int[] c : new int[][]{{-7, -7}, {-7, 7}, {7, -7}, {6, 7}}) for (int y = 0; y < 26; y++) put(level, mid.offset((int) Math.round(c[0] * (1 - 0.25 * y / 26)), y, (int) Math.round(c[1] * (1 - 0.45 * y / 26))), Blocks.CHAIN.defaultBlockState());
    }

    /** Грозовой кристалл: растёт на островах, быстрее всего в алмазный дождь и в Тёмном пятне. Взрослый даёт алмаз. */
    public static class Crystal extends Block {
        public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
        private static final VoxelShape[] SHAPES = {box(5, 0, 5, 11, 5, 11), box(4, 0, 4, 12, 9, 12), box(3, 0, 3, 13, 12, 13), box(2, 0, 2, 14, 15, 14)};

        public Crystal(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(AGE, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AGE);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPES[state.getValue(AGE)];
        }

        @Override
        protected boolean isRandomlyTicking(BlockState state) {
            return state.getValue(AGE) < 3;
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!IceGiant.here(level) || !level.canSeeSky(pos.above()) || random.nextInt(IceGiant.rough(level) ? 2 : 14) > 0) return;
            level.setBlockAndUpdate(pos, state.setValue(AGE, state.getValue(AGE) + 1));
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
        }

        @Override
        protected BlockState updateShape(BlockState state, net.minecraft.core.Direction side, BlockState other, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos next) {
            return side == net.minecraft.core.Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
        }

        @Override
        public void animateTick(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, RandomSource random) {
            if (state.getValue(AGE) > 1 && random.nextInt(5) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.3 + random.nextDouble() * 0.7, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.01, 0);
        }
    }

    private Isles() {
    }
}
