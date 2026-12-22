package dev.linkerboost.diagnostics;

/**
 * What a GarbageCollectorMXBean's time means on Java 21, decided by its name.
 */
public enum GcKind {
    /** Stop-the-world time: the game thread is stopped. */
    PAUSE,
    /** Wall time of a concurrent cycle: the game keeps running meanwhile. */
    CONCURRENT,
    /** Unrecognised collector: reported separately, never counted as a pause. */
    UNKNOWN;

    public static GcKind of(String beanName) {
        return switch (beanName) {
            // Despite its name, "G1 Concurrent GC" (JDK 20+) reports the Remark and
            // Cleanup PAUSES, not concurrent work (JDK-8297247).
            case "G1 Young Generation", "G1 Old Generation", "G1 Concurrent GC",
                 "ZGC Pauses", "ZGC Minor Pauses", "ZGC Major Pauses",
                 "Shenandoah Pauses",
                 "PS Scavenge", "PS MarkSweep",
                 "Copy", "MarkSweepCompact" -> PAUSE;
            case "ZGC Cycles", "ZGC Minor Cycles", "ZGC Major Cycles",
                 "Shenandoah Cycles" -> CONCURRENT;
            default -> UNKNOWN;
        };
    }
}
