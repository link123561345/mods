package dev.holyalt.pocketsun.landing;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.holyalt.pocketsun.client.SunShaders;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Небо Марса: пыльный день, голубой закат и две луны. */
final class RedSky extends DimensionSpecialEffects {
    RedSky() {
        super(Float.NaN, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return color.multiply(brightness * 0.93 + 0.07, brightness * 0.93 + 0.07, brightness * 0.91 + 0.09);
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
        ShaderInstance shader = SunShaders.marsSky;
        if (shader == null || foggy) return true;
        float[] fog = RenderSystem.getShaderFogColor();
        int r = (int) (255 * clamp(fog[0])), gr = (int) (255 * clamp(fog[1])), bl = (int) (255 * clamp(fog[2]));
        shader.safeGetUniform("ViewMat").set(view);
        shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
        shader.safeGetUniform("Look").set(level.getTimeOfDay(partial), 0f);
        float[] moons = Moons.places(level, partial);
        shader.safeGetUniform("Moons").set(moons[0], moons[1], moons[2], moons[3]);
        shader.safeGetUniform("Air").set(0f, 0f, 0f, 0f);
        shader.safeGetUniform("Terra").set(blue(), step(0.40f, 0.95f), wet, status == null ? 0f : (float) status.mirrors());
        RenderSystem.setShader(() -> shader);
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float s = 64;
        float[][] cube = {{-1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1, -1}, {-1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1}, {-1, -1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1},
                {1, -1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1}, {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1}, {-1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1}};
        for (float[] q : cube) for (int k = 0; k < 12; k += 3) b.addVertex(q[k] * s, q[k + 1] * s, q[k + 2] * s).setUv(0, 0).setColor(r, gr, bl, 255);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        return true;
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
        // во время затмения открытая равнина темнеет
        float left = 1 - 0.55f * Moons.eclipse(level, partial) * y / 15f;
        float red = 1 - blue();
        left *= 1 - 0.22f * wet * y / 15f;
        colors.set(Math.min(1, colors.x * (1 + 0.04f * red)) * left, colors.y * (1 - 0.015f * red) * left, colors.z * (1 - 0.07f * red) * left);
    }
}

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class RedSkySetup {
    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(RedLanding.id("mars"), new RedSky());
    }
}
