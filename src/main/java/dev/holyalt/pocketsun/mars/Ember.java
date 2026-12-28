package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Жар-кристаллы. Горячий взрывается под киркой и поджигает соседей, остуженный можно спокойно добыть. */
public final class Ember {
    public static final BooleanProperty COLD = BooleanProperty.create("cold");
    /** Сколько тиков кристалл остаётся холодным. */
    private static final int KEEP = 1400;

    static boolean hot(BlockState state) {
        return state.hasProperty(COLD) && !state.getValue(COLD);
    }

    /** Остужает всё горячее вокруг и возвращает, сколько кристаллов остыло. */
    static int chill(ServerLevel level, BlockPos pos, int reach) {
        int found = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach))) {
            BlockState state = level.getBlockState(p);
            if (!state.hasProperty(COLD) || p.distSqr(pos) > (reach + 0.6) * (reach + 0.6)) continue;
            // уже холодный остаётся холодным дальше
            level.scheduleTick(p.immutable(), state.getBlock(), KEEP);
            if (state.getValue(COLD)) continue;
            found++;
            level.setBlock(p, state.setValue(COLD, true), 3);
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 9, 0.35, 0.35, 0.35, 0.01);
        }
        return found;
    }

    /** Кристалл остыл или, наоборот, догорел запал соседнего взрыва. */
    private static void tick(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(COLD)) {
            if (level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) return;
            level.setBlock(pos, state.setValue(COLD, false), 3);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.6f, 0.6f);
            return;
        }
        level.removeBlock(pos, false);
        blast(level, pos);
    }

    private static void blast(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        level.explode(null, x, y, z, 2.7f, Level.ExplosionInteraction.NONE);
        level.sendParticles(ParticleTypes.LAVA, x, y, z, 26, 0.5, 0.5, 0.5, 0);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 40, 0.3, 0.3, 0.3, 0.12);
        for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(3.5))) {
            if (player.isCreative() || player.isSpectator()) continue;
            player.setRemainingFireTicks(Radiation.tier(player) >= 3 ? 20 : 90);
            player.setData(Mars.SHIELD.get(), Math.max(0, player.getData(Mars.SHIELD.get()) - 500));
        }
        // соседние горячие кристаллы взрываются следом, один за другим
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            BlockState near = level.getBlockState(p);
            if (hot(near)) level.scheduleTick(p.immutable(), near.getBlock(), 3 + level.random.nextInt(9));
        }
    }

    private static ItemInteractionResult coolant(ItemStack stack, Level level, BlockPos pos, Player player) {
        if (!stack.is(Mars.COOLANT.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) {
            if (chill(server, pos, 3) == 0) return ItemInteractionResult.CONSUME;
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.5f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Взрывается вместо добычи. Возвращает true, если добывать уже нечего. */
    private static boolean mined(Level level, Player player, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer miner)) return false;
        if (!hot(state) || player.isCreative()) {
            if (!hot(state)) MarsEvents.award(miner, "ember");
            return false;
        }
        player.displayClientMessage(Component.translatable("pocketsun.ember.hot"), true);
        blast(server, pos);
        return true;
    }

    /** Руда с кристаллом внутри. */
    public static class Ore extends DropExperienceBlock {
        public Ore(IntProvider experience, Properties properties) {
            super(experience, properties);
            registerDefaultState(defaultBlockState().setValue(COLD, false));
        }

        @Override
        public MapCodec<? extends DropExperienceBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(COLD);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            Ember.tick(state, level, pos);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            return coolant(stack, level, pos, player);
        }

        @Override
        public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool) {
            if (!mined(level, player, pos, state)) super.playerDestroy(level, player, pos, state, entity, tool);
        }
    }

    /** Друза на стенах лавовой трубки. */
    public static class Cluster extends AmethystClusterBlock {
        public Cluster(Properties properties) {
            super(11, 3, properties);
            registerDefaultState(defaultBlockState().setValue(COLD, false));
        }

        @Override
        public MapCodec<AmethystClusterBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(COLD);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            Ember.tick(state, level, pos);
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            return coolant(stack, level, pos, player);
        }

        @Override
        public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool) {
            if (!mined(level, player, pos, state)) super.playerDestroy(level, player, pos, state, entity, tool);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(state.getValue(COLD) ? 12 : 5) != 0) return;
            level.addParticle(state.getValue(COLD) ? ParticleTypes.SNOWFLAKE : ParticleTypes.SMALL_FLAME, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.2 + random.nextDouble() * 0.6, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, state.getValue(COLD) ? -0.01 : 0.015, 0);
        }
    }
}
