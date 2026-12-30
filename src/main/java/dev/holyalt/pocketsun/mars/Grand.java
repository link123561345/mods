package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Большой верстак: сетка девять на девять. Рецепты лежат в данных, разложить их помогают чертежи. */
public final class Grand {
    public static final int SIDE = 9, CELLS = SIDE * SIDE;

    // ------------------------------------------------------------------ рецепт

    public record Recipe(ShapedRecipePattern pattern, ItemStack result) implements net.minecraft.world.item.crafting.Recipe<CraftingInput> {
        @Override
        public boolean matches(CraftingInput input, Level level) {
            return pattern.matches(input);
        }

        @Override
        public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
            return result.copy();
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width >= pattern.width() && height >= pattern.height();
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return result;
        }

        @Override
        public NonNullList<Ingredient> getIngredients() {
            return pattern.ingredients();
        }

        /** В обычную книгу рецептов такое не влезет. */
        @Override
        public boolean isSpecial() {
            return true;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return Mars.GRAND_SERIALIZER.get();
        }

        @Override
        public RecipeType<?> getType() {
            return Mars.GRAND_RECIPE.get();
        }

        /** Что лежит в ячейке сетки 9 на 9; чертёж всегда по центру. */
        public Ingredient at(int cell) {
            int x = cell % SIDE - (SIDE - pattern.width()) / 2, y = cell / SIDE - (SIDE - pattern.height()) / 2;
            return x < 0 || y < 0 || x >= pattern.width() || y >= pattern.height() ? Ingredient.EMPTY : pattern.ingredients().get(y * pattern.width() + x);
        }
    }

    public static class Serializer implements RecipeSerializer<Recipe> {
        static {
            // игра по умолчанию читает рецепты не шире трёх клеток
            ShapedRecipePattern.setCraftingSize(SIDE, SIDE);
        }

        private static final MapCodec<Recipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                ShapedRecipePattern.MAP_CODEC.forGetter(Recipe::pattern), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(Recipe::result)).apply(i, Recipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Recipe> STREAM = StreamCodec.composite(ShapedRecipePattern.STREAM_CODEC, Recipe::pattern, ItemStack.STREAM_CODEC, Recipe::result, Recipe::new);

        @Override
        public MapCodec<Recipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Recipe> streamCodec() {
            return STREAM;
        }
    }

    /** Все чертежи в одном порядке у клиента и сервера: сначала ранние, потом дальние. */
    public static List<RecipeHolder<Recipe>> all(Level level) {
        List<RecipeHolder<Recipe>> found = new ArrayList<>(level.getRecipeManager().getAllRecipesFor(Mars.GRAND_RECIPE.get()));
        found.sort(Comparator.<RecipeHolder<Recipe>>comparingInt(holder -> tier(holder.value().result())).thenComparing(holder -> holder.id().toString()));
        return found;
    }

    /** Уровень предмета по меткам: от первого до девятого. */
    private static int tier(ItemStack stack) {
        for (int k = 1; k <= 9; k++) if (stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Mars.id("tier_" + k)))) return k;
        return 10;
    }

    // ------------------------------------------------------------------ блок

    public static class Table extends BaseEntityBlock {
        public Table(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends BaseEntityBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(HorizontalDirectionalBlock.FACING);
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
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof Entity entity) server.openMenu(entity, pos);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
            if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Entity entity)
                for (int i = 0; i < CELLS; i++) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), entity.items.getStackInSlot(i));
            super.onRemove(state, level, pos, next, moved);
        }
    }

    /** Детали остаются на верстаке, даже если окно закрыть. */
    public static class Entity extends BlockEntity implements MenuProvider {
        int version;
        public final ItemStackHandler items = new ItemStackHandler(CELLS) {
            @Override
            protected void onContentsChanged(int slot) {
                version++;
                setChanged();
            }
        };

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.GRAND_ENTITY.get(), pos, state);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.put("items", items.serializeNBT(registries));
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            items.deserializeNBT(registries, tag.getCompound("items"));
        }

        @Override
        public Component getDisplayName() {
            return getBlockState().getBlock().getName();
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new Menu(id, inventory, worldPosition, this);
        }
    }

    // ------------------------------------------------------------------ окно

    public static class Menu extends AbstractContainerMenu {
        /** Где на экране сетка, результат и инвентарь. */
        public static final int GRID_X = 10, GRID_Y = 22, OUT_X = 323, OUT_Y = 88, BAG_X = 184, BAG_Y = 116;
        /** С этой кнопки начинаются чертежи: до неё служебные. */
        public static final int CLEAR = 0, PLANS = 10;
        private final BlockPos pos;
        private final Entity entity;
        private final ItemStackHandler items;
        private final Player owner;
        private final SimpleContainer out = new SimpleContainer(1);
        private int seen = -1;
        private RecipeHolder<Recipe> last;

        public Menu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
            this(id, inventory, buf.readBlockPos(), null);
        }

        Menu(int id, Inventory inventory, BlockPos pos, Entity entity) {
            super(Mars.GRAND_MENU.get(), id);
            this.pos = pos;
            this.entity = entity;
            items = entity == null ? new ItemStackHandler(CELLS) {
                @Override
                protected void onContentsChanged(int slot) {
                    seen = -1;
                }
            } : entity.items;
            owner = inventory.player;
            addSlot(new Slot(out, 0, OUT_X, OUT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public void onTake(Player player, ItemStack stack) {
                    stack.onCraftedBy(player.level(), player, stack.getCount());
                    spend(player);
                    super.onTake(player, stack);
                    count();
                }
            });
            for (int i = 0; i < CELLS; i++) addSlot(new SlotItemHandler(items, i, GRID_X + i % SIDE * 18, GRID_Y + i / SIDE * 18));
            for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, BAG_X + col * 18, BAG_Y + row * 18));
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, BAG_X + col * 18, BAG_Y + 58));
        }

        private CraftingInput input() {
            List<ItemStack> grid = new ArrayList<>(CELLS);
            for (int i = 0; i < CELLS; i++) grid.add(items.getStackInSlot(i));
            return CraftingInput.of(SIDE, SIDE, grid);
        }

        /** Что получится. Маленькие рецепты обычного верстака здесь тоже работают. */
        private void count() {
            seen = entity == null ? 0 : entity.version;
            CraftingInput input = input();
            Level level = owner.level();
            ItemStack made = ItemStack.EMPTY;
            if (!input.isEmpty()) {
                var grand = level.getRecipeManager().getRecipeFor(Mars.GRAND_RECIPE.get(), input, level, last);
                last = grand.orElse(null);
                if (grand.isPresent()) made = grand.get().value().result().copy();
                else if (input.width() <= 3 && input.height() <= 3) made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
            }
            out.setItem(0, made);
        }

        private void spend(Player player) {
            boolean grand = last != null;
            for (int i = 0; i < CELLS; i++) {
                ItemStack stack = items.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                ItemStack left = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
                items.extractItem(i, 1, false);
                if (!left.isEmpty()) {
                    if (items.getStackInSlot(i).isEmpty()) items.setStackInSlot(i, left);
                    else if (!player.getInventory().add(left)) player.drop(left, false);
                }
            }
            if (grand && player instanceof ServerPlayer server) {
                MarsEvents.award(server, "grand_table");
                server.level().playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8f, 0.8f);
            }
        }

        @Override
        public void broadcastChanges() {
            if (entity != null && seen != entity.version) count();
            super.broadcastChanges();
        }

        /** Кнопки: убрать всё с верстака или разложить чертёж из того, что есть в инвентаре. */
        @Override
        public boolean clickMenuButton(Player player, int id) {
            if (entity == null) return true;
            if (id == CLEAR) {
                for (int i = 0; i < CELLS; i++) back(player, i);
                return true;
            }
            List<RecipeHolder<Recipe>> all = all(player.level());
            if (id < PLANS || id - PLANS >= all.size()) return false;
            lay(player, all.get(id - PLANS).value());
            return true;
        }

        private void back(Player player, int cell) {
            ItemStack stack = items.getStackInSlot(cell);
            if (stack.isEmpty()) return;
            items.setStackInSlot(cell, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(stack);
        }

        private void lay(Player player, Recipe recipe) {
            Inventory bag = player.getInventory();
            for (int i = 0; i < CELLS; i++) {
                Ingredient want = recipe.at(i);
                ItemStack there = items.getStackInSlot(i);
                if (!there.isEmpty() && !want.test(there)) {
                    back(player, i);
                    there = ItemStack.EMPTY;
                }
                if (want.isEmpty() || !there.isEmpty() && there.getCount() >= there.getMaxStackSize()) continue;
                if (player.isCreative()) {
                    if (there.isEmpty()) items.setStackInSlot(i, want.getItems()[0].copyWithCount(1));
                    continue;
                }
                for (int k = 0; k < bag.items.size(); k++) {
                    ItemStack have = bag.items.get(k);
                    if (have.isEmpty() || !want.test(have) || !there.isEmpty() && !ItemStack.isSameItemSameComponents(there, have)) continue;
                    ItemStack one = have.split(1);
                    if (there.isEmpty()) items.setStackInSlot(i, one);
                    else items.setStackInSlot(i, there.copyWithCount(there.getCount() + 1));
                    break;
                }
            }
            bag.setChanged();
            player.level().playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.2f);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Slot slot = slots.get(index);
            if (!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem(), before = stack.copy();
            if (index == 0) {
                if (!moveItemStackTo(stack, CELLS + 1, slots.size(), true)) return ItemStack.EMPTY;
                slot.onQuickCraft(stack, before);
                slot.onTake(player, before);
                return before;
            }
            boolean moved = index <= CELLS ? moveItemStackTo(stack, CELLS + 1, slots.size(), true) : moveItemStackTo(stack, 1, CELLS + 1, false);
            if (!moved) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            return before;
        }

        @Override
        public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
            return slot.container != out && super.canTakeItemForPickAll(stack, slot);
        }

        @Override
        public boolean stillValid(Player player) {
            return player.level().getBlockState(pos).getBlock() instanceof Table && player.canInteractWithBlock(pos, 4);
        }
    }

    private Grand() {
    }
}
