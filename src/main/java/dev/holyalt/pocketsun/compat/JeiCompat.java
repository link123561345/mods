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

    private static final RecipeType<Work> PACKING = RecipeType.create("pocketsun", "packing", Work.class), MELTING = RecipeType.create("pocketsun", "melting", Work.class);
    private static final RecipeType<Work> SABATIER = RecipeType.create("pocketsun", "sabatier", Work.class);

    private static final RecipeType<Work> ACID = RecipeType.create("pocketsun", "acid", Work.class);
    private static final RecipeType<Work> ASSEMBLY = RecipeType.create("pocketsun", "assembly", Work.class);

    @Override
    public ResourceLocation getPluginUid() {
        return Mars.id("machines");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(PRESSING, Mars.COMPRESSOR.get(), gui), new Category(REFINING, Mars.REFINERY.get(), gui), new Category(SABATIER, Mars.SABATIER.get(), gui), new Category(PACKING, Mars.PACKER.get(), gui), new Category(MELTING, Mars.SOLAR_FORGE.get(), gui), new Category(ACID, Mars.ACID_COLLECTOR.get(), gui), new Category(ASSEMBLY, Mars.ASSEMBLY_TABLE.get(), gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PRESSING, List.of(new ItemStack(Mars.INGOT.get()), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.COPPER_INGOT), new ItemStack(Mars.PHOBOSITE.get()), new ItemStack(Mars.TUNGSTEN.get()), new ItemStack(Mars.REFRACTORY.get()), new ItemStack(Mars.SOLAR_STEEL.get())).stream()
                .map(in -> new Work(List.of(in), Machine.pressed(in), 80, 20)).toList());
        registration.addRecipes(MELTING, Machine.MELTS.stream().map(m -> new Work(List.of(new ItemStack(m.a().get()), new ItemStack(m.b().get())), new ItemStack(m.out().get()), 160, 0)).toList());
        registration.addRecipes(REFINING, List.of(new Work(List.of(new ItemStack(Mars.HELIUM_CRYSTAL.get()), new ItemStack(Mars.SULFUR_DUST.get(), 2)), new ItemStack(Mars.FUEL_CELL.get()), 160, 40)));
        registration.addRecipes(PACKING, List.of(new Work(List.of(new ItemStack(Mars.DEIMOS_CRYSTAL.get(), 4), new ItemStack(Mars.EMPTY_ROD.get())), new ItemStack(Mars.CRYSTAL_ROD.get()), 240, 120), new Work(List.of(new ItemStack(Mars.VENUS_CRYSTAL.get(), 4), new ItemStack(Mars.EMPTY_ROD.get())), new ItemStack(Mars.EMBER_ROD.get()), 240, 120), new Work(List.of(new ItemStack(Mars.MAGNESIUM.get(), 4), new ItemStack(Mars.EMPTY_ROD.get())), new ItemStack(Mars.MAGNESIUM_ROD.get()), 240, 120)));
        registration.addRecipes(SABATIER, List.of(new Work(List.of(new ItemStack(Mars.ICE.get()), new ItemStack(Mars.NICKEL.get())), new ItemStack(Mars.METHANE_CELL.get()), 200, 90)));
        registration.addRecipes(ACID, List.of(new Work(List.of(new ItemStack(Items.GLASS_BOTTLE)), new ItemStack(Mars.ACID_FLASK.get()), 360, 30)));
        registration.addRecipes(ASSEMBLY, java.util.Arrays.stream(dev.holyalt.pocketsun.mars.Rover.Kind.values()).map(kind -> new Work(kind.parts().stream().map(part -> part.icon().get().copyWithCount(part.count())).toList(),
                new ItemStack(Mars.ROVER_ITEMS.get(kind).get()), 0, 0)).toList());
        info(registration, Mars.GENERATOR.get(), "oxygen");
        info(registration, Mars.DATA_CRYSTAL.get(), "crystal");
        info(registration, Mars.OXYFRUIT.get(), "oxyfruit");
        info(registration, Mars.BREATH_AMULET.get(), "amulet");
        info(registration, Mars.CLAY_URN.get(), "urn");
        for (var plant : List.of(Mars.EMBER_BLOOM, Mars.NIGHT_BELL, Mars.RUST_FERN, Mars.OXY_BUSH)) info(registration, plant.get(), "plant");
        info(registration, Mars.HYDROPONIC.get(), "hydroponic");
        info(registration, Mars.SCANNER.get(), "scanner");
        info(registration, Mars.NAVIGATION_CORE.get(), "core");
        info(registration, Mars.STAR_SHARD.get(), "shard");
        for (var hot : List.of(Mars.VENUS_CRYSTAL_ORE.get(), Mars.EMBER_CLUSTER.get())) info(registration, hot, "ember");
        info(registration, Mars.THERMO.get(), "thermo");
    }

    private static void info(IRecipeRegistration registration, net.minecraft.world.level.ItemLike item, String key) {
        registration.addIngredientInfo(item, Component.translatable("pocketsun.info." + key));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Mars.COMPRESSOR.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(Mars.REFINERY.get()), REFINING);
        registration.addRecipeCatalyst(new ItemStack(Mars.SABATIER.get()), SABATIER);
        registration.addRecipeCatalyst(new ItemStack(Mars.PACKER.get()), PACKING);
        registration.addRecipeCatalyst(new ItemStack(Mars.SOLAR_FORGE.get()), MELTING);
        registration.addRecipeCatalyst(new ItemStack(Mars.ACID_COLLECTOR.get()), ACID);
        registration.addRecipeCatalyst(new ItemStack(Mars.ASSEMBLY_TABLE.get()), ASSEMBLY);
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
            return type == ASSEMBLY ? 42 : 34;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Work recipe, IFocusGroup focuses) {
            boolean table = type == ASSEMBLY;
            for (int i = 0; i < recipe.in.size(); i++) builder.addSlot(RecipeIngredientRole.INPUT, table ? 2 + i % 4 * 18 : 3 + i * 20, table ? 3 + i / 4 * 18 : 3).setBackground(slot, -1, -1).addItemStack(recipe.in.get(i));
            builder.addSlot(RecipeIngredientRole.OUTPUT, table ? 91 : 88, table ? 12 : 3).setBackground(slot, -1, -1).addItemStack(recipe.out);
        }

        @Override
        public void draw(Work recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            if (type == ASSEMBLY) return;
            arrow.draw(g, 54, 3);
            g.drawString(Minecraft.getInstance().font, recipe.ticks / 20 + " s   " + recipe.power + " FE/t", 3, 25, 0xFF606060, false);
        }
    }
}
