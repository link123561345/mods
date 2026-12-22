package dev.linkerboost.diagnostics;

/**
 * Fixed-size ring of recent GC pauses, used to match them with long frames.
 *
 * Written by the JVM notification thread, read by the render thread.
 *
 * GC notifications carry milliseconds on the JVM's own clock. The offset to
 * System.nanoTime() is estimated as the smallest "received minus ended" difference
 * seen so far (delivery can only be late, never early).
 */
public final class GcEventLog {
    private static final int CAPACITY = 512;

    private final long[] startMillis = new long[CAPACITY];
    private final long[] endMillis = new long[CAPACITY];
    private long written;
    private long offsetNanos = Long.MAX_VALUE;

    public synchronized void add(long start, long end, long receivedNanos) {
        offsetNanos = Math.min(offsetNanos, receivedNanos - end * 1_000_000L);
        int slot = (int) (written % CAPACITY);
        startMillis[slot] = start;
        endMillis[slot] = end;
        written++;
    }

    /** Sum of the parts of recorded pauses that fall inside [fromNanos, toNanos]. */
    public synchronized long overlapNanos(long fromNanos, long toNanos) {
        long total = 0L;
        int size = (int) Math.min(written, CAPACITY);
        for (int i = 0; i < size; i++) {
            long start = startMillis[i] * 1_000_000L + offsetNanos;
            long end = endMillis[i] * 1_000_000L + offsetNanos;
            total += Math.max(0L, Math.min(end, toNanos) - Math.max(start, fromNanos));
        }
        return Math.min(total, toNanos - fromNanos);
    }
}
