package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/** Интерфейс ракеты: стеклянные панели, кольцевые приборы и гладкий шрифт. Всё рисует шейдер, поэтому лесенок нет при любом масштабе. */
public final class Glass {
    private static final ResourceLocation TEXT = id("cockpit"), SMALL = id("cockpit_small"), TITLE = id("cockpit_title"), BIG = id("cockpit_big");
    public static final int CYAN = 0xFF6CDCFF, WHITE = 0xFFE8F2FA, DIM = 0xFF8FA6BA, AMBER = 0xFFFFC070, RED = 0xFFFF6A50, GREEN = 0xFF7CF0A8;

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("pocketsun", name);
    }

    public static MutableComponent text(Component c) {
        return c.copy().withStyle(s -> s.withFont(TEXT));
    }

    public static MutableComponent text(String c) {
        return text(Component.literal(c));
    }

    public static MutableComponent small(Component c) {
        return c.copy().withStyle(s -> s.withFont(SMALL));
    }

    public static MutableComponent title(Component c) {
        return c.copy().withStyle(s -> s.withFont(TITLE));
    }

    public static void write(GuiGraphics g, Component c, float x, float y, int color) {
        g.drawString(Minecraft.getInstance().font, c.getVisualOrderText(), x, y, color, false);
    }

    /** Строка, которая сжимается, если не помещается по ширине. */
    public static void fit(GuiGraphics g, Component c, float x, float y, float wide, int color) {
        float k = Math.min(1, wide / Math.max(1, Minecraft.getInstance().font.width(c)));
        g.pose().pushPose();
        g.pose().translate(x, y + 4 * (1 - k), 0);
        g.pose().scale(k, k, 1);
        write(g, c, 0, 0, color);
        g.pose().popPose();
    }

    public static void centre(GuiGraphics g, Component c, float x, float y, int color) {
        write(g, c, x - Minecraft.getInstance().font.width(c) / 2f, y, color);
    }

    /** Пишет абзац и возвращает, где он кончился. */
    public static int block(GuiGraphics g, Component c, int x, int y, int wide, int step, int bottom, int color) {
        Font font = Minecraft.getInstance().font;
        for (FormattedCharSequence row : font.split(c, wide)) {
            if (y > bottom) break;
            g.drawString(font, row, x, y, color, false);
            y += step;
        }
        return y;
    }

    /** Название в космосе: буквы проявляются по одной, под ними вырастает черта. */
    public static void name(GuiGraphics g, int width, float y, String title, String under, float since, float left) {
        float fade = ease(left / 0.7f), total = -3;
        if (since < 0 || fade < 0.03f) return;
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < title.length(); i++) total += font.width(big(title, i)) + 3;
        float x = width / 2f - total / 2;
        for (int i = 0; i < title.length(); i++) {
            float in = ease((since - i * 0.045f) / 0.6f);
            int alpha = (int) (255 * in * fade);
            if (alpha > 8) {
                write(g, big(title, i), x + 1, y + (1 - in) * 6 + 1, alpha / 2 << 24);
                write(g, big(title, i), x, y + (1 - in) * 6, alpha << 24 | 0xFFE9CC);
            }
            x += font.width(big(title, i)) + 3;
        }
        int half = (int) (total * 0.5f * ease((since - 0.3f) / 1.1f)), line = (int) y + 28;
        g.fill(width / 2 - half, line, width / 2 + half, line + 1, (int) (190 * fade) << 24 | 0xE0A060);
        int alpha = (int) (235 * fade * ease((since - 0.9f) / 0.6f));
        if (alpha > 8 && !under.isEmpty()) {
            centre(g, text(under), width / 2f + 0.6f, line + 7.6f, alpha / 2 << 24);
            centre(g, text(under), width / 2f, line + 7, alpha << 24 | 0xF0D8BC);
        }
    }

    private static Component big(String title, int i) {
        return Component.literal(title.substring(i, i + 1)).withStyle(s -> s.withFont(BIG));
    }

    private static float ease(float k) {
        k = Math.max(0, Math.min(1, k));
        return k * k * (3 - 2 * k);
    }

    // ------------------------------------------------------------------ детали

    private static void draw(GuiGraphics g, float x, float y, float w, float h, float round, float kind, float a, float b, int fill, int edge, float alpha) {
        ShaderInstance shader = SunShaders.glass;
        if (shader == null) return;
        g.flush();
        RenderSystem.enableBlend();
        shader.safeGetUniform("Size").set(w, h, round, 1f / (float) Minecraft.getInstance().getWindow().getGuiScale());
        shader.safeGetUniform("Kind").set(kind, a, b, 0f);
        shader.safeGetUniform("Fill").set((fill >> 16 & 255) / 255f, (fill >> 8 & 255) / 255f, (fill & 255) / 255f, (fill >>> 24) / 255f);
        shader.safeGetUniform("Edge").set((edge >> 16 & 255) / 255f, (edge >> 8 & 255) / 255f, (edge & 255) / 255f, (edge >>> 24) / 255f);
        Quads.draw(shader, x, y, x + w, y + h, 0, 0, 1, 1, (int) (255 * alpha), net.minecraft.Util.getMillis() % 1000000 / 1000f, w / h, 0, 0);
        RenderSystem.enableBlend();
    }

    /** Стеклянная панель. glow - насколько светится кромка. */
    public static void panel(GuiGraphics g, float x, float y, float w, float h, float round, float glow) {
        draw(g, x - 5, y - 5, w + 10, h + 10, round, 0, glow, 0, 0xD00B121C, 0xFF3E7896, 1);
    }

    public static void panel(GuiGraphics g, float x, float y, float w, float h, float round, float glow, int fill, int edge) {
        draw(g, x - 5, y - 5, w + 10, h + 10, round, 0, glow, 0, fill, edge, 1);
    }

    /** Кольцевой прибор: value - сколько есть, cost - сколько уйдёт. */
    public static void ring(GuiGraphics g, float x, float y, float size, float thick, float value, float cost, int tone) {
        draw(g, x - 5, y - 5, size + 10, size + 10, thick, 1, value, cost, tone, 0xFFB8D8EC, 1);
    }

    public static void bar(GuiGraphics g, float x, float y, float w, float h, float value, int tone) {
        draw(g, x, y, w, h, 0, 2, value, 0, tone, 0xFF7FB8D8, 1);
    }

    public static void glow(GuiGraphics g, float x, float y, float r, int tone) {
        draw(g, x - r, y - r, r * 2, r * 2, 0, 3, 0, 0, tone, 0, 1);
    }

    /** Кнопка в том же стиле. */
    public static class Button extends AbstractButton {
        private final Runnable action;
        private final int tone;
        private float glow;

        public Button(int x, int y, int w, int h, Component text, int tone, Runnable action) {
            super(x, y, w, h, text);
            this.action = action;
            this.tone = tone;
        }

        @Override
        public void onPress() {
            action.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            glow += ((active && isHoveredOrFocused() ? 1 : 0) - glow) * 0.18f;
            int edge = active ? tone : 0xFF3A4652, fill = active ? 0xE0000000 | (tone >> 16 & 255) / 6 << 16 | (tone >> 8 & 255) / 6 << 8 | (tone & 255) / 5 : 0xB010161E;
            panel(g, getX(), getY(), getWidth(), getHeight(), Math.min(getHeight() / 2f, 7), glow, fill, edge);
            centre(g, text(getMessage()), getX() + getWidth() / 2f, getY() + (getHeight() - 9) / 2f, !active ? 0xFF5E6C7A : glow > 0.5f ? 0xFFFFFFFF : WHITE);
        }
    }
}
