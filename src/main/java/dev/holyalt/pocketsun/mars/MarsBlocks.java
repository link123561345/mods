package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MarsBlocks {
    /** Второе карманное солнце: ещё спит. */
    public static class DormantSun extends Block {
        public DormantSun(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("pocketsun.dormant_sun"), true);
                level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 2, 0.5f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5 + random.nextGaussian(), pos.getY() + 0.5 + random.nextGaussian(), pos.getZ() + 0.5 + random.nextGaussian(), 0, 0.01, 0);
            }
        }
    }

    /** Плита стартовой площадки. */
    public static class Pad extends Block {
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

        public Pad(Properties properties) {
            super(properties.noOcclusion());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }
    }

    /** Серный источник: дымит и обжигает. */
    public static class Vent extends Block {
        public Vent(Properties properties) {
            super(properties);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (!level.isClientSide && !entity.isSteppingCarefully() && entity instanceof LivingEntity) entity.hurt(level.damageSources().hotFloor(), 1);
            super.stepOn(level, pos, state, entity);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (!level.getBlockState(pos.above()).isAir()) return;
            for (int i = 0; i < 2; i++) {
                level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 1.05, pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0, 0.07 + random.nextDouble() * 0.05, 0);
            }
            // раз в полминуты источник бьёт столбом пара и камешков
            if (Math.floorMod(level.getGameTime() + pos.asLong() * 31, 620) < 70) {
                for (int i = 0; i < 7; i++) level.addAlwaysVisibleParticle(i < 5 ? ParticleTypes.CLOUD : ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.getX() + 0.4 + random.nextDouble() * 0.2, pos.getY() + 1.1, pos.getZ() + 0.4 + random.nextDouble() * 0.2, random.nextGaussian() * 0.04, 0.35 + random.nextDouble() * 0.45, random.nextGaussian() * 0.04);
                level.addParticle(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, random.nextGaussian() * 2, 9, random.nextGaussian() * 2);
                level.playLocalSound(pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 0.35f, false);
            }
            if (random.nextInt(12) == 0) level.playLocalSound(pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 0.5f, false);
        }
    }

    /** Грядка: всегда влажная, не вытаптывается. */
    public static class Hydroponic extends FarmBlock {
        public Hydroponic(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(MOISTURE, 7));
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
            return defaultBlockState();
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return true;
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        }

        @Override
        public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
            entity.causeFallDamage(distance, 1, level.damageSources().fall());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.block();
        }
    }
}
