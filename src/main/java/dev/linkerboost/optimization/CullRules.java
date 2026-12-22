package dev.linkerboost.optimization;

/** Pure distance rule, kept free of game classes so it can be tested on its own. */
public final class CullRules {
    private CullRules() {
    }

    public static boolean beyond(double distanceSquared, int limitBlocks) {
        return distanceSquared > (double) limitBlocks * limitBlocks;
    }
}
