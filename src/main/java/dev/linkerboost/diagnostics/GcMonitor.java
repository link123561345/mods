package dev.linkerboost.diagnostics;

import com.sun.management.GarbageCollectionNotificationInfo;
import com.sun.management.GcInfo;
import dev.linkerboost.LinkerBoost;

import javax.management.NotificationEmitter;
import javax.management.openmbean.CompositeData;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

/**
 * GC counters (polled on the render thread) and pause timestamps (notifications).
 * Makes no OpenGL or game calls from the notification thread.
 */
final class GcMonitor {
    private final List<GarbageCollectorMXBean> beans = ManagementFactory.getGarbageCollectorMXBeans();
    private final GcKind[] kinds = new GcKind[beans.size()];
    private final long[] baseCount = new long[beans.size()];
    private final long[] baseMillis = new long[beans.size()];

    /** Totals of the current window, indexed by GcKind.ordinal(). */
    final long[] windowCount = new long[GcKind.values().length];
    final long[] windowMillis = new long[GcKind.values().length];

    final GcEventLog pauses = new GcEventLog();
    private boolean notificationsAvailable;

    GcMonitor() {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < kinds.length; i++) {
            String name = beans.get(i).getName();
            kinds[i] = GcKind.of(name);
            names.append(i == 0 ? "" : ", ").append(name).append('=').append(kinds[i]);
        }
        rebaseline();
        try {
            subscribe();
        } catch (RuntimeException | LinkageError e) {
            // e.g. a runtime without the jdk.management module
            LinkerBoost.LOGGER.warn("GC notifications unavailable; long frames cannot be matched with GC pauses", e);
        }
        LinkerBoost.LOGGER.info("[LB-ENV] gcBeans=[{}] maxHeapMiB={} notifications={}",
                names, Runtime.getRuntime().maxMemory() >> 20, notificationsAvailable);
    }

    boolean notificationsAvailable() {
        return notificationsAvailable;
    }

    private void subscribe() {
        for (int i = 0; i < kinds.length; i++) {
            if (kinds[i] != GcKind.PAUSE || !(beans.get(i) instanceof NotificationEmitter emitter)) {
                continue;
            }
            emitter.addNotificationListener((notification, handback) -> {
                if (!GarbageCollectionNotificationInfo.GARBAGE_COLLECTION_NOTIFICATION
                        .equals(notification.getType())) {
                    return;
                }
                long received = System.nanoTime();
                GcInfo info = GarbageCollectionNotificationInfo
                        .from((CompositeData) notification.getUserData())
                        .getGcInfo();
                pauses.add(info.getStartTime(), info.getEndTime(), received);
            }, null, null);
            notificationsAvailable = true;
        }
    }

    /** Start counting from now (GC before this call is not part of the window). */
    void rebaseline() {
        for (int i = 0; i < kinds.length; i++) {
            baseCount[i] = beans.get(i).getCollectionCount();
            baseMillis[i] = beans.get(i).getCollectionTime();
        }
    }

    /** Add everything since the last rebaseline to the window totals. */
    void collect() {
        for (int i = 0; i < kinds.length; i++) {
            int kind = kinds[i].ordinal();
            windowCount[kind] += Math.max(0L, beans.get(i).getCollectionCount() - baseCount[i]);
            windowMillis[kind] += Math.max(0L, beans.get(i).getCollectionTime() - baseMillis[i]);
        }
        rebaseline();
    }

    void resetWindow() {
        java.util.Arrays.fill(windowCount, 0L);
        java.util.Arrays.fill(windowMillis, 0L);
    }
}
