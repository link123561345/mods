package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Уран и Нептун: бездна холоднее, чем у Сатурна. На Уране идёт алмазный дождь, на Нептуне приходит Тёмное пятно. */
@EventBusSubscriber(modid = "pocketsun")
public final class IceGiant {
    public static final int WARN = 1200, LONG = 3000;
    private static final int R = 17;

    public static boolean here(Level level) {
        return uranus(level) || neptune(level);
    }

    public static boolean uranus(Level level) {
        return level.dimension() == Space.URANUS;
    }

    public static boolean neptune(Level level) {
        return level.dimension() == Space.NEPTUNE;
    }

    /** Идёт ли сейчас непогода этой планеты. */
    static boolean rough(ServerLevel level) {
        return MarsData.get(level.getServer()).iceLeft[neptune(level) ? 1 : 0] > 0;
    }

    static int next(ServerLevel level) {
        return MarsData.get(level.getServer()).iceNext[neptune(level) ? 1 : 0];
    }

    static int celsius(Level level, double y) {
        return (int) Math.round((neptune(level) ? -201 : -197) + Math.max(0, Jupiter.DECK - y) * 1.5);
    }

    /** Ветер: на Нептуне самый быстрый во всей системе, в Тёмном пятне он ещё втрое сильнее. */
    static double breeze(ServerLevel level) {
        return neptune(level) ? rough(level) ? 900 : 300 : rough(level) ? 240 : 120;
    }

    /**
     * Магнитное поле у обеих планет наклонено и сдвинуто, поэтому на месте оно всё время то сильнее, то слабее.
     * Полный оборот - десять минут. Возвращает долю от 0.35 до 1.
     */
    static double field(ServerLevel level) {
        double turn = level.getGameTime() * Math.PI * 2 / 12000;
        return 0.675 + 0.225 * Math.sin(turn) + 0.10 * Math.sin(turn * 2.7 + 1);
    }

    static void player(ServerPlayer player) {
        if (player.getY() >= Jupiter.DEEP || player.isCreative() || player.isSpectator() || player.tickCount % 10 != 0) return;
        player.hurt(MarsDamage.of(player.level(), MarsDamage.CRUSH, null), player.getY() < 10 ? 40 : 2 + (float) (Jupiter.DEEP - player.getY()) / 8);
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        Base.tick(level);
        Isles.tick(level);
        MarsData data = MarsData.get(level.getServer());
        boolean neptune = neptune(level);
        int k = neptune ? 1 : 0;
        String key = neptune ? "pocketsun.neptune.storm" : "pocketsun.uranus.rain";
        if (data.iceLeft[k] > 0) {
            if (--data.iceLeft[k] == 0) {
                data.iceNext[k] = Rules.gap(18000 + level.random.nextInt(12000));
                for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key + ".over"), true);
            }
            if (level.getGameTime() % 20 == 0) for (ServerPlayer player : level.players()) MarsEvents.award(player, neptune ? "dark_spot" : "diamond_rain");
            if (neptune) Jupiter.push(level, 1.15);
        } else if (data.iceNext[k]-- == WARN) for (ServerPlayer player : level.players()) MarsEvents.title(player, key, key + ".sub");
        else if (data.iceNext[k] <= 0) data.iceLeft[k] = LONG;
        if (level.getGameTime() % 100 == 0) data.setDirty();
        if (level.random.nextInt(Math.max(40, Rules.gap(data.iceLeft[k] > 0 ? 80 : 520))) == 0) {
            ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
            double a = level.random.nextDouble() * Math.PI * 2, far = 60 + level.random.nextDouble() * 60;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) return;
            bolt.moveTo(near.getX() + Math.cos(a) * far, Jupiter.DECK - 64 + level.random.nextInt(40), near.getZ() + Math.sin(a) * far);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** Шестиугольная палуба с шестью причалами-лепестками. У Урана она из кольцевой стали, у Нептуна из небесной. */
    static void unfold(ServerLevel level, BlockPos pad) {
        for (int cx = pad.getX() - 34 >> 4; cx <= pad.getX() + 34 >> 4; cx++) for (int cz = pad.getZ() - 34 >> 4; cz <= pad.getZ() + 34 >> 4; cz++) level.getChunk(cx, cz);
        if (!level.isEmptyBlock(pad.below())) return;
        boolean neptune = neptune(level);
        Block plate = (neptune ? Mars.SKYSTEEL_PLATING : Mars.KRONIAN_PLATING).get(), panel = (neptune ? Mars.SKYSTEEL_PANEL : Mars.KRONIAN_PANEL).get(), light = Mars.HULL_LIGHT.get();
        Block wall = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id(neptune ? "skysteel_plating_wall" : "kronian_plating_wall"));
        for (int x = -R - 13; x <= R + 13; x++) for (int z = -R - 13; z <= R + 13; z++) {
            boolean deck = deck(x, z);
            if (!deck) continue;
            boolean rim = false;
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) rim |= !deck(x + i, z + k);
            double d = Math.hypot(x, z), hex = hex(x, z);
            boolean seam = Math.abs(hex - 8.5) < 0.55 || Math.abs(hex - 15) < 0.5;
            put(level, pad.offset(x, -1, z), rim ? Mars.HAZARD.get() : seam ? panel : d > 19 && petal(x, z) < 1.2 ? light : plate);
            if (rim) put(level, pad.offset(x, 0, z), wall);
            else if ((x + z & 3) == 0 && d > 6) put(level, pad.offset(x, -2, z), Mars.HULL.get());
        }
        // под лепестками баллоны с тёплым водородом
        for (int n = 0; n < 6; n++) {
            double a = Math.PI / 3 * n;
            BlockPos mid = pad.offset((int) Math.round(Math.cos(a) * 24), -7, (int) Math.round(Math.sin(a) * 24));
            for (int x = -5; x <= 5; x++) for (int y = -4; y <= 4; y++) for (int z = -5; z <= 5; z++) {
                double d = Math.sqrt(x * x + y * y * 1.5 + z * z);
                if (d <= 5.2 && d > 4.0) put(level, mid.offset(x, y, z), y == 0 ? panel : (neptune ? Mars.CAELIUM_BLOCK : Mars.RING_CERAMIC_BLOCK).get());
            }
        }
        for (int x = -R - 13; x <= R + 13; x++) for (int z = -R - 13; z <= R + 13; z++) {
            BlockPos at = pad.offset(x, 0, z);
            BlockState state = level.getBlockState(at);
            if (state.is(wall)) level.setBlock(at, Block.updateFromNeighbourShapes(state, level, at), 2);
        }
        for (int k = 3; k < 16; k++) level.setBlock(pad.offset(0, -k, 0), Blocks.CHAIN.defaultBlockState(), 2);
        put(level, pad.offset(0, -16, 0), light);
    }

    /** Расстояние до середины в шестиугольной мере. */
    private static double hex(int x, int z) {
        double a = Math.abs(x), b = Math.abs(z);
        return Math.max(b * 0.866 + a * 0.5, a);
    }

    /** Расстояние до середины ближайшей дорожки к лепестку. */
    private static double petal(int x, int z) {
        double best = 99;
        for (int n = 0; n < 6; n++) {
            double a = Math.PI / 3 * n, along = x * Math.cos(a) + z * Math.sin(a);
            if (along > 0) best = Math.min(best, Math.abs(-x * Math.sin(a) + z * Math.cos(a)));
        }
        return best;
    }

    private static boolean deck(int x, int z) {
        if (hex(x, z) <= R) return true;
        for (int n = 0; n < 6; n++) {
            double a = Math.PI / 3 * n;
            if (Math.hypot(x - Math.cos(a) * 24, z - Math.sin(a) * 24) <= 5.4) return true;
        }
        return Math.hypot(x, z) < 24 && petal(x, z) <= 2.2;
    }

    private IceGiant() {
    }
}
