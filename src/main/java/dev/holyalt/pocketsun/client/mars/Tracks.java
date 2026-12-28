package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Колея за марсоходами: держится полторы минуты и постепенно заносится пылью. */
final class Tracks {
    private static final ResourceLocation TEXTURE = Mars.id("textures/entity/rover_track.png");
    private static final int LIFE = 1800, LIMIT = 2400;

    /** Отрезок колеи; координаты двух поперечных сечений: левое, правое. */
    private record Mark(Vec3 al, Vec3 ar, Vec3 bl, Vec3 br, long born, float v, BlockPos at) {
    }

    private record Last(Vec3 pos, Vec3 left, Vec3 right, float v) {
    }

    private static final ArrayDeque<Mark> marks = new ArrayDeque<>();
    private static final Map<Integer, Last> last = new HashMap<>();

    static void clear() {
        marks.clear();
        last.clear();
    }

    static void tick(Minecraft mc) {
        long now = mc.level.getGameTime();
        while (!marks.isEmpty() && (now - marks.peek().born > LIFE || marks.size() > LIMIT)) marks.poll();
        if (now % 100 == 0) last.keySet().removeIf(id -> !(mc.level.getEntity(id) instanceof Rover));
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Rover rover) || rover.derelict()) continue;
            Last old = last.get(rover.getId());
            Vec3 pos = rover.position();
            if (old != null && old.pos.distanceToSqr(pos) < 0.16) continue;
            BlockState ground = mc.level.getBlockState(BlockPos.containing(pos.x, pos.y - 0.2, pos.z));
            boolean soft = ground.is(Mars.GROUND) && Math.abs(pos.y - Math.round(pos.y)) < 0.02;
            Vec3 step = old == null ? Vec3.ZERO : pos.subtract(old.pos);
            double length = step.horizontalDistance();
            if (!soft || old == null || length < 0.05 || length > 3) {
                last.put(rover.getId(), new Last(pos, null, null, 0));
                continue;
            }
            Vec3 side = new Vec3(-step.z / length, 0, step.x / length).scale(rover.kind.width * 0.5);
            Vec3 left = pos.add(side), right = pos.subtract(side);
            float v = old.v + (float) length;
            if (old.left != null && Math.abs(step.y) < 0.05) {
                marks.add(new Mark(old.left, old.right, left, right, now, old.v, BlockPos.containing(pos.x, pos.y + 0.5, pos.z)));
                for (Vec3 wheel : new Vec3[]{left, right}) if (mc.level.random.nextInt(3) == 0)
                    mc.level.addParticle(mc.level.random.nextInt(4) > 0 ? Mars.DUST.get() : new BlockParticleOption(ParticleTypes.BLOCK, ground), wheel.x, wheel.y + 0.1, wheel.z, -step.x * 0.3, 0.04, -step.z * 0.3);
            }
            last.put(rover.getId(), new Last(pos, left, right, v % 64));
        }
    }

    static void render(RenderLevelStageEvent event) {
        if (marks.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.entityTranslucent(TEXTURE);
        VertexConsumer out = buffers.getBuffer(type);
        PoseStack.Pose pose = event.getPoseStack().last();
        long now = mc.level.getGameTime();
        for (Mark m : marks) {
            double far = m.bl.distanceToSqr(cam);
            if (far > 3600) continue;
            float left = 1 - (now - m.born) / (float) LIFE;
            int alpha = (int) (205 * Math.min(1, left * 2.5f) * Math.min(1, (3600 - far) / 900));
            if (alpha < 8) continue;
            int light = LevelRenderer.getLightColor(mc.level, m.at);
            // чем дальше, тем выше полоса над землёй, иначе она мерцает
            double lift = 0.012 + Math.sqrt(far) * 0.0006;
            float v = m.v * 0.5f, v1 = v + (float) m.al.distanceTo(m.bl) * 0.5f;
            strip(out, pose, cam, m.al, m.ar, m.bl, m.br, lift, v, v1, alpha, light, 0);
            strip(out, pose, cam, m.ar, m.al, m.br, m.bl, lift, v, v1, alpha, light, 1);
        }
        buffers.endBatch(type);
    }

    /** Одна колея шириной в треть блока вдоль левого или правого борта. */
    private static void strip(VertexConsumer out, PoseStack.Pose pose, Vec3 cam, Vec3 a, Vec3 other, Vec3 b, Vec3 otherB, double lift, float v0, float v1, int alpha, int light, int mirror) {
        double w = 0.34 / Math.max(0.4, a.distanceTo(other));
        Vec3 ai = a.lerp(other, w), bi = b.lerp(otherB, w);
        Vec3[] q = {a, ai, bi, b};
        for (int k = 0; k < 4; k++) {
            float u = k == 1 || k == 2 ? 1 : 0, v = k < 2 ? v0 : v1;
            out.addVertex(pose, (float) (q[k].x - cam.x), (float) (q[k].y + lift - cam.y), (float) (q[k].z - cam.z)).setColor(255, 255, 255, alpha).setUv(mirror == 0 ? u : 1 - u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
        }
    }
}
