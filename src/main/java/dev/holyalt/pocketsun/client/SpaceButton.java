package dev.holyalt.pocketsun.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Кнопка в стиле космоса: звёздное окно в стальной раме, при наведении по нему идёт свет. */
public class SpaceButton extends AbstractButton {
    private final Runnable action;
    private final boolean planet;
    private float glow;
    private final long born = net.minecraft.Util.getMillis();

    public SpaceButton(int x, int y, int width, int height, Component text, Runnable action) {
        this(x, y, width, height, text, false, action);
    }

    /** planet - большая кнопка с Марсом и ракетой. */
    public SpaceButton(int x, int y, int width, int height, Component text, boolean planet, Runnable action) {
        super(x, y, width, height, text);
        this.action = action;
        this.planet = planet;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private static int mix(int a, int b, float f) {
        int r = 0;
        for (int s = 0; s <= 24; s += 8) r |= (int) ((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * f) << s;
        return r;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
        boolean hot = active && isHoveredOrFocused();
        glow += ((hot ? 1 : 0) - glow) * 0.25f;
        float t = (net.minecraft.Util.getMillis() - born) / 1000f, in = planet ? Math.min(1, t / 0.7f) : 1;
        in = 1 - (1 - in) * (1 - in);
        // окно раскрывается от середины
        int w = Math.max(8, (int) (getWidth() * in)), h = getHeight(), x = getX() + (getWidth() - w) / 2, y = getY();
        int accent = !active ? 0xFF504D5B : mix(0xFF3CC4E8, 0xFFFFB04A, planet ? 0.5f + 0.5f * (float) Math.sin(t * 1.3f) : glow);
        for (int k = 3; k > 0; k--) g.fill(x - k, y - k, x + w + k, y + h + k, (int) ((planet ? 26 : 8) + 26 * glow) / k << 24 | accent & 0xFFFFFF);
        g.fill(x + 2, y, x + w - 2, y + h, 0xFF14121A);
        g.fill(x, y + 2, x + w, y + h - 2, 0xFF14121A);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF504D5B);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFF8B8994);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF14121A);
        g.fillGradient(x + 3, y + 3, x + w - 3, y + h - 3, mix(0xFF0A0A1C, 0xFF1C1440, glow), mix(0xFF1A1230, 0xFF3A2050, glow));
        g.enableScissor(x + 3, y + 3, x + w - 3, y + h - 3);
        for (int i = 0; i < w / 5; i++) {
            float speed = 2 + i % 4 * 3;
            int sx = x + 3 + (int) ((i * i * 37 + i * 101 + t * speed * (1 + glow * 3)) % (w - 6)), sy = y + 3 + (i * i * 13 + i * 7) % Math.max(1, h - 6);
            int light = (int) (90 + 80 * Math.sin(t * 2 + i));
            g.fill(sx, sy, sx + (glow > 0.4f && i % 4 == 3 ? 3 : 1), sy + 1, light << 24 | 0xD8E8FF);
        }
        int sweep = x - 30 + (int) (t * 90 % (w * 2 + 60));
        if (active) for (int k = 0; k < h; k++) g.fill(sweep + (h - k) / 2, y + k, sweep + (h - k) / 2 + 7, y + k + 1, 0x18FFFFFF);
        if (planet) {
            // восходящий Марс слева, ракета тянет к нему след
            int cx = x + 20, cy = y + h - 2;
            for (int j = -15; j <= 0; j++) {
                int half = (int) Math.sqrt(225 - j * j);
                for (int i = -half; i <= half; i += 2) {
                    int band = (i * 7 + j * 13 + (int) (t * 2)) % 11;
                    g.fill(cx + i, cy + j, cx + i + 2, cy + j + 1, j < -half * 0.4f - 5 ? 0xFFF0AE66 : band > 7 ? 0xFF9C442F : i > half / 2 ? 0xFF7A3230 : 0xFFD3773C);
                }
            }
            float fly = t * 0.22f % 1;
            int rx = x + w - 14 - (int) (fly * (w - 60)), ry = y + 6 + (int) (fly * (h - 18));
            for (int k = 0; k < 16; k++) g.fill(rx + 5 + k, ry + 1 - k / 6, rx + 6 + k, ry + 3 - k / 6, (180 - k * 11) << 24 | (k < 5 ? 0xFFE08C : 0x3CC4E8));
            g.fill(rx, ry + 1, rx + 2, ry + 3, 0xFFE8853A);
            g.fill(rx + 2, ry, rx + 5, ry + 4, 0xFFE4E4EA);
        }
        g.disableScissor();
        // угловые метки прицела
        int c = accent, e = 3 + (int) (3 * glow);
        for (int[] q : new int[][]{{x + 3, y + 3, 1, 1}, {x + w - 4, y + 3, -1, 1}, {x + 3, y + h - 4, 1, -1}, {x + w - 4, y + h - 4, -1, -1}}) {
            g.fill(Math.min(q[0], q[0] + q[2] * e), q[1], Math.max(q[0], q[0] + q[2] * e) + 1, q[1] + 1, c);
            g.fill(q[0], Math.min(q[1], q[1] + q[3] * e), q[0] + 1, Math.max(q[1], q[1] + q[3] * e) + 1, c);
        }
        if (in > 0.9f) {
            var font = Minecraft.getInstance().font;
            g.drawCenteredString(font, getMessage(), x + w / 2 + (planet ? 12 : 0), y + (h - 8) / 2, !active ? 0xFF6A6875 : mix(0xFFDCE8F4, 0xFFFFE8C0, glow));
        }
    }
}
