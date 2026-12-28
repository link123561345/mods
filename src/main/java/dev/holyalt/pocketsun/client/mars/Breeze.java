package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Space;
import dev.holyalt.pocketsun.mars.Venus;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Ветер для глаз: один поворот на все ветряки и чашки, поэтому при смене погоды они разгоняются и тормозят плавно. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class Breeze {
    static float force;
    private static float spin, before;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        force += (want(mc) - force) * 0.02f;
        before = spin;
        spin += force;
        if (spin > 36000) {
            spin -= 36000;
            before -= 36000;
        }
    }

    /** Градусы за тик. */
    private static float want(Minecraft mc) {
        MarsNetwork.Status status = MarsClient.status();
        if (VenusClient.here(mc)) return status == null ? 9 : new float[]{9, 11, 16, 30, 12}[Math.max(0, Math.min(4, status.weather() - Venus.CALM))];
        if (Space.harsh(mc.level)) return status != null && status.storm() ? 20 : Space.moon(mc.level) ? 0 : 2.5f;
        return mc.level.isThundering() ? 16 : mc.level.isRaining() ? 10 : 6;
    }

    static float angle(float partial) {
        return before + (spin - before) * partial;
    }

    /** Куда дует ветер, в градусах от востока. */
    static float heading() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return 0;
        return (float) (Math.toDegrees(mc.level.getGameTime() / (VenusClient.here(mc) ? 1400.0 : 900.0)) % 360);
    }
}
