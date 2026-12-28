package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Первый за миллиард лет дождь. Биомы Марса дождя не знают, поэтому рисуем его сами. */
final class Rain {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/environment/rain.png");

    static void tick(Minecraft mc, float power) {
        if (power < 0.05f) return;
        RandomSource random = mc.level.random;
        BlockPos eye = BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        for (int i = 0; i < 26 * power; i++) {
            int x = eye.getX() + random.nextInt(21) - 10, z = eye.getZ() + random.nextInt(21) - 10, y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (Math.abs(y - eye.getY()) < 12) mc.level.addParticle(ParticleTypes.RAIN, x + random.nextDouble(), y + 0.05, z + random.nextDouble(), 0, 0, 0);
        }
        if (mc.level.getGameTime() % 6 == 0) {
            int roof = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ());
            boolean under = roof > eye.getY() + 1;
            mc.level.playLocalSound(eye, under ? SoundEvents.WEATHER_RAIN_ABOVE : SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, (under ? 0.10f : 0.22f) * power, 1, false);
        }
    }

    static void render(RenderLevelStageEvent event, float power) {
        render(event, power, 0.88f, 0.94f, 1);
    }

    static void render(RenderLevelStageEvent event, float power, float red, float green, float blue) {
        if (power < 0.02f) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        float t = mc.level.getGameTime() % 100000 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        int reach = mc.options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST ? 5 : 9, cx = Mth.floor(cam.x), cy = Mth.floor(cam.y), cz = Mth.floor(cam.z);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.setShader(GameRenderer::getParticleShader);
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        for (int x = cx - reach; x <= cx + reach; x++) for (int z = cz - reach; z <= cz + reach; z++) {
            double dx = x + 0.5 - cam.x, dz = z + 0.5 - cam.z, far = Math.sqrt(dx * dx + dz * dz);
            if (far > reach || far < 0.6) continue;
            int ground = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), low = Math.max(ground, cy - 10), high = Math.max(ground, cy + 10);
            if (low >= high) continue;
            int seed = x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761;
            float fall = -((mc.level.getGameTime() + seed & 31) + t % 1) / 32f * (3 + (seed >> 5 & 7) / 7f), alpha = (float) (1 - far / reach) * 0.5f * power;
            // полотно повёрнуто к камере
            double sx = -dz / far * 0.5, sz = dx / far * 0.5;
            int light = LevelRenderer.getLightColor(mc.level, new BlockPos(x, high, z));
            float v0 = low * 0.25f + fall, v1 = high * 0.25f + fall;
            b.addVertex((float) (dx - sx), (float) (high - cam.y), (float) (dz - sz)).setUv(0, -v1).setColor(red, green, blue, alpha).setLight(light);
            b.addVertex((float) (dx + sx), (float) (high - cam.y), (float) (dz + sz)).setUv(1, -v1).setColor(red, green, blue, alpha).setLight(light);
            b.addVertex((float) (dx + sx), (float) (low - cam.y), (float) (dz + sz)).setUv(1, -v0).setColor(red, green, blue, alpha).setLight(light);
            b.addVertex((float) (dx - sx), (float) (low - cam.y), (float) (dz - sz)).setUv(0, -v0).setColor(red, green, blue, alpha).setLight(light);
        }
        MeshData mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        mc.gameRenderer.lightTexture().turnOffLightLayer();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }
}
