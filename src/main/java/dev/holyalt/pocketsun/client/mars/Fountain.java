package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

/** Лавовый фонтан извержения. Светит сквозь туман, поэтому виден издалека: обычные частицы в нём тонут. */
final class Fountain {
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath("pocketsun", "textures/misc/lava_glow.png");
    private static final int DROPS = 170;

    private static float hash(int n) {
        n = (n << 13) ^ n;
        return ((n * (n * n * 15731 + 789221) + 1376312589) & 0x7fffffff) / (float) 0x7fffffff;
    }

    static void render(RenderLevelStageEvent event, BlockPos from, float power) {
        if (from == null || power < 0.02f) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        float x = (float) (from.getX() + 0.5 - cam.x), y = (float) (from.getY() + 5 - cam.y), z = (float) (from.getZ() + 0.5 - cam.z);
        if (x * x + z * z > 420 * 420) return;
        float time = (mc.level.getGameTime() % 72000 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / 20;
        Vector3f left = event.getCamera().getLeftVector(), up = event.getCamera().getUpVector();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderTexture(0, GLOW);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        // выброс идёт толчками
        float beat = 0.72f + 0.28f * (float) Math.sin(time * 1.7f) * (float) Math.sin(time * 0.63f + 1);
        glow(b, left, up, x, y + 4, z, 42 + 3 * (float) Math.sin(time * 11), 1, 0.36f, 0.10f, 0.45f * power);
        glow(b, left, up, x, y + 2, z, 13, 1, 0.70f, 0.30f, 0.70f * power * beat);
        for (int i = 0; i < DROPS; i++) {
            float life = 2.3f + 2.2f * hash(i * 3 + 1), turn = time / life + hash(i * 7 + 2), k = turn - (float) Math.floor(turn), t = k * life;
            // у каждого витка свой бросок
            int lap = i * 131 + (int) Math.floor(turn) * 977;
            float angle = hash(lap) * 6.2832f, wide = 1.2f + 6.5f * hash(lap + 1) * hash(lap + 2), high = (15 + 17 * hash(lap + 3)) * (0.8f + 0.3f * beat);
            float px = x + (float) Math.cos(angle) * wide * t, pz = z + (float) Math.sin(angle) * wide * t, py = y + high * t - 9.5f * t * t;
            float size = (0.9f + 2.0f * hash(i + 40)) * (1 - 0.45f * k), heat = 1 - k;
            glow(b, left, up, px, py, pz, size, 1, 0.28f + 0.60f * heat, 0.05f + 0.45f * heat * heat, power * Math.min(1, 8 * k) * Math.min(1, (1 - k) * 4));
        }
        MeshData mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void glow(BufferBuilder b, Vector3f left, Vector3f up, float x, float y, float z, float r, float red, float green, float blue, float alpha) {
        for (int k = 0; k < 4; k++) {
            float s = (k == 0 || k == 3 ? 1 : -1) * r, t = (k < 2 ? 1 : -1) * r;
            b.addVertex(x + left.x() * s + up.x() * t, y + left.y() * s + up.y() * t, z + left.z() * s + up.z() * t).setUv(k == 0 || k == 3 ? 0 : 1, k < 2 ? 0 : 1).setColor(red, green, blue, Math.min(1, alpha));
        }
    }
}
