package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayDeque;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Три подземелья предшественников: храм Солнца, упавший ковчег и катакомбы. */
public class Ruins extends Structure {
    public static final MapCodec<Ruins> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Codec.STRING.fieldOf("kind").forGetter(r -> r.kind)).apply(i, Ruins::new));
    private final String kind;

    public Ruins(StructureSettings settings, String kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        int y = height(context, x, z), low = y, limit = kind.equals("catacombs") || kind.equals("mine") || kind.equals("frost_crypt") ? 6 : 8, reach = kind.equals("citadel") ? 17 : 11;
        for (int[] d : new int[][]{{reach, 0}, {-reach, 0}, {0, reach}, {0, -reach}}) {
            int other = height(context, x + d[0], z + d[1]);
            if (Math.abs(other - y) > limit) return Optional.empty();
            low = Math.min(low, other);
        }
        if (y < context.heightAccessor().getMinBuildHeight() + 60) return Optional.empty();
        BlockPos origin = new BlockPos(x, limit == 6 ? y : (y + low) / 2, z);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(new Piece(kind, origin, context.seed() ^ origin.asLong()))));
    }

    private static int height(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return Mars.RUIN_TYPE.get();
    }

    public static class Piece extends StructurePiece {
        private final String kind;
        private final BlockPos origin;
        private final long seed;
        private WorldGenLevel level;
        private BoundingBox box;

        public Piece(String kind, BlockPos o, long seed) {
            super(Mars.RUIN_PIECE.get(), 0, switch (kind) {
                case "sun_temple" -> new BoundingBox(o.getX() - 17, o.getY() - 18, o.getZ() - 17, o.getX() + 17, o.getY() + 19, o.getZ() + 38);
                case "ark" -> new BoundingBox(o.getX() - 32, o.getY() - 20, o.getZ() - 12, o.getX() + 30, o.getY() + 18, o.getZ() + 12);
                case "observatory" -> new BoundingBox(o.getX() - 10, o.getY() - 12, o.getZ() - 10, o.getX() + 10, o.getY() + 28, o.getZ() + 10);
                case "frost_crypt" -> new BoundingBox(o.getX() - 20, o.getY() - 24, o.getZ() - 24, o.getX() + 20, o.getY() + 11, o.getZ() + 14);
                case "mine" -> new BoundingBox(o.getX() - 32, o.getY() - 33, o.getZ() - 32, o.getX() + 32, o.getY() + 8, o.getZ() + 32);
                case "citadel" -> new BoundingBox(o.getX() - 22, o.getY() - 12, o.getZ() - 22, o.getX() + 22, o.getY() + 18, o.getZ() + 22);
                default -> new BoundingBox(o.getX() - 28, o.getY() - 32, o.getZ() - 28, o.getX() + 28, o.getY() + 9, o.getZ() + 28);
            });
            this.kind = kind;
            this.origin = o;
            this.seed = seed;
        }

        public Piece(CompoundTag tag) {
            super(Mars.RUIN_PIECE.get(), tag);
            kind = tag.getString("kind");
            origin = BlockPos.of(tag.getLong("origin"));
            seed = tag.getLong("seed");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("kind", kind);
            tag.putLong("origin", origin.asLong());
            tag.putLong("seed", seed);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
            this.level = level;
            this.box = box;
            switch (kind) {
                case "sun_temple" -> temple();
                case "ark" -> ark();
                case "observatory" -> Depths.observatory(this);
                case "frost_crypt" -> Depths.frost(this);
                case "mine" -> Depths.mine(this);
                case "citadel" -> Depths.citadel(this);
                default -> catacombs();
            }
        }

        BlockPos origin() {
            return origin;
        }

        // ------------------------------------------------------------ инструменты
        double chance(int x, int y, int z) {
            long h = seed ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 42317861L);
            h = (h ^ (h >>> 31)) * 0x7FB5D329728EA185L;
            h ^= h >>> 27;
            return (h & 0xFFFFFF) / (double) 0x1000000;
        }

        void put(int x, int y, int z, BlockState state) {
            BlockPos pos = origin.offset(x, y, z);
            if (box.isInside(pos)) level.setBlock(pos, state, 2);
        }

        void put(int x, int y, int z, Block block) {
            put(x, y, z, block.defaultBlockState());
        }

        BlockState at(int x, int y, int z) {
            BlockPos pos = origin.offset(x, y, z);
            return box.isInside(pos) ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState();
        }

        void chest(int x, int y, int z, Direction facing, String loot) {
            BlockPos pos = origin.offset(x, y, z);
            if (!box.isInside(pos)) return;
            level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
            RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(seed ^ pos.asLong()), pos, ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/" + loot)));
        }

        void spawner(int x, int y, int z, EntityType<?> type) {
            BlockPos pos = origin.offset(x, y, z);
            if (!box.isInside(pos)) return;
            level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
            if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) spawner.setEntityId(type, RandomSource.create(seed ^ pos.asLong()));
        }

        /** Хранитель подземелья: крупный страж с именем и полосой здоровья. */
        void guardian(int x, int y, int z) {
            BlockPos pos = origin.offset(x, y, z);
            if (!box.isInside(pos)) return;
            MarsMobs.Sentinel guard = Mars.SENTINEL.get().create(level.getLevel());
            if (guard == null) return;
            guard.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 180, 0);
            guard.crown();
            level.addFreshEntity(guard);
        }

        private Block sun(int x, int y, int z) {
            double c = chance(x, y, z);
            return c < 0.08 ? Mars.CRACKED_SUN_BRICK.get() : c < 0.12 ? Mars.OCHRE.get() : Mars.SUN_BRICK.get();
        }

        private Block tomb(int x, int y, int z) {
            double c = chance(x, y, z);
            return c < 0.16 ? Mars.COBBLE.get() : c < 0.24 ? Mars.STONE.get() : c < 0.27 && y % 4 == 2 ? Mars.RUNE_BLOCK.get() : Mars.BRICKS.get();
        }

        void urns(int x, int y, int z) {
            if (chance(x, y + 90, z) < 0.6) put(x, y, z, Mars.CLAY_URN.get());
        }

        /** Комната с полом на y0; внутренний полуразмер half - 1. */
        private void room(int cx, int y0, int cz, int hx, int height, int hz, boolean sunny) {
            for (int x = -hx; x <= hx; x++)
                for (int z = -hz; z <= hz; z++)
                    for (int y = 0; y <= height; y++) {
                        int px = cx + x, py = y0 + y, pz = cz + z;
                        boolean shell = Math.abs(x) == hx || Math.abs(z) == hz || y == 0 || y == height;
                        put(px, py, pz, !shell ? Blocks.AIR : y == 0 && !sunny ? Mars.ANCIENT_TILE.get() : sunny ? sun(px, py, pz) : tomb(px, py, pz));
                    }
        }

        // ------------------------------------------------------------ храм Солнца
        private void temple() {
            for (int x = -13; x <= 13; x++)
                for (int z = -13; z <= 13; z++) {
                    int far = Math.max(Math.abs(x), Math.abs(z));
                    for (int y = -9; y <= 0; y++) if (y > -2 || !at(x, y, z).isSolid()) put(x, y, z, y == 0 ? sun(x, y, z) : Mars.COBBLE.get());
                    for (int tier = 0; tier < 4; tier++) {
                        int half = 13 - tier * 3;
                        for (int y = 1 + tier * 3; y <= 3 + tier * 3; y++) {
                            if (far > half) {
                                if (!at(x, y, z).isAir()) put(x, y, z, Blocks.AIR);
                                continue;
                            }
                            boolean edge = far == half, corner = Math.abs(x) == half && Math.abs(z) == half;
                            boolean mark = edge && y == 2 + tier * 3 && (x + z & 3) == 0;
                            put(x, y, z, corner ? Mars.SUN_PILLAR.get() : mark ? Mars.CARVED_SUN_BRICK.get() : sun(x, y, z));
                        }
                    }
                }
            // парадная лестница на вершину
            for (int h = 1; h <= 12; h++)
                for (int x = -2; x <= 2; x++) {
                    int z = 17 - h;
                    boolean rail = Math.abs(x) == 2;
                    put(x, h, z, rail ? Mars.SUN_BRICK.get().defaultBlockState() : Mars.SUN_BRICK_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                    for (int y = h - 1; y >= -3; y--) if (y < 1 || z > 13 - (y - 1) / 3 * 3) put(x, y, z, Mars.SUN_BRICK.get());
                    for (int y = h + 1; y <= h + 3; y++) put(x, y, z, Blocks.AIR);
                    if (rail && h % 4 == 0) put(x, h + 1, z, Mars.SUN_LAMP.get());
                }
            // алтарь
            for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
                for (int y = 13; y <= 16; y++) put(c[0], y, c[1], chance(c[0], 3, c[1]) < 0.3 && y > 14 ? Blocks.AIR : Mars.SUN_PILLAR.get());
                put(c[0], 12, c[1], Mars.SUN_BRICK.get());
            }
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (chance(x, 17, z) > 0.35) put(x, 17, z, Math.max(Math.abs(x), Math.abs(z)) == 3 ? Mars.SUN_BRICK.get() : Mars.CARVED_SUN_BRICK.get());
            put(0, 13, 0, Mars.CARVED_SUN_BRICK.get());
            put(0, 14, 0, Mars.SUN_LAMP.get());
            // вход с севера и главный зал
            room(0, 0, 0, 8, 7, 8, true);
            for (int z = -13; z <= -8; z++)
                for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) put(x, y, z, Blocks.AIR);
            for (int z = -18; z < -13; z++) for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) if (z >= -17) put(x, y, z, Blocks.AIR);
            for (int x : new int[]{-2, 2}) for (int y = 1; y <= 4; y++) put(x, y, -14, y == 4 ? Mars.SUN_LAMP.get() : Mars.SUN_PILLAR.get());
            for (int x = -7; x <= 7; x++)
                for (int z = -7; z <= 7; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    int ray = Math.floorMod((int) Math.round(Math.atan2(z, x) / Math.PI * 8), 2);
                    put(x, 0, z, d < 2.6 ? Mars.CARVED_SUN_BRICK.get() : d < 6.6 && ray == 0 ? Mars.SUN_BRICK.get() : Mars.OCHRE.get());
                }
            for (int[] c : new int[][]{{-5, -5}, {5, -5}, {-5, 5}, {5, 5}, {-5, 0}, {5, 0}}) for (int y = 1; y <= 6; y++) put(c[0], y, c[1], y == 4 ? Mars.SUN_LAMP.get() : Mars.SUN_PILLAR.get());
            for (int[] c : new int[][]{{-7, -7}, {-6, -7}, {7, -7}, {7, -6}, {-7, 7}, {7, 7}, {6, 7}, {-7, 2}, {7, 3}, {-7, -2}}) urns(c[0], 1, c[1]);
            chest(-7, 1, 6, Direction.EAST, "sun_temple");
            spawner(6, 1, 6, Mars.SENTINEL.get());
            // спуск под алтарём
            for (int k = 0; k <= 8; k++) {
                int z = -1 + k, y = -k;
                for (int x = -2; x <= 2; x++)
                    for (int h = 0; h <= 4; h++) {
                        if (y + h > 0) continue;
                        boolean wall = Math.abs(x) == 2;
                        if (wall && y + h < 0) put(x, y + h, z, sun(x, y + h, z));
                        else if (!wall) put(x, y + h, z, h == 0 ? Mars.SUN_BRICK_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH) : h == 4 && y + h < 0 ? sun(x, y + h, z).defaultBlockState() : Blocks.AIR.defaultBlockState());
                    }
                for (int x = -2; x <= 2; x++) put(x, y - 1, z, Mars.SUN_BRICK.get());
            }
            // коридор испытаний
            for (int z = 8; z <= 24; z++)
                for (int x = -2; x <= 2; x++)
                    for (int y = -9; y <= -4; y++) {
                        boolean shell = Math.abs(x) == 2 || y == -9 || y == -4;
                        if (z == 8 && !shell) put(x, y, z, Blocks.AIR);
                        else put(x, y, z, shell ? (Math.abs(x) == 2 && y == -6 && z % 5 == 0 ? Mars.SUN_LAMP.get() : sun(x, y, z)) : Blocks.AIR);
                    }
            // пол, который не держит: один ряд всегда безопасен
            for (int z = 11; z <= 16; z++) {
                int safe = (int) (chance(3, 3, z / 3) * 3) - 1;
                for (int x = -1; x <= 1; x++) {
                    put(x, -9, z, x == safe ? Mars.CARVED_SUN_BRICK.get() : Mars.CRUMBLING_BRICK.get());
                    for (int y = -14; y < -9; y++) put(x, y, z, Blocks.AIR);
                    put(x, -15, z, chance(x, 15, z) < 0.5 ? Blocks.MAGMA_BLOCK : Mars.BASALT.get());
                }
                for (int y = -15; y < -9; y++) for (int x : new int[]{-2, 2}) put(x, y, z, Mars.BASALT.get());
            }
            for (int y = -15; y < -9; y++) for (int x = -2; x <= 2; x++) for (int z : new int[]{10, 17}) put(x, y, z, Mars.BASALT.get());
            // выход из ямы
            for (int x = 0; x <= 1; x++) put(x, -9, 16, Mars.CARVED_SUN_BRICK.get());
            for (int y = -14; y <= -9; y++) put(-1, y, 16, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.NORTH));
            for (int z = 19; z <= 23; z += 2) for (int x = -1; x <= 1; x++) if (chance(x, 8, z) < 0.6) put(x, -9, z, Mars.VENT_TILE.get());
            // сокровищница
            room(0, -9, 31, 6, 8, 7, true);
            for (int x = -1; x <= 1; x++) for (int y = -8; y <= -5; y++) put(x, y, 24, Blocks.AIR);
            for (int[] c : new int[][]{{-4, 27}, {4, 27}, {-4, 35}, {4, 35}}) for (int y = -8; y <= -2; y++) put(c[0], y, c[1], y == -5 ? Mars.SUN_LAMP.get() : Mars.SUN_PILLAR.get());
            for (int x = -2; x <= 2; x++) put(x, -8, 36, Mars.SUN_BRICK.get());
            chest(-1, -7, 36, Direction.NORTH, "sun_treasure");
            chest(1, -7, 36, Direction.NORTH, "sun_treasure");
            put(0, -7, 36, Mars.CARVED_SUN_BRICK.get());
            put(0, -6, 36, Mars.SUN_LAMP.get());
            for (int[] c : new int[][]{{-5, 25}, {5, 25}, {-5, 37}, {5, 37}, {-5, 31}, {5, 31}}) urns(c[0], -8, c[1]);
            guardian(0, -8, 32);
        }

        // ------------------------------------------------------------ ковчег
        private int slope(int x) {
            return Math.floorDiv(x, 5);
        }

        private void ark() {
            for (int x = -30; x <= 26; x++) {
                // корпус сужается к носу, нос ушёл в грунт
                double r = x < -14 ? 6.5 * Math.sqrt(Math.max(0, 1 - Math.pow((-14 - x) / 17.0, 2))) : x > 18 ? 6.5 - (x - 18) * 0.12 : 6.5;
                int mid = 3 + slope(x);
                boolean ring = Math.floorMod(x, 8) == 0;
                for (int z = -9; z <= 9; z++)
                    for (int y = -9; y <= 9; y++) {
                        double d = Math.sqrt(z * z + y * y);
                        int py = mid + y;
                        // стабилизаторы кормы
                        if (x > 14 && d > r - 0.5 && d <= 9 - (26 - x) * 0.3 && (z == 0 && y > 0 || y == 0)) {
                            put(x, py, z, Mars.ANCIENT_METAL.get());
                            continue;
                        }
                        if (d > r) continue;
                        // пробоина в борту и сорванная обшивка
                        boolean gap = x > -4 && x < 5 && z > 2 && y > -2 || !ring && y > 1 && chance(Math.floorDiv(x, 2), 60 + Math.floorDiv(y, 2), Math.floorDiv(z, 2)) < 0.2;
                        if (d > r - 1.2) {
                            if (gap) {
                                if (y > -2 && x > -4 && x < 5 && z > 2) put(x, py, z, Blocks.AIR);
                                continue;
                            }
                            boolean window = Math.floorMod(x, 8) == 4 && y == 1;
                            put(x, py, z, window ? Mars.HULL_GLASS.get() : ring ? Mars.ANCIENT_METAL.get() : chance(x, y, z) < 0.12 ? Mars.CRUST.get() : Mars.HULL.get());
                        } else if (y == -4) put(x, py, z, chance(x, 9, z) < 0.06 ? Mars.REGOLITH.get() : Mars.ANCIENT_TILE.get());
                        else if (y < -4) put(x, py, z, Mars.ANCIENT_METAL.get());
                        else if (ring && (Math.abs(z) > 1 || y > 0)) put(x, py, z, y == 0 && Math.abs(z) == 3 ? Mars.ANCIENT_LAMP.get() : Mars.HULL.get());
                        else {
                            boolean sand = x > -6 && x < 7 && y < -2 && z > 3 && chance(x, 5, z) < 0.6;
                            put(x, py, z, sand ? Mars.REGOLITH.get() : chance(x, y, z) < 0.02 ? Blocks.COBWEB : Blocks.AIR);
                        }
                    }
            }
            // насыпь к пробоине
            for (int x = -3; x <= 4; x++) for (int z = 7; z <= 10; z++) for (int y = -4; y <= 5; y++) {
                int top = slope(x) + 1;
                if (y > top) put(x, y, z, Blocks.AIR);
                else if (!at(x, y, z).isSolid()) put(x, y, z, Mars.REGOLITH.get());
            }
            // двигатели
            for (int[] c : new int[][]{{0, 0}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}}) for (int k = 0; k < 3; k++) put(27 + k, 3 + slope(26) + c[0], c[1], k == 2 ? Mars.CRUST.get() : Mars.BASALT.get());
            // отсеки: капсулы, груз, мостик
            for (int x = -23; x <= 23; x++) {
                int floor = slope(x) + 3 - 4, m = Math.floorMod(x, 8);
                if (m == 0) continue;
                boolean cryo = x > 8 && x < 16 || x > -16 && x < -8;
                if (cryo && m % 2 == 0) for (int z : new int[]{-4, 4}) put(x, floor + 1, z, Mars.SARCOPHAGUS.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, z < 0 ? Direction.SOUTH : Direction.NORTH));
                if (!cryo && (m == 2 || m == 6)) for (int z : new int[]{-4, -3, 4}) if (z < 0 || x < -4 || x > 5) urns(x, floor + 1, z);
            }
            chest(12, slope(12), 0, Direction.WEST, "ark");
            chest(21, slope(21), -3, Direction.SOUTH, "ark");
            spawner(-12, slope(-12), 0, Mars.CRAWLER.get());
            spawner(20, slope(20), 2, Mars.SENTINEL.get());
            chest(-26, slope(-26), 0, Direction.EAST, "ark_bridge");
            for (int z : new int[]{-2, -1, 1, 2}) put(-26, slope(-26), z, Mars.ANCIENT_LAMP.get());
        }

        // ------------------------------------------------------------ катакомбы
        private static final int CELLS = 5, STEP = 10, FLOOR = -26;

        private void catacombs() {
            // усыпальница на поверхности
            for (int x = -5; x <= 5; x++)
                for (int z = -5; z <= 5; z++) {
                    for (int y = -5; y <= 0; y++) if (!at(x, y, z).isSolid() || y == 0) put(x, y, z, y == 0 ? Mars.ANCIENT_TILE.get() : Mars.COBBLE.get());
                    int far = Math.max(Math.abs(x), Math.abs(z));
                    for (int y = 1; y <= 7; y++) {
                        boolean wall = far == 4 && y <= 4, door = z == -4 && Math.abs(x) <= 1 && y <= 3, roof = y > 4 && far <= 9 - y;
                        put(x, y, z, wall && !door ? Math.abs(x) == 4 && Math.abs(z) == 4 ? Mars.STONE_PILLAR.get() : chance(x, y, z) < 0.12 && y > 2 ? Blocks.AIR : tomb(x, y, z) : roof ? chance(x, y, z) < 0.15 ? Blocks.AIR : Mars.BRICKS.get() : Blocks.AIR);
                    }
                }
            boolean[][] open = maze();
            for (int cx = 0; cx < CELLS; cx++)
                for (int cz = 0; cz < CELLS; cz++) cell(cx, cz);
            // проходы
            for (int cx = 0; cx < CELLS; cx++)
                for (int cz = 0; cz < CELLS; cz++) {
                    if (cx + 1 < CELLS && open[cx * CELLS + cz][0]) passage((cx - 2) * STEP + 5, (cz - 2) * STEP, true);
                    if (cz + 1 < CELLS && open[cx * CELLS + cz][1]) passage((cx - 2) * STEP, (cz - 2) * STEP + 5, false);
                }
            // винтовая лестница
            int[][] ring = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
            for (int y = 0; y > FLOOR; y--) {
                for (int x = -2; x <= 2; x++)
                    for (int z = -2; z <= 2; z++) {
                        boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                        if (wall && y < 0 && y > FLOOR + 5) put(x, y, z, tomb(x, y, z));
                        else if (!wall) put(x, y, z, x == 0 && z == 0 ? y % 5 == 0 ? Mars.RUNE_BLOCK.get() : Mars.STONE_PILLAR.get() : Blocks.AIR);
                    }
                int[] s = ring[Math.floorMod(-y, 8)], n = ring[Math.floorMod(-y + 1, 8)];
                put(s[0], y, s[1], Mars.BRICKS.get());
                put(n[0], y, n[1], net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id("mars_brick_slab")));
            }
        }

        /** Лабиринт одним деревом плюс несколько лишних проходов. open[клетка] = {на восток, на юг}. */
        private boolean[][] maze() {
            RandomSource random = RandomSource.create(seed);
            boolean[][] open = new boolean[CELLS * CELLS][2];
            boolean[] seen = new boolean[CELLS * CELLS];
            ArrayDeque<Integer> stack = new ArrayDeque<>();
            stack.push(12);
            seen[12] = true;
            while (!stack.isEmpty()) {
                int c = stack.peek(), x = c / CELLS, z = c % CELLS, shift = random.nextInt(4), next = -1;
                for (int k = 0; k < 4 && next < 0; k++) {
                    int side = (k + shift) % 4, nx = x + (side == 0 ? 1 : side == 1 ? -1 : 0), nz = z + (side == 2 ? 1 : side == 3 ? -1 : 0);
                    if (nx < 0 || nz < 0 || nx >= CELLS || nz >= CELLS || seen[nx * CELLS + nz]) continue;
                    next = nx * CELLS + nz;
                    if (side < 2) open[Math.min(x, nx) * CELLS + z][0] = true;
                    else open[x * CELLS + Math.min(z, nz)][1] = true;
                }
                if (next < 0) stack.pop();
                else {
                    seen[next] = true;
                    stack.push(next);
                }
            }
            for (int k = 0; k < 5; k++) open[random.nextInt(CELLS * CELLS)][random.nextInt(2)] = true;
            return open;
        }

        private void passage(int x, int z, boolean east) {
            for (int a = -2; a <= 2; a++)
                for (int s = -2; s <= 2; s++)
                    for (int y = 0; y <= 4; y++) {
                        int px = east ? x + a : x + s, pz = east ? z + s : z + a;
                        boolean end = Math.abs(a) == 2, shell = Math.abs(s) == 2 || y == 0 || y == 4;
                        if (shell && end) continue;
                        put(px, FLOOR + y, pz, !shell ? chance(px, y, pz) < 0.04 ? Blocks.COBWEB : Blocks.AIR : y == 0 ? chance(px, 7, pz) < 0.08 ? Mars.VENT_TILE.get() : Mars.ANCIENT_TILE.get() : tomb(px, y, pz));
                    }
        }

        private void cell(int cx, int cz) {
            int x = (cx - 2) * STEP, z = (cz - 2) * STEP, y = FLOOR;
            room(x, y, z, 4, 5, 4, false);
            for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) put(x + sx, y + 4, z + sz, chance(x + sx, y, z + sz) < 0.55 ? Mars.ANCIENT_LAMP.get() : Mars.STONE_PILLAR.get());
            if (cx == 2 && cz == 2) return;
            boolean corner = (cx == 0 || cx == 4) && (cz == 0 || cz == 4);
            int lord = (int) (chance(1, 1, 1) * 4);
            if (corner && (cx == 0 ? 0 : 1) + (cz == 0 ? 0 : 2) == lord) {
                // усыпальница хранителя
                for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) put(x + a, y, z + b, Mars.RUNE_BLOCK.get());
                chest(x - 3, y + 1, z, Direction.EAST, "catacomb_lord");
                chest(x + 3, y + 1, z, Direction.WEST, "catacomb");
                guardian(x, y + 1, z);
                return;
            }
            double type = chance(cx, 200, cz);
            if (type < 0.36) {
                // склеп
                for (int k : new int[]{-3, 3}) for (int b : new int[]{-3, 3}) put(x + k, y + 1, z + b, Mars.SARCOPHAGUS.get().defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, k < 0 ? Direction.EAST : Direction.WEST));
                urns(x - 3, y + 1, z + 2);
                urns(x + 3, y + 1, z - 2);
                if (chance(cx, 201, cz) < 0.5) spawner(x, y + 1, z, chance(cx, 202, cz) < 0.5 ? Mars.SENTINEL.get() : Mars.CRAWLER.get());
                if (chance(cx, 203, cz) < 0.6) chest(x + 2, y + 1, z + 3, Direction.NORTH, "catacomb");
            } else if (type < 0.56) {
                // подземный сад
                for (int a = -2; a <= 2; a++)
                    for (int b = -2; b <= 2; b++) {
                        if (a == 0 || b == 0) continue;
                        put(x + a, y, z + b, Mars.ANCIENT_SOIL.get());
                        if (chance(x + a, 210, z + b) < 0.7) put(x + a, y + 1, z + b, MarsPlants.any(chance(x + a, 211, z + b)));
                    }
                put(x, y + 5, z, Mars.SUN_LAMP.get());
            } else if (type < 0.78) {
                // кладовая
                for (int a = -3; a <= 3; a++) for (int b : new int[]{-3, 3}) if (Math.abs(a) > 1) urns(x + a, y + 1, z + b);
                chest(x + 3, y + 1, z + 2, Direction.WEST, "catacomb");
            } else {
                // архив: стены из рун
                for (int a = -3; a <= 3; a++)
                    for (int h = 1; h <= 3; h++)
                        for (int b : new int[]{-3, 3}) if (Math.abs(a) > 1) put(x + a, y + h, z + b, chance(x + a, y + h, z + b) < 0.5 ? Mars.RUNE_BLOCK.get() : Blocks.BOOKSHELF);
                if (chance(cx, 205, cz) < 0.5) chest(x, y + 1, z, Direction.NORTH, "catacomb");
            }
        }
    }
}
