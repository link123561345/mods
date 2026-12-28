package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Растения предшественников. Живут только на древней почве, а она есть лишь в их поселениях. */
public final class MarsPlants {
    static boolean soil(BlockState state) {
        return state.is(Mars.ANCIENT_SOIL.get());
    }

    /** Случайное растение для древнего сада. */
    static BlockState any(double roll) {
        if (roll < 0.28) return Mars.RUST_FERN.get().defaultBlockState();
        if (roll < 0.52) return Mars.EMBER_BLOOM.get().defaultBlockState();
        if (roll < 0.74) return Mars.NIGHT_BELL.get().defaultBlockState();
        return Mars.OXY_BUSH.get().defaultBlockState().setValue(OxyBush.AGE, 3);
    }

    public static class Flower extends BushBlock {
        public static final MapCodec<Flower> CODEC = simpleCodec(Flower::new);

        public Flower(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return CODEC;
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return soil(state);
        }

        /** Растения дышат: искры над углецветом, светящаяся пыльца у ночного колокольчика, пузырьки у спелого куста. */
        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            double x = pos.getX() + 0.2 + random.nextDouble() * 0.6, y = pos.getY() + 0.35 + random.nextDouble() * 0.45, z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            boolean dark = level.isNight() || level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) < 8;
            if (state.is(Mars.EMBER_BLOOM.get())) {
                if (random.nextInt(3) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.012 + random.nextDouble() * 0.012, 0);
            } else if (state.is(Mars.NIGHT_BELL.get())) {
                if (random.nextInt(dark ? 2 : 9) == 0) level.addParticle(Mars.FIREFLY.get(), x, y, z, 0, 0, 0);
            } else if (state.is(Mars.OXY_BUSH.get()) && state.getValue(OxyBush.AGE) == 3) {
                if (random.nextInt(4) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.BUBBLE_POP, x, y, z, 0, 0.03, 0);
            } else if (dark && random.nextInt(16) == 0) level.addParticle(Mars.FIREFLY.get(), x, y + 0.3, z, 0, 0, 0);
        }

        /** Медленно занимает свободную древнюю почву рядом. */
        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (random.nextInt(14) != 0) return;
            BlockPos next = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.isEmptyBlock(next) && soil(level.getBlockState(next.below()))) level.setBlockAndUpdate(next, defaultBlockState());
        }
    }

    /** Кислородный куст: спелые плоды собирают рукой. */
    public static class OxyBush extends Flower {
        public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
        public static final MapCodec<OxyBush> CODEC = simpleCodec(OxyBush::new);

        public OxyBush(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(AGE, 0));
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AGE);
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(AGE) < 3) {
                if (random.nextInt(5) == 0) level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
            } else super.randomTick(state, level, pos, random);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (state.getValue(AGE) < 2) return InteractionResult.PASS;
            if (!level.isClientSide) {
                popResource(level, pos, new ItemStack(Mars.OXYFRUIT.get(), state.getValue(AGE) - 1 + level.random.nextInt(2)));
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1, 1.2f);
                level.setBlock(pos, state.setValue(AGE, 1), 2);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class Reed extends DoublePlantBlock {
        public Reed(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return soil(state);
        }
    }
}
