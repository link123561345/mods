package dev.holyalt.pocketsun.landing;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Форма ракеты из обычных блоков игры. */
final class RocketShape {
    public static final int HEIGHT = 24;

    /**
     * Блок ракеты в точке относительно основания; null - вне корпуса. stage от 0 до 4, landed - стоит на земле:
     * тогда открыт люк, выдвинут трап и видны повреждения.
     */
    public static BlockState part(int stage, int x, int h, int z, boolean landed) {
        BlockState air = Blocks.AIR.defaultBlockState();
        if (landed && z == 0 && h < 3 && x == h - 6) return Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.EAST);
        if (landed && z == 0 && (x == -4 && h < 2 || x == -5 && h == 0)) return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        double r = h < 2 ? 1.6 + h * 0.5 : h < 17 ? 3.2 : 3.2 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 17) / 7.0, 2)));
        if (h < 6 && (x > 0 && z == 0 || x == 0) && d > 3.5 && d <= 4.2 + (h < 4 ? 0.5 : 0)) return stage > 0 || !landed ? Blocks.ORANGE_CONCRETE.defaultBlockState() : h < 3 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : null;
        if (d > r + 0.3) return null;
        boolean deck = h == 2 || h == 9 || h == 14;
        if (d <= r - 0.9 && !deck) return (h == 8 || h == 13) && x == 0 && z == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : air;
        int roll = Math.floorMod((x * 73428767 ^ h * 9122831 ^ z * 4384243) * 1274126177 >>> 9, 100);
        if (h < 2) return (landed && stage < 3 && roll < 55 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_BASALT).defaultBlockState();
        if (z == 0 && x < -2 && (h == 3 || h == 4)) return landed ? air : Blocks.YELLOW_CONCRETE.defaultBlockState();
        // обгоревшие и сорванные листы обшивки
        if (landed && stage == 0 && !deck && h > 4 && roll < 26) return roll < 15 ? air : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        if (h >= 17) return Blocks.ORANGE_CONCRETE.defaultBlockState();
        if ((h == 11 || h == 12) && (x == 0 || z == 0)) return landed && stage < 2 ? air : Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        if (deck) return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        if (h == 7 || h == 15) return Blocks.ORANGE_CONCRETE.defaultBlockState();
        if (h == 5) return Blocks.YELLOW_CONCRETE.defaultBlockState();
        return Blocks.WHITE_CONCRETE.defaultBlockState();
    }
}
