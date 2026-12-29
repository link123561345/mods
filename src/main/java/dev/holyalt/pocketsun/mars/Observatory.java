package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Подготовка к Сатурну: телескоп, четыре наблюдения и зонд, который двадцать минут летает за кристаллами. */
public final class Observatory {
    /** Энергия на одно наблюдение и сколько наблюдений нужно. */
    public static final int POWER = 20000, ALL = 4;
    /** Сколько тиков зонда нет: двадцать минут. */
    public static final int AWAY = 24000;
    /** Взлёт и посадка в кадре, в тиках. */
    public static final int RISE = 130, FALL = 150;

    /** Что мешает наблюдать: 1 - ничего, 2 - не тот мир, 3 - закрыто небо, 4 - день, 5 - мало энергии, 6 - нет криожидкости. */
    static int ready(ServerLevel level, BlockPos pos, int energy, boolean cold) {
        int world = Galilean.world(level);
        // на Ио мешает сернистый туман, у Европы - пояса радиации
        if (world != MoonShape.CERES && world < MoonShape.GANYMEDE) return 2;
        if (!level.canSeeSky(pos.above())) return 3;
        long clock = Math.floorMod(level.getDayTime(), 24000L);
        if (clock < 12800 || clock > 23200) return 4;
        return energy < POWER ? 5 : cold ? 1 : 6;
    }

    /** Наблюдение закончено: игрок удержал цель в поле зрения. */
    static void observe(ServerPlayer player, int target) {
        if (!(player.containerMenu instanceof MachineMenu menu) || menu.machine.kind != Machine.Kind.SCOPE || !menu.machine.observe(player.serverLevel())) return;
        MarsData data = MarsData.get(player.server);
        if (target != data.saturn || data.saturn >= ALL) return;
        data.saturn++;
        data.setDirty();
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 0.8f, 1.2f);
        MarsEvents.award(player, "telescope");
        if (data.saturn == ALL) for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            MarsEvents.award(other, "saturn_window");
            other.sendSystemMessage(Component.translatable("pocketsun.scope.done").withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }

    // ------------------------------------------------------------------ площадка зонда

    public static class Pad extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

        public Pad(Properties properties) {
            super(properties);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Entity(pos, state);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (stack.is(Mars.VOYAGER.get()) && level.getBlockEntity(pos) instanceof Entity pad) {
                if (!(player instanceof ServerPlayer pilot)) return ItemInteractionResult.SUCCESS;
                pad.settle();
                String wrong = MarsData.get(pilot.server).voyager != 0 ? "twice" : pad.back != 0 ? "busy" : Space.PLACES.indexOf(level.dimension()) < Flight.JUPITER ? "far" : !level.canSeeSky(pos.above()) ? "sky" : !player.isCreative() && player.getInventory().countItem(Mars.FUSION_ROD.get()) < 2 ? "fuel" : null;
                if (wrong != null) {
                    player.displayClientMessage(Component.translatable("pocketsun.voyager.wrong." + wrong), true);
                    level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.7f, 1);
                    return ItemInteractionResult.SUCCESS;
                }
                if (!player.isCreative()) Rocket.take(pilot, new Rocket.Need(null, () -> new ItemStack(Mars.FUSION_ROD.get()), s -> s.is(Mars.FUSION_ROD.get()), 2), 2);
                stack.consume(1, player);
                pad.start = level.getGameTime();
                pad.back = pad.start + RISE + 40;
                pad.away = true;
                pad.sync();
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 3, 0.4f);
                level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 4, 0.4f);
                Voyager.launch(pilot);
                return ItemInteractionResult.SUCCESS;
            }
            if (!stack.is(Mars.PROBE.get()) || !(level.getBlockEntity(pos) instanceof Entity pad) || pad.back != 0 && !pad.away) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (pad.away && level.getGameTime() < pad.back) return ItemInteractionResult.SUCCESS;
            if (!(player instanceof ServerPlayer pilot)) return ItemInteractionResult.SUCCESS;
            String wrong = null;
            if (MarsData.get(pilot.server).saturn < ALL) wrong = "blind";
            else if (Space.PLACES.indexOf(level.dimension()) < Flight.BELT) wrong = "far";
            else if (!level.canSeeSky(pos.above())) wrong = "sky";
           
            else if (!player.isCreative() && !player.getInventory().hasAnyMatching(s -> s.is(Mars.PLASMA_ROD.get()))) wrong = "fuel";
            if (wrong != null) {
                player.displayClientMessage(Component.translatable("pocketsun.probe." + wrong), true);
                level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.7f, 1);
                return ItemInteractionResult.SUCCESS;
            }
            if (!player.isCreative()) Rocket.take(pilot, FUEL, 1);
            stack.consume(1, player);
            pad.start = level.getGameTime();
            pad.back = pad.start + AWAY;
            pad.sync();
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 2, 0.6f);
            level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 3, 0.5f);
            player.displayClientMessage(Component.translatable("pocketsun.probe.go"), true);
            MarsEvents.award(pilot, "saturn_probe");
            return ItemInteractionResult.SUCCESS;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!(level.getBlockEntity(pos) instanceof Entity pad)) return InteractionResult.PASS;
            if (level.isClientSide) return InteractionResult.SUCCESS;
            pad.settle();
            long left = pad.back - level.getGameTime();
            if (pad.back == 0) player.displayClientMessage(Component.translatable("pocketsun.probe.empty"), true);
            else if (left > 0) player.displayClientMessage(Component.translatable("pocketsun.probe.wait", String.format("%d:%02d", left / 1200, left / 20 % 60)), true);
            else {
                pad.back = pad.start = 0;
                pad.sync();
                ItemStack found = new ItemStack(Mars.SATURN_CRYSTAL.get(), 3 + level.random.nextInt(3));
                player.displayClientMessage(Component.translatable("pocketsun.probe.home", found.getCount()), true);
                for (ItemStack give : new ItemStack[]{found, new ItemStack(Mars.PROBE.get())}) if (!player.getInventory().add(give)) player.drop(give, false);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2, 0.7f);
                if (player instanceof ServerPlayer pilot) MarsEvents.award(pilot, "saturn_crystal");
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
            // пустая площадка теряет зонд, если её сломали, пока он летает; севший выпадает вместе с добычей
            if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Entity pad && pad.back != 0 && !pad.away && level.getGameTime() >= pad.back) {
                popResource(level, pos, new ItemStack(Mars.SATURN_CRYSTAL.get(), 3));
                popResource(level, pos, new ItemStack(Mars.PROBE.get()));
            }
            super.onRemove(state, level, pos, next, moved);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (!(level.getBlockEntity(pos) instanceof Entity pad) || pad.back == 0) return;
            double h = pad.height(0);
            if (h > 0.05 && h < 60) for (int i = 0; i < 6; i++) level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.getX() + 0.5 + random.nextGaussian() * 0.2, pos.getY() + h * random.nextDouble(), pos.getZ() + 0.5 + random.nextGaussian() * 0.2, 0, -0.04, 0);
            else if (h == 0) level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(), pos.getY() + 1 + random.nextDouble(), pos.getZ() + random.nextDouble(), 0, 0.02, 0);
        }
    }

    private static final Rocket.Need FUEL = new Rocket.Need(null, () -> new ItemStack(Mars.PLASMA_ROD.get()), s -> s.is(Mars.PLASMA_ROD.get()), 1);

    public static class Entity extends BlockEntity {
        /** Время старта и возвращения по общим часам мира. Ноль - площадка пуста. */
        public long start, back;
        /** Стартовал «Вояджер»: он не возвращается. */
        public boolean away;

        /** Площадка снова свободна, когда «Вояджер» ушёл. */
        void settle() {
            if (!away || level == null || level.getGameTime() < back) return;
            start = back = 0;
            away = false;
            sync();
        }

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.PROBE_ENTITY.get(), pos, state);
        }

        /** Высота зонда над площадкой или -1, если его не видно. */
        public double height(float partial) {
            if (level == null || back == 0 || away && level.getGameTime() >= start + RISE) return -1;
            double gone = level.getGameTime() - start + partial, left = back - level.getGameTime() - partial;
            if (left <= 0) return away ? -1 : 0;
            if (gone < RISE) return gone < 20 ? 0.001 : 110 * Math.pow((gone - 20) / (RISE - 20), 2.4);
            return left < FALL && !away ? 90 * Math.pow(left / FALL, 2) : -1;
        }

        void sync() {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putLong("start", start);
            tag.putLong("back", back);
            tag.putBoolean("away", away);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            start = tag.getLong("start");
            back = tag.getLong("back");
            away = tag.getBoolean("away");
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            return saveWithoutMetadata(registries);
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }

    private Observatory() {
    }
}
