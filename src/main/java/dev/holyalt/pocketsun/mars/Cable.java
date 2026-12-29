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

    /** Сколько тока за тик проходит через один кабель. */
    public static final int COPPER = 2400, SUPER = 120000;
    public final int flux;

    public Cable(Properties properties) {
        this(COPPER, properties);
    }

    public Cable(int flux, Properties properties) {
        super(0.1875f, properties);
        this.flux = flux;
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
        public final Machine.Cell energy = new Machine.Cell(SUPER, SUPER, 0) {
            @Override
            public int receiveEnergy(int amount, boolean simulate) {
                return super.receiveEnergy(Math.min(amount, flux() - energy), simulate);
            }
        };

        int flux() {
            return getBlockState().getBlock() instanceof Cable cable ? cable.flux : COPPER;
        }

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.CABLE_ENTITY.get(), pos, state);
        }

        /** Кабели, которые в этом тике уже посчитаны вместе со своей сетью. */
        private static final java.util.Map<Level, Pass> PASSES = new java.util.WeakHashMap<>();
        private static final int REACH = 1024;

        private static final class Pass {
            long time = -1;
            final it.unimi.dsi.fastutil.longs.LongOpenHashSet done = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        }

        /** Вся связанная сеть считается разом: длина линии больше не съедает ток. Сначала станки, остаток - аккумуляторам. */
        static void tick(Level level, BlockPos pos, BlockState state, Entity entity) {
            Pass pass = PASSES.computeIfAbsent(level, k -> new Pass());
            if (pass.time != level.getGameTime()) {
                pass.time = level.getGameTime();
                pass.done.clear();
            }
            if (!pass.done.add(pos.asLong())) return;
            java.util.List<Entity> net = new java.util.ArrayList<>();
            java.util.List<IEnergyStorage> users = new java.util.ArrayList<>(), stores = new java.util.ArrayList<>();
            net.add(entity);
            int total = 0, widest = 0, room = 0;
            for (int k = 0; k < net.size(); k++) {
                Entity cable = net.get(k);
                total += cable.energy.getEnergyStored();
                widest = Math.max(widest, cable.flux());
                room += cable.flux();
                BlockState shape = cable.getBlockState();
                for (Direction side : Direction.values()) {
                    if (!shape.getValue(PROPERTY_BY_DIRECTION.get(side))) continue;
                    BlockPos next = cable.worldPosition.relative(side);
                    if (!level.isLoaded(next)) continue;
                    BlockEntity there = level.getBlockEntity(next);
                    if (there instanceof Entity other) {
                        if (net.size() < REACH && pass.done.add(next.asLong())) net.add(other);
                        continue;
                    }
                    IEnergyStorage other = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, side.getOpposite());
                    if (other != null && other.canReceive()) (there instanceof Machine.Entity machine && machine.kind.stores() ? stores : users).add(other);
                }
            }
            if (total <= 0) return;
            // сверхпроводник в линии поднимает предел для всей сети
            int cap = widest > COPPER ? SUPER : 1600;
            total = give(stores, give(users, total, cap), cap);
            // остаток ложится по кабелям в меру их толщины
            int left = total;
            for (Entity cable : net) {
                int part = (int) Math.min(left, Math.ceil(total * (double) cable.flux() / Math.max(1, room)));
                cable.energy.set(part);
                left -= part;
            }
        }

        /** Делит ток поровну; что один не взял, достаётся следующим. Возвращает остаток. */
        private static int give(java.util.List<IEnergyStorage> to, int total, int cap) {
            for (int k = 0; k < to.size() && total > 0; k++) total -= to.get(k).receiveEnergy(Math.min(cap, Math.max(1, total / (to.size() - k))), false);
            return total;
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
