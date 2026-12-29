package dev.holyalt.pocketsun.mars;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Пока идёт сцена, игрок ничего не видит вокруг себя, поэтому и убить его нельзя: ни мобам, ни пустоте, ни радиации. */
@EventBusSubscriber(modid = "pocketsun")
public final class Safe {
    private static final Map<UUID, Integer> UNTIL = new HashMap<>();

    /** Защищает на столько тиков вперёд. Клиент повторяет просьбу, пока сцена не кончится. */
    static void hold(ServerPlayer player, int ticks) {
        UNTIL.merge(player.getUUID(), player.server.getTickCount() + ticks, Math::max);
        player.fallDistance = 0;
        player.clearFire();
    }

    public static boolean on(Player player) {
        if (!(player instanceof ServerPlayer real)) return false;
        Integer until = UNTIL.get(real.getUUID());
        if (until == null) return false;
        if (until >= real.server.getTickCount()) return true;
        UNTIL.remove(real.getUUID());
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurt(LivingIncomingDamageEvent event) {
        // команда /kill работает и во время сцены
        if (event.getEntity() instanceof ServerPlayer player && on(player) && !event.getSource().is(DamageTypes.GENERIC_KILL)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player && on(player)) event.setCanceled(true);
    }

    static void clear() {
        UNTIL.clear();
    }

    private Safe() {
    }
}
