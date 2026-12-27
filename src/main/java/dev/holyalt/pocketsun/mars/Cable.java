package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Силовой кабель: выравнивает заряд с соседними кабелями и питает станки. */
public class Cable extends PipeBlock implements EntityBlock {
    public static final MapCodec<Cable> CODEC = simpleCodec(Cable::new);

    public Cable(Properties properties) {
        super(0.1875f, properties);
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values()) state = state.setValue(PROPERTY_BY_DIRECTION.get(side), false);
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    private static boolean joins(LevelAccessor level, BlockPos pos, Direction side) {
        BlockPos next = pos.relative(side);
        Block block = level.getBlockState(next).getBlock();
        if (block instanceof Cable || block instanceof Machine) return true;
        return level instanceof Level full && full.getCapability(Capabilities.EnergyStorage.BLOCK, next, side.getOpposite()) != null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values()) state = state.setValue(PROPERTY_BY_DIRECTION.get(side), joins(context.getLevel(), context.getClickedPos(), side));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos next) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(side), joins(level, pos, side));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != Mars.CABLE_ENTITY.get() ? null : (BlockEntityTicker<T>) (BlockEntityTicker<Entity>) Entity::tick;
    }

    public static class Entity extends BlockEntity {
        public final Machine.Cell energy = new Machine.Cell(1200, 1200, 0);

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.CABLE_ENTITY.get(), pos, state);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Entity entity) {
            Machine.Cell mine = entity.energy;
            for (Direction side : Direction.values()) {
                if (mine.getEnergyStored() <= 0) return;
                if (!state.getValue(PROPERTY_BY_DIRECTION.get(side))) continue;
                if (level.getBlockEntity(pos.relative(side)) instanceof Entity other) {
                    int flow = (mine.getEnergyStored() - other.energy.getEnergyStored()) / 2;
                    if (flow <= 0) continue;
                    other.energy.set(other.energy.getEnergyStored() + flow);
                    mine.set(mine.getEnergyStored() - flow);
                } else {
                    IEnergyStorage other = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(side), side.getOpposite());
                    if (other != null && other.canReceive()) mine.set(mine.getEnergyStored() - other.receiveEnergy(Math.min(400, mine.getEnergyStored()), false));
                }
            }
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            energy.set(tag.getInt("energy"));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("energy", energy.getEnergyStored());
        }
    }
}
