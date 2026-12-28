package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Детали ландшафта. Всё укладывается в 16 блоков от начала, как требует генератор. */
public final class MarsFeatures {
    public interface Builder {
        boolean place(WorldGenLevel level, RandomSource random, BlockPos pos);
    }

    public static class CodeFeature extends Feature<NoneFeatureConfiguration> {
        private final Builder builder;

        public CodeFeature(Codec<NoneFeatureConfiguration> codec, Builder builder) {
            super(codec);
            this.builder = builder;
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            return builder.place(context.level(), context.random(), context.origin());
        }
    }

    static boolean ground(BlockState state) {
        return state.is(Mars.GROUND) || state.is(Blocks.SNOW_BLOCK);
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private static int top(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
    }

    /** Чаша с валом по краю и оплавленным дном. */
    static boolean crater(WorldGenLevel level, RandomSource random, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int out = radius + 3, base = 0, n = 0;
        for (int a = 0; a < 8; a++) {
            base += top(level, pos.getX() + (int) (Math.cos(a * Math.PI / 4) * radius), pos.getZ() + (int) (Math.sin(a * Math.PI / 4) * radius));
            n++;
        }
        base /= n;
        if (Math.abs(base - pos.getY()) > 6) return false;
        double depth = radius * 0.42;
        for (int dx = -out; dx <= out; dx++) {
            for (int dz = -out; dz <= out; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.7;
                if (d > out) continue;
                int x = pos.getX() + dx, z = pos.getZ() + dz, surface = top(level, x, z);
                BlockState skin = level.getBlockState(at.set(x, surface - 1, z));
                if (!ground(skin)) continue;
                double f = d / radius;
                // парабола внутри, затухающий вал снаружи
                int want = (int) Math.round(f < 1 ? base - depth * (1 - f * f) + 1.6 * f * f : surface + 1.8 * (1 - (d - radius) / 3));
                for (int y = surface - 1; y >= want; y--) set(level, at.set(x, y, z), Blocks.AIR.defaultBlockState());
                if (f < 1) {
                    BlockState floor = f < 0.35 && random.nextInt(3) > 0 ? Mars.CRUST.get().defaultBlockState() : random.nextInt(4) == 0 ? Mars.BASALT.get().defaultBlockState() : Mars.COBBLE.get().defaultBlockState();
                    if (want <= surface) set(level, at.set(x, want - 1, z), floor);
                } else {
                    for (int y = surface; y < want; y++) set(level, at.set(x, y, z), skin.is(Mars.LICHEN.get()) ? Mars.REGOLITH.get().defaultBlockState() : skin);
                }
            }
        }
        // в центре крупных кратеров - осколок
        if (radius > 9) {
            int y = top(level, pos.getX(), pos.getZ());
            blob(level, random, new BlockPos(pos.getX(), Math.min(y, (int) (base - depth) + 1), pos.getZ()), 2, Mars.CRUST.get().defaultBlockState(), Mars.HEMATITE.get().defaultBlockState());
        }
        return true;
    }

    /** Валун из той породы, на которой лежит. */
    static boolean moonRock(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        boolean phobos = level.getBlockState(pos.below()).is(Mars.PHOBOS_REGOLITH.get()) || level.getBlockState(pos.below()).is(Mars.PHOBOS_STONE.get());
        int r = random.nextInt(9) == 0 ? 3 : 1 + random.nextInt(2);
        BlockState main = (phobos ? Mars.PHOBOS_STONE : random.nextInt(3) == 0 ? Mars.DEIMOS_SLATE : Mars.CHONDRITE).get().defaultBlockState();
        blob(level, random, pos.above(random.nextInt(2) - 1), r, main, (phobos ? Mars.PHOBOS_REGOLITH : Mars.DEIMOS_STONE).get().defaultBlockState());
        return true;
    }

    private static void blob(WorldGenLevel level, RandomSource random, BlockPos pos, int r, BlockState main, BlockState rare) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
            if (p.distSqr(pos) <= r * r + random.nextInt(2)) set(level, p, random.nextInt(6) == 0 ? rare : main);
        }
    }

    static boolean boulder(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        BlockState main = random.nextBoolean() ? Mars.BASALT.get().defaultBlockState() : Mars.STONE.get().defaultBlockState();
        BlockPos at = pos;
        for (int i = 0; i < 2 + random.nextInt(2); i++) {
            blob(level, random, at, 1 + random.nextInt(2), main, Mars.COBBLE.get().defaultBlockState());
            BlockPos next = at.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            at = new BlockPos(next.getX(), top(level, next.getX(), next.getZ()), next.getZ());
        }
        return true;
    }

    /** Каменный столб со слоями и широкой шапкой. */
    static boolean hoodoo(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        for (int k = 0, count = 1 + random.nextInt(4); k < count; k++) {
            int x = pos.getX() + random.nextInt(11) - 5, z = pos.getZ() + random.nextInt(11) - 5, y0 = top(level, x, z);
            if (Math.abs(y0 - pos.getY()) > 5) continue;
            int height = 5 + random.nextInt(9);
            double lean = random.nextDouble() * 0.5;
            for (int y = -2; y < height; y++) {
                double f = y / (double) height;
                double r = y >= height - 2 ? 2.2 : 1.9 - 1.1 * Math.sin(Math.max(0, f) * Math.PI) + lean * 0.4;
                BlockState layer = switch ((y0 + y) % 7) {
                    case 0, 1 -> Mars.PALE.get().defaultBlockState();
                    case 3, 4 -> Mars.OCHRE.get().defaultBlockState();
                    default -> Mars.STONE.get().defaultBlockState();
                };
                if (y >= height - 2) layer = Mars.BASALT.get().defaultBlockState();
                for (int dx = -2; dx <= 2; dx++)
                    for (int dz = -2; dz <= 2; dz++)
                        if (dx * dx + dz * dz <= r * r) set(level, new BlockPos(x + dx + (int) (lean * y * 0.35), y0 + y, z + dz), layer);
            }
        }
        return true;
    }

    static boolean vents(WorldGenLevel level, RandomSource random, BlockPos pos) {
        boolean any = false;
        for (int k = 0; k < 3 + random.nextInt(4); k++) {
            int x = pos.getX() + random.nextInt(13) - 6, z = pos.getZ() + random.nextInt(13) - 6, y = top(level, x, z);
            if (Math.abs(y - pos.getY()) > 4 || !ground(level.getBlockState(new BlockPos(x, y - 1, z)))) continue;
            int height = random.nextInt(3);
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    if (random.nextInt(3) > 0) set(level, new BlockPos(x + dx, top(level, x + dx, z + dz) - 1, z + dz), random.nextInt(4) == 0 ? Mars.SULFUR.get().defaultBlockState() : Mars.BASALT.get().defaultBlockState());
            for (int h = 0; h < height; h++) set(level, new BlockPos(x, y + h, z), Mars.BASALT.get().defaultBlockState());
            set(level, new BlockPos(x, y + height - (height == 0 ? 1 : 0), z), Mars.VENT.get().defaultBlockState());
            any = true;
        }
        return any;
    }

    /** Заброшенный сад предшественников: кольцо колонн и живая древняя почва. */
    static boolean garden(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        for (int a = 0; a < 6; a++) if (Math.abs(top(level, pos.getX() + (int) (Math.cos(a) * 6), pos.getZ() + (int) (Math.sin(a) * 6)) - pos.getY()) > 3) return false;
        int y = pos.getY() - 1;
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.5;
                if (d > 7) continue;
                BlockPos at = new BlockPos(pos.getX() + dx, y, pos.getZ() + dz);
                for (int h = 1; h < 6; h++) if (!level.isEmptyBlock(at.above(h))) set(level, at.above(h), Blocks.AIR.defaultBlockState());
                for (int h = 1; h < 5; h++) if (level.isEmptyBlock(at.below(h))) set(level, at.below(h), Mars.COBBLE.get().defaultBlockState());
                boolean path = Math.abs(dx) <= 0 || Math.abs(dz) <= 0;
                BlockState floor = d > 5.6 || path ? random.nextInt(4) == 0 ? Mars.REGOLITH.get().defaultBlockState() : Mars.ANCIENT_TILE.get().defaultBlockState() : Mars.ANCIENT_SOIL.get().defaultBlockState();
                set(level, at, floor);
                if (floor.is(Mars.ANCIENT_SOIL.get())) sow(level, random, at.above());
            }
        for (int a = 0; a < 8; a++) {
            int x = pos.getX() + (int) Math.round(Math.cos(a * Math.PI / 4) * 6), z = pos.getZ() + (int) Math.round(Math.sin(a * Math.PI / 4) * 6), height = 1 + random.nextInt(4);
            for (int h = 1; h <= height; h++) set(level, new BlockPos(x, y + h, z), Mars.ANCIENT_METAL.get().defaultBlockState());
            if (height > 2) set(level, new BlockPos(x, y + height, z), Mars.ANCIENT_LAMP.get().defaultBlockState());
        }
        BlockPos heart = pos.atY(y);
        set(level, heart.above(), Blocks.CHEST.defaultBlockState());
        net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, random, heart.above(), net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Mars.id("chests/ancient_garden")));
        return true;
    }

    /** Сажает случайное растение на древнюю почву. */
    static void sow(WorldGenLevel level, RandomSource random, BlockPos at) {
        if (random.nextInt(100) > 62) return;
        if (random.nextInt(6) == 0 && level.isEmptyBlock(at.above())) {
            BlockState reed = Mars.GLASS_REED.get().defaultBlockState();
            set(level, at, reed);
            set(level, at.above(), reed.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        } else set(level, at, MarsPlants.any(random.nextDouble()));
    }

    /** Марсоход, посланный с Земли и замолчавший. */
    static boolean rover(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below())) || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) return false;
        return leave(level, random, pos, Rover.Kind.values()[random.nextInt(4)]);
    }

    static boolean leave(net.minecraft.world.level.ServerLevelAccessor level, RandomSource random, BlockPos pos, Rover.Kind kind) {
        Rover rover = Mars.ROVERS.get(kind).get().create(level.getLevel());
        if (rover == null) return false;
        float yaw = random.nextFloat() * 360;
        rover.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0);
        rover.yBodyRot = rover.yHeadRot = yaw;
        rover.abandon();
        level.addFreshEntity(rover);
        return true;
    }

    static boolean iceSpike(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        for (int k = 0; k < 1 + random.nextInt(3); k++) {
            int height = 4 + random.nextInt(random.nextInt(6) == 0 ? 20 : 8);
            double tx = random.nextGaussian() * 0.22, tz = random.nextGaussian() * 0.22;
            int x = pos.getX() + random.nextInt(9) - 4, z = pos.getZ() + random.nextInt(9) - 4, y0 = top(level, x, z) - 2;
            for (int y = 0; y < height; y++) {
                double r = (1 - y / (double) height) * (1 + height * 0.09);
                int sx = x + Math.max(-6, Math.min(6, (int) (tx * y))), sz = z + Math.max(-6, Math.min(6, (int) (tz * y)));
                for (int dx = -2; dx <= 2; dx++)
                    for (int dz = -2; dz <= 2; dz++)
                        if (dx * dx + dz * dz <= r * r) set(level, new BlockPos(sx + dx, y0 + y, sz + dz), random.nextInt(9) == 0 ? Blocks.BLUE_ICE.defaultBlockState() : Mars.ICE.get().defaultBlockState());
            }
        }
        return true;
    }

    /** Поляна споровиков: только на дне каньонов и в провалах. */
    static boolean spores(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (pos.getY() > 46) return false;
        boolean any = false;
        for (int i = 0; i < 34; i++) {
            int x = pos.getX() + random.nextInt(13) - 6, z = pos.getZ() + random.nextInt(13) - 6, y = top(level, x, z);
            BlockPos at = new BlockPos(x, y, z);
            if (Math.abs(y - pos.getY()) > 4 || !level.isEmptyBlock(at) || !ground(level.getBlockState(at.below()))) continue;
            set(level, at, (random.nextInt(4) == 0 ? Mars.LICHEN : Mars.SPORE_POD).get().defaultBlockState());
            any = true;
        }
        return any;
    }

    /** Поле фумарол на склоне: сера, столбы канатной лавы и дымящие жерла. */
    static boolean fumaroles(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!ground(level.getBlockState(pos.below()))) return false;
        for (int i = 0; i < 60; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * 8;
            int x = pos.getX() + (int) (Math.cos(a) * r), z = pos.getZ() + (int) (Math.sin(a) * r), y = top(level, x, z);
            BlockPos at = new BlockPos(x, y - 1, z);
            if (Math.abs(y - pos.getY()) > 6 || !ground(level.getBlockState(at))) continue;
            int roll = random.nextInt(20);
            set(level, at, (roll < 6 ? Mars.SULFUR : roll < 9 ? Mars.CRUST : roll < 11 ? Mars.VENT : Mars.ROPE).get().defaultBlockState());
            if (roll == 19) for (int h = 0; h < 1 + random.nextInt(4); h++) set(level, at.above(h + 1), Mars.ROPE.get().defaultBlockState());
        }
        return true;
    }

    /** Опускает точку на пол пещеры или поднимает к своду; null - не пещера. */
    private static BlockPos cave(WorldGenLevel level, BlockPos pos, Direction way) {
        // только под землёй: над точкой должна быть порода
        if (!level.isEmptyBlock(pos) || pos.getY() > top(level, pos.getX(), pos.getZ()) - 5) return null;
        BlockPos.MutableBlockPos at = pos.mutable();
        for (int i = 0; i < 14; i++) {
            at.move(way);
            if (level.isOutsideBuildHeight(at)) return null;
            if (!level.isEmptyBlock(at)) return ground(level.getBlockState(at)) ? at.move(way.getOpposite()).immutable() : null;
        }
        return null;
    }

    static boolean lichen(WorldGenLevel level, RandomSource random, BlockPos pos) {
        BlockPos start = cave(level, pos, Direction.DOWN);
        if (start == null) return false;
        for (int i = 0; i < 40; i++) {
            BlockPos at = cave(level, start.offset(random.nextInt(9) - 4, 2, random.nextInt(9) - 4), Direction.DOWN);
            if (at != null && Math.abs(at.getY() - start.getY()) < 4) set(level, at, Mars.LICHEN.get().defaultBlockState());
        }
        return true;
    }

    static boolean crystals(WorldGenLevel level, RandomSource random, BlockPos pos) {
        Direction way = random.nextInt(3) == 0 ? Direction.UP : Direction.DOWN;
        BlockPos start = cave(level, pos, way);
        if (start == null) return false;
        for (int i = 0; i < 9; i++) {
            BlockPos at = cave(level, start.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2), way);
            if (at != null) set(level, at, Mars.CRYSTAL.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, way.getOpposite()));
        }
        return true;
    }

    /** Ледяные сталактиты и сталагмиты. */
    static boolean frost(WorldGenLevel level, RandomSource random, BlockPos pos) {
        Direction way = random.nextBoolean() ? Direction.UP : Direction.DOWN;
        BlockPos start = cave(level, pos, way);
        if (start == null) return false;
        for (int i = 0; i < 6; i++) {
            BlockPos at = cave(level, start.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3), way);
            if (at == null) continue;
            set(level, at.relative(way), Mars.ICE.get().defaultBlockState());
            for (int h = 0; h < 1 + random.nextInt(4) && level.isEmptyBlock(at); h++) {
                set(level, at, Mars.ICE.get().defaultBlockState());
                at = at.relative(way.getOpposite());
            }
        }
        return true;
    }
}
