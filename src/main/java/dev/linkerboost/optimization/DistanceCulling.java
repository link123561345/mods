package dev.linkerboost.optimization;

import dev.linkerboost.LinkerBoost;
import dev.linkerboost.config.LinkerBoostConfig;
import dev.linkerboost.diagnostics.ClientDiagnostics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.TriState;

/**
 * Skips drawing far-away mobs and name tags. Visual only: the entities keep
 * ticking, making sounds and being targetable.
 *
 * Runs on the render thread and does not allocate.
 */
@EventBusSubscriber(modid = LinkerBoost.MOD_ID, value = Dist.CLIENT)
public final class DistanceCulling {
    /** Entities wider or taller than this stay visible: they are noticeable from far away. */
    private static final double LARGE_SIZE = 3.0;

    private static long culled;
    private static int frameCulled;
    private static int lastFrameCulled;

    private DistanceCulling() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (!LinkerBoostConfig.SPEC.isLoaded() || !LinkerBoostConfig.ENABLE_ENTITY_CULLING.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (isFar(entity, LinkerBoostConfig.ENTITY_CULL_DISTANCE.get()) && !mustStayVisible(entity)) {
            event.setCanceled(true);
            frameCulled++;
            if (ClientDiagnostics.isMeasuring()) {
                culled++;
            }
        }
    }

    @SubscribeEvent
    public static void onNameTag(RenderNameTagEvent event) {
        if (!LinkerBoostConfig.SPEC.isLoaded() || !LinkerBoostConfig.ENABLE_NAME_TAG_CULLING.get()) {
            return;
        }
        Entity entity = event.getEntity();
        // Players matter in multiplayer; armor stands are used as server holograms.
        if (entity instanceof Player || entity instanceof ArmorStand) {
            return;
        }
        if (isFar(entity, LinkerBoostConfig.NAME_TAG_DISTANCE.get())) {
            event.setCanRender(TriState.FALSE);
        }
    }

    /** False for menus and for display entities that are not part of the world. */
    private static boolean isFar(Entity entity, int limitBlocks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null || mc.player.isScoping() || !entity.isAddedToLevel()) {
            return false;
        }
        return CullRules.beyond(
                entity.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()), limitBlocks);
    }

    private static boolean mustStayVisible(LivingEntity entity) {
        return entity instanceof Player
                || entity instanceof ArmorStand
                || entity.hasCustomName()
                || entity.isCurrentlyGlowing()
                || entity.isOnFire() // flames are drawn separately and would float on their own
                || entity.isPassenger()
                || entity.isVehicle()
                || entity instanceof Leashable leashable && leashable.isLeashed()
                || entity.getType().is(Tags.EntityTypes.BOSSES)
                || entity.getBbWidth() > LARGE_SIZE
                || entity.getBbHeight() > LARGE_SIZE;
    }

    @SubscribeEvent
    public static void onFrameStart(RenderFrameEvent.Pre event) {
        lastFrameCulled = frameCulled;
        frameCulled = 0;
    }

    /** Skipped mob renders in the previous frame. */
    public static int lastFrameCulledCount() {
        return lastFrameCulled;
    }

    /** Skipped mob renders since the previous call. */
    public static long takeCulledCount() {
        long result = culled;
        culled = 0L;
        return result;
    }
}
