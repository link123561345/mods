package dev.holyalt.pocketsun.client.mars;

import net.minecraft.client.gui.GuiGraphics;

/** Общие элементы интерфейсов: листовая сталь, болты, трубы. */
final class MarsUi {
    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y, x + w - 2, y + h, 0xFF14121A);
        g.fill(x, y + 2, x + w, y + h - 2, 0xFF14121A);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF6A6875);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF2B2834);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF3B3846);
        for (int i : new int[]{x + 4, x + w - 6}) for (int j : new int[]{y + 4, y + h - 6}) {
            g.fill(i, j, i + 2, j + 2, 0xFF1D1A24);
            g.fill(i, j, i + 1, j + 1, 0xFF8B8994);
        }
        // полоса опасности по нижней кромке
        for (int i = x + 10; i < x + w - 10; i += 8) g.fill(i, y + h - 5, i + 4, y + h - 3, 0xFFF0A830);
    }

    static void inset(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF1D1A24);
        g.fill(x + 1, y + 1, x + w, y + h, 0xFF504D5B);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF2B2834);
        for (int k = 4; k < h - 3; k += 4) g.fill(x + 2, y + k, x + w - 2, y + k + 1, 0xFF272430);
    }

    static void box(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF14121A);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF6A6875);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF3B3846);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF1D1A24);
    }

    static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF14121A);
        g.fill(x, y, x + 17, y + 17, 0xFF6A6875);
        g.fill(x, y, x + 16, y + 16, 0xFF211E29);
    }

    static void pipe(GuiGraphics g, int x, int y, int w, boolean arrow) {
        g.fill(x, y - 1, x + w, y + 6, 0xFF14121A);
        g.fill(x, y, x + w, y + 5, 0xFF504D5B);
        g.fill(x, y, x + w, y + 1, 0xFF8B8994);
        g.fill(x, y + 4, x + w, y + 5, 0xFF3B3846);
        if (!arrow) for (int k = x + 3; k < x + w - 2; k += 8) g.fill(k, y - 1, k + 2, y + 6, 0xFF2B2834);
    }

    static void battery(GuiGraphics g, int x, int y, int w, int h, float level) {
        g.fill(x + 4, y - 3, x + w - 4, y, 0xFF8B8994);
        box(g, x, y, w, h);
        int full = (int) ((h - 4) * Math.max(0, Math.min(1, level)));
        int top = y + h - 2 - full;
        g.fill(x + 2, top, x + w - 2, y + h - 2, 0xFF2A8CC0);
        g.fill(x + 2, top, x + 5, y + h - 2, 0xFF7CE8FF);
        for (int k = y + 6; k < y + h - 2; k += 5) g.fill(x + 2, k, x + w - 2, k + 1, 0x9014121A);
    }

    /** Квадратная пиксельная планета. */
    static void planet(GuiGraphics g, int x, int y, int size, int[] tones, int seed) {
        int n = 8, cell = Math.max(1, size / n);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                int h = (i * 73428767 ^ j * 9122831 ^ seed * 4384243) * 1274126177;
                h = (h ^ h >>> 15) >>> 4;
                int light = i + j < 5 ? 1 : i + j > 10 ? -1 : 0;
                int tone = Math.max(0, Math.min(tones.length - 1, tones.length / 2 + light + (h % 5 == 0 ? 1 : h % 5 == 1 ? -1 : 0)));
                g.fill(x + i * cell, y + j * cell, x + (i + 1) * cell, y + (j + 1) * cell, tones[tone]);
            }
    }
}
