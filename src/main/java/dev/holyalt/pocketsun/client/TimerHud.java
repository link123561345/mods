package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.holyalt.pocketsun.Timeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Смуга відліку: лише час і сонце, що рухається по ній та синіє під кінець. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class TimerHud {
    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || SunShaders.hudSun == null) return;
        float elapsed = ClientSun.elapsed(event.getPartialTick().getGameTimeDeltaPartialTick(false), 1, Timeline.DURATION);
        if (elapsed < 0) return;
        GuiGraphics g = event.getGuiGraphics();
        float p = Math.max(0, Math.min(1, elapsed / Timeline.DURATION));
        float blue = Timeline.blue(elapsed);
        int width = Math.min(240, g.guiWidth() - 60);
        int left = (g.guiWidth() - width) / 2;
        int top = 16;
        g.fill(left - 2, top - 2, left + width + 2, top + 5, 0xB0000000);
        g.fill(left - 1, top - 1, left + width + 1, top + 4, 0xFF2A1A14);
        int done = (int) (width * p);
        for (int x = 0; x < done; x++) {
            float near = x / (float) Math.max(1, done);
            g.fill(left + x, top, left + x + 1, top + 3, mix(tone(0x7A2408, 0x6B5F66, 0x10307A, blue), tone(0xFFB030, 0xFFF6EA, 0x6FD0FF, blue), near));
        }
        g.flush();
        float sx = left + width * p, sy = top + 1.5f, size = 13 + 2 * blue;
        RenderSystem.enableBlend();
        RenderSystem.disableDepthTest();
        Quads.draw(SunShaders.hudSun, sx - size, sy - size, sx + size, sy + size, -1, 1, 1, -1,
                (int) (255 * blue), elapsed / 20, 1, 0, 0);
        RenderSystem.enableDepthTest();

        int seconds = (int) Math.ceil((Timeline.DURATION - elapsed) / 20);
        String time = String.format("%d:%02d", seconds / 60, seconds % 60);
        int color = seconds <= 10 && seconds % 2 == 0 ? 0xFFFFFF : tone(0xFFD27A, 0xFFFFFF, 0x9FE0FF, blue);
        g.drawString(mc.font, time, (g.guiWidth() - mc.font.width(time)) / 2, top + 15, 0xFF000000 | color);
    }

    /** Переход через белый, как у настоящих звёзд. */
    private static int tone(int warm, int white, int cold, float blue) {
        return blue < 0.5f ? mix(warm, white, blue * 2) : mix(white, cold, blue * 2 - 1);
    }

    private static int mix(int a, int b, float f) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = a >> shift & 255, to = b >> shift & 255;
            result |= (int) (from + (to - from) * f) << shift;
        }
        return result;
    }
}
