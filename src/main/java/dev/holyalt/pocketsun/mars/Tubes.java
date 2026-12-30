package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.holyalt.pocketsun.PocketSun;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Лавовые трубки под куполами Венеры: сами туннели, то, что в них растёт из камня, и обвалы. */
public final class Tubes {
    // ------------------------------------------------------------------ туннель для генератора

    /** Считается для каждого блока, а не для ячейки 4x8x4, поэтому пол ровный, а русло узкое. */
    public record Bore(DensityFunction side, DensityFunction wide, DensityFunction open) implements DensityFunction {
        public static final MapCodec<Bore> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("side").forGetter(Bore::side), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("wide").forGetter(Bore::wide),
                DensityFunction.HOLDER_HELPER_CODEC.fieldOf("open").forGetter(Bore::open)).apply(i, Bore::new));
        private static final KeyDispatchDataCodec<Bore> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            int y = context.blockY();
            if (y < 17 || y > 100) return 1;
            double w = wide.compute(context) * 16;
            if (w < 3) return 1;
            double s = Math.abs(side.compute(context)) * 64;
            return s > w * 3.2 ? 1 : VenusShape.tunnel(y, s, w, Math.max(0, Math.min(1, open.compute(context))));
        }

        @Override
        public void fillArray(double[] array, ContextProvider provider) {
            provider.fillAllDirectly(array, this);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Bore(side.mapAll(visitor), wide.mapAll(visitor), open.mapAll(visitor)));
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

    // ------------------------------------------------------------------ убранство: по одному разу на чанк

    static boolean fill(WorldGenLevel level, RandomSource random, BlockPos pos) {
        VenusShape.Field field = Venus.field(level.getLevel());
        int x0 = pos.getX() >> 4 << 4, z0 = pos.getZ() >> 4 << 4;
        boolean any = false;
        var shafts = VenusShape.shafts(field, x0, z0);
        for (int i = 0; i < 4; i++) for (int k = 0; k < 4; k++) {
            double[] c = VenusShape.tube(field, x0 + 2 + i * 4, z0 + 2 + k * 4);
            if (c[1] > 0 && Math.abs(c[0]) < c[1] + 3) any = true;
        }
        if (!any) {
            for (Lift.Shaft shaft : shafts) Lift.build(level, x0, z0, shaft);
            return !shafts.isEmpty();
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        // стены, по которым текла лава, оплавлены
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) for (int y = 16; y < 46; y++) {
            BlockState state = level.getBlockState(p.set(x, y, z));
            if (!state.is(Mars.VENUS_BASALT.get()) || !touches(level, p, random)) continue;
            boolean wet = y <= VenusShape.FLOOR;
            int roll = random.nextInt(1000);
            level.setBlock(p, (wet && roll < 140 ? Mars.GLOWING_BASALT : roll < 620 ? Mars.GLAZED_BASALT : roll < 631 ? Mars.VENUS_CRYSTAL_ORE : roll < 647 ? Mars.RHENIUM_ORE : Mars.VENUS_BASALT).get().defaultBlockState(), 2);
        }
        // друзы жар-кристаллов гроздьями
        for (int n = 0; n < 3; n++) {
            if (random.nextInt(3) == 0) continue;
            BlockPos seat = inside(level, x0 + random.nextInt(16), z0 + random.nextInt(16), random);
            if (seat == null) continue;
            int left = 4 + random.nextInt(8);
            for (int t = 0; t < 70 && left > 0; t++) {
                p.setWithOffset(seat, random.nextInt(9) - 4, random.nextInt(9) - 4, random.nextInt(9) - 4);
                if (!level.getBlockState(p).isAir()) continue;
                Direction side = Direction.getRandom(random);
                if (!solid(level, p.relative(side.getOpposite()))) continue;
                level.setBlock(p, Mars.EMBER_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, side), 2);
                if (random.nextInt(3) == 0) level.setBlock(p.relative(side.getOpposite()), Mars.VENUS_CRYSTAL_ORE.get().defaultBlockState(), 2);
                left--;
            }
        }
        // потёки под сводом и иглы на полу
        for (int n = 0; n < 26; n++) {
            BlockPos air = inside(level, x0 + random.nextInt(16), z0 + random.nextInt(16), random);
            if (air == null) continue;
            boolean down = random.nextInt(4) != 0;
            p.set(air);
            for (int k = 0; k < 14 && level.getBlockState(p).isAir(); k++) p.move(down ? Direction.UP : Direction.DOWN);
            if (!solid(level, p)) continue;
            p.move(down ? Direction.DOWN : Direction.UP);
            if (level.getBlockState(p).isAir()) level.setBlock(p, Mars.BASALT_FANG.get().defaultBlockState().setValue(Fang.HANGING, down), 2);
        }
        for (Lift.Shaft shaft : shafts) Lift.build(level, x0, z0, shaft);
        return true;
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        return MarsFeatures.ground(level.getBlockState(pos));
    }

    /** Открыт ли блок в пустоту или в лаву. Соседние чанки не трогаем, если до них не достать. */
    private static boolean touches(WorldGenLevel level, BlockPos pos, RandomSource random) {
        for (Direction side : Direction.values()) {
            BlockState near = level.getBlockState(pos.relative(side));
            if (near.isAir() || near.is(Blocks.LAVA)) return true;
        }
        return false;
    }

    /** Случайная точка воздуха в трубке над этим столбцом или null. */
    private static BlockPos inside(WorldGenLevel level, int x, int z, RandomSource random) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, VenusShape.FLOOR + 1 + random.nextInt(6), z);
        return level.getBlockState(p).isAir() && level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z) > p.getY() + 4 ? p.immutable() : null;
    }

    // ------------------------------------------------------------------ потёк застывшего базальта

    public static class Fang extends Block {
        public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
        private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

        public Fang(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(HANGING, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(HANGING);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
            boolean down = context.getClickedFace() == Direction.DOWN;
            BlockState state = defaultBlockState().setValue(HANGING, down);
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) return state;
            state = state.setValue(HANGING, !down);
            return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            Direction to = state.getValue(HANGING) ? Direction.UP : Direction.DOWN;
            return level.getBlockState(pos.relative(to)).isFaceSturdy(level, pos.relative(to), to.getOpposite());
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos next) {
            return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
        }
    }

    // ------------------------------------------------------------------ обвалы

    /** Сколько тиков до следующего обвала рядом с игроком. */
    private static final Map<UUID, Integer> UNREST = new HashMap<>();
    /** Свод, который вот-вот рухнет: место и сколько тиков осталось. */
    private static final Map<BlockPos, Integer> LOOSE = new HashMap<>();

    static void clear() {
        VenusShape.clear();
        UNREST.clear();
        LOOSE.clear();
    }

    /** Игрок сейчас в лавовой трубке. */
    static boolean here(ServerPlayer player) {
        if (!Venus.here(player.level()) || player.getY() > 48 || player.getY() < 16 || player.level().canSeeSky(player.blockPosition().above())) return false;
        double[] c = VenusShape.tube(Venus.field(player.serverLevel()), player.getX(), player.getZ());
        return c[1] > 0 && Math.abs(c[0]) < c[1] + 2;
    }

    static void tick(ServerLevel level, MarsData data) {
        for (var entry : Map.copyOf(LOOSE).entrySet()) {
            int left = entry.getValue() - 1;
            if (left > 0) {
                LOOSE.put(entry.getKey(), left);
                if (left % 4 == 0) crumbs(level, entry.getKey());
            } else {
                LOOSE.remove(entry.getKey());
                fall(level, entry.getKey());
            }
        }
        if (level.getGameTime() % 20 != 0) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !here(player)) continue;
            MarsEvents.award(player, "tube");
            if (!PocketSun.CAVE_INS.get()) continue;
            // во время извержения своды сыплются вчетверо чаще
            int left = UNREST.getOrDefault(player.getUUID(), 900 + level.random.nextInt(900)) - (data.venusWeather == Venus.ERUPTION ? 80 : 20);
            if (left <= 0) {
                shake(level, player);
                left = 1300 + level.random.nextInt(1900);
            }
            UNREST.put(player.getUUID(), left);
        }
    }

    /** Выбирает место под сводом в нескольких шагах от игрока и предупреждает о нём. */
    static boolean shake(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 24; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, far = 1 + level.random.nextDouble() * 6;
            BlockPos.MutableBlockPos p = player.blockPosition().mutable().move((int) (Math.cos(a) * far), 1, (int) (Math.sin(a) * far));
            int up = 0;
            while (up < 18 && level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                p.move(Direction.UP);
                up++;
            }
            if (up < 3 || up >= 18 || !MarsFeatures.ground(level.getBlockState(p))) continue;
            LOOSE.put(p.immutable(), 34);
            level.playSound(null, player.blockPosition(), Venus.sound("quake_far"), SoundSource.BLOCKS, 0.9f, 1.3f);
            level.playSound(null, p, SoundEvents.BASALT_BREAK, SoundSource.BLOCKS, 2, 0.5f);
            for (ServerPlayer near : level.players()) if (near.blockPosition().closerThan(p, 26)) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(near, new MarsNetwork.Shake(p.immutable(), 0, 40));
                near.displayClientMessage(Component.translatable("pocketsun.tube.cavein"), true);
            }
            return true;
        }
        return false;
    }

    private static void crumbs(ServerLevel level, BlockPos roof) {
        BlockState state = level.getBlockState(roof);
        if (state.isAir()) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), roof.getX() + 0.5, roof.getY() - 0.1, roof.getZ() + 0.5, 14, 1.3, 0.05, 1.3, 0.02);
        level.sendParticles(Mars.DUST.get(), roof.getX() + 0.5, roof.getY() - 0.4, roof.getZ() + 0.5, 3, 1.2, 0.1, 1.2, 0.01);
        level.playSound(null, roof, SoundEvents.GRAVEL_FALL, SoundSource.BLOCKS, 0.8f, 0.6f);
    }

    /** Падают настоящие блоки свода, поэтому после обвала над головой остаётся ниша. */
    private static void fall(ServerLevel level, BlockPos roof) {
        int r = 1 + level.random.nextInt(2);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = 0; y < 2; y++) {
            BlockPos at = roof.offset(x, y, z);
            if (x * x + z * z > r * r + 1 || level.random.nextInt(4) == 0) continue;
            BlockState state = level.getBlockState(at);
            if (!MarsFeatures.ground(state) || Ember.hot(state) || !level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty() && y == 0) continue;
            FallingBlockEntity rock = FallingBlockEntity.fall(level, at, state);
            rock.setHurtsEntities(1.2f, 14);
            rock.disableDrop();
        }
        level.playSound(null, roof, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.4f, 0.5f);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, roof.getX() + 0.5, roof.getY() - 1, roof.getZ() + 0.5, 26, 1.6, 0.4, 1.6, 0.02);
    }

    /** Куда идти к ближайшему провалу: для сканера и метеостанции. */
    static int[] entrance(ServerLevel level, BlockPos from) {
        return VenusShape.skylight(Venus.field(level), from.getX(), from.getZ(), 700);
    }
}
