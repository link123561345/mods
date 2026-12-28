package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Сейсмограф: за полминуты до толчков поднимает тревогу и подаёт сигнал редстоуна. */
public class Seismograph extends BaseEntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int WARNING = 600;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16);

    public Seismograph(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Mars.SEISMOGRAPH_ENTITY.get(), Seismograph::watch);
    }

    private static void watch(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.getGameTime() % 10 != 0) return;
        MarsData data = level.dimension() == Mars.LEVEL && dev.holyalt.pocketsun.PocketSun.QUAKES.get() ? MarsData.get(level.getServer()) : null;
        boolean alarm = data != null && (data.quake > 0 || data.nextQuake <= WARNING);
        if (alarm && data.quake == 0 && level.getGameTime() % 20 == 0) level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 1.4f, level.getGameTime() % 40 == 0 ? 0.8f : 1.1f);
        if (alarm == state.getValue(POWERED)) return;
        level.setBlock(pos, state.setValue(POWERED, alarm), 3);
        if (alarm && data.quake == 0) for (Player player : level.players()) if (player.blockPosition().closerThan(pos, 64)) player.displayClientMessage(Component.translatable("pocketsun.quake.soon", Math.max(1, data.nextQuake / 20)), true);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            MarsData data = MarsData.get(server.server);
            Component text;
            if (level.dimension() != Mars.LEVEL) text = Component.translatable("pocketsun.quake.silent");
            else if (data.quake > 0) text = Component.translatable("pocketsun.quake.now");
            else text = Component.translatable("pocketsun.quake.forecast", Math.max(1, Math.round(data.nextQuake / 1200f)));
            server.displayClientMessage(text, true);
            // координаты последнего разлома, чтобы его можно было найти
            if (data.rift != null) server.sendSystemMessage(Component.translatable("pocketsun.quake.last", data.rift.getX(), data.rift.getZ(), (int) Math.sqrt(data.rift.distSqr(pos))));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static class Entity extends BlockEntity {
        public Entity(BlockPos pos, BlockState state) {
            super(Mars.SEISMOGRAPH_ENTITY.get(), pos, state);
        }
    }
}
