package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Плавность всех меню мода: окно мягко выезжает, а значения и выделение перетекают, а не прыгают. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class MenuMotion {
    private static final float OPEN = 260;
    private static Screen current;
    private static long opened;
    private static boolean pushed;
    private static final Map<String, float[]> values = new HashMap<>();

    private static boolean ours(Screen screen) {
        return screen instanceof MachineScreen || screen instanceof MarsScreens.Smooth;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void before(ScreenEvent.Render.Pre event) {
        pushed = false;
        Screen screen = event.getScreen();
        if (!ours(screen)) return;
        if (screen != current) {
            current = screen;
            opened = net.minecraft.Util.getNanos();
            values.clear();
        }
        float t = Math.min(1, (net.minecraft.Util.getNanos() - opened) / 1.0e6f / OPEN);
        if (t >= 1) return;
        // окно садится на место из чуть большего размера: так фон всегда закрывает края экрана
        float u = 1 - t, scale = 1 + 0.14f * u * u * u;
        PoseStack pose = event.getGuiGraphics().pose();
        pose.pushPose();
        pose.translate(screen.width / 2f, screen.height / 2f, 0);
        pose.scale(scale, scale, 1);
        pose.translate(-screen.width / 2f, -screen.height / 2f, 0);
        pushed = true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void after(ScreenEvent.Render.Post event) {
        if (pushed) event.getGuiGraphics().pose().popPose();
        pushed = false;
    }

    @SubscribeEvent
    static void closed(ScreenEvent.Closing event) {
        if (event.getScreen() == current) current = null;
    }

    /** Значение, которое плавно догоняет цель. speed - доля пути за десятую секунды. */
    static float smooth(String key, float target, float speed) {
        long now = net.minecraft.Util.getNanos();
        float[] v = values.computeIfAbsent(key, k -> new float[]{target, 0});
        float seconds = v[1] == 0 ? 0 : Math.min(0.2f, (now / 1000 % 1000000000L - v[1]) / 1.0e6f);
        if (seconds < 0) seconds = 0;
        v[1] = now / 1000 % 1000000000L;
        v[0] += (target - v[0]) * (1 - (float) Math.pow(1 - speed, seconds * 10));
        if (Math.abs(target - v[0]) < 0.0005f) v[0] = target;
        return v[0];
    }
}
