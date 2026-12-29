package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Belt;
import dev.holyalt.pocketsun.mars.Jupiter;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Radiation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Пояс астероидов и Юпитер глазами игрока. */
final class FarClient {
    static boolean here(Minecraft mc) {
        return mc.level != null && (Belt.here(mc.level) || Jupiter.here(mc.level));
    }

    /** Приборы Юпитера: защита, температура и давление. В поясе радиации нет, поэтому прибор один - расстояние до ракеты. */
    static void hud(Minecraft mc, GuiGraphics g, MarsNetwork.Status status, int x, int y) {
        if (Belt.here(mc.level)) {
            double far = Math.sqrt(mc.player.distanceToSqr(0.5, Belt.TOP, 0.5));
            float turn = (float) (Math.atan2(-mc.player.getZ(), -mc.player.getX()) * 180 / Math.PI) - 90 - mc.player.getYRot();
            g.pose().pushPose();
            g.pose().translate(x + 6, y + 6, 0);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
            for (int i = 0; i < 5; i++) g.fill(-i, -5 + i, i + 1, -4 + i, 0xFF9CE8FF);
            g.fill(0, 0, 1, 5, 0xFF9CE8FF);
            g.pose().popPose();
            g.drawString(mc.font, (int) far + " " + I18n.get("pocketsun.mercury.metres"), x + 14, y + 2, 0xFFD8E8F0);
            return;
        }
        long tick = mc.level.getGameTime();
        int left = Math.max(0, status.shield()) / 20, pressure = status.mirrors();
        float k = MenuMotion.smooth("jupiter_suit", status.shield() / (float) Radiation.FULL, 0.92f);
        boolean deep = mc.player.getY() < Jupiter.DEEP + 20;
        int tone = left == 0 || left < 60 && tick / 6 % 2 == 0 ? 0xFFFF5040 : left < 60 ? 0xFFFFA83C : k > 0.6f ? 0xFF7CE8FF : 0xFFF8E04A;
        g.fill(x, y, x + 44, y + 5, 0xC014121A);
        g.fill(x + 1, y + 1, x + 1 + Math.round(42 * Mth.clamp(k, 0, 1)), y + 4, tone);
        String time = String.format("%d:%02d", left / 60, left % 60);
        g.drawString(mc.font, time, x + (44 - mc.font.width(time)) / 2, y + 8, tone);
        g.drawString(mc.font, (status.terra() > 0 ? "+" : "") + status.terra() + " °C", x, y + 20, 0xFFB8D8F0);
        g.drawString(mc.font, pressure + " " + I18n.get("pocketsun.jupiter.atm"), x, y + 31, deep && tick / 5 % 2 == 0 ? 0xFFFF5040 : pressure > 4 ? 0xFFFFB060 : 0xFF9CF0B0);
    }

    static class Sky extends DimensionSpecialEffects {
        private final boolean jupiter;

        Sky(boolean jupiter) {
            super(Float.NaN, true, SkyType.NORMAL, false, false);
            this.jupiter = jupiter;
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
            return color;
        }

        @Override
        public boolean isFoggyAt(int x, int z) {
            return false;
        }

        @Override
        public float[] getSunriseColor(float time, float partial) {
            return null;
        }

        @Override
        public boolean renderClouds(ClientLevel level, int ticks, float partial, PoseStack pose, double x, double y, double z, Matrix4f view, Matrix4f projection) {
            return true;
        }

        @Override
        public boolean renderSnowAndRain(ClientLevel level, int ticks, float partial, LightTexture light, double x, double y, double z) {
            return true;
        }

        @Override
        public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
            return true;
        }

        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
            ShaderInstance shader = SunShaders.farSky;
            if (shader == null || foggy) return true;
            Vec3 at = camera.getPosition();
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            // куда смотрим, вспышка молнии; место камеры сдвигает облака под ногами
            shader.safeGetUniform("Look").set(jupiter ? 1f : 0f, Math.max(0, level.getSkyFlashTime() - partial) > 0 ? 1f : 0f, 0f, 0f);
            shader.safeGetUniform("Fire").set((float) at.x, (float) at.y, (float) at.z, 0f);
            RenderSystem.setShader(() -> shader);
            MarsClient.Sky.cube(255, 255, 255);
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            // Солнце здесь слабое: в поясе свет холодный и резкий, у Юпитера тёплый, отражённый облаками
            float k = y / 15f, dim = jupiter ? 0.30f : 0.36f;
            float lamp = x / 15f, keep = 1 - k * dim * (1 - lamp);
            if (jupiter) colors.set(Math.min(1, colors.x * keep), colors.y * keep * (1 - 0.07f * k), colors.z * keep * (1 - 0.20f * k));
            else colors.set(colors.x * keep * (1 - 0.05f * k), colors.y * keep, Math.min(1, colors.z * keep * (1 + 0.04f * k)));
        }
    }

    private FarClient() {
    }
}
