package dev.linkerboost.command;

import dev.linkerboost.LinkerBoost;
import dev.linkerboost.config.LinkerBoostConfig;
import dev.linkerboost.diagnostics.FrameStats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.util.Locale;

/**
 * Measures FPS with culling on, then off, and prints both. Time spent in menus or
 * with the window unfocused is not counted. The previous settings are restored.
 */
@EventBusSubscriber(modid = LinkerBoost.MOD_ID, value = Dist.CLIENT)
public final class Comparison {
    private static final long SETTLE_NANOS = 3_000_000_000L;
    private static final long MEASURE_NANOS = 30_000_000_000L;

    private static final FrameStats[] STATS = {new FrameStats(), new FrameStats()};
    private static final long[] SHORTEST = new long[2];

    /** -1 idle, 0 culling on, 1 culling off. */
    private static int phase = -1;
    private static Object level;
    private static boolean savedEntity;
    private static boolean savedNameTag;
    private static long last;
    private static long settled;
    private static long measured;

    private Comparison() {
    }

    static boolean isRunning() {
        return phase >= 0;
    }

    static void start() {
        savedEntity = LinkerBoostConfig.ENABLE_ENTITY_CULLING.get();
        savedNameTag = LinkerBoostConfig.ENABLE_NAME_TAG_CULLING.get();
        level = Minecraft.getInstance().level;
        for (int i = 0; i < 2; i++) {
            STATS[i].reset();
            SHORTEST[i] = Long.MAX_VALUE;
        }
        begin(0);
    }

    private static void begin(int next) {
        phase = next;
        last = 0L;
        settled = 0L;
        measured = 0L;
        setCulling(next == 0, next == 0);
    }

    private static void setCulling(boolean entity, boolean nameTag) {
        LinkerBoostConfig.ENABLE_ENTITY_CULLING.set(entity);
        LinkerBoostConfig.ENABLE_NAME_TAG_CULLING.set(nameTag);
    }

    private static void finish() {
        phase = -1;
        setCulling(savedEntity, savedNameTag);
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        if (phase < 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level || mc.player == null) {
            finish();
            return;
        }
        if (mc.screen != null || mc.getOverlay() != null || mc.isPaused() || !mc.isWindowActive()) {
            last = 0L;
            return;
        }
        long now = System.nanoTime();
        long total = last == 0L ? 0L : now - last;
        last = now;
        if (total <= 0L) {
            return;
        }
        if (settled < SETTLE_NANOS) {
            settled += total;
            return;
        }
        STATS[phase].record(now - total, total, 0L, 0L, Long.MAX_VALUE);
        SHORTEST[phase] = Math.min(SHORTEST[phase], total);
        measured += total;
        if (measured < MEASURE_NANOS) {
            return;
        }
        if (phase == 0) {
            say(mc, "LinkerBoost: тепер без мода, ще 33 с. Не рухайся.");
            begin(1);
        } else {
            finish();
            say(mc, line("З модом ", 0));
            say(mc, line("Без мода", 1));
            if (mc.options.enableVsync().get() || mc.options.framerateLimit().get() < 260) {
                say(mc, "Увага: увімкнений VSync або ліміт FPS, різницю може бути не видно.");
            }
        }
    }

    private static String line(String label, int i) {
        FrameStats s = STATS[i];
        return String.format(Locale.ROOT, "%s: середній %.0f, мін %.0f, макс %.0f, 1%% low %.0f FPS",
                label, fps(s.meanNanos()), fps(s.maxNanos()), fps(SHORTEST[i]), fps(s.percentileNanos(99)));
    }

    private static double fps(long frameNanos) {
        return frameNanos > 0L ? 1e9 / frameNanos : 0.0;
    }

    private static void say(Minecraft mc, String text) {
        mc.player.displayClientMessage(Component.literal(text), false);
        LinkerBoost.LOGGER.info("[LB-COMPARE] {}", text);
    }
}
