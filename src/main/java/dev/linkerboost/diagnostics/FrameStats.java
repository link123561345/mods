package dev.linkerboost.diagnostics;

import java.util.Arrays;

/**
 * Frame time statistics for one report window.
 *
 * A fixed-size histogram (0.1 ms bins up to 1000 ms) plus a fixed list of the worst
 * long frames. Recording never allocates, the window length is unlimited, and
 * percentiles need no sorting. Not thread-safe: render thread only.
 */
public final class FrameStats {
    public static final int LONG_CAPACITY = 64;
    private static final long BIN_NANOS = 100_000L;
    private static final int BINS = 10_000;

    /** The last bin collects everything at or above 1000 ms. */
    private final int[] histogram = new int[BINS + 1];
    private long count;
    private long sumNanos;
    private long maxNanos;
    private long longCount;

    private final long[] longStart = new long[LONG_CAPACITY];
    private final long[] longTotal = new long[LONG_CAPACITY];
    private final long[] longRender = new long[LONG_CAPACITY];
    private final long[] longTick = new long[LONG_CAPACITY];
    private int stored;

    /**
     * @param startNanos  System.nanoTime() at the start of the frame interval
     * @param totalNanos  whole interval
     * @param renderNanos part spent between the render frame events
     * @param tickNanos   part spent in client ticks
     */
    public void record(long startNanos, long totalNanos, long renderNanos, long tickNanos,
                       long longThresholdNanos) {
        if (totalNanos < 0L) {
            return;
        }
        histogram[(int) Math.min(totalNanos / BIN_NANOS, BINS)]++;
        count++;
        sumNanos += totalNanos;
        maxNanos = Math.max(maxNanos, totalNanos);

        if (totalNanos <= longThresholdNanos) {
            return;
        }
        longCount++;
        int slot = stored;
        if (stored < LONG_CAPACITY) {
            stored++;
        } else {
            // Keep the worst frames: replace the shortest one if this one is longer.
            slot = 0;
            for (int i = 1; i < LONG_CAPACITY; i++) {
                if (longTotal[i] < longTotal[slot]) {
                    slot = i;
                }
            }
            if (longTotal[slot] >= totalNanos) {
                return;
            }
        }
        longStart[slot] = startNanos;
        longTotal[slot] = totalNanos;
        longRender[slot] = renderNanos;
        longTick[slot] = tickNanos;
    }

    /** Upper edge of the bin holding the given percentile (0.1 ms resolution). */
    public long percentileNanos(double percentile) {
        if (count == 0L) {
            return 0L;
        }
        long rank = Math.max(1L, (long) Math.ceil(percentile / 100.0 * count));
        long seen = 0L;
        for (int i = 0; i < BINS; i++) {
            seen += histogram[i];
            if (seen >= rank) {
                return Math.min((i + 1) * BIN_NANOS, maxNanos);
            }
        }
        return maxNanos;
    }

    public long count() { return count; }
    public long meanNanos() { return count == 0L ? 0L : sumNanos / count; }
    public long maxNanos() { return maxNanos; }
    public long longCount() { return longCount; }
    public int storedLongFrames() { return stored; }
    public long longStartNanos(int i) { return longStart[i]; }
    public long longTotalNanos(int i) { return longTotal[i]; }
    public long longRenderNanos(int i) { return longRender[i]; }
    public long longTickNanos(int i) { return longTick[i]; }

    public void reset() {
        Arrays.fill(histogram, 0);
        count = 0L;
        sumNanos = 0L;
        maxNanos = 0L;
        longCount = 0L;
        stored = 0;
    }
}
