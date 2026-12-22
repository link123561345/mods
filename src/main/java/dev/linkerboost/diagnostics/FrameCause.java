package dev.linkerboost.diagnostics;

/** Rough attribution of a long frame: whichever part covers at least half of it. */
public enum FrameCause {
    GC, RENDER, TICK, OTHER, MIXED;

    public static FrameCause of(long total, long gcPause, long render, long tick) {
        long half = total / 2;
        // GC first: a pause lands inside one of the other parts and inflates it.
        if (gcPause >= half && gcPause > 0L) {
            return GC;
        }
        if (render >= half) {
            return RENDER;
        }
        if (tick >= half) {
            return TICK;
        }
        if (total - render - tick >= half) {
            return OTHER;
        }
        return MIXED;
    }
}
