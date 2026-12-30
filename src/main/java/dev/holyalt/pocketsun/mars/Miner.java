package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Причал добытчика: летательный аппарат сам уходит на Марс, Венеру или Меркурий и привозит то, что попросили. */
public class Miner extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    /** Что и сколько аппарат берёт за рейс. */
    public record Ore(Supplier<? extends ItemLike> item, int count) {
    }

    /** Куда летает: номера мест. */
    public static final int[] PLANETS = {0, Flight.VENUS, Flight.MERCURY};
    public static final List<List<Ore>> ORES = List.of(
            List.of(new Ore(() -> Items.RAW_IRON, 64), new Ore(() -> Items.RAW_COPPER, 96), new Ore(Mars.RAW_TITANIUM, 48), new Ore(Mars.RAW_NICKEL, 40), new Ore(Mars.SILICON, 48), new Ore(Mars.SULFUR_DUST, 48), new Ore(() -> Items.REDSTONE, 64), new Ore(Mars.HELIUM_CRYSTAL, 16), new Ore(Mars.RAW_IRIDIUM, 16), new Ore(() -> Items.DIAMOND, 6)),
            List.of(new Ore(Mars.RAW_TUNGSTEN, 40), new Ore(Mars.RAW_BISMUTH, 40), new Ore(Mars.RAW_RHENIUM, 20), new Ore(Mars.VENUS_CRYSTAL, 12), new Ore(Mars.SULFUR_DUST, 64)),
            List.of(new Ore(Mars.RAW_CHROMIUM, 40), new Ore(Mars.RAW_MAGNESIUM, 48), new Ore(Mars.GRAPHITE, 40), new Ore(Mars.RAW_CORE, 10)));

    public static final int COST = 60000, CAPACITY = 240000, OUT = 9, FUEL = 0, ANIM = 90;

    /** Сколько тиков займёт рейс отсюда: база плюс дорога от своей системы. Со станции вдвое быстрее. */
    public static int way(int place, int planet) {
        int far = Math.max(0, Flight.system(place));
        int ticks = 3000 + planet * 600 + far * 1000;
        return place == Flight.STATION ? ticks / 2 : ticks;
    }

    public Miner(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Mars.MINER_ENTITY.get(), level.isClientSide ? Entity::smoke : Entity::tick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Mars.MINER_CRAFT.get()) || !(level.getBlockEntity(pos) instanceof Entity entity)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (entity.craft) {
            player.displayClientMessage(Component.translatable("pocketsun.miner.taken"), true);
            return ItemInteractionResult.CONSUME;
        }
        entity.craft = true;
        entity.show();
        stack.consume(1, player);
        level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1, 0.8f);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof Entity entity) {
            // крадучись и с пустой рукой аппарат снимают с причала
            if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty() && entity.craft && entity.back == 0) {
                entity.craft = false;
                entity.show();
                player.getInventory().placeItemBackInInventory(new ItemStack(Mars.MINER_CRAFT.get()));
            } else server.openMenu(entity, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Entity entity) {
            for (int i = 0; i < entity.items.getSlots(); i++) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), entity.items.getStackInSlot(i));
            if (entity.craft) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(Mars.MINER_CRAFT.get()));
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Компаратор: аппарат дома и сколько привезённого лежит. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Entity entity)) return 0;
        int full = 0;
        for (int i = 1; i <= OUT; i++) if (!entity.items.getStackInSlot(i).isEmpty()) full++;
        return entity.craft && entity.back == 0 ? 1 + full * 14 / OUT : 0;
    }

    public static class Entity extends BlockEntity implements MenuProvider {
        public boolean craft, repeat;
        public int planet, ore, total, why;
        /** Время мира, когда аппарат вернётся; ноль - он на причале. left - когда он вылетел. */
        public long back, left;

        public final EnergyStorage energy = new EnergyStorage(CAPACITY, 8000, 0) {
            @Override
            public int receiveEnergy(int amount, boolean simulate) {
                if (!simulate) setChanged();
                return super.receiveEnergy(amount, simulate);
            }
        };
        public final ItemStackHandler items = new ItemStackHandler(1 + OUT) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == FUEL && stack.is(Mars.HYDROGEN.get());
            }
        };
        /** Снаружи кладут водород и забирают добычу. */
        final IItemHandler outside = new IItemHandler() {
            @Override
            public int getSlots() {
                return items.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return items.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return slot == FUEL ? items.insertItem(slot, stack, simulate) : stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot == FUEL ? ItemStack.EMPTY : items.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return items.isItemValid(slot, stack);
            }
        };

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.MINER_ENTITY.get(), pos, state);
        }

        private int place() {
            return Space.PLACES.indexOf(level.dimension());
        }

        /** Был ли экипаж на этой планете: вслепую аппарат не летает. */
        private static boolean known(MarsData data, int planet) {
            return PLANETS[planet] == 0 || data.pads[PLANETS[planet]] != null;
        }

        private boolean room(ItemStack load) {
            int left = load.getCount();
            for (int i = 1; i <= OUT; i++) {
                ItemStack there = items.getStackInSlot(i);
                if (there.isEmpty()) left -= load.getMaxStackSize();
                else if (ItemStack.isSameItemSameComponents(there, load)) left -= there.getMaxStackSize() - there.getCount();
            }
            return left <= 0;
        }

        private ItemStack load() {
            Ore wanted = ORES.get(planet).get(Math.min(ore, ORES.get(planet).size() - 1));
            int count = wanted.count;
            // палуба добытчиков на станции грузит в полтора раза больше
            if (level instanceof ServerLevel server && place() == Flight.STATION && Outpost.has(MarsData.get(server.getServer()), Outpost.HANGAR)) count = count * 3 / 2;
            return new ItemStack(wanted.item.get(), count);
        }

        /** Почему рейса не будет: 0 - всё готово, 1 - нет аппарата, 2 - планета не разведана, 3 - закрыто небо, 4 - нет водорода, 5 - мало тока, 6 - некуда грузить, 7 - в полёте, 8 - не то место. */
        private int trouble(ServerLevel level) {
            return !craft ? 1 : back > 0 ? 7 : place() < 0 ? 8 : !known(MarsData.get(level.getServer()), planet) ? 2 : !level.canSeeSky(worldPosition.above()) ? 3 : items.getStackInSlot(FUEL).isEmpty() ? 4 : energy.getEnergyStored() < COST ? 5 : !room(load()) ? 6 : 0;
        }

        boolean launch(ServerPlayer by) {
            ServerLevel server = (ServerLevel) level;
            why = trouble(server);
            if (why != 0) return false;
            items.extractItem(FUEL, 1, false);
            energy.deserializeNBT(server.registryAccess(), net.minecraft.nbt.IntTag.valueOf(energy.getEnergyStored() - COST));
            total = way(place(), planet);
            left = level.getGameTime();
            back = left + total;
            show();
            level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 2, 0.6f);
            if (by != null) MarsEvents.award(by, "miner");
            return true;
        }

        private static void tick(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (entity.back > 0 && level.getGameTime() >= entity.back) {
                ItemStack load = entity.load();
                while (!load.isEmpty()) {
                    ItemStack part = load.split(load.getMaxStackSize());
                    for (int i = 1; i <= OUT && !part.isEmpty(); i++) {
                        ItemStack there = entity.items.getStackInSlot(i);
                        if (there.isEmpty()) {
                            entity.items.setStackInSlot(i, part);
                            part = ItemStack.EMPTY;
                        } else if (ItemStack.isSameItemSameComponents(there, part)) {
                            int move = Math.min(part.getCount(), there.getMaxStackSize() - there.getCount());
                            entity.items.setStackInSlot(i, there.copyWithCount(there.getCount() + move));
                            part.shrink(move);
                        }
                    }
                    if (!part.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY() + 1, pos.getZ(), part);
                }
                entity.back = 0;
                entity.show();
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4f, 0.8f);
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
            }
            if (Math.floorMod(level.getGameTime() + pos.asLong(), 40) != 0) return;
            if (entity.repeat && entity.back == 0) entity.launch(null);
            else if (entity.back == 0) entity.why = entity.trouble((ServerLevel) level);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }

        void show() {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        /** Где аппарат относительно причала; null - его не видно. Сначала вверх, потом с разгоном вдаль. */
        public Vec3 at(float partial) {
            if (!craft || level == null) return null;
            if (back == 0) return Vec3.ZERO;
            float now = level.getGameTime() + partial, out = now - left, in = back - now, t = Math.min(out, in);
            if (t > ANIM || t < 0) return t < 0 ? Vec3.ZERO : null;
            double up = 7 * smooth(t / 40), away = Math.pow(Math.max(0, t - 34) / 14.0, 3) * 0.55;
            double side = out < in ? 1 : -1;
            return new Vec3(0, up + away * 0.35, away * side);
        }

        private static double smooth(double k) {
            k = Mth.clamp(k, 0, 1);
            return k * k * (3 - 2 * k);
        }

        private static void smoke(Level level, BlockPos pos, BlockState state, Entity entity) {
            Vec3 at = entity.at(0);
            if (at == null || entity.back == 0) return;
            RandomSource random = level.random;
            for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 2; i++)
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, true, pos.getX() + 0.5 + side * 0.9 + at.x, pos.getY() + 0.45 + at.y, pos.getZ() + 0.5 + at.z, random.nextGaussian() * 0.02, -0.12, random.nextGaussian() * 0.02);
            if (at.y < 4) for (int i = 0; i < 4; i++) {
                double a = random.nextDouble() * Math.PI * 2, v = 0.08 + 0.12 * random.nextDouble();
                level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + Math.cos(a) * 0.7, pos.getY() + 0.3, pos.getZ() + 0.5 + Math.sin(a) * 0.7, Math.cos(a) * v, 0.01, Math.sin(a) * v);
            }
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            write(tag);
            return tag;
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }

        private void write(CompoundTag tag) {
            tag.putBoolean("craft", craft);
            tag.putBoolean("repeat", repeat);
            tag.putInt("planet", planet);
            tag.putInt("ore", ore);
            tag.putInt("total", total);
            tag.putLong("back", back);
            tag.putLong("left", left);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            write(tag);
            tag.put("items", items.serializeNBT(registries));
            tag.putInt("energy", energy.getEnergyStored());
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            craft = tag.getBoolean("craft");
            repeat = tag.getBoolean("repeat");
            planet = Mth.clamp(tag.getInt("planet"), 0, PLANETS.length - 1);
            ore = Math.max(0, tag.getInt("ore"));
            total = tag.getInt("total");
            back = tag.getLong("back");
            left = tag.getLong("left");
            if (tag.contains("items")) items.deserializeNBT(registries, tag.getCompound("items"));
            if (tag.contains("energy")) energy.deserializeNBT(registries, net.minecraft.nbt.IntTag.valueOf(tag.getInt("energy")));
        }

        @Override
        public Component getDisplayName() {
            return getBlockState().getBlock().getName();
        }

        /** 0 - аппарат есть, 1 - планета, 2 - руда, 3 - повтор, 4 - осталось секунд, 5 - весь рейс в секундах, 6 - заряд в сотнях, 7 - что мешает, 8 - какие планеты разведаны, 9 - сколько привезёт. */
        private final ContainerData data = new ContainerData() {
            @Override
            public int get(int i) {
                return switch (i) {
                    case 0 -> craft ? 1 : 0;
                    case 1 -> planet;
                    case 2 -> ore;
                    case 3 -> repeat ? 1 : 0;
                    case 4 -> back == 0 ? 0 : (int) Math.max(0, back - level.getGameTime()) / 20;
                    case 5 -> (back == 0 ? way(Math.max(0, place()), planet) : total) / 20;
                    case 6 -> energy.getEnergyStored() / 100;
                    case 7 -> why;
                    case 8 -> {
                        int mask = 0;
                        for (int k = 0; k < PLANETS.length; k++) if (known(MarsData.get(level.getServer()), k)) mask |= 1 << k;
                        yield mask;
                    }
                    default -> load().getCount();
                };
            }

            @Override
            public void set(int i, int value) {
            }

            @Override
            public int getCount() {
                return 10;
            }
        };

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            why = trouble((ServerLevel) level);
            return new Menu(id, inventory, this, data);
        }
    }

    public static class Menu extends AbstractContainerMenu {
        public static final int LAUNCH = 40, REPEAT = 41;
        public final Entity entity;
        public final ContainerData data;

        public Menu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
            this(id, inventory, find(inventory.player, buf.readBlockPos()), new SimpleContainerData(10));
        }

        private static Entity find(Player player, BlockPos pos) {
            return player.level().getBlockEntity(pos) instanceof Entity entity ? entity : new Entity(pos, Mars.MINER_DOCK.get().defaultBlockState());
        }

        Menu(int id, Inventory inventory, Entity entity, ContainerData data) {
            super(Mars.MINER_MENU.get(), id);
            this.entity = entity;
            this.data = data;
            addSlot(new SlotItemHandler(entity.items, FUEL, 14, 92));
            for (int i = 0; i < OUT; i++) addSlot(new SlotItemHandler(entity.items, 1 + i, 158 + i % 3 * 18, 56 + i / 3 * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, 30 + col * 18, 128 + row * 18));
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 30 + col * 18, 186));
            addDataSlots(data);
        }

        /** 0-2 - планета, 10 и дальше - ресурс, потом запуск и повтор. */
        @Override
        public boolean clickMenuButton(Player player, int id) {
            if (player.level().isClientSide) return true;
            if (id == REPEAT) entity.repeat = !entity.repeat;
            else if (id == LAUNCH) entity.launch((ServerPlayer) player);
            else if (entity.back > 0) return false;
            else if (id >= 0 && id < PLANETS.length) {
                entity.planet = id;
                entity.ore = 0;
            } else if (id >= 10 && id - 10 < ORES.get(entity.planet).size()) entity.ore = id - 10;
            if (id != LAUNCH) entity.why = entity.trouble((ServerLevel) entity.getLevel());
            entity.show();
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Slot slot = slots.get(index);
            if (!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem(), before = stack.copy();
            boolean moved = index <= OUT ? moveItemStackTo(stack, OUT + 1, slots.size(), true) : moveItemStackTo(stack, 0, 1, false);
            if (!moved) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            return before;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.level().getBlockState(entity.getBlockPos()).getBlock() instanceof Miner && player.canInteractWithBlock(entity.getBlockPos(), 4);
        }
    }
}
