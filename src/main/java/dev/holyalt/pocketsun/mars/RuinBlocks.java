package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Блоки подземелий: ловушки, урны, саркофаги. */
public final class RuinBlocks {
    /** Осыпающийся кирпич: проваливается через полсекунды после шага. */
    public static class Crumbling extends Block {
        public Crumbling(Properties properties) {
            super(properties);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level instanceof ServerLevel server && entity instanceof LivingEntity && !(entity instanceof MarsMobs.Sentinel) && !server.getBlockTicks().hasScheduledTick(pos, this)) {
                server.scheduleTick(pos, this, 11);
                server.playSound(null, pos, SoundEvents.DECORATED_POT_STEP, SoundSource.BLOCKS, 1, 0.6f);
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 10, 0.3, 0, 0.3, 0);
            }
            super.stepOn(level, pos, state, entity);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            level.destroyBlock(pos, false);
        }
    }

    /** Паровая плита: выбрасывает струю под ногами, если на ней стоять. */
    public static class Vent extends Block {
        public Vent(Properties properties) {
            super(properties);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level instanceof ServerLevel server && entity instanceof LivingEntity && !(entity instanceof MarsMobs.Sentinel) && !server.getBlockTicks().hasScheduledTick(pos, this)) {
                server.scheduleTick(pos, this, 14);
                server.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.8f);
            }
            super.stepOn(level, pos, state, entity);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 0.7f);
            for (int h = 0; h < 14; h++) level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1 + h * 0.2, pos.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.02);
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(pos).expandTowards(0, 2.5, 0))) {
                if (living instanceof MarsMobs.Sentinel) continue;
                living.hurt(level.damageSources().hotFloor(), 4);
                living.push(0, 0.55, 0);
                living.hurtMarked = true;
            }
        }
    }

    /** Глиняная урна: разбивается одним ударом, внутри бывает находка. */
    public static class Urn extends Block {
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

        public Urn(Properties properties) {
            super(properties);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected void onProjectileHit(Level level, BlockState state, net.minecraft.world.phys.BlockHitResult hit, net.minecraft.world.entity.projectile.Projectile projectile) {
            if (!level.isClientSide) level.destroyBlock(hit.getBlockPos(), true, projectile);
        }
    }

    /** Печать предшественников: рассыпается вся сразу, если приложить ключ. */
    public static class Seal extends Block {
        public Seal(Properties properties) {
            super(properties);
        }

        @Override
        protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
            if (!stack.is(Mars.SEAL_KEY.get())) {
                if (!level.isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.seal.locked"), true);
                return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (level instanceof ServerLevel server) {
                stack.consume(1, player);
                server.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.2f, 0.8f);
                // дальние печати осыпаются позже ближних
                java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>(java.util.List.of(pos));
                java.util.Set<BlockPos> seen = new java.util.HashSet<>(queue);
                while (!queue.isEmpty() && seen.size() < 80) {
                    BlockPos next = queue.poll();
                    server.scheduleTick(next, this, 4 + 5 * next.distManhattan(pos));
                    for (Direction side : Direction.values()) {
                        BlockPos other = next.relative(side);
                        if (server.getBlockState(other).is(this) && seen.add(other)) queue.add(other);
                    }
                }
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.04);
            level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.BLOCKS, 0.8f, 0.7f + random.nextFloat() * 0.4f);
            MarsNetwork.cut(level, 4, pos, 0, 48);
        }
    }

    public static class Sarcophagus extends HorizontalDirectionalBlock {
        public static final MapCodec<Sarcophagus> CODEC = simpleCodec(Sarcophagus::new);
        /** Крышка сдвинута: тот, кто здесь спал, проснулся. */
        public static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN = net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
        private static final VoxelShape EMPTY = net.minecraft.world.phys.shapes.Shapes.join(Block.box(0, 0, 0, 16, 9, 16), Block.box(2, 2, 2, 14, 9, 14), net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16);

        public Sarcophagus(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, OPEN);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return state.getValue(OPEN) ? EMPTY : SHAPE;
        }
    }
}
