package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;

/** Огромные машины терраформирования: парниковый генератор и станция орбитальных зеркал. Собираются из блоков вокруг пульта. */
public class Titan extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Газ: ходит на метане. Зеркало: запускает зеркала и держит их наведёнными. */
    public final boolean mirror;

    public Titan(boolean mirror, Properties properties) {
        super(properties);
        this.mirror = mirror;
        registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(LIT, false));
    }

    // ------------------------------------------------------------------ чертёж: a - вглубь от пульта, b - вбок

    private static final Map<Boolean, Map<BlockPos, Block>> PLANS = new java.util.HashMap<>();

    /** Смещения для пульта, который смотрит на север: вглубь - это юг. */
    public static Map<BlockPos, Block> plan(boolean mirror) {
        return PLANS.computeIfAbsent(mirror, Titan::draw);
    }

    private static Map<BlockPos, Block> draw(boolean mirror) {
        Map<BlockPos, Block> p = new LinkedHashMap<>();
        for (int a = 0; a <= 6; a++) for (int b = -3; b <= 3; b++) {
            boolean edge = a == 0 || a == 6 || Math.abs(b) == 3;
            if (a == 0 && b == 0) continue;
            p.put(new BlockPos(b, 0, a), edge ? Mars.HULL_TILES.get() : mirror ? Mars.HULL.get() : Mars.FACTORY.get());
        }
        for (int y = 1; y <= 12; y++) for (int a = 0; a <= 6; a++) for (int b = -3; b <= 3; b++) {
            double d = Math.hypot(a - 3, b);
            boolean corner = Math.abs(a - 3) == 3 && Math.abs(b) == 3, ring = d > 1.6 && d < 2.5, wide = d > 2.5 && d < 3.3;
            Block block = null;
            if (mirror) {
                // пусковой стол, четыре мачты и кольцо антенны
                if (y == 1 && d < 1.5) block = Mars.LAUNCH_PAD.get();
                else if (corner && y <= 8) block = y == 8 ? Mars.HULL_LIGHT.get() : Mars.PILLAR.get();
                else if (y == 6 && (Math.abs(a - 3) == 3 || Math.abs(b) == 3)) block = Mars.HULL.get();
                else if (y == 7 && wide) block = Mars.HULL_GLASS.get();
            } else {
                // башня с поясами, расширенный верх и угловые колонны
                if (ring && y <= 10) block = y % 4 == 0 ? Mars.HAZARD.get() : y % 4 == 2 ? Mars.PANEL.get() : Mars.HULL.get();
                else if (y >= 11 && wide) block = y == 12 ? Mars.HAZARD.get() : Mars.PANEL.get();
                else if (corner && y <= 4) block = y == 4 ? Mars.HULL_LIGHT.get() : Mars.GLOW_PILLAR.get();
            }
            if (block != null) p.put(new BlockPos(b, y, a), block);
        }
        return p;
    }

    /** Место блока чертежа в мире. */
    public static BlockPos at(BlockPos core, Direction facing, BlockPos offset) {
        Direction deep = facing.getOpposite();
        return core.relative(deep, offset.getZ()).relative(deep.getClockWise(), -offset.getX()).above(offset.getY());
    }

    // ------------------------------------------------------------------ блок

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, LIT);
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Mars.TITAN_ENTITY.get(), (l, pos, s, entity) -> entity.tick((ServerLevel) l, pos, s));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof Entity entity) || !stack.is((mirror ? Mars.ORBITAL_MIRROR : Mars.METHANE_CELL).get())) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide) {
            ItemStack rest = entity.items.insertItem(0, stack.copy(), false);
            int put = stack.getCount() - rest.getCount();
            if (put > 0) {
                stack.consume(put, player);
                level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.8f, 1.3f);
            }
            player.displayClientMessage(Component.translatable("pocketsun.titan.loaded", entity.items.getStackInSlot(0).getCount()), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof Entity entity) {
            if (player.isSecondaryUseActive() && !entity.formed) entity.build(server, state);
            else {
                WATCHING.put(server.getUUID(), pos.immutable());
                entity.report(server, true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Entity entity) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), entity.items.getStackInSlot(0));
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        BlockPos mid = at(pos, state.getValue(HorizontalDirectionalBlock.FACING), new BlockPos(0, 0, 3));
        double x = mid.getX() + 0.5, z = mid.getZ() + 0.5;
        if (mirror) for (int i = 0; i < 5; i++) level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x + random.nextGaussian() * 0.25, mid.getY() + 2 + random.nextDouble() * 12, z + random.nextGaussian() * 0.25, 0, 0.25, 0);
        else {
            // столб газа виден издалека
            for (int i = 0; i < 7; i++) level.addAlwaysVisibleParticle(i < 5 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CLOUD, true, x + random.nextGaussian() * 0.9, mid.getY() + 13 + random.nextDouble(), z + random.nextGaussian() * 0.9, random.nextGaussian() * 0.01, 0.14 + random.nextDouble() * 0.06, random.nextGaussian() * 0.01);
            if (random.nextInt(3) == 0) level.playLocalSound(mid.above(6), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.6f, 0.4f, false);
        }
    }

    private static final Map<UUID, BlockPos> WATCHING = new java.util.HashMap<>();

    static void refresh(ServerPlayer player) {
        BlockPos pos = WATCHING.get(player.getUUID());
        if (pos != null && pos.closerThan(player.blockPosition(), 12) && player.level().getBlockEntity(pos) instanceof Entity entity) entity.report(player, false);
    }

    // ------------------------------------------------------------------ работа

    public static class Entity extends BlockEntity {
        public static final int POWER = 300, CELL = 3000;
        public final boolean mirror;
        public final Machine.Cell energy = new Machine.Cell(400000, 4000, 0);
        public final ItemStackHandler items = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is((mirror ? Mars.ORBITAL_MIRROR : Mars.METHANE_CELL).get());
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        public boolean formed;
        private int burn, launch;

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.TITAN_ENTITY.get(), pos, state);
            mirror = state.getBlock() instanceof Titan titan && titan.mirror;
        }

        /** Сколько блоков чертежа ещё не стоит. */
        public Map<Block, Integer> missing(Level level, BlockState state) {
            Map<Block, Integer> left = new LinkedHashMap<>();
            plan(mirror).forEach((offset, block) -> {
                if (!level.getBlockState(at(worldPosition, state.getValue(HorizontalDirectionalBlock.FACING), offset)).is(block)) left.merge(block, 1, Integer::sum);
            });
            return left;
        }

        /** Достраивает всё, на что хватает блоков в инвентаре. */
        void build(ServerPlayer player, BlockState state) {
            int placed = 0;
            Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
            for (var entry : plan(mirror).entrySet()) {
                BlockPos pos = at(worldPosition, facing, entry.getKey());
                BlockState old = level.getBlockState(pos);
                if (old.is(entry.getValue()) || !old.isAir() && !old.canBeReplaced() && !MarsFeatures.ground(old)) continue;
                if (!player.isCreative()) {
                    int slot = player.getInventory().findSlotMatchingItem(new ItemStack(entry.getValue()));
                    if (slot < 0) continue;
                    player.getInventory().getItem(slot).shrink(1);
                }
                level.setBlock(pos, entry.getValue().defaultBlockState(), 3);
                ((ServerLevel) level).sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2, 0.4, 0.4, 0.4, 0.05);
                placed++;
            }
            if (placed > 0) level.playSound(null, worldPosition, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1.5f, 0.7f);
            check(state);
            Map<Block, Integer> left = missing(level, state);
            if (left.isEmpty()) return;
            MutableComponent text = Component.translatable("pocketsun.titan.missing");
            int shown = 0;
            for (var need : left.entrySet()) if (shown++ < 6) text.append(shown > 1 ? ", " : " ").append(need.getKey().getName()).append(" ×" + need.getValue());
            player.sendSystemMessage(text);
        }

        private void check(BlockState state) {
            boolean now = missing(level, state).isEmpty();
            if (now && !formed) {
                level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3, 0.6f);
                for (Player player : level.players()) if (player instanceof ServerPlayer server && server.blockPosition().closerThan(worldPosition, 40)) MarsEvents.award(server, "titan");
            }
            if (now != formed) {
                formed = now;
                setChanged();
                level.sendBlockUpdated(worldPosition, state, state, 2);
            }
        }

        void tick(ServerLevel level, BlockPos pos, BlockState state) {
            if ((level.getGameTime() + pos.asLong()) % 40 == 0) check(state);
            boolean on = formed && level.dimension() == Mars.LEVEL && energy.getEnergyStored() >= POWER;
            if (on && mirror) on = orbit(level, pos, state);
            else if (on) {
                if (burn <= 0 && !items.getStackInSlot(0).isEmpty()) {
                    items.extractItem(0, 1, false);
                    burn = CELL;
                }
                on = burn > 0;
                if (on) {
                    burn--;
                    // баллон метана - один процент атмосферы
                    Terra.add(level, 1f / CELL);
                }
            }
            if (on) energy.set(energy.getEnergyStored() - POWER);
            if (level.getGameTime() % 40 == 0) setChanged();
            if (state.getValue(LIT) != on) level.setBlock(pos, state.setValue(LIT, on), 3);
        }

        /** Запуск зеркал и наведение: без тока зеркала на орбите отворачиваются и не греют. */
        private boolean orbit(ServerLevel level, BlockPos pos, BlockState state) {
            MarsData data = MarsData.get(level.getServer());
            BlockPos mid = at(pos, state.getValue(HorizontalDirectionalBlock.FACING), new BlockPos(0, 2, 3));
            if (launch > 0) {
                launch--;
                int t = 100 - launch;
                double y = mid.getY() + Math.pow(t / 100.0, 2.4) * 210;
                level.sendParticles(ParticleTypes.FLAME, mid.getX() + 0.5, y, mid.getZ() + 0.5, 12, 0.2, 0.6, 0.2, 0.03);
                level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, mid.getX() + 0.5, y - 1, mid.getZ() + 0.5, 4, 0.3, 0.6, 0.3, 0.01);
                level.sendParticles(ParticleTypes.END_ROD, mid.getX() + 0.5, y + 1.5, mid.getZ() + 0.5, 6, 0.4, 0.2, 0.4, 0.02);
                if (t < 40) level.sendParticles(Mars.DUST.get(), mid.getX() + 0.5, mid.getY(), mid.getZ() + 0.5, 8, 1.6, 0.2, 1.6, 0.12);
                if (t == 1) level.playSound(null, mid, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 6, 0.4f);
                if (launch == 0) {
                    data.mirrors = Math.min(Terra.MIRRORS, data.mirrors + 1);
                    for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable("pocketsun.titan.orbit", data.mirrors, Terra.MIRRORS), true);
                }
            } else if (data.mirrors < Terra.MIRRORS && !items.getStackInSlot(0).isEmpty() && level.canSeeSky(mid)) {
                items.extractItem(0, 1, false);
                launch = 100;
            }
            if (data.mirrors == 0) return launch > 0;
            data.aim = 40;
            return true;
        }

        void report(ServerPlayer player, boolean open) {
            MarsData data = MarsData.get(player.server);
            int left = missing(level, getBlockState()).values().stream().mapToInt(Integer::intValue).sum();
            PacketDistributor.sendToPlayer(player, new MarsNetwork.TerraState(open, mirror, formed, new int[]{left, plan(mirror).size(), energy.getEnergyStored() / 100, items.getStackInSlot(0).getCount(), burn, data.mirrors, Math.round(data.warmth * 10), Math.round(data.gas * 10), Math.round(data.terra * 10), getBlockState().getValue(LIT) ? 1 : 0, data.aim > 0 ? 1 : 0}));
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            energy.set(tag.getInt("energy"));
            burn = tag.getInt("burn");
            launch = tag.getInt("launch");
            formed = tag.getBoolean("formed");
            if (tag.contains("items")) items.deserializeNBT(registries, tag.getCompound("items"));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("energy", energy.getEnergyStored());
            tag.putInt("burn", burn);
            tag.putInt("launch", launch);
            tag.putBoolean("formed", formed);
            tag.put("items", items.serializeNBT(registries));
        }

        /** Клиенту нужно только знать, собрана ли машина: по этому рисуется голограмма. */
        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("formed", formed);
            return tag;
        }

        @Override
        public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
            return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
