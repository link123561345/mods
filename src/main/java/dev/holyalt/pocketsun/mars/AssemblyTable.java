package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Сборочный стол: этапы ракеты и четыре марсохода. */
public class AssemblyTable extends HorizontalDirectionalBlock implements net.minecraft.world.level.block.EntityBlock {
    /** Пустой: нужен только голограмме над столом. */
    public static class Entity extends net.minecraft.world.level.block.entity.BlockEntity {
        public Entity(BlockPos pos, BlockState state) {
            super(Mars.TABLE_ENTITY.get(), pos, state);
        }
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    public static final MapCodec<AssemblyTable> CODEC = simpleCodec(AssemblyTable::new);
    /** Как далеко от ракеты может стоять стол. */
    public static final int RANGE = 48;

    public AssemblyTable(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) MarsNetwork.sendTable(server, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static boolean nearRocket(ServerPlayer player, BlockPos table) {
        MarsData data = MarsData.get(player.server);
        return data.built && player.level().dimension() == Mars.LEVEL && data.crash.closerThan(table, RANGE);
    }

    /** project: 0 - ракета, 1..4 - марсоходы. */
    static void assemble(ServerPlayer player, BlockPos table, int project) {
        if (!player.level().isLoaded(table) || !player.level().getBlockState(table).is(Mars.ASSEMBLY_TABLE.get()) || !player.blockPosition().closerThan(table, 8)) return;
        if (project == 0) {
            if (nearRocket(player, table)) Rocket.deliver(player, table);
            else player.displayClientMessage(Component.translatable("pocketsun.table.far", RANGE), true);
        } else if (project <= Rover.Kind.values().length && project > 0) {
            Rover.Kind kind = Rover.Kind.values()[project - 1];
            List<Rocket.Need> parts = kind.parts();
            if (!player.isCreative()) {
                for (Rocket.Need part : parts) if (Rocket.count(player, part) < part.count()) return;
                for (Rocket.Need part : parts) Rocket.take(player, part, part.count());
            }
            ItemStack rover = new ItemStack(Mars.ROVER_ITEMS.get(kind).get());
            if (!player.getInventory().add(rover)) player.drop(rover, false);
            player.level().playSound(null, table, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 0.8f);
            player.level().playSound(null, table, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
            player.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK, table.getX() + 0.5, table.getY() + 1.2, table.getZ() + 0.5, 40, 0.3, 0.2, 0.3, 0.15);
        }
        MarsNetwork.sendTable(player, table);
    }
}
