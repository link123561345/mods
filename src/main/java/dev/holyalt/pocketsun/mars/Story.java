package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Сквозная история: первая экспедиция прошла весь этот путь раньше и у каждой посадки теряла планшеты с записями. */
@EventBusSubscriber(modid = "pocketsun")
public class Story extends Block {
    /** Какие записи лежат в каждом месте, по порядку Space.PLACES. */
    public static final List<int[]> LOGS = List.of(new int[]{1, 2}, new int[]{3}, new int[]{4}, new int[]{5, 6}, new int[]{7, 8}, new int[]{9}, new int[]{10, 11}, new int[]{12}, new int[]{13}, new int[]{14, 15}, new int[]{16}, new int[]{17},
            new int[]{18, 19}, new int[]{20, 21}, new int[]{22}, new int[]{23}, new int[]{24}, new int[]{25}, new int[]{26}, new int[]{27}, new int[]{28}, new int[]{29}, new int[]{30}, new int[]{31, 32}, new int[]{33}, new int[]{34}, new int[]{35}, new int[]{36, 37}, new int[]{38, 39}, new int[]{40});
    public static final int COUNT = 40;
    public static final IntegerProperty LOG = IntegerProperty.create("log", 1, COUNT);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 3, 13);

    public Story(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LOG, 1).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOG, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** В каком мире лежит запись. */
    public static int place(int log) {
        for (int p = 0; p < LOGS.size(); p++) for (int n : LOGS.get(p)) if (n == log) return p;
        return 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            int n = state.getValue(LOG);
            MarsData data = MarsData.get(server.server);
            if ((data.logs & 1L << n) == 0) {
                data.logs |= 1L << n;
                data.setDirty();
                level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.4f, 1.6f);
            }
            MarsEvents.award(server, "first_log");
            if (Long.bitCount(data.logs) >= COUNT) MarsEvents.award(server, "whole_story");
            send(server, n);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static void send(ServerPlayer player, int log) {
        PacketDistributor.sendToPlayer(player, new MarsNetwork.LogState(log, MarsData.get(player.server).logs));
    }

    /** Журнал экспедиции с приседанием открывает последнюю найденную запись. */
    static boolean open(ServerPlayer player) {
        long found = MarsData.get(player.server).logs;
        if (found == 0) {
            player.displayClientMessage(Component.translatable("pocketsun.log.none"), true);
            return false;
        }
        send(player, 63 - Long.numberOfLeadingZeros(found));
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.25, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.018, 0);
    }

    // ------------------------------------------------------------------ где они лежат

    /** Места вокруг площадки: сперва те, куда выходят по трапу. */
    private static final int[][] SPOTS = {{-9, 2}, {-9, -3}, {-8, 4}, {-10, 0}, {-8, -5}, {-6, 6}, {-6, -6}, {-12, 3}, {-12, -4}, {7, 4}, {7, -4}, {0, 8}, {0, -8}};

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 11 || !player.isAlive()) return;
        int place = Space.PLACES.indexOf(player.level().dimension());
        if (place < 0) return;
        MarsData data = MarsData.get(player.server);
        BlockPos pad = place == 0 ? data.touched ? Rocket.base(data.crash) : null : data.pads[place];
        if ((data.story & 1 << place) != 0 || pad == null || data.flight > 0 || !player.blockPosition().closerThan(pad, 40)) return;
        data.story |= 1 << place;
        data.setDirty();
        lay(player.serverLevel(), pad, place);
    }

    static void lay(ServerLevel level, BlockPos pad, int place) {
        int[] logs = LOGS.get(place);
        int done = 0;
        for (int[] spot : SPOTS) {
            if (done >= logs.length) return;
            for (int h = 5; h > -9; h--) {
                BlockPos at = pad.offset(place == Flight.STATION ? spot[0] + 1 : spot[0], h, spot[1]);
                if (!level.getBlockState(at).canBeReplaced() || !level.getFluidState(at).isEmpty() || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) continue;
                level.setBlock(at, Mars.EXPEDITION_LOG.get().defaultBlockState().setValue(LOG, logs[done++]).setValue(FACING, Direction.Plane.HORIZONTAL.getRandomDirection(level.random)), 3);
                break;
            }
        }
    }
}
