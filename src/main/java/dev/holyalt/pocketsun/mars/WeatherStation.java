package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

/** Метеостанция: за минуту знает, что начнётся, а на экране показывает, где рванёт вулкан. */
public class WeatherStation extends BaseEntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Докуда слышен сигнал. */
    private static final int REACH = 160;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(1, 0, 1, 15, 6, 15), Block.box(6, 6, 6, 10, 16, 10));

    public WeatherStation(Properties properties) {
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
        return level.isClientSide ? null : createTickerHelper(type, Mars.STATION_ENTITY.get(), WeatherStation::watch);
    }

    // ------------------------------------------------------------------ прогноз

    /** Что идёт сейчас, сколько секунд осталось, что начнётся дальше (-1 - ещё неизвестно) и через сколько секунд. */
    private static int[] forecast(ServerLevel level, MarsData data) {
        if (Venus.here(level)) return new int[]{data.venusWeather, data.venusLeft / 20, data.venusWeather != Venus.CALM || data.venusPlan == 0 ? -1 : data.venusPlan, Math.max(0, data.venusNext / 20)};
        if (Mercury.here(level)) return new int[]{data.mercuryWeather == Mercury.FLARE ? Mercury.FLARE : Mercury.CALM, data.mercuryLeft / 20, data.mercuryWeather == Mercury.WARNING ? Mercury.FLARE : -1, Math.max(0, data.mercuryNext / 20)};
        if (level.dimension() == Mars.LEVEL) return new int[]{data.storm > 0 ? 1 : 0, data.storm / 20, data.storm > 0 || data.nextStorm > 1200 || data.terra >= Terra.RAIN ? -1 : 1, Math.max(0, data.nextStorm / 20)};
        return new int[]{0, 0, -1, 0};
    }

    private static boolean works(ServerLevel level, BlockPos pos) {
        return level.canSeeSky(pos.above()) && (Venus.here(level) || Mercury.here(level) || level.dimension() == Mars.LEVEL);
    }

    private static void watch(Level world, BlockPos pos, BlockState state, Entity entity) {
        if (world.getGameTime() % 10 != 0) return;
        ServerLevel level = (ServerLevel) world;
        MarsData data = MarsData.get(level.getServer());
        int[] f = forecast(level, data);
        boolean calm = f[0] == 0 || f[0] == Venus.CALM || f[0] == Mercury.CALM, soon = f[2] >= 0, alarm = works(level, pos) && (!calm || soon);
        if (alarm != state.getValue(POWERED)) level.setBlock(pos, state.setValue(POWERED, alarm), 3);
        if (!alarm || !calm) {
            entity.told = 99;
            return;
        }
        // предупреждаем за минуту, за полминуты и за десять секунд
        int mark = f[3] > 32 ? 60 : f[3] > 12 ? 30 : 10;
        if (f[3] <= 10 && level.getGameTime() % 20 == 0) level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 1.2f, 1.5f);
        if (mark >= entity.told) return;
        entity.told = mark;
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 1.6f, 1.2f);
        for (ServerPlayer player : level.players()) {
            if (!player.blockPosition().closerThan(pos, REACH)) continue;
            Component what = Component.translatable("pocketsun.station.kind." + (Venus.here(level) ? Venus.NAMES[f[2] - Venus.CALM] : Mercury.here(level) ? "mercury_flare" : "storm"));
            player.displayClientMessage(Component.translatable("pocketsun.station.soon", f[3], what), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.8f, mark == 10 ? 1.7f : 1.2f);
            // место будущего извержения пишем в чат, чтобы успеть уйти
            if (f[2] == Venus.ERUPTION && mark == 60 && data.venusFire != null) player.sendSystemMessage(Component.translatable("pocketsun.station.erupts",
                    (int) Math.hypot(data.venusFire.getX() - player.getX(), data.venusFire.getZ() - player.getZ()), MarsItems.side(player, data.venusFire), data.venusFire.getX(), data.venusFire.getZ()));
        }
    }

    // ------------------------------------------------------------------ экран

    private static final Map<UUID, BlockPos> WATCHING = new HashMap<>();

    static void clear() {
        WATCHING.clear();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            WATCHING.put(server.getUUID(), pos.immutable());
            send(server, pos, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static void refresh(ServerPlayer player) {
        BlockPos pos = WATCHING.get(player.getUUID());
        if (pos != null && pos.closerThan(player.blockPosition(), 10) && player.level().getBlockState(pos).is(Mars.STATION.get())) send(player, pos, false);
    }

    private static void send(ServerPlayer player, BlockPos pos, boolean open) {
        ServerLevel level = player.serverLevel();
        MarsData data = MarsData.get(player.server);
        boolean venus = Venus.here(level);
        int[] f = forecast(level, data);
        int wind = (int) Math.floorMod(Math.round(Math.toDegrees(venus ? Venus.angle(level) : level.getGameTime() / 900.0)), 360L);
        boolean fire = venus && data.venusFire != null && (data.venusWeather == Venus.ERUPTION || data.venusPlan == Venus.ERUPTION);
        double[] cone = venus ? VenusShape.nearest(Venus.field(level), pos.getX(), pos.getZ(), 900) : null;
        int[] hole = venus && open ? Tubes.entrance(level, pos) : null;
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Forecast(open, new int[]{venus ? 3 : Mercury.here(level) ? 4 : level.dimension() == Mars.LEVEL ? 0 : -1, works(level, pos) ? 1 : 0, f[0], f[1], f[2], f[3], Heat.ambient(level, pos), venus ? Venus.pressure(pos.getY()) : 0,
                wind, (int) Math.round(Machine.Entity.breeze(level, pos.getY()) * (venus ? 0.12 : 1.1)), fire ? 1 : 0, fire ? data.venusFire.getX() - pos.getX() : 0, fire ? data.venusFire.getZ() - pos.getZ() : 0,
                cone == null ? 0 : (int) cone[2], cone == null ? 0 : (int) cone[0] - pos.getX(), cone == null ? 0 : (int) cone[1] - pos.getZ(), hole == null ? 0 : 1, hole == null ? 0 : hole[0] - pos.getX(), hole == null ? 0 : hole[1] - pos.getZ()}));
    }

    public static class Entity extends BlockEntity {
        private int told = 99;

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.STATION_ENTITY.get(), pos, state);
        }
    }
}
