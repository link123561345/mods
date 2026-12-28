package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.client.SunShaders;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Пыльная дымка Марса. Шейдер читает глубину кадра и закрывает даль пылью, а раз дальше пыли ничего не видно,
 * мод на это время сокращает число прорисовываемых чанков.
 */
final class Haze {
    private static RenderTarget depth;
    /** Дальность, которую поставил мод; 0 - не вмешивался. */
    private static int forced, original;
    private static Boolean iris;
    static float open;

    static boolean on() {
        return PocketSun.HAZE.get();
    }

    /** Граница, за которой не видно ничего, в блоках. */
    static float end(Minecraft mc) {
        return mc.options.getEffectiveRenderDistance() * 16;
    }

    static void tick(Minecraft mc, boolean mars) {
        int now = mc.options.getEffectiveRenderDistance(), own = mc.options.renderDistance().get();
        if (!mars || !on()) {
            if (forced > 0) mc.options.setServerRenderDistance(original);
            forced = 0;
            return;
        }
        int want = PocketSun.HAZE_CHUNKS.get() + Math.round(4 * MarsClient.blue());
        if (forced == 0 || now != Math.min(own, forced)) original = now < own ? now : 0;
        int next = original > 0 ? Math.min(original, want) : want;
        if (forced != next || now != Math.min(own, next)) mc.options.setServerRenderDistance(next);
        forced = next;
    }

    /** Со включёнными шейдерпаками кадр собирают они, поэтому остаётся только обычный туман. */
    static boolean shaderpack() {
        if (iris == null) iris = net.neoforged.fml.ModList.get().isLoaded("iris") || net.neoforged.fml.ModList.get().isLoaded("oculus");
        if (!iris) return false;
        try {
            Object api = Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("getInstance").invoke(null);
            return (boolean) Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("isShaderPackInUse").invoke(api);
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    static void render(RenderLevelStageEvent event, float storm, float cold, float flash) {
        ShaderInstance shader = SunShaders.marsDust;
        Minecraft mc = Minecraft.getInstance();
        if (shader == null || !on() || shaderpack() || event.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        RenderTarget main = mc.getMainRenderTarget();
        if (depth == null) {
            depth = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            if (main.isStencilEnabled()) depth.enableStencil();
        } else if (depth.width != main.width || depth.height != main.height) depth.resize(main.width, main.height, Minecraft.ON_OSX);
        depth.copyDepthFrom(main);
        main.bindWrite(false);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        float[] fog = RenderSystem.getShaderFogColor();
        double angle = mc.level.getSunAngle(partial);
        shader.setSampler("DepthSampler", depth.getDepthTextureId());
        shader.safeGetUniform("InvMat").set(new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert());
        shader.safeGetUniform("Cam").set((float) (cam.x % 4096), (float) cam.y, (float) (cam.z % 4096));
        shader.safeGetUniform("SunDir").set((float) -Math.sin(angle), (float) Math.cos(angle), 0f);
        shader.safeGetUniform("Time").set((mc.level.getGameTime() % 72000 + partial) / 20);
        // дальность, буря, открытое небо над головой, число шагов по лучу
        shader.safeGetUniform("Haze").set(end(mc), storm, open, mc.options.graphicsMode().get() == GraphicsStatus.FAST ? 0f : 10f);
        shader.safeGetUniform("Air").set(cold, 1 - cold, MarsClient.blue(), flash);
        int r = (int) (255 * Math.min(1, fog[0])), g = (int) (255 * Math.min(1, fog[1])), b = (int) (255 * Math.min(1, fog[2]));
        RenderSystem.setShader(() -> shader);
        // режим смешивания у шейдера запоминается игрой, поэтому включаем его сами
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (float[] q : new float[][]{{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) quad.addVertex(q[0], q[1], 0).setUv(q[0] * 0.5f + 0.5f, q[1] * 0.5f + 0.5f).setColor(r, g, b, 255);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }
}
