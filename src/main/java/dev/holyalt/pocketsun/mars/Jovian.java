package dev.holyalt.pocketsun.mars;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;

/** Промышленность Юпитера: что из чего делают газовые станки и что поднимает лазерный бур. */
public final class Jovian {
    /** Рецепт станка: до трёх входов, выход, время и расход тока за тик. */
    public record Process(Machine.Kind kind, Supplier<? extends ItemLike> a, int na, Supplier<? extends ItemLike> b, int nb, Supplier<? extends ItemLike> c, int nc, Supplier<? extends ItemLike> out, int count, int time, int cost) {
        boolean fits(ItemStack x, ItemStack y, ItemStack z) {
            return take(a, na, x) && take(b, nb, y) && take(c, nc, z);
        }

        private static boolean take(Supplier<? extends ItemLike> item, int n, ItemStack stack) {
            return item == null || stack.is(item.get().asItem()) && stack.getCount() >= n;
        }

        Supplier<? extends ItemLike> input(int slot) {
            return slot == 0 ? a : slot == 1 ? b : slot == 3 ? c : null;
        }
    }

    /** Рецепты с третьей частью стоят раньше: они точнее. */
    private static final List<Process> GAS = List.of(
            new Process(Machine.Kind.CRYOSTAT, Mars.AMMONIA, 1, Mars.CRYO_SPROUT, 2, null, 0, Mars.CRYOFLUID, 2, 200, 80),
            new Process(Machine.Kind.CRYOSTAT, Mars.AMMONIA, 1, Mars.BRIGHT_SALT, 2, null, 0, Mars.CRYOFLUID, 1, 200, 80),
            new Process(Machine.Kind.PLASMA, Mars.OSMIUM, 1, Mars.RHODIUM, 1, Mars.HYDROGEN, 1, Mars.GALILEAN, 4, 240, 160),
            new Process(Machine.Kind.PLASMA, Mars.NEODYMIUM, 1, Mars.PALLADIUM, 1, Mars.HYDROGEN, 1, Mars.MAGNET_ALLOY, 4, 240, 160),
            new Process(Machine.Kind.PLASMA, Mars.CORE_FRAGMENT, 1, Mars.GALILEAN, 1, Mars.HYDROGEN, 2, Mars.JOVIUM, 2, 400, 240),
            new Process(Machine.Kind.SYNTH, Mars.METALLIC_HYDROGEN, 1, Mars.HELIUM3, 2, Mars.SATURN_CRYSTAL, 1, Mars.FUSION_ROD, 2, 600, 300),
            // Сатурн: сплавы спутников, керамика из пыли трёх колец и всё, что держится на жидком гелии
            new Process(Machine.Kind.PLASMA, Mars.TANTALUM, 1, Mars.HAFNIUM, 1, Mars.HYDROGEN, 2, Mars.TANHAF, 4, 280, 200),
            new Process(Machine.Kind.PLASMA, Mars.RUTHENIUM, 1, Mars.RING_CERAMIC, 1, Mars.DEUTERIUM, 1, Mars.RINGSTEEL, 4, 280, 200),
            new Process(Machine.Kind.SINTER, Mars.DUST_A, 2, Mars.DUST_B, 2, Mars.DUST_C, 1, Mars.RING_CERAMIC, 3, 240, 140),
            new Process(Machine.Kind.CASCADE, Mars.KRONIUM_FRAGMENT, 1, Mars.SATURNITE, 1, Mars.LIQUID_HELIUM, 2, Mars.KRONIUM, 2, 400, 280),
            new Process(Machine.Kind.CASCADE, Mars.DEUTERIUM, 2, Mars.DUST_C, 1, Mars.LIQUID_HELIUM, 1, Mars.DEUTERIUM_ICE, 2, 300, 220),
            new Process(Machine.Kind.CASCADE, Mars.FUSION_ROD, 1, Mars.DEUTERIUM_ICE, 1, Mars.LIQUID_METHANE, 1, Mars.HELION_ROD, 2, 600, 340),
            // Уран и Нептун: сплавы спутников, а всё самое редкое собирает по частицам коллайдер
            new Process(Machine.Kind.PLASMA, Mars.NIOBIUM, 1, Mars.GERMANIUM, 1, Mars.HYDROGEN, 2, Mars.CRYOCONDUCTOR, 4, 300, 260),
            new Process(Machine.Kind.PLASMA, Mars.YTTRIUM, 1, Mars.CRYOCONDUCTOR, 1, Mars.DEUTERIUM, 1, Mars.SKYSTEEL, 4, 300, 280),
            new Process(Machine.Kind.PLASMA, Mars.SCANDIUM, 1, Mars.VANADIUM, 1, Mars.LIQUID_NITROGEN, 1, Mars.ABYSSAL, 4, 300, 400),
            new Process(Machine.Kind.SINTER, Mars.NODULE, 2, Mars.GEYSER_BRINE, 1, null, 0, Mars.BIOPOLYMER, 2, 200, 140),
            new Process(Machine.Kind.COLLIDER, Mars.CAELIUM_FRAGMENT, 1, Mars.SUPERIONIC_ICE, 2, Mars.LIQUID_HELIUM, 2, Mars.CAELIUM, 2, 400, 700),
            new Process(Machine.Kind.COLLIDER, Mars.HELION_ROD, 1, Mars.SUPERIONIC_ICE, 2, Mars.STORM_DIAMOND, 1, Mars.SUPERIONIC_ROD, 2, 600, 900),
            new Process(Machine.Kind.COLLIDER, Mars.NEPTUNIUM_FRAGMENT, 1, Mars.SUPERIONIC_ICE, 2, Mars.LIQUID_NITROGEN, 2, Mars.NEPTUNIUM, 2, 400, 1200),
            new Process(Machine.Kind.COLLIDER, Mars.METALLIC_HYDROGEN, 1, Mars.STORM_DIAMOND, 1, Mars.LIQUID_NITROGEN, 1, Mars.ANTIMATTER, 2, 800, 2000),
            // пояс Койпера: стержень на антиматерии, рассветная сталь и пять реликвий
            new Process(Machine.Kind.COLLIDER, Mars.SUPERIONIC_ROD, 1, Mars.ANTIMATTER, 1, Mars.STORM_DIAMOND, 1, Mars.ANTIMATTER_ROD, 2, 600, 1600),
            new Process(Machine.Kind.PLASMA, Mars.LUTETIUM, 1, Mars.HOLMIUM, 1, Mars.HYDROGEN, 2, Mars.DAWNSTEEL, 4, 300, 600),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(0), 3, Mars.PLUTONIUM, 4, Mars.LIQUID_NITROGEN, 2, Mars.RELICS.get(0), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(1), 3, Mars.CESIUM, 4, Mars.STORM_DIAMOND, 2, Mars.RELICS.get(1), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(2), 3, Mars.LUTETIUM, 4, Mars.CAELIUM, 1, Mars.RELICS.get(2), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(3), 3, Mars.SELENIUM, 4, Mars.STORM_DIAMOND, 2, Mars.RELICS.get(3), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(4), 3, Mars.HOLMIUM, 4, Mars.NEPTUNIUM, 1, Mars.RELICS.get(4), 1, 800, 3000),
            new Process(Machine.Kind.SYNTH, Mars.METALLIC_HYDROGEN, 1, Mars.HELIUM3, 1, null, 0, Mars.PLASMA_ROD, 2, 400, 200));

    private static Process make(Machine.Kind kind, Supplier<? extends ItemLike> a, int na, Supplier<? extends ItemLike> b, int nb, Supplier<? extends ItemLike> c, int nc, Supplier<? extends ItemLike> out, int count, int time, int cost) {
        return new Process(kind, a, na, b, nb, c, nc, out, count, time, cost);
    }

    /** Электроника. Каждый следующий чип растёт на предыдущем и просит металлы своей планеты. */
    private static final List<Process> WIRES = List.of(
            make(Machine.Kind.WIRE, Mars.GERMANIUM, 1, () -> Items.GLASS, 1, null, 0, Mars.FIBER, 6, 120, 60),
            make(Machine.Kind.WIRE, Mars.SILICON, 1, null, 0, null, 0, Mars.WAFER, 2, 80, 30),
            make(Machine.Kind.WIRE, () -> Items.COPPER_INGOT, 1, null, 0, null, 0, Mars.COPPER_WIRE, 4, 60, 20),
            make(Machine.Kind.WIRE, Mars.NICKEL, 1, null, 0, null, 0, Mars.NICKEL_WIRE, 4, 60, 20),
            make(Machine.Kind.WIRE, Mars.TUNGSTEN, 1, null, 0, null, 0, Mars.TUNGSTEN_WIRE, 4, 80, 40),
            make(Machine.Kind.WIRE, Mars.NIOBIUM, 1, null, 0, null, 0, Mars.NIOBIUM_WIRE, 4, 80, 60));
    private static final List<Process> LITHO = List.of(
            make(Machine.Kind.LITHO, Mars.WAFER, 1, Mars.COPPER_WIRE, 2, () -> Items.REDSTONE, 1, Mars.CHIPS.get(0), 1, 120, 40),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(0), 1, Mars.NICKEL_WIRE, 2, Mars.DEIMOS_CRYSTAL, 1, Mars.CHIPS.get(1), 1, 140, 60),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(1), 1, Mars.TUNGSTEN_WIRE, 2, Mars.BISMUTH, 1, Mars.CHIPS.get(2), 1, 160, 80),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(2), 1, Mars.CHROMIUM, 1, Mars.MAGNESIUM, 1, Mars.CHIPS.get(3), 1, 180, 100),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(3), 1, Mars.RHODIUM, 1, Mars.OSMIUM, 1, Mars.CHIPS.get(4), 1, 200, 140),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(4), 1, Mars.RUTHENIUM, 1, Mars.TANTALUM, 1, Mars.CHIPS.get(5), 1, 220, 180),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(5), 1, Mars.FIBER, 2, Mars.YTTRIUM, 1, Mars.CHIPS.get(6), 1, 240, 240),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(6), 1, Mars.SCANDIUM, 1, Mars.VANADIUM, 1, Mars.CHIPS.get(7), 1, 260, 320),
            make(Machine.Kind.LITHO, Mars.CHIPS.get(7), 1, Mars.CESIUM, 1, Mars.SELENIUM, 1, Mars.CHIPS.get(8), 1, 300, 400));
    private static final List<Process> SOLDER = List.of(
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(0), 2, Mars.COPPER_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(0), 1, 160, 40),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(1), 2, Mars.COPPER_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(1), 1, 160, 60),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(2), 2, Mars.NICKEL_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(2), 1, 180, 80),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(3), 2, Mars.TUNGSTEN_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(3), 1, 180, 100),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(4), 2, Mars.TUNGSTEN_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(4), 1, 200, 140),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(5), 2, Mars.CAPACITOR, 4, Mars.BOARD, 1, Mars.CONTROLS.get(5), 1, 220, 180),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(6), 2, Mars.NIOBIUM_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(6), 1, 240, 240),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(7), 2, Mars.NIOBIUM_WIRE, 4, Mars.BOARD, 1, Mars.CONTROLS.get(7), 1, 260, 320),
            make(Machine.Kind.SOLDER, Mars.CHIPS.get(8), 2, Mars.FIBER, 4, Mars.BOARD, 1, Mars.CONTROLS.get(8), 1, 300, 400),
            make(Machine.Kind.SOLDER, Mars.NEODYMIUM, 2, Mars.PALLADIUM, 1, Mars.MAGNET_COIL, 1, Mars.DEFLECTOR, 2, 240, 140),
            make(Machine.Kind.SOLDER, Mars.TANTALUM, 2, Mars.HAFNIUM, 1, Mars.CAPACITOR, 2, Mars.CAPACITOR_BANK, 2, 240, 180),
            make(Machine.Kind.SOLDER, Mars.NIOBIUM_WIRE, 4, Mars.YTTRIUM, 1, Mars.CRYOFLUID, 1, Mars.SUPER_CIRCUIT, 2, 260, 240),
            make(Machine.Kind.SOLDER, Mars.SUPER_CIRCUIT, 1, Mars.VANADIUM, 2, Mars.SCANDIUM, 2, Mars.INJECTOR, 1, 300, 320),
            make(Machine.Kind.SOLDER, Mars.INJECTOR, 1, Mars.HOLMIUM, 2, Mars.LUTETIUM, 2, Mars.PHASE, 1, 400, 480));

    /** Механическая кузня: рений и жаростойкий сплав без разломов и жар-кристаллов, но на большом токе. */
    private static final List<Process> MECH = List.of(
            make(Machine.Kind.MECH, Mars.RAW_RHENIUM, 1, null, 0, null, 0, Mars.RHENIUM, 2, 160, 80),
            make(Machine.Kind.MECH, Mars.TUNGSTEN, 2, Mars.SULFUR_DUST, 2, () -> Items.COAL, 2, Mars.RHENIUM, 1, 240, 120),
            make(Machine.Kind.MECH, Mars.TUNGSTEN, 2, Mars.RHENIUM, 1, () -> Items.BLAZE_POWDER, 1, Mars.REFRACTORY, 3, 200, 120),
            make(Machine.Kind.MECH, Mars.TUNGSTEN, 2, Mars.INGOT, 2, Mars.BISMUTH, 1, Mars.REFRACTORY, 2, 240, 160));

    public static final List<Process> PROCESSES = all();

    /** Сколько тока за тик берёт синтезатор руд по уровням. */
    public static final int[] ORE_COST = {0, 0, 40, 70, 120, 220, 400, 700, 1200, 2000};

    /** Руды по уровням: синтезатор делает то, что добывали на прошлом этапе. */
    private static final List<List<Supplier<? extends ItemLike>>> ORES = List.of(
            List.of(Mars.RAW_TITANIUM, () -> Items.RAW_IRON, () -> Items.RAW_COPPER, () -> Items.RAW_GOLD, Mars.RAW_NICKEL, Mars.HELIUM_CRYSTAL, () -> Items.REDSTONE),
            List.of(Mars.RAW_PHOBOSITE, Mars.DEIMOS_CRYSTAL, Mars.RAW_IRIDIUM),
            List.of(Mars.RAW_TUNGSTEN, Mars.RAW_RHENIUM, Mars.RAW_BISMUTH, Mars.VENUS_CRYSTAL),
            List.of(Mars.RAW_CHROMIUM, Mars.RAW_MAGNESIUM, Mars.GRAPHITE, Mars.RAW_CORE, Mars.RAW_PLATINUM),
            List.of(Mars.RAW_OSMIUM, Mars.RAW_RHODIUM, Mars.RAW_NEODYMIUM, Mars.RAW_PALLADIUM),
            List.of(Mars.RAW_SATURNITE, Mars.RAW_TANTALUM, Mars.RAW_HAFNIUM, Mars.RAW_RUTHENIUM),
            List.of(Mars.RAW_NIOBIUM, Mars.RAW_GERMANIUM, Mars.RAW_YTTRIUM),
            List.of(Mars.RAW_SCANDIUM, Mars.RAW_VANADIUM, Mars.NODULE));

    public static List<Supplier<? extends ItemLike>> ores(int grade) {
        return ORES.get(Math.max(0, Math.min(ORES.size() - 1, grade - 2)));
    }


    /** В невесомости те же чипы выходят по два, а кристаллы без изъянов. */
    private static List<Process> all() {
        List<Process> made = new java.util.ArrayList<>(GAS);
        made.addAll(WIRES);
        made.addAll(LITHO);
        made.addAll(SOLDER);
        made.addAll(MECH);
        for (Process p : LITHO) made.add(new Process(Machine.Kind.ZEROG, p.a, p.na, p.b, p.nb, p.c, p.nc, p.out, p.count * 2, p.time * 3 / 2, p.cost * 2));
        made.add(new Process(Machine.Kind.ZEROG, Mars.SILICON, 1, null, 0, null, 0, Mars.WAFER, 6, 160, 120));
        made.add(new Process(Machine.Kind.ZEROG, Mars.GRAPHITE, 4, Mars.CRYOFLUID, 1, null, 0, () -> Items.DIAMOND, 3, 300, 240));
        made.add(new Process(Machine.Kind.ZEROG, Mars.LIQUID_HELIUM, 1, Mars.YTTRIUM, 1, Mars.COPPER_WIRE, 4, Mars.SUPERCONDUCTOR, 4, 300, 240));
        return List.copyOf(made);
    }

    static Process find(Machine.Kind kind, ItemStack a, ItemStack b, ItemStack c) {
        for (Process process : PROCESSES) if (process.kind == kind && process.fits(a, b, c)) return process;
        return null;
    }

    static boolean uses(Machine.Kind kind, int slot, ItemStack stack) {
        for (Process process : PROCESSES) if (process.kind == kind && process.input(slot) != null && stack.is(process.input(slot).get().asItem())) return true;
        return false;
    }

    // ------------------------------------------------------------------ лазерный бур

    /** Сколько линз вешают под буром и с какой длины хватает мощности на само ядро. */
    public static final int LENSES = 6, CORE = 3;

    /** Линзы подряд под буром. */
    public static int lenses(BlockGetter level, BlockPos pos) {
        int n = 0;
        while (n < LENSES && level.getBlockState(pos.below(n + 1)).is(Mars.LENS.get())) n++;
        return n;
    }

    /** Лучу ничего не должно мешать до самого низа мира. */
    static boolean clear(Level level, BlockPos pos) {
        for (int y = pos.getY() - 1; y > level.getMinBuildHeight(); y--) if (!level.getBlockState(pos.atY(y)).isAir()) return false;
        return true;
    }

    /** Добыча: чем больше линз, тем глубже луч и тем чаще осколки самого ядра. */
    static ItemStack loot(RandomSource random, int lenses, Level level) {
        int roll = random.nextInt(100), core = lenses < CORE ? 0 : 30 + 12 * (lenses - CORE);
        if (IceGiant.here(level)) {
            // у ледяных гигантов под облаками сверхионный лёд и алмазы, осколки ядра реже
            boolean neptune = IceGiant.neptune(level);
            if (roll < core * 0.8) return new ItemStack((neptune ? Mars.NEPTUNIUM_FRAGMENT : Mars.CAELIUM_FRAGMENT).get(), 2);
            roll = random.nextInt(100);
            if (roll < 50) return new ItemStack(Mars.SUPERIONIC_ICE.get(), 2 + random.nextInt(2));
            if (roll < 68) return new ItemStack(Items.DIAMOND, 2 + random.nextInt(3));
            if (roll < 84) return new ItemStack(Mars.METALLIC_HYDROGEN.get(), 1 + random.nextInt(2));
            return new ItemStack((neptune ? Mars.RAW_RHENIUM : Mars.RAW_IRIDIUM).get(), 1 + random.nextInt(2));
        }
        if (Saturn.here(level)) {
            if (roll < core) return new ItemStack(Mars.KRONIUM_FRAGMENT.get(), 2);
            roll = random.nextInt(100);
            if (roll < 46) return new ItemStack(Mars.RAW_SATURNITE.get(), 2 + random.nextInt(2));
            if (roll < 64) return new ItemStack(Items.DIAMOND, 1 + random.nextInt(3));
            if (roll < 80) return new ItemStack(Mars.METALLIC_HYDROGEN.get(), 1 + random.nextInt(2));
            if (roll < 92) return new ItemStack(Mars.RAW_PLATINUM.get(), 1 + random.nextInt(3));
            return new ItemStack(Mars.RAW_TUNGSTEN.get(), 2 + random.nextInt(3));
        }
        if (roll < core) return new ItemStack(Mars.CORE_FRAGMENT.get(), 2);
        roll = random.nextInt(100);
        // алмазы идут дождём в средних слоях, глубже металлический водород
        if (roll < 34) return new ItemStack(Items.DIAMOND, 1 + random.nextInt(2));
        if (roll < 56) return new ItemStack(Mars.RAW_TUNGSTEN.get(), 1 + random.nextInt(3));
        if (roll < 74) return new ItemStack(Mars.RAW_PLATINUM.get(), 1 + random.nextInt(2));
        if (roll < 88) return new ItemStack(Items.RAW_IRON, 2 + random.nextInt(4));
        return new ItemStack(Mars.METALLIC_HYDROGEN.get());
    }

    /** Ветер на платформе: ровный и сильный, в смерч втрое сильнее. */
    static double breeze(ServerLevel level) {
        return MarsData.get(level.getServer()).jupiterLeft > 0 ? 120 : 42;
    }

    private Jovian() {
    }
}
