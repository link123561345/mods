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
    public record Work(List<ItemStack> in, List<ItemStack> outs, int ticks, int power) {
        public Work(List<ItemStack> in, ItemStack out, int ticks, int power) {
            this(in, List.of(out), ticks, power);
        }
    }

    private static final RecipeType<Work> PRESSING = RecipeType.create("pocketsun", "pressing", Work.class);
    private static final RecipeType<Work> REFINING = RecipeType.create("pocketsun", "refining", Work.class);

    private static final RecipeType<Work> PACKING = RecipeType.create("pocketsun", "packing", Work.class), MELTING = RecipeType.create("pocketsun", "melting", Work.class);
    private static final RecipeType<Work> SABATIER = RecipeType.create("pocketsun", "sabatier", Work.class);

    private static final RecipeType<Work> ACID = RecipeType.create("pocketsun", "acid", Work.class);
    /** Станки со списком рецептов в Jovian: у каждого своя вкладка. */
    private static final java.util.Map<Machine.Kind, RecipeType<Work>> KINDS = new java.util.LinkedHashMap<>();
    private static final RecipeType<Work> SEPARATING = RecipeType.create("pocketsun", "separating", Work.class), SQUEEZING = RecipeType.create("pocketsun", "squeezing", Work.class), GATHERING = RecipeType.create("pocketsun", "gathering", Work.class), MINING = RecipeType.create("pocketsun", "mining", Work.class);
    private static final RecipeType<dev.holyalt.pocketsun.mars.Grand.Recipe> GRAND = RecipeType.create("pocketsun", "grand", dev.holyalt.pocketsun.mars.Grand.Recipe.class);

    static {
        for (var process : dev.holyalt.pocketsun.mars.Jovian.PROCESSES) KINDS.computeIfAbsent(process.kind(), kind -> RecipeType.create("pocketsun", "process_" + kind.name().toLowerCase(java.util.Locale.ROOT), Work.class));
    }

    private static Block block(Machine.Kind kind) {
        return switch (kind) {
            case CRYOSTAT -> Mars.CRYOSTAT.get();
            case PLASMA -> Mars.PLASMA_FURNACE.get();
            case SYNTH -> Mars.SYNTHESIZER.get();
            case SINTER -> Mars.SINTER.get();
            case CASCADE -> Mars.CASCADE.get();
            case COLLIDER -> Mars.COLLIDER.get();
            case WIRE -> Mars.WIRE_MILL.get();
            case LITHO -> Mars.LITHOGRAPH.get();
            case SOLDER -> Mars.SOLDER_STATION.get();
            case MECH -> Mars.MECH_FORGE.get();
            default -> Mars.ORBITAL_LAB.get();
        };
    }

    private static ItemStack of(net.minecraft.world.level.ItemLike item, int count) {
        return new ItemStack(item, count);
    }

    /** Станок, который ничего не смешивает, а добывает на своём месте: на входе пустая тара или топливо. */
    private static Work gather(Block machine, ItemStack in, ItemStack out, int ticks, int power) {
        return new Work(in.isEmpty() ? List.of(new ItemStack(machine)) : List.of(new ItemStack(machine), in), List.of(out), ticks, power);
    }

    private static final RecipeType<Work> ASSEMBLY = RecipeType.create("pocketsun", "assembly", Work.class);

    @Override
    public ResourceLocation getPluginUid() {
        return Mars.id("machines");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        KINDS.forEach((kind, type) -> registration.addRecipeCategories(new Category(type, block(kind), gui)));
        registration.addRecipeCategories(new Category(SEPARATING, Mars.SEPARATOR.get(), gui), new Category(SQUEEZING, Mars.HPRESS.get(), gui), new Category(GATHERING, Mars.SCOOP.get(), gui, "pocketsun.jei.gathering"), new Category(MINING, Mars.MINER_DOCK.get(), gui), new GrandCategory(gui));
        registration.addRecipeCategories(new Category(PRESSING, Mars.COMPRESSOR.get(), gui), new Category(REFINING, Mars.REFINERY.get(), gui), new Category(SABATIER, Mars.SABATIER.get(), gui), new Category(PACKING, Mars.PACKER.get(), gui), new Category(MELTING, Mars.SOLAR_FORGE.get(), gui), new Category(ACID, Mars.ACID_COLLECTOR.get(), gui), new Category(ASSEMBLY, Mars.ASSEMBLY_TABLE.get(), gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (var type : KINDS.entrySet()) registration.addRecipes(type.getValue(), dev.holyalt.pocketsun.mars.Jovian.PROCESSES.stream().filter(p -> p.kind() == type.getKey()).map(p -> {
            List<ItemStack> in = new java.util.ArrayList<>();
            in.add(of(p.a().get(), p.na()));
            if (p.b() != null) in.add(of(p.b().get(), p.nb()));
            if (p.c() != null) in.add(of(p.c().get(), p.nc()));
            return new Work(in, of(p.out().get(), p.count()), p.time(), p.cost());
        }).toList());
        ItemStack empty = of(Mars.CYLINDER.get(), 1);
        registration.addRecipes(SEPARATING, List.of(new Work(List.of(of(Mars.JOVIAN_GAS.get(), 6)), List.of(of(Mars.HYDROGEN.get(), 6), of(Mars.AMMONIA.get(), 3), of(Mars.HELIUM3.get(), 2)), 480, 80), new Work(List.of(of(Mars.SATURN_GAS.get(), 6)), List.of(of(Mars.HYDROGEN.get(), 6), of(Mars.DEUTERIUM.get(), 3), of(Mars.HELIUM3.get(), 3)), 960, 80),
                new Work(List.of(of(Mars.URANUS_GAS.get(), 1)), List.of(of(Mars.HYDROGEN.get(), 2), of(Mars.DEUTERIUM.get(), 1), of(Mars.HELIUM3.get(), 1)), 160, 80), new Work(List.of(of(Mars.NEPTUNE_GAS.get(), 2)), List.of(of(Mars.HYDROGEN.get(), 6), of(Mars.DEUTERIUM.get(), 3), of(Mars.HELIUM3.get(), 3)), 320, 80)));
        registration.addRecipes(SQUEEZING, List.of(new Work(List.of(of(Mars.HYDROGEN.get(), 32), of(Items.DIAMOND, 1)), of(Mars.METALLIC_HYDROGEN.get(), 8), 1280, 120)));
        registration.addRecipes(GATHERING, List.of(gather(Mars.SCOOP.get(), empty, of(Mars.JOVIAN_GAS.get(), 1), 80, 40), gather(Mars.SCOOP.get(), empty, of(Mars.SATURN_GAS.get(), 1), 80, 40), gather(Mars.SCOOP.get(), empty, of(Mars.URANUS_GAS.get(), 1), 80, 40), gather(Mars.SCOOP.get(), empty, of(Mars.NEPTUNE_GAS.get(), 1), 80, 40),
                gather(Mars.CONDENSER.get(), empty, of(Mars.LIQUID_HELIUM.get(), 1), 100, 60), gather(Mars.PUMP.get(), empty, of(Mars.LIQUID_METHANE.get(), 1), 60, 30), gather(Mars.GEYSER_STATION.get(), empty, of(Mars.GEYSER_BRINE.get(), 2), 60, 40), gather(Mars.GEYSER_STATION.get(), empty, of(Mars.LIQUID_NITROGEN.get(), 2), 60, 40),
                gather(Mars.RING_DOCK.get(), of(Mars.HYDROGEN.get(), 1), of(Mars.DUST_A.get(), 10), 1000, 30), gather(Mars.RING_DOCK.get(), of(Mars.HYDROGEN.get(), 1), of(Mars.DUST_B.get(), 12), 1000, 30), gather(Mars.RING_DOCK.get(), of(Mars.HYDROGEN.get(), 1), of(Mars.DUST_C.get(), 6), 1000, 30),
                gather(Mars.CATCHER.get(), ItemStack.EMPTY, of(Mars.STORM_DIAMOND.get(), 1), 360, 60),
                gather(Mars.LASER.get(), of(Mars.CRYOFLUID.get(), 1), of(Mars.CORE_FRAGMENT.get(), 2), 220, 350), gather(Mars.LASER.get(), of(Mars.CRYOFLUID.get(), 1), of(Mars.KRONIUM_FRAGMENT.get(), 2), 220, 350), gather(Mars.LASER.get(), of(Mars.CRYOFLUID.get(), 1), of(Mars.CAELIUM_FRAGMENT.get(), 2), 220, 350), gather(Mars.LASER.get(), of(Mars.CRYOFLUID.get(), 1), of(Mars.NEPTUNIUM_FRAGMENT.get(), 2), 220, 350), gather(Mars.LASER.get(), of(Mars.CRYOFLUID.get(), 1), of(Mars.SUPERIONIC_ICE.get(), 3), 220, 350)));
        registration.addRecipes(GATHERING, Mars.SAMPLES.stream().map(sample -> gather(Mars.RELIC_DRILL.get(), ItemStack.EMPTY, of(sample.get(), 1), 600, 1600)).toList());
        // синтезаторы руд: на входе только ток
        for (var synth : Mars.SYNTHS) registration.addRecipes(GATHERING, dev.holyalt.pocketsun.mars.Jovian.ores(synth.get().grade).stream().map(ore -> gather(synth.get(), ItemStack.EMPTY, of(ore.get(), 2), 200, dev.holyalt.pocketsun.mars.Jovian.ORE_COST[synth.get().grade])).toList());
        for (int planet = 0; planet < dev.holyalt.pocketsun.mars.Miner.PLANETS.length; planet++) {
            int ticks = dev.holyalt.pocketsun.mars.Miner.way(0, planet);
            registration.addRecipes(MINING, dev.holyalt.pocketsun.mars.Miner.ORES.get(planet).stream().map(ore -> new Work(List.of(of(Mars.MINER_CRAFT.get(), 1), of(Mars.HYDROGEN.get(), 1)), of(ore.item().get(), ore.count()), ticks, 0)).toList());
        }
        if (Minecraft.getInstance().level != null) registration.addRecipes(GRAND, dev.holyalt.pocketsun.mars.Grand.all(Minecraft.getInstance().level).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
        // пресс берёт любой слиток, у которого есть пластина
        registration.addRecipes(PRESSING, net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(in -> !Machine.pressed(in).isEmpty())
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

    /** Плюсик в окне рецепта раскладывает детали по большому верстаку. */
    @Override
    public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(dev.holyalt.pocketsun.mars.Grand.Menu.class, Mars.GRAND_MENU.get(), GRAND, 1, dev.holyalt.pocketsun.mars.Grand.CELLS, dev.holyalt.pocketsun.mars.Grand.CELLS + 1, 36);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        KINDS.forEach((kind, type) -> registration.addRecipeCatalyst(new ItemStack(block(kind)), type));
        registration.addRecipeCatalyst(new ItemStack(Mars.SEPARATOR.get()), SEPARATING);
        registration.addRecipeCatalyst(new ItemStack(Mars.HPRESS.get()), SQUEEZING);
        registration.addRecipeCatalyst(new ItemStack(Mars.MINER_DOCK.get()), MINING);
        registration.addRecipeCatalyst(new ItemStack(Mars.GRAND_TABLE.get()), GRAND);
        for (Block machine : List.<Block>of(Mars.SCOOP.get(), Mars.CONDENSER.get(), Mars.PUMP.get(), Mars.GEYSER_STATION.get(), Mars.RING_DOCK.get(), Mars.CATCHER.get(), Mars.LASER.get(), Mars.RELIC_DRILL.get())) registration.addRecipeCatalyst(new ItemStack(machine), GATHERING);
        for (var synth : Mars.SYNTHS) registration.addRecipeCatalyst(new ItemStack(synth.get()), GATHERING);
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
        private final String title;

        Category(RecipeType<Work> type, Block block, IGuiHelper gui) {
            this(type, block, gui, null);
        }

        Category(RecipeType<Work> type, Block block, IGuiHelper gui, String title) {
            this.title = title;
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
            return title == null ? block.getName() : Component.translatable(title);
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return type == ASSEMBLY ? 110 : 148;
        }

        @Override
        public int getHeight() {
            return type == ASSEMBLY ? 42 : 34;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Work recipe, IFocusGroup focuses) {
            boolean table = type == ASSEMBLY;
            for (int i = 0; i < recipe.in.size(); i++) builder.addSlot(RecipeIngredientRole.INPUT, table ? 2 + i % 4 * 18 : 3 + i * 20, table ? 3 + i / 4 * 18 : 3).setBackground(slot, -1, -1).addItemStack(recipe.in.get(i));
for (int i = 0; i < recipe.outs.size(); i++) builder.addSlot(RecipeIngredientRole.OUTPUT, table ? 91 : 90 + i * 19, table ? 12 : 3).setBackground(slot, -1, -1).addItemStack(recipe.outs.get(i));
        }

        @Override
        public void draw(Work recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            if (type == ASSEMBLY) return;
            arrow.draw(g, 63, 3);
            g.drawString(Minecraft.getInstance().font, recipe.ticks / 20 + " s" + (recipe.power > 0 ? "   " + recipe.power + " FE/t" : ""), 3, 25, 0xFF606060, false);
        }
    }

    /** Большой верстак: сетка 9 на 9 целиком, пустые клетки тоже слоты, иначе плюсик не поймёт, что куда. */
    private static class GrandCategory implements IRecipeCategory<dev.holyalt.pocketsun.mars.Grand.Recipe> {
        private final IDrawable icon, slot, arrow;

        GrandCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(new ItemStack(Mars.GRAND_TABLE.get()));
            slot = gui.getSlotDrawable();
            arrow = gui.getRecipeArrow();
        }

        @Override
        public RecipeType<dev.holyalt.pocketsun.mars.Grand.Recipe> getRecipeType() {
            return GRAND;
        }

        @Override
        public Component getTitle() {
            return Mars.GRAND_TABLE.get().getName();
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return 162;
        }

        @Override
        public int getHeight() {
            return 186;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, dev.holyalt.pocketsun.mars.Grand.Recipe recipe, IFocusGroup focuses) {
            for (int i = 0; i < dev.holyalt.pocketsun.mars.Grand.CELLS; i++) builder.addSlot(RecipeIngredientRole.INPUT, 1 + i % 9 * 18, 1 + i / 9 * 18).setBackground(slot, -1, -1).addIngredients(recipe.at(i));
            builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 167).setBackground(slot, -1, -1).addItemStack(recipe.result());
        }

        @Override
        public void draw(dev.holyalt.pocketsun.mars.Grand.Recipe recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            arrow.draw(g, 58, 167);
        }
    }
}
