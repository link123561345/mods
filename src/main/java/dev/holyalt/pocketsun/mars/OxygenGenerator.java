package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Кислородный генератор: ест лёд и наполняет воздухом герметичную комнату. */
public class OxygenGenerator extends BaseEntityBlock {
    public static final MapCodec<OxygenGenerator> CODEC = simpleCodec(OxygenGenerator::new);
    private static final int PER_ICE = 3600;
    private static final int MAX_FUEL = PER_ICE * 64;

    public OxygenGenerator(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Mars.GENERATOR_ENTITY.get(), Entity::tick);
    }

    private static int worth(ItemStack stack) {
        if (stack.is(Mars.ICE.get().asItem()) || stack.is(Items.ICE)) return PER_ICE;
        if (stack.is(Items.PACKED_ICE)) return PER_ICE * 9;
        if (stack.is(Items.SNOW_BLOCK)) return PER_ICE / 3;
        return 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int worth = worth(stack);
        if (worth == 0) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity entity) {
            int wanted = player.isShiftKeyDown() ? 1 : stack.getCount();
            int used = Math.min(wanted, (MAX_FUEL - entity.fuel) / worth);
            if (used > 0) {
                entity.fuel += used * worth;
                entity.wait = 0;
                entity.setChanged();
                stack.consume(used, player);
                level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.7f, 1.4f);
            }
            entity.report(player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity entity) entity.report(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static class Entity extends BlockEntity {
        int fuel;
        int wait;
        private int cells;
        private boolean sealed;

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.GENERATOR_ENTITY.get(), pos, state);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level.dimension() != Mars.LEVEL || entity.fuel <= 0) return;
            entity.fuel--;
            if (entity.fuel == 0) {
                Oxygen.remove(pos);
                level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1, 0.8f);
            }
            if (entity.wait-- > 0) return;
            entity.wait = 40;
            Oxygen.Room room = Oxygen.scan(level, pos, level.getGameTime() + 60);
            Oxygen.put(pos, room);
            if (room.sealed() && !entity.sealed) {
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 1.2f);
                for (Player player : level.players()) {
                    if (player instanceof ServerPlayer server && room.cells().contains(player.blockPosition().asLong())) MarsEvents.award(server, "breathe");
                }
            }
            entity.sealed = room.sealed();
            entity.cells = room.cells().size();
            entity.setChanged();
            ((ServerLevel) level).sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 4, 0.15, 0.05, 0.15, 0.02);
        }

        void report(Player player) {
            int seconds = fuel / 20;
            String time = String.format("%d:%02d", seconds / 60, seconds % 60);
            String key = level.dimension() != Mars.LEVEL ? "pocketsun.generator.idle" : fuel <= 0 ? "pocketsun.generator.empty" : wait <= 0 && cells == 0 ? "pocketsun.generator.starting" : sealed ? "pocketsun.generator.sealed" : "pocketsun.generator.leak";
            player.displayClientMessage(Component.translatable(key, time, cells), true);
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            if (level != null && !level.isClientSide) Oxygen.remove(worldPosition);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            fuel = tag.getInt("fuel");
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("fuel", fuel);
        }
    }
}
