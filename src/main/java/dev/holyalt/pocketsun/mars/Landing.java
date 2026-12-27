package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.SunData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
            data.crash = findSite(mars);
            data.built = true;
            data.setDirty();
            Rocket.crash(mars, data.crash);
        }
        player.setData(Mars.LANDED.get(), true);
        player.setGameMode(GameType.SURVIVAL);
        player.setData(Mars.AIR.get(), Oxygen.BASE);
        arrive(player, mars, data.crash);
        MarsEvents.award(player, "landing");
        MarsEvents.title(player, "pocketsun.chapter2", "pocketsun.chapter2.sub");
    }

    /** Ставит игрока рядом с пультом в шлеме и привязывает возрождение к месту крушения. */
    static void arrive(ServerPlayer player, ServerLevel mars, BlockPos crash) {
        BlockPos spot = crash.offset(0, 0, 2);
        player.teleportTo(mars, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 180, 0);
        player.setRespawnPosition(Mars.LEVEL, spot, 180, true, false);
        helmet(player);
        MarsEvents.gravity(player);
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(player.getData(Mars.AIR.get()), Oxygen.capacity(player), true, MarsData.get(player.server).storm > 0));
    }

    static void helmet(ServerPlayer player) {
        if (Oxygen.hasHelmet(player)) return;
        ItemStack old = player.getItemBySlot(EquipmentSlot.HEAD).copy();
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Mars.HELMET.get()));
        if (!old.isEmpty() && !player.getInventory().add(old)) player.drop(old, false);
    }

    /** Самое ровное место недалеко от начала координат. */
    private static BlockPos findSite(ServerLevel level) {
        BlockPos best = new BlockPos(0, 80, 0);
        int bestScore = Integer.MAX_VALUE;
        for (int i = 0; i < 24 && bestScore > 3; i++) {
            double angle = i * 2.4, far = i * 22;
            int x = (int) (Math.cos(angle) * far), z = (int) (Math.sin(angle) * far);
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int[] d : new int[][]{{0, 0}, {-8, 0}, {17, 0}, {0, 8}, {0, -8}, {11, 7}, {11, -7}}) {
                level.getChunk((x + d[0]) >> 4, (z + d[1]) >> 4);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + d[0], z + d[1]);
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
}
