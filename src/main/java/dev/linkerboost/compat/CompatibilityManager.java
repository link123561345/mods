package dev.linkerboost.compat;

import dev.linkerboost.LinkerBoost;
import net.neoforged.fml.ModList;

import java.util.List;

/**
 * Detects neighboring optimization/render mods without linking against them.
 * Detection alone does not disable anything: each future optimization must
 * declare its own conflict set and fail closed only for that feature.
 */
public final class CompatibilityManager {
    private static final List<String> RELEVANT_MODS = List.of(
            "sodium",
            "iris",
            "embeddium",
            "oculus",
            "immediatelyfast",
            "entityculling",
            "modernfix",
            "ferritecore"
    );

    private CompatibilityManager() {
    }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static void logDetectedMods() {
        List<String> found = RELEVANT_MODS.stream()
                .filter(CompatibilityManager::isLoaded)
                .toList();

        if (found.isEmpty()) {
            LinkerBoost.LOGGER.info("No known neighboring optimization/render mods detected.");
        } else {
            LinkerBoost.LOGGER.info("Detected neighboring mods: {}", String.join(", ", found));
        }
    }
}
