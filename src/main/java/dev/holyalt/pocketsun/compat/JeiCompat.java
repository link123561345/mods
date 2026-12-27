package dev.holyalt.pocketsun.compat;

import dev.holyalt.pocketsun.mars.Machine;
import dev.holyalt.pocketsun.mars.Mars;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Рецепты станков в JEI. Класс загружает только сам JEI. */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    public record Work(List<ItemStack> in, ItemStack out, int ticks, int power) {
    }

    private static final RecipeType<Work> PRESSING = RecipeType.create("pocketsun", "pressing", Work.class);
    private static final RecipeType<Work> REFINING = RecipeType.create("pocketsun", "refining", Work.class);

    @Override
    public ResourceLocation getPluginUid() {
        return Mars.id("machines");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(PRESSING, Mars.COMPRESSOR.get(), gui), new Category(REFINING, Mars.REFINERY.get(), gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PRESSING, List.of(new ItemStack(Mars.INGOT.get()), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.COPPER_INGOT)).stream()
                .map(in -> new Work(List.of(in), Machine.pressed(in), 80, 20)).toList());
        registration.addRecipes(REFINING, List.of(new Work(List.of(new ItemStack(Mars.HELIUM_CRYSTAL.get()), new ItemStack(Mars.SULFUR_DUST.get(), 2)), new ItemStack(Mars.FUEL_CELL.get()), 160, 40)));
        info(registration, Mars.GENERATOR.get(), "oxygen");
        info(registration, Mars.HYDROPONIC.get(), "hydroponic");
        info(registration, Mars.SCANNER.get(), "scanner");
        info(registration, Mars.NAVIGATION_CORE.get(), "core");
        info(registration, Mars.STAR_SHARD.get(), "shard");
    }

    private static void info(IRecipeRegistration registration, net.minecraft.world.level.ItemLike item, String key) {
        registration.addIngredientInfo(item, Component.translatable("pocketsun.info." + key));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Mars.COMPRESSOR.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(Mars.REFINERY.get()), REFINING);
    }

    private static class Category implements IRecipeCategory<Work> {
        private final RecipeType<Work> type;
        private final Block block;
        private final IDrawable icon, slot, arrow;

        Category(RecipeType<Work> type, Block block, IGuiHelper gui) {
            this.type = type;
            this.block = block;
            icon = gui.createDrawableItemStack(new ItemStack(block));
            slot = gui.getSlotDrawable();
            arrow = gui.getRecipeArrow();
        }

        @Override
        public RecipeType<Work> getRecipeType() {
            return type;
        }

        @Override
        public Component getTitle() {
            return block.getName();
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return 110;
        }

        @Override
        public int getHeight() {
            return 34;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Work recipe, IFocusGroup focuses) {
            for (int i = 0; i < recipe.in.size(); i++) builder.addSlot(RecipeIngredientRole.INPUT, 3 + i * 20, 3).setBackground(slot, -1, -1).addItemStack(recipe.in.get(i));
            builder.addSlot(RecipeIngredientRole.OUTPUT, 88, 3).setBackground(slot, -1, -1).addItemStack(recipe.out);
        }

        @Override
        public void draw(Work recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            arrow.draw(g, 54, 3);
            g.drawString(Minecraft.getInstance().font, recipe.ticks / 20 + " s   " + recipe.power + " FE/t", 3, 25, 0xFF606060, false);
        }
    }
}
