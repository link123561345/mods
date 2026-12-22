package dev.linkerboost.diagnostics;

import dev.linkerboost.LinkerBoost;
import dev.linkerboost.config.LinkerBoostConfig;
import dev.linkerboost.optimization.DistanceCulling;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.util.Locale;

/**
 * Measures frame intervals (render frame start to the next one) while the player is
 * actually playing, and writes one report per window. Measurement only.
 *
 * Skipped: loading, menus and any open screen, pause, unfocused window, and the
 * warm-up after joining a world or changing dimension.
 *
 * The per-frame path does not allocate.
 */
@EventBusSubscriber(modid = LinkerBoost.MOD_ID, value = Dist.CLIENT)
public final class ClientDiagnostics {
    private static final long NANOS_PER_MILLI = 1_000_000L;
    private static final int LOGGED_FRAMES = 5;

    private static final FrameStats FRAMES = new FrameStats();
    private static GcMonitor gc;

    private static Object level;
    private static long warmupUntil;
    private static boolean measuring;
    private static long activeNanos;

    private static long frameStart;
    private static long renderNanos;
    private static long tickStart;
    private static long tickNanos;

    private ClientDiagnostics() {
    }

    public static boolean isMeasuring() {
        return measuring;
    }

    @SubscribeEvent
    public static void onTickStart(ClientTickEvent.Pre event) {
        tickStart = System.nanoTime();
    }

    @SubscribeEvent
    public static void onTickEnd(ClientTickEvent.Post event) {
        if (tickStart != 0L) {
            tickNanos += System.nanoTime() - tickStart;
            tickStart = 0L;
        }
    }

    @SubscribeEvent
    public static void onFrameStart(RenderFrameEvent.Pre event) {
        if (!LinkerBoostConfig.SPEC.isLoaded()) {
            return;
        }
        boolean frameTiming = LinkerBoostConfig.ENABLE_FRAME_TIMING.get();
        boolean gcDiagnostics = LinkerBoostConfig.ENABLE_GC_DIAGNOSTICS.get();
        if (gcDiagnostics && gc == null) {
            gc = new GcMonitor();
        }

        long now = System.nanoTime();
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != level) {
            // Joined, left or changed dimension: close the old window, warm up again.
            stopMeasuring();
            report();
            level = mc.level;
            warmupUntil = now + LinkerBoostConfig.WARMUP_SECONDS.get() * 1_000_000_000L;
        }

        boolean playing = (frameTiming || gcDiagnostics)
                && mc.level != null && mc.player != null
                && mc.screen == null && mc.getOverlay() == null
                && !mc.isPaused() && mc.isWindowActive()
                && now - warmupUntil >= 0L;

        if (!playing) {
            stopMeasuring();
        } else if (!measuring) {
            // First playable frame: only set baselines, the gap before it is not counted.
            measuring = true;
            if (gc != null) {
                gc.rebaseline();
            }
        } else {
            long total = now - frameStart;
            activeNanos += total;
            if (frameTiming) {
                FRAMES.record(frameStart, total, renderNanos, tickNanos,
                        LinkerBoostConfig.LONG_FRAME_MILLIS.get() * NANOS_PER_MILLI);
            }
            if (activeNanos >= LinkerBoostConfig.SUMMARY_INTERVAL_SECONDS.get() * 1_000_000_000L) {
                if (gc != null) {
                    gc.collect();
                }
                report();
                // Do not measure our own logging: the next frame only sets new baselines.
                measuring = false;
            }
        }

        frameStart = now;
        renderNanos = 0L;
        tickNanos = 0L;
    }

    @SubscribeEvent
    public static void onFrameEnd(RenderFrameEvent.Post event) {
        if (measuring) {
            renderNanos = System.nanoTime() - frameStart;
        }
    }

    private static void stopMeasuring() {
        if (measuring) {
            measuring = false;
            if (gc != null) {
                gc.collect();
            }
        }
    }

    private static void report() {
        // Very short leftovers (leaving a world right after a report) are noise.
        if (activeNanos >= 5_000_000_000L) {
            writeReport();
        }
        DistanceCulling.takeCulledCount();
        FRAMES.reset();
        if (gc != null) {
            gc.resetWindow();
        }
        activeNanos = 0L;
    }

    private static void writeReport() {
        int stored = FRAMES.storedLongFrames();
        long[] pause = new long[stored];
        int[] causes = new int[FrameCause.values().length];
        boolean useGc = gc != null && LinkerBoostConfig.ENABLE_GC_DIAGNOSTICS.get();
        long longestMatchedPause = 0L;

        for (int i = 0; i < stored; i++) {
            long start = FRAMES.longStartNanos(i);
            long total = FRAMES.longTotalNanos(i);
            pause[i] = useGc ? gc.pauses.overlapNanos(start, start + total) : 0L;
            longestMatchedPause = Math.max(longestMatchedPause, pause[i]);
            causes[FrameCause.of(total, pause[i], FRAMES.longRenderNanos(i),
                    FRAMES.longTickNanos(i)).ordinal()]++;
        }

        // Mean pause per collection is a fallback; the matched overlap is the longest seen in a long frame.
        int p = GcKind.PAUSE.ordinal();
        long meanPauseMillis = useGc && gc.windowCount[p] > 0 ? gc.windowMillis[p] / gc.windowCount[p] : 0L;
        long pauseLimit = LinkerBoostConfig.GC_PAUSE_WARNING_MILLIS.get();
        boolean problem = FRAMES.maxNanos() >= LinkerBoostConfig.WARN_FRAME_MILLIS.get() * NANOS_PER_MILLI
                || longestMatchedPause >= pauseLimit * NANOS_PER_MILLI
                || meanPauseMillis >= pauseLimit;
        boolean verbose = LinkerBoostConfig.LOG_SUMMARIES_AT_INFO.get();
        if (!problem && !verbose && !LinkerBoost.LOGGER.isDebugEnabled()) {
            return;
        }

        StringBuilder out = new StringBuilder(1024);
        out.append(String.format(Locale.ROOT, "[LB-SUMMARY] activeSeconds=%.1f", activeNanos / 1e9));
        if (FRAMES.count() > 0L) {
            out.append(String.format(Locale.ROOT,
                    " frames=%d avgMs=%.2f p95Ms=%.1f p99Ms=%.1f maxMs=%.1f longFrames=%d(>%dms)",
                    FRAMES.count(), ms(FRAMES.meanNanos()), ms(FRAMES.percentileNanos(95)),
                    ms(FRAMES.percentileNanos(99)), ms(FRAMES.maxNanos()), FRAMES.longCount(),
                    LinkerBoostConfig.LONG_FRAME_MILLIS.get()));
        }
        if (useGc) {
            appendGc(out, "gcPause", GcKind.PAUSE);
            appendGc(out, "gcConcurrent", GcKind.CONCURRENT);
            appendGc(out, "gcUnknown", GcKind.UNKNOWN);
            Runtime runtime = Runtime.getRuntime();
            out.append(" heapUsedMiB=").append((runtime.totalMemory() - runtime.freeMemory()) >> 20);
        }
        out.append(" culledMobRenders=").append(DistanceCulling.takeCulledCount());
        if (stored > 0) {
            out.append("\n[LB-CAUSES] analysed=").append(stored);
            for (FrameCause cause : FrameCause.values()) {
                out.append(' ').append(cause).append('=').append(causes[cause.ordinal()]);
            }
            if (!useGc || !gc.notificationsAvailable()) {
                out.append(" (GC matching unavailable)");
            }
            appendWorstFrames(out, pause, useGc && gc.notificationsAvailable());
        }

        if (problem) {
            LinkerBoost.LOGGER.warn("{}", out);
        } else if (verbose) {
            LinkerBoost.LOGGER.info("{}", out);
        } else {
            LinkerBoost.LOGGER.debug("{}", out);
        }
    }

    private static void appendGc(StringBuilder out, String label, GcKind kind) {
        int k = kind.ordinal();
        if (kind == GcKind.PAUSE || gc.windowCount[k] > 0L) {
            out.append(' ').append(label).append('=').append(gc.windowCount[k])
                    .append('/').append(gc.windowMillis[k]).append("ms");
        }
    }

    private static void appendWorstFrames(StringBuilder out, long[] pause, boolean gcKnown) {
        boolean[] used = new boolean[pause.length];
        for (int n = 0; n < Math.min(LOGGED_FRAMES, pause.length); n++) {
            int worst = -1;
            for (int i = 0; i < pause.length; i++) {
                if (!used[i] && (worst < 0 || FRAMES.longTotalNanos(i) > FRAMES.longTotalNanos(worst))) {
                    worst = i;
                }
            }
            used[worst] = true;
            long total = FRAMES.longTotalNanos(worst);
            long render = FRAMES.longRenderNanos(worst);
            long tick = FRAMES.longTickNanos(worst);
            out.append(String.format(Locale.ROOT,
                    "%n[LB-FRAME] totalMs=%.1f gcPauseMs=%s renderMs=%.1f tickMs=%.1f otherMs=%.1f cause=%s",
                    ms(total), gcKnown ? String.format(Locale.ROOT, "%.1f", ms(pause[worst])) : "?",
                    ms(render), ms(tick), ms(Math.max(0L, total - render - tick)),
                    FrameCause.of(total, pause[worst], render, tick)));
        }
    }

    private static double ms(long nanos) {
        return nanos / 1e6;
    }
}
