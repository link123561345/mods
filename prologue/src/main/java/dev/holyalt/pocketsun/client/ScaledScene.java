package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;

/** Рисует катсцену в уменьшенную текстуру; если кадры идут медленно, размер снижается сам. */
public final class ScaledScene {
    private static final float[] SCALES = {0.8f, 0.6f, 0.45f, 0.33f};
    private int level = Minecraft.getInstance().options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST ? 2 : 0;
    private RenderTarget target;
    private float average;
    private int frames;

    /** dt - время прошлого кадра в секундах. */
    public void measure(float dt) {
        if (dt <= 0 || dt > 1) return;
        average = frames++ == 0 ? dt : average + (dt - average) * 0.1f;
        int limit = Math.max(10, Minecraft.getInstance().options.framerateLimit().get());
        if (frames > 25 && average > Math.max(1 / 34f, 1.3f / limit) && level < SCALES.length - 1) {
            level++;
            frames = 0;
        }
    }

    public void draw(ShaderInstance shader, int width, int height, float time, float lookX, float lookY) {
        // шейдер мог не загрузиться из-за чужого ресурспака: кадр просто остаётся чёрным
        if (shader == null) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int w = Math.max(64, (int) (main.width * SCALES[level])), h = Math.max(36, (int) (main.height * SCALES[level]));
        if (target == null) {
            target = new TextureTarget(w, h, false, Minecraft.ON_OSX);
            target.setFilterMode(GL11.GL_LINEAR);
        } else if (target.width != w || target.height != h) {
            target.resize(w, h, Minecraft.ON_OSX);
            target.setFilterMode(GL11.GL_LINEAR);
        }
        target.bindWrite(true);
        Quads.draw(shader, 0, 0, width, height, 0, 1, 1, 0, 255, time, width / (float) Math.max(1, height), lookX, lookY);
        main.bindWrite(true);

        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.addVertex(0, 0, 0).setUv(0, 1);
        b.addVertex(0, height, 0).setUv(0, 0);
        b.addVertex(width, height, 0).setUv(1, 0);
        b.addVertex(width, 0, 0).setUv(1, 1);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    public void close() {
        if (target != null) target.destroyBuffers();
        target = null;
    }
}
