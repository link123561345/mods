package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Terra;
import dev.holyalt.pocketsun.mars.Titan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Пульт терраформирования: состояние машины и планета, которая оживает на глазах. */
public class TerraScreen extends Screen {
    private static final int W = 300, H = 190;
    private MarsNetwork.TerraState state;
    private int age;

    private TerraScreen(MarsNetwork.TerraState state) {
        super(Component.translatable(state.mirror() ? "block.pocketsun.mirror_station" : "block.pocketsun.greenhouse_core"));
        this.state = state;
    }

    public static void accept(MarsNetwork.TerraState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TerraScreen screen) screen.state = state;
        else if (state.open()) mc.setScreen(new TerraScreen(state));
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) PacketDistributor.sendToServer(new MarsNetwork.Action(5));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private static int mix(int a, int b, float k) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) out |= (int) Mth.lerp(k, a >> s & 255, b >> s & 255) << s;
        return out;
    }

    private static float noise(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 1023) / 1023f;
    }

    private static float smooth(float x, float y, int seed) {
        int ix = Mth.floor(x), iy = Mth.floor(y);
        float fx = x - ix, fy = y - iy;
        return Mth.lerp(fy, Mth.lerp(fx, noise(ix, iy, seed), noise(ix + 1, iy, seed)), Mth.lerp(fx, noise(ix, iy + 1, seed), noise(ix + 1, iy + 1, seed)));
    }

    /** Пиксельный Марс вращается, а его цвета зависят от прогресса. */
    private void planet(GuiGraphics g, int cx, int cy, int r, float terra, float t) {
        for (int y = -r; y <= r; y += 2) for (int x = -r; x <= r; x += 2) {
            float d = (x * x + y * y) / (float) (r * r);
            if (d > 1) {
                if (d < 1.22f && terra > 0.15f) g.fill(cx + x, cy + y, cx + x + 2, cy + y + 2, (int) (110 * terra * (1.22f - d) / 0.22f) << 24 | 0x8CC8FF);
                continue;
            }
            float z = (float) Math.sqrt(1 - d), lon = (float) Math.atan2(x / (float) r, z) * 5.2f + t * 0.03f, lat = y / (float) r * 5.2f;
            float land = smooth(lon + 40, lat + 9, 3) * 0.65f + smooth(lon * 2.3f + 90, lat * 2.3f + 20, 5) * 0.35f, cap = Math.abs(y) / (float) r;
            int tone = mix(0xFF8E3524, 0xFFE09450, land);
            float water = Mth.clamp((terra - 0.3f) / 0.6f, 0, 1), green = Mth.clamp((terra - 0.45f) / 0.5f, 0, 1);
            if (land < 0.24f + 0.26f * water && water > 0) tone = mix(0xFF1C4C9C, 0xFF3C84D8, land * 2);
            else if (smooth(lon * 3 + 11, lat * 3 + 7, 8) < green) tone = mix(0xFF2E6A2C, 0xFF7CB04A, land);
            if (cap > 0.86f + 0.12f * terra + 0.04f * smooth(lon * 2, 4, 9)) tone = 0xFFECF4FA;
            if (terra > 0.35f && smooth(lon * 1.6f + t * 0.02f + 70, lat * 2.4f + 50, 12) > 0.86f - 0.22f * terra) tone = mix(tone, 0xFFFFFFFF, 0.75f);
            float light = Mth.clamp(0.25f + 0.95f * (z * 0.75f - x / (float) r * 0.55f - y / (float) r * 0.25f), 0.12f, 1.1f);
            g.fill(cx + x, cy + y, cx + x + 2, cy + y + 2, mix(0xFF05060C, tone, Math.min(1, light)));
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        int[] v = state.values();
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), terra = MenuMotion.smooth("terra", v[8] / 1000f, 0.9f);
        MarsUi.panel(g, x, y, W, H);
        g.drawString(font, title, x + 12, y + 8, 0xFFE4E4EA, false);
        // космос с планетой
        int sx = x + 10, sy = y + 22, sw = 118, sh = 118;
        g.fill(sx - 1, sy - 1, sx + sw + 1, sy + sh + 1, 0xFF14121A);
        g.fill(sx, sy, sx + sw, sy + sh, 0xFF05060C);
        for (int k = 0; k < 40; k++) g.fill(sx + (int) (noise(k, 1, 1) * sw), sy + (int) (noise(k, 2, 1) * sh), sx + (int) (noise(k, 1, 1) * sw) + 1, sy + (int) (noise(k, 2, 1) * sh) + 1, 0x90FFFFFF);
        planet(g, sx + sw / 2, sy + sh / 2, 40, terra, t);
        // зеркала на орбите: ромбики, вспыхивают по очереди
        for (int k = 0; k < Terra.MIRRORS; k++) {
            double a = k * Math.PI * 2 / Terra.MIRRORS + t * 0.006;
            int mx = sx + sw / 2 + (int) (Math.cos(a) * 53), my = sy + sh / 2 + (int) (Math.sin(a) * 53);
            boolean there = k < v[5];
            int tone = !there ? 0xFF2B2834 : v[10] == 0 ? 0xFF8B8994 : ((int) t / 6 + k) % 12 == 0 ? 0xFFFFFFFF : 0xFFFFE08C;
            g.fill(mx - 2, my - 1, mx + 3, my + 2, tone);
            g.fill(mx - 1, my - 2, mx + 2, my + 3, tone);
        }
        // показания
        int tx = x + 138, ty = y + 22, w = W - 148;
        MarsUi.inset(g, tx, ty, w, sh);
        tx += 6;
        ty += 6;
        ty = gauge(g, tx, ty, w - 12, "warmth", Terra.celsius(v[6] / 10f) + " °C", v[6] / 1000f, 0xFFE8853A, 0xFFFFD070);
        ty = gauge(g, tx, ty, w - 12, "gas", Terra.pressure(v[7] / 10f) + " mbar", v[7] / 1000f, 0xFF3C8CD0, 0xFF9CD8FF);
        ty = gauge(g, tx, ty, w - 12, "terra", String.format("%.1f%%", v[8] / 10f), v[8] / 1000f, 0xFF3C9040, 0xFF9CE070);
        ty += 2;
        if (!state.formed()) {
            ty = line(g, tx, ty, w - 12, "blocks", v[1] - v[0] + " / " + v[1], 0xFFF8B456);
            for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.titan.hint"), w - 12)) {
                g.drawString(font, row, tx, ty, 0xFFAEADB5, false);
                ty += 10;
            }
        } else {
            ty = line(g, tx, ty, w - 12, "power", v[2] * 100 / 1000 + "k FE", v[2] * 100 >= Titan.Entity.POWER ? 0xFFC0FBFF : 0xFFFF7A5C);
            ty = line(g, tx, ty, w - 12, state.mirror() ? "stock" : "methane", "" + v[3], v[3] > 0 || state.mirror() || v[4] > 0 ? 0xFFE4E4EA : 0xFFFF7A5C);
            line(g, tx, ty, w - 12, state.mirror() ? "orbit_" : "burn", state.mirror() ? v[5] + " / " + Terra.MIRRORS : v[4] / 20 + " s", v[9] == 1 ? 0xFF58FF8C : 0xFFAEADB5);
        }
        // что ждёт впереди
        int stage = 0;
        for (int at : new int[]{Terra.THAW, Terra.SKY, Terra.RAIN, Terra.TREES, Terra.AIR}) if (v[8] / 10f >= at) stage++;
        int by = y + 146;
        for (FormattedCharSequence row : font.split(stage == 5 ? Component.translatable("pocketsun.terra.done") : Component.translatable("pocketsun.terra.next", new int[]{Terra.THAW, Terra.SKY, Terra.RAIN, Terra.TREES, Terra.AIR}[stage], Component.translatable("pocketsun.terra.stage" + (stage + 1) + ".sub")), W - 24)) {
            g.drawString(font, row, x + 12, by, 0xFFDCE4EC, false);
            by += 10;
        }
    }

    private int gauge(GuiGraphics g, int x, int y, int w, String key, String value, float level, int dark, int light) {
        g.drawString(font, Component.translatable("pocketsun.terra." + key), x, y, 0xFF8B8994, false);
        g.drawString(font, value, x + w - font.width(value), y, 0xFFE4E4EA, false);
        MarsUi.box(g, x, y + 10, w, 8);
        int full = (int) ((w - 4) * MenuMotion.smooth("g_" + key, level, 0.9f));
        g.fill(x + 2, y + 12, x + 2 + full, y + 16, dark);
        g.fill(x + 2, y + 12, x + 2 + full, y + 13, light);
        return y + 22;
    }

    private int line(GuiGraphics g, int x, int y, int w, String key, String value, int color) {
        g.drawString(font, Component.translatable("pocketsun.titan." + key), x, y, 0xFF8B8994, false);
        g.drawString(font, value, x + w - font.width(value), y, color, false);
        return y + 12;
    }
}
