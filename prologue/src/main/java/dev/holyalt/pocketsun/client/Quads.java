package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;

/** Прямокутник в координатах інтерфейсу, намальований власним шейдером. */
public final class Quads {
    public static void draw(ShaderInstance shader, float x0, float y0, float x1, float y1,
                     float u0, float vTop, float u1, float vBottom, int red, float time, float aspect, float lookX, float lookY) {
        shader.safeGetUniform("ViewMat").set(RenderSystem.getModelViewMatrix());
        shader.safeGetUniform("Time").set(time);
        shader.safeGetUniform("Aspect").set(aspect);
        shader.safeGetUniform("Look").set(lookX, lookY);
        RenderSystem.setShader(() -> shader);
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        b.addVertex(x0, y0, 0).setUv(u0, vTop).setColor(red, 255, 255, 255);
        b.addVertex(x0, y1, 0).setUv(u0, vBottom).setColor(red, 255, 255, 255);
        b.addVertex(x1, y1, 0).setUv(u1, vBottom).setColor(red, 255, 255, 255);
        b.addVertex(x1, y0, 0).setUv(u1, vTop).setColor(red, 255, 255, 255);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
    }
}
