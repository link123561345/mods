package dev.holyalt.pocketsun.client;

import dev.holyalt.pocketsun.SunSyncPayload;
import net.minecraft.client.Minecraft;

/** Последнее состояние солнца, присланное сервером. */
public final class ClientSun {
    static SunSyncPayload state;
    private static long receivedAt;

    public static void accept(SunSyncPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        state = payload;
        receivedAt = mc.level.getGameTime();
    }

    /** Тики с начала текущей фазы или -1, если рисовать нечего. */
    static float elapsed(float partial, int phase, int total) {
        Minecraft mc = Minecraft.getInstance();
        if (state == null || mc.level == null || state.phase() != phase) return -1;
        long since = mc.level.getGameTime() - receivedAt;
        if (since < 0 || since > 40) return -1;
        return Math.min(total, total - state.ticks() + since + partial);
    }
}
