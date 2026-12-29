package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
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

/** Юпитер: твёрдой поверхности нет. Ракета раскрывает платформу на аэростатах, ниже давление сминает всё. */
@EventBusSubscriber(modid = "pocketsun")
public final class Jupiter {
    /** Высота платформы и высота, ниже которой давит атмосфера. */
    public static final int DECK = 120, DEEP = 60;
    private static final int R = 13;

    public static boolean here(Level level) {
        return level.dimension() == Space.JUPITER;
    }

    /** Давление в атмосферах: на платформе одна, ниже быстро растёт. */
    public static int pressure(double y) {
        return (int) Math.round(Math.pow(2, (DECK - y) / 18.0));
    }

    /** Сколько градусов снаружи: чем глубже, тем теплее. */
    public static int celsius(double y) {
        return (int) Math.round(-108 + Math.max(0, DECK - y) * 1.9);
    }

    static void player(ServerPlayer player) {
        if (player.getY() >= DEEP || player.isCreative() || player.isSpectator() || player.tickCount % 10 != 0) return;
        player.hurt(MarsDamage.of(player.level(), MarsDamage.CRUSH, null), player.getY() < 10 ? 40 : 2 + (float) (DEEP - player.getY()) / 8);
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        Base.tick(level);
        storm(level);
        // молнии бьют между облаками вокруг платформы, но не в неё
        if (level.random.nextInt(Math.max(30, Rules.gap(160))) == 0) {
            ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
            double a = level.random.nextDouble() * Math.PI * 2, far = 46 + level.random.nextDouble() * 50;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) return;
            bolt.moveTo(near.getX() + Math.cos(a) * far, DECK - 50 + level.random.nextInt(40), near.getZ() + Math.sin(a) * far);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    /** За сколько тиков предупреждают о красном смерче и сколько он идёт. */
    public static final int WARN = 1200, LONG = 2400;

    /** Большое Красное Пятно задевает платформу краем: ветер сносит всех, кто не держится, зато газозаборники и ветряки работают втрое сильнее. */
    private static void storm(ServerLevel level) {
        MarsData data = MarsData.get(level.getServer());
        if (data.jupiterLeft > 0) {
            if (--data.jupiterLeft == 0) {
                data.jupiterNext = Rules.gap(20000 + level.random.nextInt(12000));
                for (ServerPlayer player : level.players()) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.jupiter.storm.over"), true);
            }
            for (ServerPlayer player : level.players()) MarsEvents.award(player, "red_storm");
            push(level, 0.85);
        } else if (data.jupiterNext-- == WARN) {
            for (ServerPlayer player : level.players()) MarsEvents.title(player, "pocketsun.jupiter.storm", "pocketsun.jupiter.storm.sub");
        } else if (data.jupiterNext <= 0) data.jupiterLeft = LONG;
        if (level.getGameTime() % 100 == 0) data.setDirty();
    }

    /** Порывы сносят всех, кто стоит под открытым небом и не пригнулся. */
    static void push(ServerLevel level, double power) {
        double turn = level.getGameTime() * 0.004, gust = 0.55 + 0.45 * Math.sin(level.getGameTime() * 0.05);
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator() || player.isPassenger() || !level.canSeeSky(BlockPos.containing(player.getEyePosition())) || Flight.aboard(level, player.blockPosition().above())) continue;
            // пригнувшись, на палубе можно устоять
            if (player.tickCount % 5 != 0 || player.isShiftKeyDown() && player.onGround()) continue;
            double force = (player.onGround() ? power : power * 0.26) * gust;
            player.setDeltaMovement(player.getDeltaMovement().add(Math.cos(turn) * force, 0.01, Math.sin(turn) * force));
            player.hurtMarked = true;
        }
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** Платформа раскрывается при первой посадке: палуба, перила, фермы и четыре баллона с горячим водородом. */
    static void unfold(ServerLevel level, BlockPos pad) {
        for (int cx = pad.getX() - 20 >> 4; cx <= pad.getX() + 20 >> 4; cx++) for (int cz = pad.getZ() - 20 >> 4; cz <= pad.getZ() + 20 >> 4; cz++) level.getChunk(cx, cz);
        if (!level.isEmptyBlock(pad.below())) return;
        Block wall = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id("solar_steel_plating_wall"));
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > R + 0.3) continue;
            boolean rim = false, beam = x == 0 || z == 0;
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) rim |= Math.hypot(x + i, z + k) > R + 0.3;
            put(level, pad.offset(x, -1, z), rim ? Mars.HAZARD.get() : Math.abs(d - 7) < 0.55 ? Mars.HULL_LIGHT.get() : beam ? Mars.SOLAR_PANEL_BLOCK.get() : Mars.SOLAR_PLATING.get());
            if (rim) {
                // перила с проходами по четырём сторонам
                if (Math.abs(x) > 1 && Math.abs(z) > 1) put(level, pad.offset(x, 0, z), wall);
            }
            if (beam && !rim) put(level, pad.offset(x, -2, z), Mars.HULL.get());
        }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            BlockPos mid = pad.offset(sx * 11, -7, sz * 11);
            for (int x = -5; x <= 5; x++) for (int y = -5; y <= 5; y++) for (int z = -5; z <= 5; z++) {
                double d = Math.sqrt(x * x + y * y + z * z);
                if (d <= 5.2 && d > 4.1) put(level, mid.offset(x, y, z), y == 0 ? Mars.HAZARD.get() : Mars.SHELL.get());
            }
            // ферма от баллона к палубе
            for (int k = 0; k < 7; k++) put(level, pad.offset(sx * (4 + k), -2 - k / 3, sz * (4 + k)), Mars.HULL.get());
        }
        // перила соединяются, когда стоят уже все
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            BlockPos at = pad.offset(x, 0, z);
            BlockState state = level.getBlockState(at);
            if (state.is(wall)) level.setBlock(at, Block.updateFromNeighbourShapes(state, level, at), 2);
        }
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        for (int k = 3; k < 12; k++) level.setBlock(pad.offset(0, -k, 0), chain, 2);
        put(level, pad.offset(0, -12, 0), Mars.HULL_LIGHT.get());
    }

    private Jupiter() {
    }
}
