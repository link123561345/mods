package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/** Общие элементы окон: те же стекло и свет, что у пульта ракеты. */
final class MarsUi {
    static final int EDGE = 0xFF2F5468;

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        Glass.panel(g, x, y, w, h, 10, 0.3f);
    }

    static void inset(GuiGraphics g, int x, int y, int w, int h) {
        Glass.panel(g, x, y, w, h, 7, 0, 0x90101A26, EDGE);
    }

    static void box(GuiGraphics g, int x, int y, int w, int h) {
        Glass.panel(g, x, y, w, h, 4, 0, 0xD0060C14, EDGE);
    }

    static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF2A4458);
        g.fill(x, y, x + 16, y + 16, 0xFF0C141E);
    }

    /** Стоячая батарея: столбик света за стеклом. */
    static void battery(GuiGraphics g, int x, int y, int w, int h, float level) {
        int full = Math.round((h - 6) * Mth.clamp(level, 0, 1)), top = y + h - 3 - full;
        Glass.panel(g, x + w / 2f - 3, y - 4, 6, 5, 2, 0, 0xFF1A2C3A, EDGE);
        Glass.panel(g, x, y, w, h, 5, 0.2f, 0xE0060C14, 0xFF3E7896);
        g.fillGradient(x + 3, top, x + w - 3, y + h - 3, 0xFF7CE8FF, 0xFF1E78B4);
        for (int k = y + 9; k < y + h - 4; k += 7) g.fill(x + 3, k, x + w - 3, k + 1, 0x90060C14);
        if (full > 2) Glass.glow(g, x + w / 2f, top, w * 0.8f, 0x907CE8FF);
    }

    /** Кольцо с заполнением и сиянием в цвет станка. */
    static void gauge(GuiGraphics g, float cx, float cy, float r, float value, int tone, boolean on) {
        if (on) Glass.glow(g, cx, cy, r * 1.35f, 0x48000000 | tone & 0xFFFFFF);
        Glass.ring(g, cx - r, cy - r, r * 2, 4, Mth.clamp(value, 0, 1), 0, tone);
    }

    /** Труба: тонкая линия, по которой бегут огоньки. */
    static void flow(GuiGraphics g, float x0, float y0, float x1, float y1, int tone, boolean on, float t) {
        int n = (int) (Math.hypot(x1 - x0, y1 - y0) / 1.5) + 1;
        for (int k = 0; k <= n; k++) {
            float x = Mth.lerp(k / (float) n, x0, x1), y = Mth.lerp(k / (float) n, y0, y1);
            g.fill((int) x, (int) y, (int) x + 1, (int) y + 1, on ? 0xFF4C88A4 : 0xFF24404F);
        }
        if (on) for (int k = 0; k < 2; k++) {
            float p = (t * 0.035f + k * 0.5f) % 1;
            Glass.glow(g, Mth.lerp(p, x0, x1), Mth.lerp(p, y0, y1), 3.5f, 0xE0000000 | tone & 0xFFFFFF);
        }
    }

    /** Огоньки внутри кольца: летят в одну сторону и гаснут на краю. */
    static void motes(GuiGraphics g, float cx, float cy, float r, float vx, float vy, int tone, int n, float t) {
        for (int k = 0; k < n; k++) {
            float p = (t * 0.022f * (1 + k % 3 * 0.3f) + k * 0.618f) % 1, side = ((k * 7919 & 255) / 255f - 0.5f) * r * 1.1f;
            float x = cx + side * Math.abs(vy) + vx * (p - 0.5f) * r * 1.7f, y = cy + side * Math.abs(vx) + vy * (p - 0.5f) * r * 1.7f;
            Glass.glow(g, x, y, 2.2f + k % 3 * 0.7f, (int) (0xD0 * Mth.sin(p * Mth.PI)) << 24 | tone & 0xFFFFFF);
        }
    }

    private MarsUi() {
    }
}
