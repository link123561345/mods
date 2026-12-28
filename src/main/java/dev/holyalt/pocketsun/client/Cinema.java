package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.holyalt.pocketsun.PocketSun;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL30;

/**
 * Свой шейдер кадра. До дымки: затенение углов и тени от солнца по глубине. После дымки: свечение, лучи и цвет.
 * Не вмешивается, если включён сторонний шейдерпак.
 */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class Cinema {
    private static RenderTarget scene, light, glow, blur;
    private static Boolean iris;
    private static float open = 1;
    private static boolean active;

    private static boolean mars(Minecraft mc) {
        return mc.level.dimension().location().toString().equals("pocketsun:mars");
    }

    private static boolean shaderpack() {
        if (iris == null) iris = ModList.get().isLoaded("iris") || ModList.get().isLoaded("oculus");
        if (!iris) return false;
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return (boolean) type.getMethod("isShaderPackInUse").invoke(type.getMethod("getInstance").invoke(null));
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    private static RenderTarget fit(RenderTarget target, int width, int height, boolean depth, boolean stencil) {
        if (target == null) {
            target = new TextureTarget(width, height, depth, Minecraft.ON_OSX);
            if (stencil) target.enableStencil();
            target.setFilterMode(depth ? 9728 : 9729);
        } else if (target.width != width || target.height != height) {
            target.resize(width, height, Minecraft.ON_OSX);
            target.setFilterMode(depth ? 9728 : 9729);
        }
        return target;
    }

    private static void quad(ShaderInstance shader, RenderTarget to, boolean multiply) {
        to.bindWrite(true);
        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        if (multiply) RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO);
        else RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (float[] q : new float[][]{{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) quad.addVertex(q[0], q[1], 0).setUv(q[0] * 0.5f + 0.5f, q[1] * 0.5f + 0.5f).setColor(255, 255, 255, 255);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }

    private static void restore(RenderTarget main) {
        main.bindWrite(true);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static Vector3f sun(Minecraft mc, float partial) {
        double angle = mc.level.getSunAngle(partial);
        return new Vector3f((float) -Math.sin(angle), (float) Math.cos(angle), 0);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void light(RenderLevelStageEvent event) {
        // до воды, частиц и погоды: тени ложатся только на твёрдое
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        active = PocketSun.CINEMA.get() && SunShaders.cinemaFinal != null && mc.level != null && (mars(mc) || ClientSun.busy()) && !shaderpack();
        if (!active) return;
        RenderTarget main = mc.getMainRenderTarget();
        scene = fit(scene, main.width, main.height, true, main.isStencilEnabled());
        scene.copyDepthFrom(main);
        float sky = mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(event.getCamera().getPosition())) / 15f;
        open += (sky - open) * 0.04f;
        if (mc.options.graphicsMode().get() == GraphicsStatus.FAST) {
            main.bindWrite(true);
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vector3f sun = sun(mc, partial);
        float day = Mth.clamp(sun.y * 5, 0, 1) * open;
        shade(event, main, sun, day);
    }

    private static void shade(RenderLevelStageEvent event, RenderTarget main, Vector3f sun, float day) {
        light = fit(light, main.width, main.height, false, false);
        Matrix4f matrix = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
        ShaderInstance shader = SunShaders.cinemaLight;
        shader.setSampler("DepthSampler", scene.getDepthTextureId());
        shader.safeGetUniform("Mat").set(matrix);
        shader.safeGetUniform("InvMat").set(new Matrix4f(matrix).invert());
        shader.safeGetUniform("SunDir").set(sun);
        shader.safeGetUniform("Look").set(day, open, 1f / main.width, 1f / main.height);
        quad(shader, light, false);
        shader = SunShaders.cinemaApply;
        shader.setSampler("LightSampler", light.getColorTextureId());
        shader.safeGetUniform("Look").set(day, day, 1f / main.width, 1f / main.height);
        quad(shader, main, true);
        restore(main);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void grade(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !active || scene == null) return;
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        // копия готового кадра
        active = false;
        scene.copyDepthFrom(main);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
        GL30.glBlitFramebuffer(0, 0, main.width, main.height, 0, 0, scene.width, scene.height, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, main.frameBufferId);
        int w = Math.max(1, main.width / 4), h = Math.max(1, main.height / 4);
        glow = fit(glow, w, h, false, false);
        blur = fit(blur, w, h, false, false);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vector3f sun = sun(mc, partial);
        Vector4f at = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).transform(new Vector4f(sun.x * 100, sun.y * 100, sun.z * 100, 1));
        float x = at.x / at.w * 0.5f + 0.5f, y = at.y / at.w * 0.5f + 0.5f;
        float rays = at.w > 0 ? Mth.clamp(sun.y * 6 + 0.4f, 0, 1) * Mth.clamp(1.7f - Math.max(Math.abs(x - 0.5f), Math.abs(y - 0.5f)) * 1.7f, 0, 1) * 0.75f : 0;
        ShaderInstance shader = SunShaders.cinemaBright;
        shader.setSampler("SceneSampler", scene.getColorTextureId());
        shader.setSampler("DepthSampler", scene.getDepthTextureId());
        shader.safeGetUniform("SunPos").set(x, y, rays);
        shader.safeGetUniform("Look").set(0f, 0f, 1f / main.width, 1f / main.height);
        quad(shader, glow, false);
        shader = SunShaders.cinemaBlur;
        for (int pass = 0; pass < 2; pass++) {
            float spread = 1 + pass * 1.6f;
            shader.setSampler("SceneSampler", glow.getColorTextureId());
            shader.safeGetUniform("Look").set(spread / w, 0f, 0f, 0f);
            quad(shader, blur, false);
            shader.setSampler("SceneSampler", blur.getColorTextureId());
            shader.safeGetUniform("Look").set(0f, spread / h, 0f, 0f);
            quad(shader, glow, false);
        }
        shader = SunShaders.cinemaFinal;
        shader.setSampler("SceneSampler", scene.getColorTextureId());
        shader.setSampler("GlowSampler", glow.getColorTextureId());
        shader.safeGetUniform("Look").set(0f, 0f, 1f / main.width, 1f / main.height);
        shader.safeGetUniform("Mood").set(Mth.clamp(sun.y * 3 + 0.5f, 0, 1), mars(mc) ? 1f : 0f, 1f, (mc.level.getGameTime() % 1000 + partial) / 20);
        quad(shader, main, false);
        restore(main);
    }
}
