package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.mars.Ruins.Piece;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Второе поколение подземелий: обсерватория, ледяной склеп, шахта и цитадель. */
final class Depths {
    private static Block get(String name) {
        return BuiltInRegistries.BLOCK.get(Mars.id(name));
    }

    private static Block pick(Piece p, int x, int y, int z, Block main, Block rare, double share) {
        return p.chance(x, y, z) < share ? rare : main;
    }

    private static BlockState stairs(String name, Direction facing) {
        return get(name).defaultBlockState().setValue(StairBlock.FACING, facing);
    }

    private static void lantern(Piece p, int x, int y, int z) {
        p.put(x, y, z, Mars.ANCIENT_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    /** Фундамент до земли, чтобы постройка не висела. */
    private static void base(Piece p, int x, int z, int deep, Block block) {
        for (int y = -1; y >= -deep; y--) if (y >= -2 || !p.at(x, y, z).isSolid()) p.put(x, y, z, block);
    }

    /** Вместо столба посередине лестницы - подъёмник: он идёт до самого дна и на два блока выше входа. */
    static void lift(Piece p, int cx, int cz, int top, int bottom) {
        for (int y = bottom; y <= top; y++) p.put(cx, y, cz, Mars.LIFT.get().defaultBlockState());
        for (int y = top + 1; y <= top + 5; y++) p.put(cx, y, cz, Mars.LIFT.get().defaultBlockState().setValue(Lift.BEAM, true));
        p.put(cx, bottom - 1, cz, Mars.HULL_LIGHT.get());
    }

    /** Винтовая лестница в колодце 5x5. */
    private static void well(Piece p, int cx, int cz, int top, int bottom, Block wall, String slab) {
        int[][] ring = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        for (int y = top; y > bottom; y--) {
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++) {
                    boolean shell = Math.abs(x) == 2 || Math.abs(z) == 2;
                    if (shell && y < top && y > bottom + 4) p.put(cx + x, y, cz + z, wall);
                    else if (!shell) p.put(cx + x, y, cz + z, x == 0 && z == 0 ? wall : Blocks.AIR);
                }
            int[] s = ring[Math.floorMod(-y, 8)], n = ring[Math.floorMod(-y + 1, 8)];
            p.put(cx + s[0], y, cz + s[1], wall);
            p.put(cx + n[0], y, cz + n[1], get(slab));
        }
    }

    /** Закрытая сокровищница: комната, куда ведёт шахта под печатями. */
    private static void vault(Piece p, int cx, int floor, int cz, Block wall, Block mark, String loot) {
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++)
                for (int y = 0; y <= 5; y++) {
                    boolean shell = Math.abs(x) == 4 || Math.abs(z) == 4 || y == 0 || y == 5;
                    p.put(cx + x, floor + y, cz + z, !shell ? Blocks.AIR : y == 0 && (x + z & 1) == 0 ? mark : wall);
                }
        for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            p.put(cx + c[0], floor + 1, cz + c[1], mark);
            lantern(p, cx + c[0], floor + 4, cz + c[1]);
        }
        p.chest(cx - 3, floor + 1, cz, Direction.EAST, loot);
        p.chest(cx + 3, floor + 1, cz, Direction.WEST, loot);
        p.urns(cx, floor + 1, cz + 3);
        p.urns(cx - 1, floor + 1, cz + 3);
        p.urns(cx + 1, floor + 1, cz + 3);
    }

    // ---------------------------------------------------------------- обсерватория
    static void observatory(Piece p) {
        Block brick = Mars.PALE_BRICKS.get(), dark = Mars.POLISHED_BASALT.get(), map = Mars.STAR_MAP.get();
        for (int x = -9; x <= 9; x++)
            for (int z = -9; z <= 9; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 9.4) continue;
                base(p, x, z, 10, Mars.COBBLE.get());
                p.put(x, 0, z, d > 7.6 ? dark : pick(p, x, 0, z, brick, Mars.PALE.get(), 0.2));
                double angle = Math.atan2(z, x);
                for (int y = 1; y <= 27; y++) {
                    double r = y <= 17 ? 7.4 : 8.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 17) / 9.0, 2)));
                    boolean rim = y == 8 || y == 16 || y == 17;
                    if (d > r + (rim ? 1 : 0)) {
                        if (y < 10 && d < 9.4 && !p.at(x, y, z).isAir()) p.put(x, y, z, Blocks.AIR);
                        continue;
                    }
                    boolean shell = d > r - 1.1;
                    if (y > 17) {
                        // купол из звёздного стекла со щелью для телескопа
                        boolean slit = Math.abs(z) <= 1 && x > 0;
                        boolean rib = Math.floorMod((int) Math.round(angle / Math.PI * 4), 2) == 0 && Math.abs(Math.sin(angle * 4)) < 0.22;
                        p.put(x, y, z, !shell ? Blocks.AIR : slit ? Blocks.AIR : rib ? Mars.ANCIENT_METAL.get() : Mars.STAR_GLASS.get());
                    } else if (shell) {
                        boolean window = (y % 8 == 4 || y % 8 == 5) && Math.abs(Math.sin(angle * 4)) < 0.2;
                        p.put(x, y, z, rim ? dark : window ? Mars.STAR_GLASS.get() : pick(p, x, y, z, brick, Mars.PALE.get(), 0.12));
                    } else if (y == 8 || y == 16) p.put(x, y, z, d < 2.5 ? map : pick(p, x, y, z, brick, dark, 0.15));
                    else p.put(x, y, z, Blocks.AIR);
                }
            }
        // лестница вдоль стены: полублоки, поэтому подниматься можно не прыгая
        for (int h = 1; h <= 32; h++) {
            double turn = h * 0.21;
            int y = (h + 1) / 2;
            for (int x = -6; x <= 6; x++)
                for (int z = -6; z <= 6; z++) {
                    double d = Math.sqrt(x * x + z * z), off = Math.atan2(z, x) - turn;
                    off = Math.abs(off - Math.round(off / (2 * Math.PI)) * 2 * Math.PI);
                    if (d < 4 || d > 6.4 || off > 0.17) continue;
                    p.put(x, y, z, get("pale_brick_slab").defaultBlockState().setValue(SlabBlock.TYPE, h % 2 == 1 ? SlabType.BOTTOM : SlabType.TOP));
                    for (int up = 1; up <= 3; up++) if (y + up <= 17) p.put(x, y + up, z, Blocks.AIR);
                }
        }
        // вход
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) for (int z = -9; z <= -6; z++) p.put(x, y, z, Blocks.AIR);
        for (int x : new int[]{-2, 2}) for (int y = 1; y <= 4; y++) p.put(x, y, -8, y == 4 ? Mars.SUN_LAMP.get() : dark);
        // библиотека
        for (int[] c : new int[][]{{-3, -2}, {-3, 2}, {3, -2}, {3, 2}, {-3, 0}}) for (int y = 9; y <= 11; y++) p.put(c[0], y, c[1], p.chance(c[0], y, c[1]) < 0.7 ? Blocks.BOOKSHELF : map);
        p.spawner(0, 9, 0, Mars.WISP.get());
        p.chest(2, 9, 0, Direction.WEST, "observatory");
        lantern(p, 0, 15, 0);
        lantern(p, 0, 7, 0);
        // телескоп смотрит в щель купола
        for (int k = -2; k <= 6; k++) {
            int y = 18 + (k + 2) / 2;
            p.put(k, y, 0, k == 6 ? Mars.STAR_GLASS.get() : Mars.ANCIENT_METAL.get());
            if (k > 1) p.put(k, y + 1, 0, Mars.ANCIENT_METAL.get());
        }
        p.put(0, 17, 0, Mars.STONE_PILLAR.get());
        p.put(0, 18, 0, Mars.STONE_PILLAR.get());
        p.chest(-3, 17, 0, Direction.EAST, "seal_key");
        // под печатью в полу - хранилище
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) p.put(x, 0, z, Mars.SEAL.get());
        vault(p, 0, -9, 0, dark, map, "observatory_vault");
        for (int y = -4; y < 0; y++)
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++) p.put(x, y, z, Math.abs(x) == 2 || Math.abs(z) == 2 ? dark : Blocks.AIR);
        for (int y = -8; y < 0; y++) {
            p.put(0, y, 2, dark);
            p.put(0, y, 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
    }

    // ---------------------------------------------------------------- ледяной склеп
    static void frost(Piece p) {
        Block brick = Mars.ICE_BRICKS.get(), carved = Mars.CARVED_ICE.get(), pillar = Mars.FROST_PILLAR.get();
        int floor = -20;
        // портал из ледяных клыков
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++) {
                base(p, x, z, 6, Blocks.PACKED_ICE);
                p.put(x, 0, z, pick(p, x, 0, z, brick, Blocks.PACKED_ICE, 0.3));
                for (int y = 1; y <= 9; y++) if (!p.at(x, y, z).isAir()) p.put(x, y, z, Blocks.AIR);
            }
        for (int[] c : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            int tall = 5 + (int) (p.chance(c[0], 1, c[1]) * 4);
            for (int y = 1; y <= tall; y++) p.put(c[0] + (y > 4 ? -Integer.signum(c[0]) : 0), y, c[1] + (y > 4 ? -Integer.signum(c[1]) : 0), y == tall ? carved : pillar);
        }
        // главный зал
        for (int x = -13; x <= 13; x++)
            for (int z = -13; z <= 13; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 13.4) continue;
                int top = (int) Math.round(4 + 6 * Math.sqrt(Math.max(0, 1 - d * d / 180)));
                for (int y = 0; y <= top + 1; y++) {
                    boolean shell = d > 12.2 || y == 0 || y > top;
                    p.put(x, floor + y, z, !shell ? Blocks.AIR : y == 0 ? (d < 3.4 ? carved : d < 9 && p.chance(x, 1, z) < 0.6 ? Blocks.BLUE_ICE : brick) : pick(p, x, y, z, brick, Blocks.PACKED_ICE, 0.35));
                }
                // сосульки
                if (d < 11 && p.chance(x, 77, z) < 0.09) for (int y = 0; y < 1 + (int) (p.chance(x, 78, z) * 3); y++) p.put(x, floor + top - y, z, Blocks.PACKED_ICE);
                // рыхлый снег проваливается
                if (d > 4 && d < 11 && p.chance(Math.floorDiv(x, 2), 79, Math.floorDiv(z, 2)) < 0.10) {
                    p.put(x, floor, z, Blocks.POWDER_SNOW);
                    p.put(x, floor - 1, z, Blocks.POWDER_SNOW);
                    p.put(x, floor - 2, z, brick);
                }
            }
        for (int k = 0; k < 8; k++) {
            int x = (int) Math.round(Math.cos(k * Math.PI / 4 + 0.39) * 8), z = (int) Math.round(Math.sin(k * Math.PI / 4 + 0.39) * 8);
            for (int y = 1; y <= 8; y++) p.put(x, floor + y, z, y == 3 ? carved : pillar);
        }
        // предшественники, уснувшие во льду
        for (int s = -4; s <= 4; s += 2) p.put(s, floor + 1, 10, Mars.SARCOPHAGUS.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        well(p, 0, 0, 0, floor + 9, brick, "ice_brick_slab");
        // из колодца падают на снег в центре зала
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            for (int y = 1; y <= 9; y++) p.put(x, floor + y, z, Blocks.AIR);
            p.put(x, floor, z, Blocks.SNOW_BLOCK);
            p.put(x, floor + 1, z, Blocks.POWDER_SNOW);
        }
        for (int y = 1; y <= 9; y++) {
            p.put(0, floor + y, 3, pillar);
            p.put(0, floor + y, 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        p.put(0, floor + 10, 2, Blocks.AIR);
        p.put(0, floor + 10, 1, Blocks.AIR);
        lift(p, 0, 0, 2, floor + 1);
        p.spawner(-6, floor + 1, 6, Mars.WISP.get());
        p.spawner(6, floor + 1, 6, Mars.SENTINEL.get());
        // боковые кельи
        for (int s : new int[]{-1, 1}) {
            for (int x = 12; x <= 19; x++)
                for (int z = -3; z <= 3; z++)
                    for (int y = 0; y <= 5; y++) {
                        boolean shell = x > 18 || Math.abs(z) == 3 || y == 0 || y == 5;
                        if (x == 12 && !(Math.abs(z) < 2 && y > 0 && y < 4)) continue;
                        p.put(s * x, floor + y, z, shell ? brick : Blocks.AIR);
                    }
            p.put(s * 15, floor + 4, 0, Mars.STAR_GLASS.get());
        }
        p.chest(-17, floor + 1, 0, Direction.EAST, "seal_key");
        p.chest(17, floor + 1, 0, Direction.WEST, "frost_crypt");
        p.spawner(16, floor + 1, 2, Mars.WISP.get());
        // печать на севере, за ней усыпальница
        for (int z = -14; z <= -12; z++)
            for (int x = -2; x <= 2; x++)
                for (int y = 0; y <= 4; y++) p.put(x, floor + y, z, Math.abs(x) == 2 || y == 0 || y == 4 ? carved : z == -13 ? Mars.SEAL.get() : Blocks.AIR);
        vault(p, 0, floor, -18, brick, carved, "frost_vault");
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) p.put(x, floor + y, -14, Blocks.AIR);
        for (int x = -2; x <= 2; x++) for (int z = -10; z <= -6; z++) p.put(x, floor, z, carved);
        for (int k = 0; k < 8; k++) lantern(p, (int) Math.round(Math.cos(k * Math.PI / 4) * 6), floor + 9, (int) Math.round(Math.sin(k * Math.PI / 4) * 6));
        p.guardian(0, floor + 1, -8);
    }

    // ---------------------------------------------------------------- шахта
    private static void beam(Piece p, int x, int y, int z, boolean alongX) {
        BlockState post = Mars.MINE_BEAM.get().defaultBlockState(), top = post.setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.Z : Direction.Axis.X);
        for (int s = -2; s <= 2; s++) {
            int px = alongX ? x : x + s, pz = alongX ? z + s : z;
            if (Math.abs(s) == 2) for (int h = 1; h <= 3; h++) p.put(px, y + h, pz, post);
            p.put(px, y + 4, pz, top);
        }
        if (p.chance(x, 40, z) < 0.55) lantern(p, x, y + 3, z);
    }

    private static final String[] VEINS = {"hematite_ore", "mars_coal_ore", "mars_copper_ore", "titanium_ore", "mars_gold_ore", "mars_lapis_ore", "impact_diamond_ore", "helium_ore"};

    private static void tunnel(Piece p, int x0, int y, int z0, int length, int dx, int dz) {
        boolean along = dx != 0;
        for (int k = 0; k <= length; k++) {
            int cx = x0 + dx * k, cz = z0 + dz * k;
            for (int s = -3; s <= 3; s++)
                for (int h = -1; h <= 5; h++) {
                    int px = along ? cx : cx + s, pz = along ? cz + s : cz;
                    boolean open = Math.abs(s) <= 2 && h >= 1 && h <= 4 && (Math.abs(s) < 2 || p.chance(px, h, pz) < 0.75);
                    if (open) p.put(px, y + h, pz, p.chance(px, h + 9, pz) < 0.025 ? Blocks.COBWEB : Blocks.AIR);
                    else if (h == 0 && Math.abs(s) <= 2) p.put(px, y, pz, p.chance(px, 3, pz) < 0.3 ? Mars.COBBLE.get() : Mars.STONE.get());
                    else if (p.chance(px, h + 20, pz) < 0.045 && p.at(px, y + h, pz).isSolid()) p.put(px, y + h, pz, get(VEINS[(int) (Math.pow(p.chance(px, h + 30, pz), 1.6) * VEINS.length)]));
                    else if (!p.at(px, y + h, pz).isSolid()) p.put(px, y + h, pz, Mars.STONE.get());
                }
            if (k % 5 == 2) beam(p, cx, y, cz, along);
            else if (p.chance(cx, 50, cz) < 0.75) p.put(cx, y + 1, cz, Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE, along ? net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST : net.minecraft.world.level.block.state.properties.RailShape.NORTH_SOUTH));
        }
    }

    private static void reopen(Piece p, int x0, int y, int z0, int length, int dx, int dz) {
        for (int k = 0; k <= length; k++)
            for (int s = -1; s <= 1; s++)
                for (int h = 1; h <= 3; h++) {
                    int x = x0 + dx * k + (dx == 0 ? s : 0), z = z0 + dz * k + (dz == 0 ? s : 0);
                    Block block = p.at(x, y + h, z).getBlock();
                    if (block != Mars.MINE_BEAM.get() && block != Mars.ANCIENT_LANTERN.get() && p.at(x, y + h, z).isSolid()) p.put(x, y + h, z, Blocks.AIR);
                }
    }

    static void mine(Piece p) {
        int floor = -30;
        // навес над стволом
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++) {
                base(p, x, z, 6, Mars.COBBLE.get());
                p.put(x, 0, z, pick(p, x, 0, z, Mars.HULL_TILES.get(), Mars.COBBLE.get(), 0.3));
                for (int y = 1; y <= 7; y++) p.put(x, y, z, y == 6 && Math.abs(x) <= 4 && Math.abs(z) <= 4 && p.chance(x, 6, z) > 0.15 ? Mars.HULL.get() : Blocks.AIR);
            }
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-4, 4}) for (int y = 1; y <= 5; y++) p.put(x, y, z, Mars.MINE_BEAM.get());
        for (int x : new int[]{-3, 3}) lantern(p, x, 5, 0);
        // лабиринт выработок: ствол, четыре штрека, из каждого по два забоя
        for (int s : new int[]{-1, 1}) {
            tunnel(p, 0, floor, 0, 26, s, 0);
            tunnel(p, 0, floor, 0, 26, 0, s);
            for (int t : new int[]{-1, 1}) {
                tunnel(p, s * 13, floor, 0, 15, 0, t);
                tunnel(p, 0, floor, s * 22, 14, t, 0);
            }
        }
        // стенки боковых ходов не должны перегораживать главные
        for (int s : new int[]{-1, 1}) {
            reopen(p, 0, floor, 0, 26, s, 0);
            reopen(p, 0, floor, 0, 26, 0, s);
            for (int t : new int[]{-1, 1}) {
                reopen(p, s * 13, floor, 0, 15, 0, t);
                reopen(p, 0, floor, s * 22, 14, t, 0);
            }
        }
        // бригадный зал у ствола
        for (int x = -6; x <= 6; x++)
            for (int z = -6; z <= 6; z++)
                for (int y = 0; y <= 7; y++) {
                    boolean corner = Math.abs(x) == 6 && Math.abs(z) == 6;
                    if (y == 0) p.put(x, floor, z, pick(p, x, 0, z, Mars.HULL_TILES.get(), Mars.COBBLE.get(), 0.4));
                    else if (y == 7 || corner) p.put(x, floor + y, z, corner ? Mars.MINE_BEAM.get() : Mars.STONE.get());
                    else p.put(x, floor + y, z, Blocks.AIR);
                }
        well(p, 0, 0, 0, floor, Mars.BRICKS.get(), "mars_brick_slab");
        lift(p, 0, 0, 2, floor + 1);
        for (int[] c : new int[][]{{-5, -5}, {5, 5}, {-5, 5}, {5, -5}}) lantern(p, c[0], floor + 6, c[1]);
        p.put(5, floor + 1, 3, Blocks.SMITHING_TABLE);
        p.put(5, floor + 1, 4, Blocks.BLAST_FURNACE);
        p.chest(-5, floor + 1, 3, Direction.EAST, "mine");
        // забои
        int[][] ends = {{26, 0}, {-26, 0}, {0, 26}, {0, -26}};
        for (int k = 0; k < 4; k++) {
            int x = ends[k][0], z = ends[k][1];
            for (int a = -4; a <= 4; a++)
                for (int b = -4; b <= 4; b++)
                    for (int h = 0; h <= 6; h++) {
                        double d = Math.sqrt(a * a + b * b + Math.pow(Math.max(0, h - 1) * 0.9, 2));
                        if (d < 4 && h > 0) p.put(x + a, floor + h, z + b, Blocks.AIR);
                        else if (d < 5.2) p.put(x + a, floor + h, z + b, p.chance(x + a, h, z + b) < 0.16 ? get(VEINS[(k + (int) (p.chance(x + a, h + 60, z + b) * 3)) % VEINS.length]) : Mars.STONE.get());
                    }
            p.chest(x, floor + 1, z, Direction.NORTH, k == 0 ? "mine_deep" : "mine");
            p.spawner(x + 1, floor + 1, z + 1, Mars.CRAWLER.get());
        }
        // затопленный лавой забой
        for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(a) + Math.abs(b) < 4 && a != 0) p.put(a, floor, -26 + b, Blocks.LAVA);
    }

    // ---------------------------------------------------------------- цитадель
    static void citadel(Piece p) {
        Block brick = Mars.BASALT_BRICKS.get(), smooth = Mars.POLISHED_BASALT.get(), metal = Mars.ANCIENT_METAL.get();
        for (int x = -21; x <= 21; x++)
            for (int z = -21; z <= 21; z++) {
                int far = Math.max(Math.abs(x), Math.abs(z));
                boolean tower = Math.pow(Math.abs(x) - 17, 2) + Math.pow(Math.abs(z) - 17, 2) <= 18.5;
                if (far > 18 && !tower) continue;
                base(p, x, z, 11, Mars.BASALT.get());
                p.put(x, 0, z, far < 17 && !tower ? p.chance(x, 0, z) < 0.35 ? Mars.COBBLE.get() : Mars.REGOLITH.get() : smooth);
                for (int y = 1; y <= 14; y++) if (!p.at(x, y, z).isAir()) p.put(x, y, z, Blocks.AIR);
                // стены с зубцами
                if (far >= 17 && !tower) for (int y = 1; y <= 8; y++) {
                    if (y == 7 && far == 17) continue;
                    if (y == 8 && (far == 17 || (x + z & 1) == 0)) continue;
                    p.put(x, y, z, y == 4 && (x + z) % 6 == 0 ? Mars.RUNE_BLOCK.get() : pick(p, x, y, z, brick, Mars.BASALT.get(), 0.15));
                }
            }
        // башни
        for (int sx : new int[]{-1, 1})
            for (int sz : new int[]{-1, 1}) {
                int cx = sx * 17, cz = sz * 17;
                for (int x = -4; x <= 4; x++)
                    for (int z = -4; z <= 4; z++) {
                        double d = Math.sqrt(x * x + z * z);
                        if (d > 4.35) continue;
                        for (int y = 1; y <= 13; y++) {
                            boolean shell = d > 3.2;
                            if (y == 13 && (!shell || (x + z & 1) == 0)) continue;
                            boolean slot = shell && (y == 5 || y == 10) && (x == 0 || z == 0);
                            p.put(cx + x, y, cz + z, slot ? Mars.ANCIENT_BARS.get() : shell ? pick(p, cx + x, y, cz + z, brick, smooth, 0.12) : y == 6 || y == 12 ? smooth : Blocks.AIR);
                        }
                    }
                // дверь во двор и лестница
                for (int a = 2; a <= 4; a++) for (int b = 2; b <= 4; b++) for (int y = 0; y <= 3; y++) p.put(cx - sx * a, y, cz - sz * b, y == 0 ? smooth : Blocks.AIR);
                for (int y = 1; y <= 12; y++) p.put(cx, y, cz + sz * 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, sz > 0 ? Direction.NORTH : Direction.SOUTH));
                for (int y = 1; y <= 12; y++) p.put(cx, y, cz + sz * 3, brick);
                lantern(p, cx, 5, cz);
                p.put(cx, 13, cz, Mars.SUN_LAMP.get());
                if (sx > 0 && sz > 0) p.chest(cx + 2, 7, cz, Direction.WEST, "seal_key");
                else p.chest(cx + sx * 2, 7, cz, sx > 0 ? Direction.WEST : Direction.EAST, "citadel");
                if (sx * sz < 0) p.spawner(cx, 7, cz - sz, Mars.SENTINEL.get());
            }
        // ворота на севере: решётка поднята наполовину
        for (int x = -3; x <= 3; x++)
            for (int z = -19; z <= -16; z++)
                for (int y = 1; y <= 9; y++) {
                    boolean side = Math.abs(x) == 3;
                    if (y <= 5 && !side) p.put(x, y, z, y >= 4 && z == -18 ? Mars.ANCIENT_BARS.get() : Blocks.AIR);
                    else if (y <= 8 || (x & 1) != 0) p.put(x, y, z, side && y == 3 && z == -19 ? Mars.SUN_LAMP.get() : z == -19 || side ? metal : brick);
                }
        for (int z = -22; z <= -8; z++) for (int x = -1; x <= 1; x++) if (z >= -21) p.put(x, 0, z, Mars.ANCIENT_TILE.get());
        // донжон: тронный зал, над ним арсенал
        for (int x = -9; x <= 9; x++)
            for (int z = -7; z <= 11; z++) {
                int far = Math.max(Math.abs(x), Math.abs(z - 2));
                boolean corner = Math.abs(x) >= 8 && Math.abs(z - 2) >= 8;
                for (int y = 0; y <= 16; y++) {
                    boolean shell = far == 9, floor = y == 0 || y == 9;
                    if (y > 14 && !(shell && (corner || (x + z & 1) == 0 && y == 15))) continue;
                    boolean window = shell && (y == 5 || y == 6 || y == 12) && (Math.abs(x) == 5 || Math.abs(z - 2) == 5);
                    p.put(x, y, z, window ? Mars.STAR_GLASS.get() : shell ? corner ? metal : pick(p, x, y, z, brick, smooth, 0.1) : floor || y == 14 ? y == 0 && Math.abs(x) <= 1 ? Mars.ANCIENT_TILE.get() : smooth : Blocks.AIR);
                }
            }
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 4; y++) p.put(x, y, -7, Blocks.AIR);
        for (int z = -4; z <= 8; z += 4) for (int x : new int[]{-5, 5}) {
            for (int y = 1; y <= 8; y++) p.put(x, y, z, y == 4 ? Mars.RUNE_BLOCK.get() : Mars.STONE_PILLAR.get());
            lantern(p, x + (x > 0 ? -2 : 2), 8, z);
        }
        // трон
        for (int x = -3; x <= 3; x++) for (int z = 8; z <= 10; z++) p.put(x, 1, z, z == 8 ? stairs("polished_mars_basalt_stairs", Direction.SOUTH) : smooth.defaultBlockState());
        p.put(0, 2, 10, stairs("ancient_metal_stairs", Direction.SOUTH));
        for (int y = 3; y <= 5; y++) p.put(0, y, 10, y == 5 ? Mars.SUN_LAMP.get() : metal);
        for (int x : new int[]{-1, 1}) p.put(x, 2, 10, get("ancient_metal_wall"));
        p.guardian(0, 2, 7);
        // лестница в арсенал
        for (int y = 1; y <= 9; y++) p.put(-8, y, 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
        p.chest(6, 10, 2, Direction.WEST, "citadel");
        p.chest(6, 10, 5, Direction.WEST, "citadel");
        p.spawner(0, 10, 2, Mars.SENTINEL.get());
        for (int z = -4; z <= 8; z += 3) p.urns(7, 10, z);
        lantern(p, 0, 13, 0);
        lantern(p, 0, 13, 6);
        // под печатями у трона сокровищница
        for (int x = -1; x <= 1; x++) for (int z = 2; z <= 4; z++) p.put(x, 0, z, Mars.SEAL.get());
        vault(p, 0, -10, 3, brick, metal, "citadel_vault");
        for (int y = -5; y < 0; y++)
            for (int x = -2; x <= 2; x++)
                for (int z = 1; z <= 5; z++) p.put(x, y, z, Math.abs(x) == 2 || z == 1 || z == 5 ? brick : Blocks.AIR);
        for (int y = -9; y < 0; y++) {
            p.put(0, y, 5, brick);
            p.put(0, y, 4, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
    }
}
