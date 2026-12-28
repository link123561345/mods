package dev.holyalt.pocketsun;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Обугленный звездой блок: 0 - уголь, 1 - тлеющие трещины, 2 - раскалён добела. Остывает сам. */
public class ScorchedBlock extends Block {
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, 2);

    public ScorchedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEAT);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HEAT) > 0;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (SunData.get(level.getServer()).phase != SunData.Phase.COUNTDOWN) level.setBlock(pos, state.setValue(HEAT, state.getValue(HEAT) - 1), 2);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (state.getValue(HEAT) > 0 && entity instanceof LivingEntity && !entity.isSteppingCarefully()) entity.hurt(level.damageSources().hotFloor(), state.getValue(HEAT));
        super.stepOn(level, pos, state, entity);
    }
}
