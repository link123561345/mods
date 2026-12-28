package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.PocketSun;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Терраформирование. Зеркала греют планету, генераторы наполняют её газом, и по мере прогресса меняется сам мир:
 * тает лёд, вода заполняет каньоны, по берегам идёт трава, потом дождь, деревья и воздух, которым можно дышать.
 */
public final class Terra {
    public static final int MIRRORS = 12, THAW = 15, SKY = 35, RAIN = 60, TREES = 78, AIR = 95;
    private static final int[] STAGES = {THAW, SKY, RAIN, TREES, AIR};
    private static final int REACH = 7;

    /** Прогресс от 0 до 100. Тепло и газ должны расти вместе: одно без другого почти не помогает. */
    public static float now(MarsData data) {
        return Math.min(100, Math.min((data.warmth + data.gas) / 2, Math.min(data.warmth, data.gas) + 22));
    }

    /** Средняя температура планеты, градусы. */
    public static int celsius(float warmth) {
        return Math.round(-63 + 78 * warmth / 100);
    }

    /** Давление, миллибары. На Земле было 1013. */
    public static int pressure(float gas) {
        return Math.round(6 + (float) Math.pow(gas / 100, 1.4) * 694);
    }

    /** Под открытым небом уже можно дышать. */
    static boolean air(Level level, BlockPos pos) {
        return level.getServer() != null && MarsData.get(level.getServer()).terra >= AIR && level.getBrightness(LightLayer.SKY, pos) > 0;
    }

    /** Земные растения уже живут под открытым небом. */
    static boolean fertile(Level level, BlockPos pos) {
        return level.getServer() != null && level.dimension() == Mars.LEVEL && MarsData.get(level.getServer()).terra >= TREES && level.getBrightness(LightLayer.SKY, pos) > 0;
    }

    /** Во сколько раз медленнее тратится воздух в скафандре и без него. */
    static double thin(float terra) {
        return Mth.clamp(1 - (terra - SKY) / 75.0, 0.2, 1);
    }

    // ------------------------------------------------------------------ прогресс

    static void tick(ServerLevel level, MarsData data) {
        if (data.aim > 0) {
            data.aim--;
            data.warmth += data.mirrors * 1.5f / 24000 * PocketSun.TERRA.get().floatValue();
        }
        // плотный воздух сам держит тепло
        data.warmth = Math.min(100, data.warmth + data.gas * 0.03f / 24000 * PocketSun.TERRA.get().floatValue());
        data.gas = Math.min(100, data.gas);
        data.terra = now(data);
        int stage = 0;
        for (int at : STAGES) if (data.terra >= at) stage++;
        if (stage > data.green) {
            data.green = stage;
            announce(level, stage);
        } else if (stage < data.green) data.green = stage;
        if (data.terra < THAW) return;
        green(level, data);
        if (data.terra >= TREES && level.getGameTime() % 900 == 0) herd(level);
    }

    static void add(ServerLevel level, float gas) {
        MarsData data = MarsData.get(level.getServer());
        data.gas = Math.min(100, data.gas + gas * PocketSun.TERRA.get().floatValue());
    }

    private static void announce(ServerLevel level, int stage) {
        String key = "pocketsun.terra.stage" + stage;
        for (ServerPlayer player : level.players()) {
            if (stage == 5) MarsEvents.award(player, "new_world");
            else if (stage == 2) MarsEvents.award(player, "blue_sky");
            if (PocketSun.SCENES.get() && !player.isPassenger() && !player.isSpectator() && level.canSeeSky(player.blockPosition())) {
                MarsNetwork.guard(player, 200);
                PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(6, player.blockPosition(), stage, key));
            }
            else MarsEvents.title(player, key, key + ".sub");
        }
    }

    // ------------------------------------------------------------------ земля и вода

    private static int settled;
    private static final ArrayDeque<ChunkPos> QUEUE = new ArrayDeque<>();

    static void clear() {
        QUEUE.clear();
        HEIGHTS.clear();
        settled = 0;
    }

    /** Чанки вокруг игроков догоняют планету шагами по пять процентов, ближние раньше. */
    private static void green(ServerLevel level, MarsData data) {
        // после запуска мира комнаты с воздухом сперва должны найтись
        if (++settled < 200) return;
        int step = (int) data.terra / 5 * 5;
        if (QUEUE.isEmpty() && level.getGameTime() % 20 == 0) {
            List<ChunkPos> found = new ArrayList<>();
            for (ServerPlayer player : level.players()) {
                ChunkPos mid = player.chunkPosition();
                for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(mid.x + x, mid.z + z);
                    if (chunk != null && chunk.getData(Mars.GREEN.get()) < step) found.add(chunk.getPos());
                }
                found.sort(Comparator.comparingInt(p -> p.getChessboardDistance(mid)));
            }
            QUEUE.addAll(found.subList(0, Math.min(60, found.size())));
        }
        for (int i = 0; i < 1 && !QUEUE.isEmpty(); i++) {
            ChunkPos at = QUEUE.poll();
            LevelChunk chunk = level.getChunkSource().getChunkNow(at.x, at.z);
            // соседи нужны, чтобы деревья и вода не вызывали загрузку
            boolean ready = chunk != null;
            for (int x = -1; x <= 1 && ready; x++) for (int z = -1; z <= 1; z++) ready &= level.getChunkSource().getChunkNow(at.x + x, at.z + z) != null;
            if (!ready || chunk.getData(Mars.GREEN.get()) >= step) continue;
            grow(level, chunk, data, chunk.getData(Mars.GREEN.get()), step);
            chunk.setData(Mars.GREEN.get(), step);
        }
    }

    /** Уровень воды: сперва ручьи на дне каньонов, к концу - широкие реки. */
    static int sea(float terra) {
        return terra < 30 ? -100 : (int) (14 + 38 * Mth.clamp((terra - 30) / 60, 0, 1));
    }

    private static float hash(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535f;
    }

    /** Плавные пятна размером size блоков. */
    private static float patch(int x, int z, int size, int salt) {
        int cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
        float fx = Math.floorMod(x, size) / (float) size, fz = Math.floorMod(z, size) / (float) size;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        return Mth.lerp(fz, Mth.lerp(fx, hash(cx, cz, salt), hash(cx + 1, cz, salt)), Mth.lerp(fx, hash(cx, cz + 1, salt), hash(cx + 1, cz + 1, salt)));
    }

    private static boolean soil(BlockState state) {
        return state.is(Mars.REGOLITH.get()) || state.is(Mars.SAND.get()) || state.is(Mars.STONE.get()) || state.is(Mars.OCHRE.get()) || state.is(Mars.PALE.get()) || state.is(Mars.COBBLE.get()) || state.is(Mars.SALT.get()) || state.is(Mars.BASALT.get()) || state.is(Mars.ROPE.get());
    }

    // ------------------------------------------------------------------ реки

    private static final java.util.HashMap<Long, Integer> HEIGHTS = new java.util.HashMap<>();
    public static final int RIVERS = 50;

    private static float field(float x, float z) {
        return wave(x, z, 230, 21) * 0.78f + wave(x, z, 67, 22) * 0.22f;
    }

    /** То же пятно, но в любой точке, а не только в целой. */
    private static float wave(float x, float z, int size, int salt) {
        float gx = x / size, gz = z / size;
        int cx = Mth.floor(gx), cz = Mth.floor(gz);
        float fx = gx - cx, fz = gz - cz;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        return Mth.lerp(fz, Mth.lerp(fx, hash(cx, cz, salt), hash(cx + 1, cz, salt)), Mth.lerp(fx, hash(cx, cz + 1, salt), hash(cx + 1, cz + 1, salt)));
    }

    /** Расстояние до середины русла, примерно в блоках. */
    static float river(int x, int z) {
        float f = field(x, z) - 0.5f, dx = field(x + 2, z) - field(x - 2, z), dz = field(x, z + 2) - field(x, z - 2);
        return Math.abs(f) / Math.max(0.0035f, Mth.sqrt(dx * dx + dz * dz) / 4);
    }

    /** Высота равнины по задумке генератора: от неё, а не от построек, зависит уровень реки. */
    static int plain(ServerLevel level, int gx, int gz) {
        long key = (long) gx << 32 | gz & 0xFFFFFFFFL;
        Integer known = HEIGHTS.get(key);
        if (known != null) return known;
        if (HEIGHTS.size() > 30000) HEIGHTS.clear();
        int height = level.getChunkSource().getGenerator().getBaseHeight(gx * 16, gz * 16, Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        HEIGHTS.put(key, height);
        return height;
    }

    private static int low(ServerLevel level, int gx, int gz) {
        return Math.min(Math.min(plain(level, gx, gz), plain(level, gx + 1, gz)), Math.min(Math.min(plain(level, gx - 1, gz), plain(level, gx, gz + 1)), plain(level, gx, gz - 1)));
    }

    /** Уровень воды в русле или -999, если склон слишком крутой. */
    static int bed(ServerLevel level, int x, int z) {
        int gx = Math.floorDiv(x, 16), gz = Math.floorDiv(z, 16);
        int a = low(level, gx, gz), b = low(level, gx + 1, gz), c = low(level, gx, gz + 1), d = low(level, gx + 1, gz + 1);
        if (Math.max(Math.max(a, b), Math.max(c, d)) - Math.min(Math.min(a, b), Math.min(c, d)) > 12) return -999;
        float fx = Math.floorMod(x, 16) / 16f, fz = Math.floorMod(z, 16) / 16f;
        return (int) Mth.lerp(fz, Mth.lerp(fx, a, b), Mth.lerp(fx, c, d)) - 2;
    }

    /** База рядом: воду и русла туда не пускаем. */
    private static boolean home(ServerLevel level, ChunkPos at, MarsData data) {
        BlockPos mid = at.getMiddleBlockPosition(60);
        if (Awake.near(data, mid, 24) || Oxygen.nearRoom(level, mid, 40) || data.built && Math.hypot(data.crash.getX() - mid.getX(), data.crash.getZ() - mid.getZ()) < 44) return true;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(at.x + x, at.z + z);
            if (chunk != null) for (var entity : chunk.getBlockEntities().values()) if (entity instanceof Machine.Entity || entity instanceof Titan.Entity || entity instanceof Cable.Entity) return true;
        }
        return false;
    }

    private static boolean bare(BlockState state) {
        return state.isAir() || state.canBeReplaced() || state.getBlock() instanceof MarsPlants.Flower;
    }

    // ------------------------------------------------------------------ превращение чанка

    private static void grow(ServerLevel level, LevelChunk chunk, MarsData data, float was, float terra) {
        int sea = sea(terra), x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        boolean home = home(level, chunk.getPos(), data);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockState state = level.getBlockState(p.set(x, top, z));
            float h = hash(x, z, 1);
            // уже залитый столб только доливаем
            if (state.is(Blocks.WATER)) {
                if (top >= sea && state.getFluidState().isSource() || home) continue;
                while (state.is(Blocks.WATER) && top > sea - 60) state = level.getBlockState(p.set(x, --top, z));
                if (top < sea) flood(level, p, x, z, top, sea, terra, state);
                continue;
            }
            // полярный снег и лёд тают пятнами
            if (state.is(Blocks.SNOW_BLOCK)) {
                if (terra < THAW + h * 22 + patch(x, z, 21, 2) * 14) continue;
                while (state.is(Blocks.SNOW_BLOCK)) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                    state = level.getBlockState(p.move(0, -1, 0));
                }
                top = p.getY();
            }
            if (state.is(Mars.ICE.get())) {
                if (terra < 36 + h * 12 + patch(x, z, 17, 3) * 34) continue;
                boolean bowl = true;
                for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) bowl &= level.getBlockState(p.relative(side)).isSolid() || level.getBlockState(p.relative(side)).is(Blocks.WATER);
                level.setBlock(p, (bowl ? Blocks.WATER : Mars.REGOLITH.get()).defaultBlockState(), 18);
                if (bowl) continue;
                state = Mars.REGOLITH.get().defaultBlockState();
            }
            boolean natural = MarsFeatures.ground(state) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT);
            if (!natural) continue;
            if (top < sea) {
                if (home) continue;
                // берег не размываем: заполняем только то, что открыто небу
                if (state.is(Blocks.GRASS_BLOCK)) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 18);
                else if (h < 0.35f && soil(state)) level.setBlock(p, (h < 0.12f ? Blocks.CLAY : Mars.SAND.get()).defaultBlockState(), 18);
                flood(level, p, x, z, top, sea, terra, state);
                continue;
            }
            if (terra >= RIVERS && !home && bare(level.getBlockState(p.set(x, top + 1, z)))) {
                float far = river(x, z), wide = 2.6f + 2.4f * patch(x, z, 90, 23);
                int bed = far < wide + 6 ? bed(level, x, z) : -999;
                if (bed > sea && top <= bed + 16) {
                    // русло глубже к середине, берега срезаны полого
                    int floor = far < wide ? bed - 1 - (int) (2.4f * (1 - far / wide)) : bed + 1 + (int) ((far - wide) * 1.3f);
                    if (far < wide || top > floor) {
                        for (int y = top + 1; y > floor; y--) if (!level.getBlockState(p.set(x, y, z)).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                        top = Math.min(top, floor);
                        BlockState ground = level.getBlockState(p.set(x, top, z));
                        if (ground.isAir()) continue;
                        state = (far < wide ? h < 0.2f ? Blocks.CLAY : h < 0.5f ? Blocks.GRAVEL : Mars.SAND.get() : Mars.REGOLITH.get()).defaultBlockState();
                        if (MarsFeatures.ground(ground) || !ground.isSolid() || ground.is(Mars.TITANIUM.get()) || ground.is(Mars.HEMATITE.get()) || ground.is(Mars.COPPER.get())) level.setBlock(p, state, 18);
                        if (far < wide) {
                            flood(level, p, x, z, top, bed, terra, state);
                            continue;
                        }
                    }
                }
            }
            plants(level, p, x, top, z, state, was, terra, sea, h);
        }
    }

    private static void flood(ServerLevel level, BlockPos.MutableBlockPos p, int x, int z, int top, int sea, float terra, BlockState floor) {
        for (int y = top + 1; y <= sea; y++) {
            BlockState old = level.getBlockState(p.set(x, y, z));
            if (old.isAir() || old.canBeReplaced() && !old.getFluidState().isSource()) level.setBlock(p, Blocks.WATER.defaultBlockState(), 18);
        }
        if (terra > 65 && floor.isSolid() && hash(x, z, 4) < 0.16f && sea - top > 1) level.setBlock(p.set(x, top + 1, z), Blocks.SEAGRASS.defaultBlockState(), 18);
    }

    private static void plants(ServerLevel level, BlockPos.MutableBlockPos p, int x, int top, int z, BlockState state, float was, float terra, int sea, float h) {
        if (terra < 45) return;
        BlockState above = level.getBlockState(p.set(x, top + 1, z));
        boolean free = bare(above) && !above.is(Blocks.WATER), fresh = false;
        if (!state.is(Blocks.GRASS_BLOCK)) {
            if (!soil(state) || !free) return;
            // у воды зеленеет раньше, на лаве и соли позже
            float need = 45 + patch(x, z, 26, 5) * 34 + h * 10 - Mth.clamp(16 - (top - sea), 0, 16) - Mth.clamp(20 - river(x, z), 0, 16) + (state.is(Mars.ROPE.get()) || state.is(Mars.BASALT.get()) ? 16 : 0) + Math.max(0, top - 110) * 0.3f;
            if (terra < need) return;
            level.setBlock(p.set(x, top, z), Blocks.GRASS_BLOCK.defaultBlockState(), 18);
            for (int d = 1; d < 3; d++) if (soil(level.getBlockState(p.set(x, top - d, z)))) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 18);
            fresh = true;
        }
        if (!free) return;
        // рощи и поляны
        float r = hash(x, z, 6), when = TREES - 8 + hash(x, z, 7) * 26, wood = patch(x, z, 90, 10) > 0.55f ? 0.976f : 0.9965f;
        p.set(x, top + 1, z);
        if (r > wood && when > was && when <= terra) {
            boolean cold = level.getBiome(p).unwrapKey().map(key -> key.location().getPath().contains("polar")).orElse(false);
            ResourceKey<ConfiguredFeature<?, ?>> tree = cold ? TreeFeatures.SPRUCE : patch(x, z, 60, 8) > 0.6f ? TreeFeatures.BIRCH : hash(x, z, 9) > 0.95f ? TreeFeatures.CHERRY : hash(x, z, 9) > 0.80f ? TreeFeatures.FANCY_OAK : TreeFeatures.OAK;
            if (!above.isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
            level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(tree).map(Holder::value).ifPresent(feature -> feature.place(level, level.getChunkSource().getGenerator(), level.random, p.immutable()));
        } else if (fresh && above.isAir() && r < 0.30f) level.setBlock(p, (r < 0.24f ? Blocks.SHORT_GRASS : r < 0.26f ? Blocks.FERN : r < 0.275f ? Blocks.DANDELION : r < 0.29f ? Blocks.POPPY : Blocks.CORNFLOWER).defaultBlockState(), 18);
    }

    /** На траву возвращаются земные животные. */
    private static void herd(ServerLevel level) {
        ServerPlayer player = level.getRandomPlayer();
        if (player == null || level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(70)).size() > 14) return;
        double angle = level.random.nextDouble() * Math.PI * 2, far = 28 + level.random.nextInt(30);
        BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(player.getX() + Math.cos(angle) * far, 0, player.getZ() + Math.sin(angle) * far));
        if (!level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK)) return;
        EntityType<?> type = List.<EntityType<?>>of(EntityType.COW, EntityType.SHEEP, EntityType.CHICKEN, EntityType.PIG, EntityType.RABBIT, EntityType.HORSE).get(level.random.nextInt(6));
        for (int i = 0; i < 2 + level.random.nextInt(2); i++) type.spawn(level, at.offset(i, 0, 0), MobSpawnType.EVENT);
    }

    public static boolean set(MinecraftServer server, int percent) {
        ServerLevel level = server.getLevel(Mars.LEVEL);
        if (level == null) return false;
        MarsData data = MarsData.get(server);
        data.warmth = data.gas = percent;
        data.terra = percent;
        data.setDirty();
        return true;
    }
}
