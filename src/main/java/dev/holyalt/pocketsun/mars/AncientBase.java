package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** База предшественников: разбитый купол, шахта, пять залов и хранилище со спящим солнцем. */
public class AncientBase extends Structure {
    public static final MapCodec<AncientBase> CODEC = simpleCodec(AncientBase::new);
    private static final int DEPTH = 30;
    private static final int VAULT = 18;
    private static final int REACH = 27;

    public AncientBase(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        int y = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        for (int[] d : new int[][]{{9, 0}, {-9, 0}, {0, 9}, {0, -9}}) {
            int other = context.chunkGenerator().getFirstOccupiedHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (Math.abs(other - y) > 6) return Optional.empty();
        }
        if (y - DEPTH - VAULT < context.heightAccessor().getMinBuildHeight() + 12) return Optional.empty();
        BlockPos origin = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(new Piece(origin, context.seed() ^ origin.asLong()))));
    }

    @Override
    public StructureType<?> type() {
        return Mars.BASE_TYPE.get();
    }

    public static class Piece extends StructurePiece {
        private final BlockPos origin;
        private final long seed;

        public Piece(BlockPos origin, long seed) {
            super(Mars.BASE_PIECE.get(), 0, new BoundingBox(origin.getX() - REACH, origin.getY() - DEPTH - VAULT - 10, origin.getZ() - REACH, origin.getX() + REACH, origin.getY() + 12, origin.getZ() + REACH));
            this.origin = origin;
            this.seed = seed;
        }

        public Piece(CompoundTag tag) {
            super(Mars.BASE_PIECE.get(), tag);
            origin = BlockPos.of(tag.getLong("origin"));
            seed = tag.getLong("seed");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putLong("origin", origin.asLong());
            tag.putLong("seed", seed);
        }

        private WorldGenLevel level;
        private BoundingBox box;

        /** Одинаковый для всех чанков шум: постройка рисуется по частям. */
        private double chance(int x, int y, int z) {
            long h = seed ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 42317861L);
            h = (h ^ (h >>> 31)) * 0x7FB5D329728EA185L;
            h ^= h >>> 27;
            return (h & 0xFFFFFF) / (double) 0x1000000;
        }

        private void put(int x, int y, int z, BlockState state) {
            BlockPos pos = origin.offset(x, y, z);
            if (box.isInside(pos)) level.setBlock(pos, state, 2);
        }

        private void put(int x, int y, int z, Block block) {
            put(x, y, z, block.defaultBlockState());
        }

        private Block wall(int x, int y, int z) {
            double c = chance(x, y, z);
            return c < 0.10 ? Mars.STONE.get() : c < 0.16 ? Mars.COBBLE.get() : c < 0.2 && y % 3 == 0 ? Mars.ANCIENT_LAMP.get() : Mars.ANCIENT_METAL.get();
        }

        private Block floor(int x, int y, int z) {
            return chance(x, y, z) < 0.13 ? Mars.REGOLITH.get() : Mars.ANCIENT_TILE.get();
        }

        private void chest(int x, int y, int z, String loot) {
            BlockPos pos = origin.offset(x, y, z);
            if (!box.isInside(pos)) return;
            level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(seed ^ pos.asLong()), pos, ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/" + loot)));
        }

        private void guard(int x, int y, int z) {
            BlockPos pos = origin.offset(x, y, z);
            if (!box.isInside(pos)) return;
            level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
            if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) spawner.setEntityId(Mars.SENTINEL.get(), RandomSource.create(seed ^ pos.asLong()));
        }

        private void room(int cx, int cz, int half, int y0, int height) {
            for (int x = -half; x <= half; x++)
                for (int z = -half; z <= half; z++)
                    for (int y = 0; y <= height; y++) {
                        int px = cx + x, pz = cz + z, py = y0 + y;
                        boolean edge = Math.abs(x) == half || Math.abs(z) == half;
                        if (y == 0) put(px, py, pz, floor(px, py, pz));
                        else if (edge || y == height) put(px, py, pz, wall(px, py, pz));
                        else put(px, py, pz, Blocks.AIR);
                    }
            for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) put(cx + sx * (half - 1), y0 + height - 1, cz + sz * (half - 1), Mars.ANCIENT_LAMP.get());
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
            this.level = level;
            this.box = box;
            dome();
            int hall = -DEPTH;
            // круглый зал
            for (int x = -9; x <= 9; x++)
                for (int z = -9; z <= 9; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    if (d > 9.2) continue;
                    for (int y = 0; y <= 7; y++) {
                        if (y == 0) put(x, hall, z, d < 3.4 && d > 2.4 ? Mars.ANCIENT_LAMP.get() : floor(x, hall, z));
                        else if (d > 8.1 || y == 7) put(x, hall + y, z, wall(x, hall + y, z));
                        else put(x, hall + y, z, Blocks.AIR);
                    }
                }
            // клумбы по диагоналям зала
            for (int x = -7; x <= 7; x++)
                for (int z = -7; z <= 7; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    if (d < 5.6 || d > 7.9 || Math.abs(x) < 4 || Math.abs(z) < 4) continue;
                    put(x, hall, z, Mars.ANCIENT_SOIL.get());
                    plant(x, hall + 1, z);
                }
            // четыре коридора и зала
            int[][] ways = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            for (int[] w : ways) room(w[0] * 20, w[1] * 20, 6, hall, 6);
            for (int[] w : ways)
                for (int k = 8; k <= 14; k++)
                    for (int s = -2; s <= 2; s++)
                        for (int y = 0; y <= 4; y++) {
                            int x = w[0] * k + w[1] * s, z = w[1] * k + w[0] * s;
                            if (y == 0) put(x, hall, z, floor(x, hall, z));
                            else if (Math.abs(s) == 2 || y == 4) {
                                if (k > 8 && k < 14) put(x, hall + y, z, wall(x, hall + y, z));
                            } else put(x, hall + y, z, chance(x, y, z) < 0.05 ? Blocks.COBWEB : Blocks.AIR);
                        }
            greenhouse(0, hall, -20);
            quarters(20, hall, 0);
            lab(0, hall, 20);
            reactor(-20, hall, 0);
            stairs(hall);
            vault(hall - VAULT);
        }

        private void dome() {
            for (int x = -10; x <= 10; x++)
                for (int z = -10; z <= 10; z++) {
                    double flat = Math.sqrt(x * x + z * z);
                    if (flat > 10.3) continue;
                    // фундамент до грунта
                    for (int y = -5; y <= 0; y++) put(x, y, z, y == 0 ? floor(x, y, z) : flat > 9 ? Mars.ANCIENT_METAL.get() : Mars.COBBLE.get());
                    for (int y = 1; y <= 10; y++) {
                        double d = Math.sqrt(x * x + y * y + z * z);
                        if (d > 10.3) continue;
                        boolean rib = x == 0 || z == 0 || Math.abs(x) == Math.abs(z);
                        // одна сторона купола проломлена
                        boolean hole = x + z > 6 && y > 1 || chance(Math.floorDiv(x, 3), 40 + y / 3, Math.floorDiv(z, 3)) < 0.22;
                        if (d > 9.3) {
                            boolean door = z < -8 && Math.abs(x) <= 1 && y <= 3;
                            put(x, y, z, door ? Blocks.AIR : rib && chance(x, y, z) > 0.05 ? Mars.ANCIENT_METAL.get() : y == 1 ? Mars.ANCIENT_METAL.get() : hole ? Blocks.AIR : Mars.HULL_GLASS.get());
                        } else {
                            boolean drift = y <= 2 - (int) (flat * 0.12) + (x + z > 4 ? 1 : 0) && chance(x, 77, z) < 0.35 && flat > 4.5;
                            put(x, y, z, drift ? Mars.REGOLITH.get() : Blocks.AIR);
                        }
                    }
                }
            // остатки сада под куполом
            for (int x = -8; x <= 8; x++)
                for (int z = -8; z <= 8; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    if (d < 5.4 || d > 8.4 || z < -6 && Math.abs(x) < 3 || x < -5 && Math.abs(z) < 4 || chance(x, 33, z) < 0.3) continue;
                    put(x, 0, z, Mars.ANCIENT_SOIL.get());
                    put(x, 1, z, Blocks.AIR);
                    plant(x, 1, z);
                }
            for (int[] p : new int[][]{{-7, 1, -2}, {-7, 2, -2}, {-6, 1, 3}, {4, 1, -6}}) put(p[0], p[1], p[2], Mars.ANCIENT_METAL.get());
            chest(-7, 1, 0, "ancient_dome");
        }

        /** Винтовая лестница от купола до хранилища. */
        private void stairs(int hall) {
            int bottom = hall - VAULT + 1;
            for (int y = 1; y >= bottom; y--) {
                for (int x = -4; x <= 4; x++)
                    for (int z = -4; z <= 4; z++) {
                        double d = Math.sqrt(x * x + z * z);
                        if (d > 4.3) continue;
                        boolean open = y > 0 || y > hall && y < hall + 7 || y < bottom + 9;
                        if (d > 3.3) {
                            if (!open) put(x, y, z, wall(x, y, z));
                        } else if (x == 0 && z == 0) put(x, y, z, y % 6 == 0 ? Mars.ANCIENT_LAMP.get() : Mars.ANCIENT_METAL.get());
                        else if (!(y == hall && false)) put(x, y, z, Blocks.AIR);
                    }
            }
            // 16 полублоков на оборот, подъём по полблока
            for (int step = 0; ; step++) {
                double angle = step * Math.PI * 2 / 18;
                int half = -step;
                int y = Math.floorDiv(half, 2);
                if (y < bottom) break;
                BlockState slab = Mars.BRICK_SLAB.get().defaultBlockState();
                if (Math.floorMod(half, 2) == 1) slab = slab.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP);
                for (double r = 1; r <= 3.2; r += 0.45)
                    for (double a = -0.18; a <= 0.18; a += 0.09) {
                        int x = (int) Math.round(Math.cos(angle + a) * r), z = (int) Math.round(Math.sin(angle + a) * r);
                        if (x != 0 || z != 0) put(x, y, z, slab);
                    }
            }
            // посередине подъёмник: пешком по спирали долго, особенно с добычей
            for (int y = bottom; y <= 3; y++) put(0, y, 0, Mars.LIFT.get().defaultBlockState());
            // выход в зал: площадка вокруг шахты
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 3.3 && d <= 4.3) put(x, hall, z, Mars.ANCIENT_TILE.get());
            }
        }

        /** Растение на древней почве, если выпал шанс. */
        private void plant(int x, int y, int z) {
            double c = chance(x, y + 500, z);
            if (c > 0.7) return;
            if (c < 0.12) {
                BlockState reed = Mars.GLASS_REED.get().defaultBlockState();
                put(x, y, z, reed);
                put(x, y + 1, z, reed.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
            } else put(x, y, z, MarsPlants.any((c - 0.12) / 0.58));
        }

        private void greenhouse(int cx, int y0, int cz) {
            for (int x = -4; x <= 4; x++)
                for (int z = -4; z <= 4; z++) {
                    if (x % 3 == 0) continue;
                    put(cx + x, y0 + 1, cz + z, chance(cx + x, 1, cz + z) < 0.2 ? Mars.HYDROPONIC.get() : Mars.ANCIENT_SOIL.get());
                    if (chance(cx + x, 1, cz + z) >= 0.2) plant(cx + x, y0 + 2, cz + z);
                }
            chest(cx, y0 + 1, cz - 5, "ancient_greenhouse");
        }

        private void quarters(int cx, int y0, int cz) {
            for (int z = -4; z <= 4; z += 2)
                for (int side : new int[]{-1, 1}) {
                    put(cx + side * 4, y0 + 1, cz + z, Blocks.GRAY_WOOL);
                    put(cx + side * 5, y0 + 1, cz + z, Mars.ANCIENT_METAL.get());
                    if (chance(cx + side, 5, z) < 0.3) put(cx + side * 4, y0 + 2, cz + z, Blocks.SKELETON_SKULL);
                }
            guard(cx, y0 + 1, cz);
            chest(cx + 5, y0 + 1, cz + 3, "ancient_quarters");
        }

        private void lab(int cx, int y0, int cz) {
            for (int x = -4; x <= 4; x++) {
                put(cx + x, y0 + 1, cz + 5, Mars.ANCIENT_METAL.get());
                put(cx + x, y0 + 2, cz + 5, x % 2 == 0 ? Mars.ANCIENT_LAMP.get() : Blocks.TINTED_GLASS);
            }
            for (int[] p : new int[][]{{-3, -2}, {3, -2}, {-3, 2}, {3, 2}}) {
                put(cx + p[0], y0 + 1, cz + p[1], Mars.ANCIENT_METAL.get());
                put(cx + p[0], y0 + 2, cz + p[1], Mars.CRYSTAL.get());
            }
            chest(cx, y0 + 1, cz + 4, "ancient_lab");
            guard(cx, y0 + 1, cz - 1);
        }

        private void reactor(int cx, int y0, int cz) {
            for (int y = 1; y <= 5; y++)
                for (int x = -2; x <= 2; x++)
                    for (int z = -2; z <= 2; z++) {
                        boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2, core = x == 0 && z == 0;
                        if (core) put(cx, y0 + y, cz, y == 3 ? Mars.HELIUM.get() : Mars.ANCIENT_LAMP.get());
                        else if (corner) put(cx + x, y0 + y, cz + z, Mars.ANCIENT_METAL.get());
                    }
            chest(cx - 5, y0 + 1, cz - 3, "ancient_reactor");
            guard(cx + 4, y0 + 1, cz + 4);
        }

        /** Сфера со вторым солнцем на цепях. */
        private void vault(int bottom) {
            int cy = bottom + 5;
            for (int x = -10; x <= 10; x++)
                for (int z = -10; z <= 10; z++)
                    for (int y = -7; y <= 5; y++) {
                        double d = Math.sqrt(x * x + y * y * 1.7 + z * z);
                        if (d > 10.4) continue;
                        if (d > 9.3) put(x, cy + y, z, wall(x, cy + y, z));
                        else if (y <= -4) put(x, cy + y, z, y == -4 ? ((x + z) % 4 == 0 ? Mars.ANCIENT_LAMP.get() : Mars.ANCIENT_TILE.get()) : Mars.ANCIENT_METAL.get());
                        else if (x * x + z * z > 12) put(x, cy + y, z, Blocks.AIR);
                    }
            // спящее солнце в нише напротив лестницы
            for (int x = -1; x <= 1; x++) for (int z = 5; z <= 7; z++) put(x, cy - 3, z, Mars.ANCIENT_METAL.get());
            put(0, cy - 1, 6, Mars.DORMANT_SUN.get());
            put(0, cy - 2, 6, Mars.ANCIENT_LAMP.get());
            for (int y = 0; y <= 2; y++) put(0, cy + y, 6, Blocks.CHAIN);
            chest(6, cy - 3, 0, "ancient_vault");
            guard(-6, cy - 3, 0);
        }
    }
}
