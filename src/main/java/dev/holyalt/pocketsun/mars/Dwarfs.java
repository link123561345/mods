package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.mars.VenusShape.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Карликовые планеты: погода Плутона и Эриды, сутки Хаумеа, условия для реликтового бура и то, что разбросано вокруг. */
public final class Dwarfs {
    /** За сколько тиков предупреждают, сколько длится, сколько тиков в сутках Хаумеа. */
    public static final int WARN = 1200, LONG = 3600, SPIN = 4800;

    /** Номер мира из DwarfShape или -1. */
    static int world(Level level) {
        int world = Galilean.world(level);
        return world >= DwarfShape.PLUTO ? world : -1;
    }

    public static boolean here(Level level) {
        return world(level) >= 0;
    }

    /** Чья здесь погода: 0 - Плутон, 1 - Эрида, -1 - погоды нет. */
    static int sky(Level level) {
        int world = world(level);
        return world == DwarfShape.PLUTO ? 0 : world == DwarfShape.ERIS ? 1 : -1;
    }

    static boolean rough(ServerLevel level) {
        int k = sky(level);
        return k >= 0 && MarsData.get(level.getServer()).dwarfLeft[k] > 0;
    }

    static boolean warned(ServerLevel level) {
        int k = sky(level);
        return k >= 0 && MarsData.get(level.getServer()).dwarfNext[k] <= WARN;
    }

    /** Время суток на Хаумеа от 0 до 1, как у обычного неба: 0 - полдень. Оборот занимает четыре минуты. */
    public static float spin(Level level, float partial) {
        return ((level.getGameTime() + 600) % SPIN + partial) / SPIN;
    }

    static boolean lit(Level level) {
        float t = spin(level, 0);
        return t < 0.27f || t > 0.73f;
    }

    static void tick(ServerLevel level) {
        int k = sky(level);
        if (k < 0) return;
        MarsData data = MarsData.get(level.getServer());
        String key = k == 0 ? "pocketsun.pluto.wind" : "pocketsun.eris.fall";
        if (data.dwarfLeft[k] > 0) {
            if (--data.dwarfLeft[k] == 0) {
                data.dwarfNext[k] = Rules.gap(16000 + level.random.nextInt(12000));
                for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key + ".over"), true);
            }
            if (level.getGameTime() % 20 == 0) for (ServerPlayer player : level.players()) if (level.canSeeSky(player.blockPosition().above())) MarsEvents.award(player, k == 0 ? "nitrogen_wind" : "air_fall");
            // воздух Плутона редкий: ветер толкает, но с ног не сбивает
            if (k == 0) Jupiter.push(level, 0.22);
        } else if (data.dwarfNext[k]-- == WARN) for (ServerPlayer player : level.players()) MarsEvents.title(player, key, key + ".sub");
        else if (data.dwarfNext[k] <= 0) data.dwarfLeft[k] = LONG;
        if (level.getGameTime() % 100 == 0) data.setDirty();
        if (k == 1) frost(level, data.dwarfLeft[k] > 0);
    }

    /** Воздух Эриды ложится инеем в пару слоёв, а после медленно испаряется. */
    private static void frost(ServerLevel level, boolean falls) {
        RandomSource random = level.random;
        for (ServerPlayer player : level.players()) for (int i = 0; i < (falls ? 24 : 8); i++) {
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, player.blockPosition().offset(random.nextInt(81) - 40, 0, random.nextInt(81) - 40));
            if (!level.isLoaded(top)) continue;
            BlockState now = level.getBlockState(top);
            int deep = now.is(Blocks.SNOW) ? now.getValue(SnowLayerBlock.LAYERS) : 0;
            if (falls && deep < 3 && (deep > 0 || now.isAir()) && MarsFeatures.ground(level.getBlockState(top.below()))) level.setBlock(top, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, deep + 1), 2);
            else if (!falls && deep > 0) level.setBlock(top, deep == 1 ? Blocks.AIR.defaultBlockState() : now.setValue(SnowLayerBlock.LAYERS, deep - 1), 2);
        }
    }

    static void player(ServerPlayer player, ServerLevel level, int kind, Field field, BlockPos at) {
        if (kind == DwarfShape.PLUTO && DwarfShape.sputnik(field, at.getX(), at.getZ()) < 0.9) MarsEvents.award(player, "pluto_heart_walk");
        if (kind == DwarfShape.PLUTO && DwarfShape.wright(at.getX(), at.getZ()) < 0.42 && at.getY() > 140) MarsEvents.award(player, "wright_mons");
        if (kind == DwarfShape.CHARON && DwarfShape.serenity(field, at.getX(), at.getZ()) < 0.6 && at.getY() < 64) MarsEvents.award(player, "serenity");
        if (kind == DwarfShape.HAUMEA && DwarfShape.shards(field, at.getX(), at.getZ()) > 0.8) MarsEvents.award(player, "shard_field");
        if (kind == DwarfShape.ERIS && Math.abs(DwarfShape.rift(field, at.getX(), at.getZ())) < 14 && at.getY() < 60) MarsEvents.award(player, "discord");
    }

    // ------------------------------------------------------------------ реликтовый бур

    /**
     * Что мешает буру: 1 - ничего, 2 - не тот мир, 3 - на Плутоне нужна равнина Спутника, 4 - на Хароне красная шапка,
     * 5 - на Хаумеа зашло Солнце, 6 - на Макемаке рядом греется генератор, 7 - на Эриде воздух ещё не выпал (работает впятеро медленнее).
     */
    static int relic(ServerLevel level, BlockPos pos) {
        int kind = world(level);
        if (kind < 0) return 2;
        Field field = Galilean.field(level);
        int zone = DwarfShape.zone(kind, field, pos.getX(), pos.getZ());
        return switch (kind) {
            case DwarfShape.PLUTO -> zone == 1 ? 1 : 3;
            case DwarfShape.CHARON -> zone == 2 ? 1 : 4;
            case DwarfShape.HAUMEA -> lit(level) ? 1 : 5;
            case DwarfShape.MAKEMAKE -> {
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-10, -5, -10), pos.offset(10, 5, 10)))
                    if (level.getBlockState(p).getBlock() instanceof Machine machine && machine.kind.generator() && level.getBlockState(p).getValue(Machine.LIT)) yield 6;
                yield 1;
            }
            default -> rough(level) ? 1 : 7;
        };
    }

    static net.minecraft.world.item.ItemStack sample(Level level) {
        int kind = world(level);
        return kind < 0 ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(Mars.SAMPLES.get(kind - DwarfShape.PLUTO).get());
    }

    // ------------------------------------------------------------------ украшения

    static void decorate(WorldGenLevel level, Field f, RandomSource random, int kind, int x0, int z0) {
        int x = x0 + 4 + random.nextInt(8), z = z0 + 4 + random.nextInt(8), zone = DwarfShape.zone(kind, f, x, z);
        if (kind == DwarfShape.PLUTO && zone == 1 && random.nextInt(6) == 0) iceberg(level, random, x, z);
        if (kind == DwarfShape.HAUMEA && (zone == 2 ? random.nextInt(4) > 0 : random.nextInt(14) == 0)) shard(level, random, x, z, zone == 2 ? 9 + random.nextInt(15) : 4 + random.nextInt(5));
        if (kind == DwarfShape.MAKEMAKE && zone == 2 && random.nextInt(3) == 0) seep(level, random, x, z);
        if (kind == DwarfShape.ERIS && zone == 2 && random.nextInt(3) == 0) shard(level, random, x, z, 5 + random.nextInt(8));
        if (kind == DwarfShape.CHARON && zone == 1 && random.nextInt(5) == 0) shard(level, random, x, z, 4 + random.nextInt(4));
    }

    private static int top(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    /** Глыба водяного льда, которую ледник унёс от берега. */
    private static void iceberg(WorldGenLevel level, RandomSource random, int x, int z) {
        int y = top(level, x, z), high = 4 + random.nextInt(9);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double lx = random.nextDouble() * 0.7 - 0.35, lz = random.nextDouble() * 0.7 - 0.35, w = 2.2 + random.nextDouble() * 1.8;
        for (int h = -3; h <= high; h++) for (int i = -6; i <= 6; i++) for (int k = -6; k <= 6; k++) {
            double r = w * (1 - Math.max(0, h) / (high + 1.5));
            if (Math.abs(i - lx * h) + Math.abs(k - lz * h) * 1.2 <= r * 1.5) level.setBlock(p.set(x + i, y + h, z + k), (h > high - 2 ? Mars.PLUTO_THOLIN : Mars.PLUTO_ICE).get().defaultBlockState(), 2);
        }
    }

    /** Наклонный гранёный кристалл: на Хаумеа прозрачный, на Эриде синий, на Хароне из аммиачного льда. */
    private static void shard(WorldGenLevel level, RandomSource random, int x, int z, int high) {
        int kind = Galilean.world(level.getLevel()), y = top(level, x, z);
        BlockState body = (kind == DwarfShape.HAUMEA ? Mars.HAUMEA_CRYSTAL : kind == DwarfShape.ERIS ? Mars.ERIS_DEEP_ICE : Mars.CHARON_ICE).get().defaultBlockState();
        double turn = random.nextDouble() * 6.28, lean = 0.15 + random.nextDouble() * 0.35, w = Math.min(2.4, 0.8 + high * 0.10);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int h = -3; h <= high; h++) for (int i = -10; i <= 10; i++) for (int k = -10; k <= 10; k++) {
            double a = i - Math.cos(turn) * lean * h, b = k - Math.sin(turn) * lean * h, r = h > high - 4 ? w * (high + 1 - h) / 5 : w;
            // от середины чанка дальше шестнадцати блоков писать нельзя
            if (Math.max(Math.abs(a), Math.max(Math.abs(a * 0.5 + b * 0.87), Math.abs(a * 0.5 - b * 0.87))) <= r) level.setBlock(p.set(x + i, y + h, z + k), body, 2);
        }
    }

    /** Метановый выход: тёмная лужа смолы и светящийся лёд вокруг. */
    private static void seep(WorldGenLevel level, RandomSource random, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = -4; i <= 4; i++) for (int k = -4; k <= 4; k++) {
            double d = Math.hypot(i, k) + random.nextDouble();
            if (d > 4.4) continue;
            p.set(x + i, top(level, x + i, z + k) - 1, z + k);
            if (MarsFeatures.ground(level.getBlockState(p))) level.setBlock(p, d < 1.2 ? Mars.FUMAROLE.get().defaultBlockState() : Mars.MAKEMAKE_TAR.get().defaultBlockState(), 2);
        }
    }

    /** Привал первой экспедиции в сорока шагах от площадки: модуль с сундуком, на Плутоне рядом стоит макет «Новых горизонтов». */
    static void camp(ServerLevel level, BlockPos pad, int place) {
        RandomSource random = RandomSource.create(pad.asLong() + place);
        BlockPos best = null;
        int flat = 99;
        for (int i = 0; i < 16; i++) {
            int x = pad.getX() + (int) (Math.cos(i * 0.39) * 44), z = pad.getZ() + (int) (Math.sin(i * 0.39) * 44), low = 999, high = -999;
            for (int[] d : new int[][]{{0, 0}, {-5, 0}, {5, 0}, {0, -5}, {0, 5}}) {
                level.getChunk(x + d[0] >> 4, z + d[1] >> 4);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x + d[0], z + d[1]);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (high - low < flat) {
                flat = high - low;
                best = new BlockPos(x, low, z);
            }
        }
        if (best == null || flat > 9) return;
        BlockState hull = Mars.HULL.get().defaultBlockState(), glass = Mars.HULL_GLASS.get().defaultBlockState();
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) for (int y = -4; y <= 9; y++) {
            BlockPos at = best.offset(x, y, z);
            boolean inside = Math.abs(x) < 4 && Math.abs(z) < 3 && y >= 0 && y < 3, wall = y >= 0 && y <= 3 && Math.abs(x) + Math.abs(z) < 7;
            if (y < 0) {
                if (y == -1 || !level.getBlockState(at).isSolid()) level.setBlock(at, hull, 2);
            } else level.setBlock(at, inside || !wall || x == 4 && Math.abs(z) < 1 && y < 2 ? Blocks.AIR.defaultBlockState() : y == 1 && x == 0 ? glass : hull, 2);
        }
        level.setBlock(best.offset(-3, 0, 0), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, net.minecraft.core.Direction.EAST), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, best.offset(-3, 0, 0), ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/dwarf_camp")));
        level.setBlock(best.offset(-3, 2, 2), Mars.HULL_LIGHT.get().defaultBlockState(), 2);
        for (int y = 4; y < 9; y++) level.setBlock(best.offset(0, y, 0), Mars.GLOW_PILLAR.get().defaultBlockState(), 2);
        level.setBlock(best.offset(0, 9, 0), Mars.HULL_LIGHT.get().defaultBlockState(), 2);
        if (place != Flight.PLUTO) return;
        // тарелка, треугольный корпус и изотопный генератор на штанге
        BlockPos probe = best.offset(0, 0, 9);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            level.getChunk(probe.getX() + x >> 4, probe.getZ() + z >> 4);
            for (int y = -3; y < 8; y++) if (y < 0 ? !level.getBlockState(probe.offset(x, y, z)).isSolid() : true) level.setBlock(probe.offset(x, y, z), y < 0 ? Mars.PLUTO_ICE.get().defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
        for (int[] c : new int[][]{{-1, -1}, {1, -1}, {0, 1}}) level.setBlock(probe.offset(c[0], 0, c[1]), Mars.GLOW_PILLAR.get().defaultBlockState(), 2);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (z < 1 || x == 0) level.setBlock(probe.offset(x, 1, z), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < 2.6) level.setBlock(probe.offset(x, Math.hypot(x, z) > 1.5 ? 3 : 2, z), Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
        level.setBlock(probe.offset(0, 3, 0), Blocks.LIGHTNING_ROD.defaultBlockState(), 2);
        for (int x = 2; x <= 3; x++) level.setBlock(probe.offset(x, 1, 0), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
    }

    private Dwarfs() {
    }
}
