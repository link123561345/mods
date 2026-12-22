package dev.linkerboost;

import dev.linkerboost.config.LinkerBoostConfig;
import dev.linkerboost.compat.CompatibilityManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only entry point. The Dist.CLIENT restriction prevents this mod's
 * entry point from being instantiated on a dedicated server.
 */
@Mod(value = LinkerBoost.MOD_ID, dist = Dist.CLIENT)
public final class LinkerBoost {
    public static final String MOD_ID = "linkerboost";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public LinkerBoost(ModContainer modContainer) {
        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.CLIENT,
                LinkerBoostConfig.SPEC
        );

        LOGGER.info("LinkerBoost {} initialized on the client.",
                modContainer.getModInfo().getVersion());
        CompatibilityManager.logDetectedMods();
    }
}
