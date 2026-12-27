package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Обломок Земли: оплавленная корка, а внутри кусок знакомого мира. */
public final class EarthFragment {
    /** Лес, деревня, ферма, море, шахта, вишнёвая роща. */
    public static final int VARIANTS = 6;

    /** Блок, которым обломок выглядит в полёте. */
    public static BlockState face(int variant, int part) {
        return switch (Math.floorMod(variant, VARIANTS)) {
            case 0 -> pick(part, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
            case 1 -> pick(part, Blocks.COBBLESTONE, Blocks.OAK_PLANKS, Blocks.DIRT_PATH, Blocks.STONE_BRICKS);
            case 2 -> pick(part, Blocks.DIRT, Blocks.HAY_BLOCK, Blocks.GRASS_BLOCK, Blocks.OAK_PLANKS);
            case 3 -> pick(part, Blocks.SAND, Blocks.PRISMARINE, Blocks.CLAY, Blocks.PACKED_ICE);
            case 4 -> pick(part, Blocks.STONE, Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.DEEPSLATE);
            default -> pick(part, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES);
        };
    }

    private static BlockState pick(int part, Block... blocks) {
        return blocks[Math.floorMod(part, blocks.length)].defaultBlockState();
    }

    static boolean build(WorldGenLevel level, RandomSource random, BlockPos pos, int variant, boolean old) {
        if (!MarsFeatures.ground(level.getBlockState(pos.below()))) return false;
        if (old && !MarsFeatures.crater(level, random, pos, 7)) return false;
        BlockPos centre = new BlockPos(pos.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()), pos.getZ());
        if (!old) centre = pos;
        fill(level, random, centre, variant, old);
        return true;
    }

    /** Тело обломка радиусом 3 с сундуком в середине. */
    static void fill(WorldGenLevel level, RandomSource random, BlockPos centre, int variant, boolean old) {
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-4, -2, -4), centre.offset(4, 3, 4))) {
            double dx = p.getX() - centre.getX(), dy = (p.getY() - centre.getY()) * 1.25, dz = p.getZ() - centre.getZ();
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz) + random.nextDouble() * 0.8;
            if (d > 3.9) continue;
            BlockState state;
            if (d > 3.1) state = random.nextInt(old ? 40 : 6) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : random.nextInt(3) == 0 ? face(variant, random.nextInt(4)) : Mars.CRUST.get().defaultBlockState();
            else state = face(variant, random.nextInt(4));
            if (state.hasProperty(LeavesBlock.PERSISTENT)) state = state.setValue(LeavesBlock.PERSISTENT, true);
            level.setBlock(p, state, 2);
        }
        // верх остаётся живым: трава, дерево или хижина
        BlockPos top = centre.above(3);
        boolean wood = variant == 0 || variant == 5;
        if (wood) {
            Block log = variant == 0 ? Blocks.OAK_LOG : Blocks.CHERRY_LOG, leaves = variant == 0 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES;
            int height = 3 + random.nextInt(2);
            for (int y = 0; y < height; y++) level.setBlock(top.above(y), log.defaultBlockState(), 2);
            if (!old) for (BlockPos p : BlockPos.betweenClosed(top.offset(-2, height - 2, -2), top.offset(2, height + 1, 2))) {
                if (p.distSqr(top.above(height - 1)) < 5.5 && level.isEmptyBlock(p) && random.nextInt(5) > 0) level.setBlock(p, leaves.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 2);
            }
        } else if (variant == 1) {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if ((x != 0 || z != 0) && random.nextInt(3) > 0) for (int y = 0; y < 1 + random.nextInt(2); y++) level.setBlock(top.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 2);
        }
        // проход к сундуку
        level.setBlock(centre, Blocks.CHEST.defaultBlockState(), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, centre, ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/earth_fragment")));
        int sx = random.nextBoolean() ? 1 : -1;
        level.setBlock(centre.above(), Blocks.AIR.defaultBlockState(), 2);
        for (int k = 1; k <= 5; k++) for (int y = 0; y <= 1; y++) if (MarsFeatures.ground(level.getBlockState(centre.offset(sx * k, y, 0))) || k <= 4) level.setBlock(centre.offset(sx * k, y, 0), Blocks.AIR.defaultBlockState(), 2);
    }
}
