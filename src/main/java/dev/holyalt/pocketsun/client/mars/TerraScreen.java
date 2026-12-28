package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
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
    private int age, drawn = -1;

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

    private static final int SIZE = 144;
    private static final net.minecraft.resources.ResourceLocation GLOBE = dev.holyalt.pocketsun.mars.Mars.id("terra_globe");
    private net.minecraft.client.renderer.texture.DynamicTexture globe;

    /** Марс вращается, а его цвета зависят от прогресса. Картинка считается десять раз в секунду и сглажена по краю. */
    private void planet(float terra, float t) {
        if (globe == null) {
            globe = new net.minecraft.client.renderer.texture.DynamicTexture(SIZE, SIZE, false);
            globe.setFilter(true, false);
            minecraft.getTextureManager().register(GLOBE, globe);
        }
        float r = SIZE * 0.40f;
        for (int py = 0; py < SIZE; py++) for (int px = 0; px < SIZE; px++) {
            float x = (px - SIZE / 2f + 0.5f) / r, y = (py - SIZE / 2f + 0.5f) / r, d = x * x + y * y, edge = Mth.clamp((1 - Mth.sqrt(d)) * r + 0.5f, 0, 1);
            int air = d > 1.45f || d < 0.9f ? 0 : (int) (150 * Math.max(0.12f, terra) * Mth.clamp((1.45f - d) / 0.45f, 0, 1));
            if (edge <= 0) {
                globe.getPixels().setPixelRGBA(px, py, air << 24 | 0xFFC88C);
                continue;
            }
            float z = Mth.sqrt(Math.max(0, 1 - d)), lon = (float) Math.atan2(x, z) * 5.2f + t * 0.03f, lat = y * 5.2f;
            float land = smooth(lon + 40, lat + 9, 3) * 0.5f + smooth(lon * 2.3f + 90, lat * 2.3f + 20, 5) * 0.3f + smooth(lon * 5.1f + 30, lat * 5.1f + 70, 17) * 0.2f, cap = Math.abs(y);
            int tone = mix(0xFF7E2C1C, 0xFFE8A060, land);
            float water = Mth.clamp((terra - 0.3f) / 0.6f, 0, 1), green = Mth.clamp((terra - 0.45f) / 0.5f, 0, 1);
            tone = mix(tone, mix(0xFF2E6A2C, 0xFF7CB04A, land), Mth.clamp((green - smooth(lon * 3 + 11, lat * 3 + 7, 8)) * 5, 0, 1));
            if (water > 0) tone = mix(tone, mix(0xFF143C84, 0xFF3C84D8, land * 2), Mth.clamp((0.24f + 0.26f * water - land) * 16, 0, 1));
            tone = mix(tone, 0xFFECF4FA, Mth.clamp((cap - 0.86f - 0.10f * terra + 0.06f * smooth(lon * 2, lat * 2, 9)) * 18, 0, 1));
            if (terra > 0.35f) tone = mix(tone, 0xFFFFFFFF, 0.8f * Mth.clamp((smooth(lon * 1.6f + t * 0.02f + 70, lat * 2.4f + 50, 12) - 0.80f + 0.22f * terra) * 5, 0, 1));
            float light = Mth.clamp(0.10f + 1.05f * (z * 0.75f - x * 0.55f - y * 0.25f), 0.03f, 1.1f);
            tone = mix(mix(0xFF04050A, tone, Math.min(1, light)), 0xFF8CC8FF, terra * 0.5f * (float) Math.pow(1 - z, 3));
            globe.getPixels().setPixelRGBA(px, py, (int) (255 * Math.max(edge, air / 255f)) << 24 | (tone & 255) << 16 | tone & 0xFF00 | tone >> 16 & 255);
        }
        globe.upload();
    }

    @Override
    public void removed() {
        if (globe != null) minecraft.getTextureManager().release(GLOBE);
        globe = null;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        int[] v = state.values();
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), terra = MenuMotion.smooth("terra", v[8] / 1000f, 0.9f);
        MarsUi.panel(g, x, y, W, H);
        Glass.write(g, Glass.text(title), x + 13, y + 7, 0xFFFFE9CC);
        // космос с планетой
        int sx = x + 10, sy = y + 22, sw = 118, sh = 118;
        Glass.panel(g, sx, sy, sw, sh, 8, 0.2f, 0xF004060C, 0xFF3E7896);
        for (int k = 0; k < 46; k++) Glass.glow(g, sx + 4 + noise(k, 1, 1) * (sw - 8), sy + 4 + noise(k, 2, 1) * (sh - 8), 0.8f + noise(k, 3, 1) * 0.8f, (int) (0x60 + 0x90 * noise(k, 4, 1)) << 24 | 0xE8F0FF);
        if (globe == null || drawn != age / 2) {
            drawn = age / 2;
            planet(terra, t);
        }
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(GLOBE, sx + sw / 2 - 50, sy + sh / 2 - 50, 100, 100, 0, 0, SIZE, SIZE, SIZE, SIZE);
        // зеркала на орбите вспыхивают по очереди
        for (int k = 0; k < Terra.MIRRORS; k++) {
            double a = k * Math.PI * 2 / Terra.MIRRORS + t * 0.006;
            float mx = sx + sw / 2f + (float) Math.cos(a) * 53, my = sy + sh / 2f + (float) Math.sin(a) * 53;
            boolean there = k < v[5], blink = ((int) t / 6 + k) % 12 == 0;
            int tone = !there ? 0x802F5468 : v[10] == 0 ? 0xFF8FA6BA : blink ? 0xFFFFFFFF : 0xFFFFE08C;
            if (there && v[10] != 0) Glass.glow(g, mx, my, blink ? 8 : 5, 0x90FFE08C);
            Glass.glow(g, mx, my, 2.6f, tone);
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
            for (FormattedCharSequence row : font.split(Glass.small(Component.translatable("pocketsun.titan.hint")), w - 12)) {
                g.drawString(font, row, tx, ty, 0xFFB4C4D2, false);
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
        for (FormattedCharSequence row : font.split(Glass.text(stage == 5 ? Component.translatable("pocketsun.terra.done") : Component.translatable("pocketsun.terra.next", new int[]{Terra.THAW, Terra.SKY, Terra.RAIN, Terra.TREES, Terra.AIR}[stage], Component.translatable("pocketsun.terra.stage" + (stage + 1) + ".sub"))), W - 24)) {
            g.drawString(font, row, x + 12, by, 0xFFDCE4EC, false);
            by += 10;
        }
    }

    private int gauge(GuiGraphics g, int x, int y, int w, String key, String value, float level, int dark, int light) {
        Glass.write(g, Glass.small(Component.translatable("pocketsun.terra." + key)), x, y, Glass.DIM);
        Component c = Glass.text(value);
        Glass.write(g, c, x + w - font.width(c), y - 1, Glass.WHITE);
        Glass.bar(g, x, y + 11, w, 6, MenuMotion.smooth("g_" + key, level, 0.9f), light);
        return y + 22;
    }

    private int line(GuiGraphics g, int x, int y, int w, String key, String value, int color) {
        Glass.write(g, Glass.small(Component.translatable("pocketsun.titan." + key)), x, y, Glass.DIM);
        Component c = Glass.text(value);
        Glass.write(g, c, x + w - font.width(c), y - 1, color);
        return y + 12;
    }
}
