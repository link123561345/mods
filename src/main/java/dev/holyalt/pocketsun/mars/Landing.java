package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.SunData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.network.PacketDistributor;

/** Переход между главами: после гибели Земли игроки оказываются у разбитой ракеты. */
public final class Landing {
    static void request(ServerPlayer player) {
        if (SunData.get(player.server).isDestroyed() && !player.getData(Mars.LANDED.get())) land(player);
    }

    public static void land(ServerPlayer player) {
        ServerLevel mars = player.server.getLevel(Mars.LEVEL);
        if (mars == null) return;
        MarsData data = MarsData.get(player.server);
        if (!data.built) {
            data.crash = settle(mars, data.chosen ? data.crash : findSite(mars));
            data.built = true;
            data.setDirty();
            Rocket.crash(mars, data.crash);
            // запасной срок: если клиент не начнёт сцену, ракета всё равно появится
            data.touchdown = 800;
        }
        player.setData(Mars.LANDED.get(), true);
        player.setGameMode(GameType.SURVIVAL);
        player.setData(Mars.AIR.get(), Oxygen.BASE);
        arrive(player, mars, data.crash);
        ItemStack guide = new ItemStack(Mars.GUIDE.get());
        if (!player.getInventory().contains(guide) && !player.getInventory().add(guide)) player.drop(guide, false);
        MarsEvents.award(player, "landing");
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600, 4, false, false));
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Scene(Rocket.base(data.crash), !data.touched));
    }

    /** Клиент загрузил Марс и начал сцену: до касания остаётся ровно столько же, сколько на экране. */
    static void begin(ServerPlayer player) {
        Safe.hold(player, 1200);
        MarsData data = MarsData.get(player.server);
        // время задаёт первый: остальные присоединяются к той же посадке
        if (data.built && !data.touched && !data.descending) {
            data.descending = true;
            data.touchdown = MarsNetwork.DESCENT;
        }
    }

    static void finish(ServerPlayer player) {
        if (!player.getData(Mars.LANDED.get()) || player.level().dimension() != Mars.LEVEL) return;
        MarsEvents.title(player, "pocketsun.chapter2", "pocketsun.chapter2.sub");
    }

    /** Ставит игрока рядом с пультом в шлеме и привязывает возрождение к месту крушения. */
    static void arrive(ServerPlayer player, ServerLevel mars, BlockPos crash) {
        BlockPos spot = free(player, mars, crash.offset(3, 0, 0));
        player.teleportTo(mars, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90, 0);
        player.setRespawnPosition(Mars.LEVEL, spot, 90, true, false);
        helmet(player);
        MarsEvents.gravity(player);
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(player.getData(Mars.AIR.get()), Oxygen.capacity(player), true, MarsData.get(player.server).storm > 0, MarsData.get(player.server).weather, 0, Math.round(MarsData.get(player.server).terra * 10), 0, -1));
    }

    /** Если на месте высадки уже кто-то стоит, следующий встаёт рядом, а не внутрь него. */
    private static BlockPos free(ServerPlayer player, ServerLevel mars, BlockPos spot) {
        for (int[] d : new int[][]{{0, 0}, {0, 1}, {0, -1}, {1, 0}, {1, 1}, {1, -1}, {0, 2}, {0, -2}, {1, 2}, {1, -2}, {2, 0}, {2, 1}, {2, -1}}) {
            BlockPos at = spot.offset(d[0], 0, d[1]);
            net.minecraft.world.phys.AABB body = player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            if (mars.noBlockCollision(null, body) && mars.players().stream().noneMatch(p -> p != player && p.getBoundingBox().intersects(body))) return at;
        }
        return spot;
    }

    static void helmet(ServerPlayer player) {
        if (Oxygen.hasHelmet(player)) return;
        ItemStack old = player.getItemBySlot(EquipmentSlot.HEAD).copy();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Mars.HELMET.get()));
        if (!old.isEmpty() && !player.getInventory().add(old)) player.drop(old, false);
    }

    /** Во время катсцены выбирает место и заранее строит вокруг него чанки. */
    public static void prepare(MinecraftServer server) {
        ServerLevel mars = server.getLevel(Mars.LEVEL);
        MarsData data = MarsData.get(server);
        if (mars == null || data.built) return;
        data.crash = findSite(mars);
        data.chosen = true;
        data.setDirty();
        ChunkPos centre = new ChunkPos(data.crash);
        mars.getChunkSource().addRegionTicket(TicketType.PORTAL, centre, 4, data.crash);
    }

    private static final int[][] PROBES = {{0, 0}, {-8, 0}, {17, 0}, {0, 8}, {0, -8}, {11, 7}, {11, -7}};

    /** Самое ровное место недалеко от начала координат. Чанки при этом не загружаются. */
    private static BlockPos findSite(ServerLevel level) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState random = level.getChunkSource().randomState();
        BlockPos best = new BlockPos(0, 80, 0);
        int bestScore = Integer.MAX_VALUE;
        for (int i = 0; i < 40 && bestScore > 2; i++) {
            double angle = i * 2.4, far = i * 20;
            int x = (int) (Math.cos(angle) * far), z = (int) (Math.sin(angle) * far);
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int[] d : PROBES) {
                int y = generator.getBaseHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, level, random);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            int score = high - low + (level.getBiome(new BlockPos(x, high, z)).is(Mars.id("polar_cap")) ? 20 : 0);
            if (score < bestScore) {
                bestScore = score;
                best = new BlockPos(x, (low + high + 1) / 2, z);
            }
        }
        return best;
    }

    /** Точная высота площадки по уже построенным чанкам. */
    private static BlockPos settle(ServerLevel level, BlockPos site) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int[] d : PROBES) {
            level.getChunk((site.getX() + d[0]) >> 4, (site.getZ() + d[1]) >> 4);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.getX() + d[0], site.getZ() + d[1]);
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return site.atY((low + high + 1) / 2);
    }
}
