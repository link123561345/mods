package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.MinecraftServer;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Грузовая ракета: площадки в разных мирах и маленький беспилотник, который возит ящики между ними.
 * Груз помнит экспедиция, а не блок, поэтому ракету можно вызвать и с площадки, рядом с которой никого нет.
 */
@EventBusSubscriber(modid = "pocketsun")
public class Cargo extends BaseEntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);
    /** Ячейки трюма; следом идёт бак. */
    public static final int SLOTS = 27;
    /** Сколько тиков длятся взлёт и посадка. */
    public static final int UP = 120, DOWN = 120;

    public Cargo(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    // ------------------------------------------------------------------ что помнит экспедиция

    /** Площадка. Пока ракета стоит на ней, трюм открыт. */
    public static final class Dock {
        final int id, place;
        final BlockPos pos;
        String name = "";
        boolean ship, shuttle, sky = true;
        /** Куда лететь и где ракету загружают, когда она ходит челноком. */
        int target = -1, home = -1;
        /** 0 - стоит, 1 - взлёт, 2 - посадка. */
        int phase, left, calm;
        /** Расписание: раз в сколько минут рейс (0 - нет), сколько тиков до него и что помешало прошлому. */
        int every, wait;
        String why = "";
        final ItemStackHandler items = new ItemStackHandler(SLOTS + 1) {
            @Override
            protected void onContentsChanged(int slot) {
                calm = 0;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return ship && phase == 0 && (slot < SLOTS || worth(stack) > 0);
            }
        };

        Dock(int id, int place, BlockPos pos) {
            this.id = id;
            this.place = place;
            this.pos = pos;
        }

        int filled() {
            int n = 0;
            for (int i = 0; i < SLOTS; i++) if (!items.getStackInSlot(i).isEmpty()) n++;
            return n;
        }
    }

    /** Ракета между мирами. */
    static final class Trip {
        int from, to, left, total, home, every;
        boolean shuttle;
        final List<ItemStack> items = new ArrayList<>();
    }

    static CompoundTag save(MarsData data, HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag docks = new ListTag(), trips = new ListTag();
        for (Dock dock : data.docks) {
            CompoundTag t = new CompoundTag();
            t.putInt("id", dock.id);
            t.putInt("place", dock.place);
            t.putLong("pos", dock.pos.asLong());
            t.putString("name", dock.name);
            t.putBoolean("ship", dock.ship);
            t.putBoolean("shuttle", dock.shuttle);
            t.putInt("target", dock.target);
            t.putInt("home", dock.home);
            t.putInt("phase", dock.phase);
            t.putInt("left", dock.left);
            t.putInt("every", dock.every);
            t.putInt("wait", dock.wait);
            t.put("items", dock.items.serializeNBT(registries));
            docks.add(t);
        }
        for (Trip trip : data.trips) {
            CompoundTag t = new CompoundTag();
            t.putInt("from", trip.from);
            t.putInt("to", trip.to);
            t.putInt("left", trip.left);
            t.putInt("total", trip.total);
            t.putInt("home", trip.home);
            t.putInt("every", trip.every);
            t.putBoolean("shuttle", trip.shuttle);
            ListTag items = new ListTag();
            for (ItemStack stack : trip.items) items.add(stack.saveOptional(registries));
            t.put("items", items);
            trips.add(t);
        }
        tag.put("docks", docks);
        tag.put("trips", trips);
        return tag;
    }

    static void load(MarsData data, CompoundTag tag, HolderLookup.Provider registries) {
        for (Tag each : tag.getList("docks", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            Dock dock = new Dock(t.getInt("id"), t.getInt("place"), BlockPos.of(t.getLong("pos")));
            dock.name = t.getString("name");
            dock.shuttle = t.getBoolean("shuttle");
            dock.target = t.getInt("target");
            dock.home = t.getInt("home");
            dock.phase = t.getInt("phase");
            dock.left = t.getInt("left");
            dock.every = t.getInt("every");
            dock.wait = t.getInt("wait");
            dock.items.deserializeNBT(registries, t.getCompound("items"));
            dock.ship = t.getBoolean("ship");
            data.docks.add(dock);
        }
        for (Tag each : tag.getList("trips", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) each;
            Trip trip = new Trip();
            trip.from = t.getInt("from");
            trip.to = t.getInt("to");
            trip.left = t.getInt("left");
            trip.total = t.getInt("total");
            trip.home = t.getInt("home");
            trip.every = t.getInt("every");
            trip.shuttle = t.getBoolean("shuttle");
            for (Tag item : t.getList("items", Tag.TAG_COMPOUND)) trip.items.add(ItemStack.parseOptional(registries, (CompoundTag) item));
            data.trips.add(trip);
        }
    }

    private static Dock dock(MarsData data, int id) {
        for (Dock dock : data.docks) if (dock.id == id) return dock;
        return null;
    }

    private static int place(Level level) {
        return Space.PLACES.indexOf(level.dimension());
    }

    /** Площадка в этом блоке; если экспедиция о ней ещё не знает, записывает. */
    static Dock dock(ServerLevel level, BlockPos pos) {
        MarsData data = MarsData.get(level.getServer());
        int place = place(level), id = 0;
        for (Dock dock : data.docks) {
            if (dock.place == place && dock.pos.equals(pos)) return dock;
            id = Math.max(id, dock.id + 1);
        }
        for (Trip trip : data.trips) id = Math.max(id, Math.max(trip.from, trip.to) + 1);
        Dock dock = new Dock(id, place, pos.immutable());
        data.docks.add(dock);
        data.setDirty();
        return dock;
    }

    private static boolean busy(MarsData data, Dock dock) {
        if (dock.ship || dock.phase != 0) return true;
        for (Trip trip : data.trips) if (trip.to == dock.id) return true;
        return false;
    }

    // ------------------------------------------------------------------ полёт

    /** Сколько единиц топлива в одной ячейке. */
    static int worth(ItemStack stack) {
        return stack.is(Mars.METHANE_CELL.get()) || stack.is(Mars.FUEL_CELL.get()) ? 1 : stack.is(Mars.CRYSTAL_ROD.get()) ? 3 : stack.is(Mars.EMBER_ROD.get()) || stack.is(Mars.MAGNESIUM_ROD.get()) ? 6 : 0;
    }

    /** Сколько ячеек уйдёт на рейс и сколько тиков он длится без взлёта и посадки. */
    static int cost(int from, int to) {
        return from >= Flight.VENUS || to >= Flight.VENUS ? from == to ? 1 : 2 : 1;
    }

    static int way(int from, int to) {
        return from == to ? 300 : from >= Flight.VENUS || to >= Flight.VENUS ? 3600 : 1200;
    }

    private static boolean burn(Dock dock, int need, boolean simulate) {
        ItemStack fuel = dock.items.getStackInSlot(SLOTS);
        int worth = worth(fuel), count = worth == 0 ? 0 : (need + worth - 1) / worth;
        if (worth == 0 || fuel.getCount() < count) return false;
        if (!simulate) dock.items.extractItem(SLOTS, count, false);
        return true;
    }

    /** Что мешает этому рейсу, или null. */
    private static String trouble(MarsData data, Dock from, Dock to) {
        if (from == null || !from.ship) return "pocketsun.cargo.no_ship";
        if (from.phase != 0) return "pocketsun.cargo.moving";
        if (to == null || to == from) return "pocketsun.cargo.no_target";
        if (busy(data, to)) return "pocketsun.cargo.busy";
        if (!from.sky || !to.sky) return "pocketsun.cargo.sky";
        return burn(from, cost(from.place, to.place), true) ? null : "pocketsun.cargo.fuel";
    }

    private static String launch(MinecraftServer server, Dock from, Dock to, ServerPlayer by) {
        MarsData data = MarsData.get(server);
        String why = trouble(data, from, to);
        if (why != null) return why;
        burn(from, cost(from.place, to.place), false);
        Trip trip = new Trip();
        trip.from = from.id;
        trip.to = to.id;
        trip.total = trip.left = UP + way(from.place, to.place) + DOWN;
        trip.home = from.home;
        trip.shuttle = from.shuttle;
        trip.every = from.every;
        int boxes = from.filled();
        for (int i = 0; i <= SLOTS; i++) {
            trip.items.add(from.items.getStackInSlot(i));
            from.items.setStackInSlot(i, ItemStack.EMPTY);
        }
        data.trips.add(trip);
        from.ship = from.shuttle = false;
        from.every = 0;
        from.why = "";
        from.phase = 1;
        from.left = UP;
        data.setDirty();
        show(server, from);
        ServerLevel level = Flight.level(server, from.place);
        if (level != null && level.isLoaded(from.pos)) level.playSound(null, from.pos, Venus.sound("cargo_engine"), SoundSource.BLOCKS, 3, 1);
        if (by != null) {
            MarsEvents.award(by, "cargo");
            Journal.count(by, "cargo", boxes);
        }
        return null;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.overworld() == null) return;
        MarsData data = MarsData.get(server);
        if (data.docks.isEmpty() && data.trips.isEmpty()) return;
        long time = server.getTickCount();
        for (Dock dock : List.copyOf(data.docks)) {
            dock.calm++;
            if (dock.phase == 1 && --dock.left <= 0) {
                dock.phase = 0;
                show(server, dock);
            }
            ServerLevel level = Flight.level(server, dock.place);
            if (time % 40 == dock.id % 40 && level != null && level.isLoaded(dock.pos)) {
                dock.sky = level.canSeeSky(dock.pos.above());
                // площадку убрали в обход игры
                if (!(level.getBlockState(dock.pos).getBlock() instanceof Cargo)) {
                    forget(level, dock);
                    continue;
                }
            }
            // рейс по расписанию: не вышло сейчас - следующая попытка через двадцать секунд
            if (dock.ship && dock.every > 0 && dock.phase == 0 && --dock.wait <= 0) {
                String why = launch(server, dock, dock(data, dock.target), null);
                dock.why = why == null ? "" : why;
                dock.wait = 400;
                continue;
            }
            if (dock.ship && dock.shuttle && dock.phase == 0 && time % 20 == 0) {
                int filled = dock.filled();
                // дома ракета ждёт полного трюма, но не дольше минуты; на другом конце - пока её разгрузят
                boolean go = dock.home == dock.id ? filled == SLOTS && dock.calm > 40 || filled > 0 && dock.calm > 1200 : filled == 0 && dock.calm > 100;
                if (go) launch(server, dock, dock(data, dock.target), null);
            }
        }
        for (Trip trip : List.copyOf(data.trips)) {
            Dock to = dock(data, trip.to);
            if (trip.left <= DOWN + 1 && to == null) {
                // площадки больше нет: ищем другую, иначе ракета ждёт на орбите
                to = reroute(data, trip);
                if (to == null) continue;
                trip.to = to.id;
            }
            trip.left--;
            if (trip.left == DOWN && to != null) {
                to.phase = 2;
                to.left = DOWN;
                show(server, to);
                ServerLevel level = Flight.level(server, to.place);
                if (level != null && level.isLoaded(to.pos)) level.playSound(null, to.pos, Venus.sound("cargo_engine"), SoundSource.BLOCKS, 2.4f, 1.15f);
            }
            if (trip.left <= 0 && to != null) {
                data.trips.remove(trip);
                to.phase = 0;
                to.ship = true;
                for (int i = 0; i < trip.items.size() && i <= SLOTS; i++) to.items.setStackInSlot(i, trip.items.get(i));
                to.target = trip.from;
                to.shuttle = trip.shuttle;
                to.every = trip.every;
                to.wait = trip.every * 1200;
                to.why = "";
                Hub.freight(server, data, to.place, to.filled());
                to.home = trip.home;
                to.calm = 0;
                show(server, to);
                ServerLevel level = Flight.level(server, to.place);
                if (level != null) for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable("pocketsun.cargo.arrived", title(data, to)), true);
            }
        }
        data.setDirty();
    }

    /** Промежутки, которые предлагает сеть баз, в минутах. */
    private static final int[] EVERY = {0, 5, 10, 20, 40, 60};

    /** Строка площадки для экрана сети. */
    static CompoundTag row(MarsData data, Dock dock) {
        CompoundTag t = new CompoundTag();
        t.putInt("id", dock.id);
        t.putInt("place", dock.place);
        t.putInt("n", number(data, dock));
        t.putString("name", dock.name);
        t.putBoolean("ship", dock.ship);
        t.putBoolean("shuttle", dock.shuttle);
        t.putInt("filled", dock.filled());
        t.putInt("fuel", worth(dock.items.getStackInSlot(SLOTS)) * dock.items.getStackInSlot(SLOTS).getCount());
        t.putInt("every", dock.every);
        t.putInt("wait", dock.wait / 20);
        Dock to = dock(data, dock.target);
        t.putInt("target", to == null || to == dock ? -1 : to.id);
        String why = dock.ship ? trouble(data, dock, to) : null;
        t.putString("why", why == null ? "" : why);
        Trip trip = null;
        for (Trip each : data.trips) if (each.to == dock.id) trip = each;
        t.putInt("eta", trip == null ? -1 : trip.left / 20);
        return t;
    }

    /** Команды из сети баз: 1 - следующая цель, 2 - следующий промежуток, 3 - отправить сейчас. */
    static void remote(ServerPlayer player, int id, int kind) {
        MarsData data = MarsData.get(player.server);
        Dock dock = dock(data, id);
        if (dock == null) return;
        if (kind == 1) {
            List<Dock> others = data.docks.stream().filter(d -> d != dock).toList();
            if (!others.isEmpty()) dock.target = others.get((others.indexOf(dock(data, dock.target)) + 1) % others.size()).id;
        } else if (kind == 2 && dock.ship) {
            int at = 0;
            for (int i = 0; i < EVERY.length; i++) if (EVERY[i] == dock.every) at = i;
            dock.every = EVERY[(at + 1) % EVERY.length];
            dock.wait = dock.every * 1200;
            if (dock.every > 0) dock.shuttle = false;
            if (dock.every > 0) MarsEvents.award(player, "schedule");
        } else if (kind == 3) {
            String why = launch(player.server, dock, dock(data, dock.target), player);
            if (why != null) player.displayClientMessage(Component.translatable(why), true);
        }
    }

    private static Dock reroute(MarsData data, Trip trip) {
        Dock back = dock(data, trip.from);
        if (back != null && !busy(data, back)) return back;
        for (Dock dock : data.docks) if (!busy(data, dock)) return dock;
        return null;
    }

    /** Передаёт блоку, что рисовать. */
    private static void show(MinecraftServer server, Dock dock) {
        ServerLevel level = Flight.level(server, dock.place);
        if (level != null && level.isLoaded(dock.pos) && level.getBlockEntity(dock.pos) instanceof Entity entity) entity.show(dock);
    }

    /** Имя площадки: своё или мир с номером. */
    static Component title(MarsData data, Dock dock) {
        if (!dock.name.isEmpty()) return Component.literal(dock.name);
        return Component.translatable("pocketsun.body." + Space.NAMES.get(dock.place)).append(" " + number(data, dock));
    }

    private static int number(MarsData data, Dock dock) {
        int n = 1;
        for (Dock other : data.docks) if (other.place == dock.place && other.id < dock.id) n++;
        return n;
    }

    private static void forget(ServerLevel level, Dock dock) {
        MarsData data = MarsData.get(level.getServer());
        data.docks.remove(dock);
        data.setDirty();
        for (int i = 0; i <= SLOTS; i++) Containers.dropItemStack(level, dock.pos.getX(), dock.pos.getY(), dock.pos.getZ(), dock.items.getStackInSlot(i));
        if (dock.ship) Containers.dropItemStack(level, dock.pos.getX(), dock.pos.getY(), dock.pos.getZ(), new ItemStack(Mars.CARGO_ROCKET.get()));
    }

    // ------------------------------------------------------------------ блок

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        if (!(level instanceof ServerLevel server) || place(level) < 0) return;
        Dock dock = dock(server, pos);
        if (stack.has(DataComponents.CUSTOM_NAME)) dock.name = stack.getHoverName().getString(24);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level instanceof ServerLevel server && place(level) >= 0) forget(server, dock(server, pos));
        super.onRemove(state, level, pos, next, moved);
    }

    /** Красный сигнал отправляет ракету на выбранную площадку. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block from, BlockPos at, boolean moved) {
        if (!(level instanceof ServerLevel server) || place(level) < 0) return;
        boolean on = level.hasNeighborSignal(pos);
        if (on == state.getValue(POWERED)) return;
        level.setBlock(pos, state.setValue(POWERED, on), 3);
        if (!on) return;
        Dock dock = dock(server, pos);
        launch(server.getServer(), dock, dock(MarsData.get(server.getServer()), dock.target), null);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Компаратор показывает, насколько полон трюм. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server) || place(level) < 0) return 0;
        Dock dock = dock(server, pos);
        return dock.ship ? 1 + dock.filled() * 14 / SLOTS : 0;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean tag = stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME);
        if (place(level) < 0 || !tag && !stack.is(Mars.CARGO_ROCKET.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) {
            Dock dock = dock(server, pos);
            MarsData data = MarsData.get(server.getServer());
            if (tag) dock.name = stack.getHoverName().getString(24);
            else if (busy(data, dock)) {
                player.displayClientMessage(Component.translatable("pocketsun.cargo.taken"), true);
                return ItemInteractionResult.CONSUME;
            } else {
                dock.ship = true;
                show(server.getServer(), dock);
            }
            stack.consume(1, player);
            data.setDirty();
            level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1, tag ? 1.6f : 0.8f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            if (place(level) < 0) server.displayClientMessage(Component.translatable("pocketsun.cargo.earth"), true);
            else if (level.getBlockEntity(pos) instanceof Entity entity) server.openMenu(entity, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Mars.CARGO_ENTITY.get(), level.isClientSide ? Entity::smoke : Entity::watch);
    }

    // ------------------------------------------------------------------ то, что видно

    /** Высота ракеты над площадкой через t тиков после зажигания. */
    public static double lift(float t) {
        return t < 26 ? 0 : 0.0032 * Math.pow(t - 26, 2.15);
    }

    public static class Entity extends BlockEntity implements MenuProvider {
        public boolean ship;
        public int phase;
        public long start;

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.CARGO_ENTITY.get(), pos, state);
        }

        /** Насколько ракета поднялась; меньше нуля - её здесь нет. */
        public double height(float partial) {
            if (ship) return 0;
            if (phase == 0 || level == null) return -1;
            float t = level.getGameTime() - start + partial;
            return phase == 1 ? t > UP ? -1 : lift(t) : lift(Math.max(0, DOWN - t));
        }

        void show(Dock dock) {
            ship = dock.ship;
            phase = dock.phase;
            start = level.getGameTime() - (phase == 0 ? 0 : (phase == 1 ? UP : DOWN) - dock.left);
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        private static void watch(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level.getGameTime() % 20 != 0 || place(level) < 0) return;
            Dock dock = dock((ServerLevel) level, pos);
            if (dock.ship != entity.ship || dock.phase != entity.phase) entity.show(dock);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }

        /** Огонь и пар под ракетой. */
        private static void smoke(Level level, BlockPos pos, BlockState state, Entity entity) {
            double h = entity.height(0);
            if (entity.phase == 0 || h < 0) return;
            RandomSource random = level.random;
            float t = level.getGameTime() - entity.start;
            if (entity.phase == 1 && t < 12) {
                if (random.nextInt(2) == 0) level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, random.nextGaussian() * 0.1, 0.01, random.nextGaussian() * 0.1);
                return;
            }
            double x = pos.getX() + 0.5, y = pos.getY() + 0.32 + h, z = pos.getZ() + 0.5;
            for (int i = 0; i < 5; i++) level.addParticle(ParticleTypes.FLAME, true, x + random.nextGaussian() * 0.06, y, z + random.nextGaussian() * 0.06, random.nextGaussian() * 0.012, -0.22 - random.nextDouble() * 0.12, random.nextGaussian() * 0.012);
            for (int i = 0; i < 2; i++) level.addParticle(ParticleTypes.LARGE_SMOKE, true, x + random.nextGaussian() * 0.1, y - 0.6, z + random.nextGaussian() * 0.1, random.nextGaussian() * 0.02, -0.06, random.nextGaussian() * 0.02);
            if (h < 9) for (int i = 0; i < 4; i++) {
                double a = random.nextDouble() * Math.PI * 2, v = 0.10 + 0.14 * random.nextDouble();
                level.addParticle(ParticleTypes.CLOUD, x + Math.cos(a) * 0.5, pos.getY() + 0.2, z + Math.sin(a) * 0.5, Math.cos(a) * v, 0.015, Math.sin(a) * v);
            }
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            CompoundTag tag = super.getUpdateTag(registries);
            saveAdditional(tag, registries);
            return tag;
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putBoolean("ship", ship);
            tag.putInt("phase", phase);
            tag.putLong("start", start);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            ship = tag.getBoolean("ship");
            phase = tag.getInt("phase");
            start = tag.getLong("start");
        }

        /** Для воронок. Челнок дома только загружают, на другом конце только разгружают. */
        IItemHandler outside() {
            if (!(level instanceof ServerLevel server) || place(level) < 0) return null;
            BlockPos at = worldPosition;
            return new IItemHandler() {
                private Dock dock() {
                    return Cargo.dock(server, at);
                }

                @Override
                public int getSlots() {
                    return SLOTS + 1;
                }

                @Override
                public ItemStack getStackInSlot(int slot) {
                    return dock().items.getStackInSlot(slot);
                }

                @Override
                public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                    Dock dock = dock();
                    // топливо сначала идёт в бак
                    if (slot < SLOTS && dock.shuttle && dock.home != dock.id || slot < SLOTS && worth(stack) > 0 && dock.items.getStackInSlot(SLOTS).getCount() < 16) return stack;
                    return dock.items.insertItem(slot, stack, simulate);
                }

                @Override
                public ItemStack extractItem(int slot, int amount, boolean simulate) {
                    Dock dock = dock();
                    return slot >= SLOTS || !dock.ship || dock.phase != 0 || dock.shuttle && dock.home == dock.id ? ItemStack.EMPTY : dock.items.extractItem(slot, amount, simulate);
                }

                @Override
                public int getSlotLimit(int slot) {
                    return 64;
                }

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return dock().items.isItemValid(slot, stack);
                }
            };
        }

        @Override
        public Component getDisplayName() {
            return getBlockState().getBlock().getName();
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new Menu(id, inventory, worldPosition, dock((ServerLevel) level, worldPosition).items);
        }
    }

    // ------------------------------------------------------------------ окно

    public static class Menu extends AbstractContainerMenu {
        public final BlockPos pos;
        /** Стоит ли ракета: без неё трюма нет. На клиенте приходит с сервера. */
        public boolean open = true;
        private final Player owner;
        private int age;

        public Menu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
            this(id, inventory, buf.readBlockPos(), new ItemStackHandler(SLOTS + 1));
        }

        Menu(int id, Inventory inventory, BlockPos pos, ItemStackHandler items) {
            super(Mars.CARGO_MENU.get(), id);
            this.pos = pos;
            owner = inventory.player;
            for (int i = 0; i <= SLOTS; i++) {
                int slot = i;
                addSlot(new SlotItemHandler(items, i, i == SLOTS ? 10 : 10 + i % 9 * 18, i == SLOTS ? 88 : 26 + i / 9 * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return ready() && (slot < SLOTS || worth(stack) > 0);
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return ready();
                    }
                });
            }
            for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, 10 + col * 18, 124 + row * 18));
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 10 + col * 18, 182));
        }

        private boolean ready() {
            if (!(owner.level() instanceof ServerLevel level)) return open;
            Dock dock = dock(level, pos);
            return dock.ship && dock.phase == 0;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Slot slot = slots.get(index);
            if (!slot.hasItem() || !ready()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem(), before = stack.copy();
            boolean moved = index <= SLOTS ? moveItemStackTo(stack, SLOTS + 1, slots.size(), true)
                    : worth(stack) > 0 && moveItemStackTo(stack, SLOTS, SLOTS + 1, false) || moveItemStackTo(stack, 0, SLOTS, false);
            if (!moved) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            return before;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.level().getBlockState(pos).getBlock() instanceof Cargo && player.canInteractWithBlock(pos, 4);
        }

        @Override
        public void broadcastChanges() {
            super.broadcastChanges();
            if (age++ % 10 == 0 && owner instanceof ServerPlayer player) send(player);
        }

        private void send(ServerPlayer player) {
            MarsData data = MarsData.get(player.server);
            Dock own = dock(player.serverLevel(), pos);
            // пока путь не выбран, предлагаем первую же площадку
            if (dock(data, own.target) == null) for (Dock dock : data.docks) if (dock != own) {
                own.target = dock.id;
                break;
            }
            ListTag list = new ListTag();
            for (Dock dock : data.docks) {
                if (dock == own) continue;
                CompoundTag t = new CompoundTag();
                t.putInt("id", dock.id);
                t.putInt("place", dock.place);
                t.putInt("n", number(data, dock));
                t.putString("name", dock.name);
                t.putBoolean("ship", dock.ship);
                t.putInt("far", dock.place == own.place ? (int) Math.sqrt(dock.pos.distSqr(own.pos)) : -1);
                Trip trip = null;
                for (Trip each : data.trips) if (each.to == dock.id) trip = each;
                t.putInt("eta", trip == null ? -1 : trip.left / 20);
                String why = own.ship ? trouble(data, own, dock) : trouble(data, dock, own);
                t.putString("why", why == null ? "" : why);
                t.putInt("cost", cost(own.place, dock.place));
                t.putInt("time", (way(own.place, dock.place) + UP + DOWN) / 20);
                list.add(t);
            }
            CompoundTag tag = new CompoundTag();
            tag.put("docks", list);
            tag.putInt("place", own.place);
            tag.putInt("n", number(data, own));
            tag.putString("name", own.name);
            tag.putBoolean("ship", own.ship);
            tag.putInt("phase", own.phase);
            tag.putBoolean("shuttle", own.shuttle);
            tag.putBoolean("home", own.home == own.id);
            tag.putInt("target", own.target);
            // ракета, которая летит сюда, или та, что отсюда ушла
            for (Trip trip : data.trips) if (trip.to == own.id || trip.from == own.id && !tag.contains("left")) {
                tag.putInt("left", trip.left / 20);
                tag.putInt("total", trip.total / 20);
                tag.putBoolean("here", trip.to == own.id);
            }
            PacketDistributor.sendToPlayer(player, new MarsNetwork.CargoState(tag));
        }

        /** Кнопки: 0 - выбрать площадку, 1 - отправить или вызвать, 2 - челнок. */
        void act(ServerPlayer player, int kind, int value) {
            if (!stillValid(player)) return;
            MarsData data = MarsData.get(player.server);
            Dock own = dock(player.serverLevel(), pos);
            if (kind == 0 && dock(data, value) != null && value != own.id) own.target = value;
            else if (kind == 1) {
                Dock other = dock(data, own.target);
                String why = own.ship ? launch(player.server, own, other, player) : launch(player.server, other, own, player);
                if (why != null) player.displayClientMessage(Component.translatable(why), true);
            } else if (kind == 2 && own.ship) {
                own.shuttle = !own.shuttle;
                own.every = 0;
                own.home = own.id;
                own.calm = 0;
            }
            data.setDirty();
            send(player);
        }
    }
}
