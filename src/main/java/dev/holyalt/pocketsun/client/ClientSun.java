package dev.holyalt.pocketsun.client;

import dev.holyalt.pocketsun.SunData;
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

    /** Солнце на Земле растёт или взрывается прямо сейчас. */
    static boolean busy() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD && (state != null && (state.phase() == SunData.Phase.COUNTDOWN.ordinal() || state.phase() == SunData.Phase.ERUPTION.ordinal()));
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
