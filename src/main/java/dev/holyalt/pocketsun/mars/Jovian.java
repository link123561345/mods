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
    public static final List<Process> PROCESSES = List.of(
            new Process(Machine.Kind.CRYOSTAT, Mars.AMMONIA, 1, Mars.CRYO_SPROUT, 2, null, 0, Mars.CRYOFLUID, 2, 200, 80),
            new Process(Machine.Kind.CRYOSTAT, Mars.AMMONIA, 1, Mars.BRIGHT_SALT, 2, null, 0, Mars.CRYOFLUID, 1, 200, 80),
            new Process(Machine.Kind.PLASMA, Mars.OSMIUM, 1, Mars.RHODIUM, 1, Mars.HYDROGEN, 1, Mars.GALILEAN, 2, 240, 160),
            new Process(Machine.Kind.PLASMA, Mars.NEODYMIUM, 1, Mars.PALLADIUM, 1, Mars.HYDROGEN, 1, Mars.MAGNET_ALLOY, 2, 240, 160),
            new Process(Machine.Kind.PLASMA, Mars.CORE_FRAGMENT, 1, Mars.GALILEAN, 1, Mars.HYDROGEN, 2, Mars.JOVIUM, 1, 400, 240),
            new Process(Machine.Kind.SYNTH, Mars.METALLIC_HYDROGEN, 1, Mars.HELIUM3, 2, Mars.SATURN_CRYSTAL, 1, Mars.FUSION_ROD, 1, 600, 300),
            // Сатурн: сплавы спутников, керамика из пыли трёх колец и всё, что держится на жидком гелии
            new Process(Machine.Kind.PLASMA, Mars.TANTALUM, 1, Mars.HAFNIUM, 1, Mars.HYDROGEN, 2, Mars.TANHAF, 2, 280, 200),
            new Process(Machine.Kind.PLASMA, Mars.RUTHENIUM, 1, Mars.RING_CERAMIC, 1, Mars.DEUTERIUM, 1, Mars.RINGSTEEL, 2, 280, 200),
            new Process(Machine.Kind.SINTER, Mars.DUST_A, 2, Mars.DUST_B, 2, Mars.DUST_C, 1, Mars.RING_CERAMIC, 2, 240, 140),
            new Process(Machine.Kind.CASCADE, Mars.KRONIUM_FRAGMENT, 1, Mars.SATURNITE, 1, Mars.LIQUID_HELIUM, 2, Mars.KRONIUM, 1, 400, 280),
            new Process(Machine.Kind.CASCADE, Mars.DEUTERIUM, 2, Mars.DUST_C, 1, Mars.LIQUID_HELIUM, 1, Mars.DEUTERIUM_ICE, 1, 300, 220),
            new Process(Machine.Kind.CASCADE, Mars.FUSION_ROD, 1, Mars.DEUTERIUM_ICE, 1, Mars.LIQUID_METHANE, 1, Mars.HELION_ROD, 1, 600, 340),
            // Уран и Нептун: сплавы спутников, а всё самое редкое собирает по частицам коллайдер
            new Process(Machine.Kind.PLASMA, Mars.NIOBIUM, 1, Mars.GERMANIUM, 1, Mars.HYDROGEN, 2, Mars.CRYOCONDUCTOR, 2, 300, 260),
            new Process(Machine.Kind.PLASMA, Mars.YTTRIUM, 1, Mars.CRYOCONDUCTOR, 1, Mars.DEUTERIUM, 1, Mars.SKYSTEEL, 2, 300, 280),
            new Process(Machine.Kind.PLASMA, Mars.SCANDIUM, 1, Mars.VANADIUM, 1, Mars.LIQUID_NITROGEN, 1, Mars.ABYSSAL, 2, 300, 400),
            new Process(Machine.Kind.SINTER, Mars.NODULE, 2, Mars.GEYSER_BRINE, 1, null, 0, Mars.BIOPOLYMER, 2, 200, 140),
            new Process(Machine.Kind.COLLIDER, Mars.CAELIUM_FRAGMENT, 1, Mars.SUPERIONIC_ICE, 2, Mars.LIQUID_HELIUM, 2, Mars.CAELIUM, 1, 400, 700),
            new Process(Machine.Kind.COLLIDER, Mars.HELION_ROD, 1, Mars.SUPERIONIC_ICE, 2, Mars.STORM_DIAMOND, 1, Mars.SUPERIONIC_ROD, 1, 600, 900),
            new Process(Machine.Kind.COLLIDER, Mars.NEPTUNIUM_FRAGMENT, 1, Mars.SUPERIONIC_ICE, 2, Mars.LIQUID_NITROGEN, 2, Mars.NEPTUNIUM, 1, 400, 1200),
            new Process(Machine.Kind.COLLIDER, Mars.METALLIC_HYDROGEN, 1, Mars.STORM_DIAMOND, 1, Mars.LIQUID_NITROGEN, 1, Mars.ANTIMATTER, 1, 800, 2000),
            // пояс Койпера: стержень на антиматерии, рассветная сталь и пять реликвий
            new Process(Machine.Kind.COLLIDER, Mars.SUPERIONIC_ROD, 1, Mars.ANTIMATTER, 1, Mars.STORM_DIAMOND, 1, Mars.ANTIMATTER_ROD, 1, 600, 1600),
            new Process(Machine.Kind.PLASMA, Mars.LUTETIUM, 1, Mars.HOLMIUM, 1, Mars.HYDROGEN, 2, Mars.DAWNSTEEL, 2, 300, 600),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(0), 4, Mars.PLUTONIUM, 4, Mars.LIQUID_NITROGEN, 2, Mars.RELICS.get(0), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(1), 4, Mars.CESIUM, 4, Mars.STORM_DIAMOND, 2, Mars.RELICS.get(1), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(2), 4, Mars.LUTETIUM, 4, Mars.CAELIUM, 1, Mars.RELICS.get(2), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(3), 4, Mars.SELENIUM, 4, Mars.STORM_DIAMOND, 2, Mars.RELICS.get(3), 1, 800, 3000),
            new Process(Machine.Kind.COLLIDER, Mars.SAMPLES.get(4), 4, Mars.HOLMIUM, 4, Mars.NEPTUNIUM, 1, Mars.RELICS.get(4), 1, 800, 3000),
            new Process(Machine.Kind.SYNTH, Mars.METALLIC_HYDROGEN, 1, Mars.HELIUM3, 1, null, 0, Mars.PLASMA_ROD, 1, 400, 200));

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
        int roll = random.nextInt(100), core = lenses < CORE ? 0 : 16 + 10 * (lenses - CORE);
        if (IceGiant.here(level)) {
            // у ледяных гигантов под облаками сверхионный лёд и алмазы, осколки ядра реже
            boolean neptune = IceGiant.neptune(level);
            if (roll < core * 0.8) return new ItemStack((neptune ? Mars.NEPTUNIUM_FRAGMENT : Mars.CAELIUM_FRAGMENT).get());
            roll = random.nextInt(100);
            if (roll < 50) return new ItemStack(Mars.SUPERIONIC_ICE.get(), 2 + random.nextInt(2));
            if (roll < 68) return new ItemStack(Items.DIAMOND, 2 + random.nextInt(3));
            if (roll < 84) return new ItemStack(Mars.METALLIC_HYDROGEN.get(), 1 + random.nextInt(2));
            return new ItemStack((neptune ? Mars.RAW_RHENIUM : Mars.RAW_IRIDIUM).get(), 1 + random.nextInt(2));
        }
        if (Saturn.here(level)) {
            if (roll < core) return new ItemStack(Mars.KRONIUM_FRAGMENT.get());
            roll = random.nextInt(100);
            if (roll < 46) return new ItemStack(Mars.RAW_SATURNITE.get(), 2 + random.nextInt(2));
            if (roll < 64) return new ItemStack(Items.DIAMOND, 1 + random.nextInt(3));
            if (roll < 80) return new ItemStack(Mars.METALLIC_HYDROGEN.get(), 1 + random.nextInt(2));
            if (roll < 92) return new ItemStack(Mars.RAW_PLATINUM.get(), 1 + random.nextInt(3));
            return new ItemStack(Mars.RAW_TUNGSTEN.get(), 2 + random.nextInt(3));
        }
        if (roll < core) return new ItemStack(Mars.CORE_FRAGMENT.get());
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
