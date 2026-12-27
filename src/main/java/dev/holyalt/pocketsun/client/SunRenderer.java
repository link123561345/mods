package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.holyalt.pocketsun.Timeline;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SunRenderer {
    private static final int COUNTDOWN = 1;
    private static final int ERUPTION = 3;

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SunShaders.corona == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float growing = ClientSun.elapsed(partial, COUNTDOWN, Timeline.DURATION);
        float erupting = ClientSun.elapsed(partial, ERUPTION, Timeline.ERUPTION);
        if (growing < 0 && erupting < 0) return;

        Vec3 cam = event.getCamera().getPosition();
        float x = (float) (ClientSun.state.pos().getX() + 0.5 - cam.x);
        float y = (float) (ClientSun.state.pos().getY() + 0.5 - cam.y);
        float z = (float) (ClientSun.state.pos().getZ() + 0.5 - cam.z);
        Matrix4f view = event.getModelViewMatrix();

        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        if (growing >= 0) growing(view, x, y, z, growing);
        else eruption(view, x, y, z, erupting);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void growing(Matrix4f view, float x, float y, float z, float elapsed) {
        int max = ClientSun.state.radius();
        int stage = Timeline.stage(elapsed);
        float time = elapsed / 20;
        // сердцебиение: чаще с каждым этапом
        float beat = (float) Math.pow(Math.max(0, Math.sin(time * Math.PI * (1 + stage * 0.45))), 6);

        BufferBuilder b = begin();
        // сама звезда закрывает блок и меняет цвет вместе с полоской таймера
        float blue = Timeline.blue(elapsed);
        float radius = 0.95f + elapsed / Timeline.DURATION * 2.2f + beat * 0.12f;
        ball(b, x, y, z, radius, 1);
        RenderSystem.depthMask(true);
        draw(b, SunShaders.fireball, view, time, blue);
        RenderSystem.depthMask(false);

        b = begin();
        billboard(b, x, y, z, radius / 0.38f + beat * 0.8f, 255);
        draw(b, SunShaders.corona, view, time, blue);

        b = begin();
        for (Timeline.Flare f : Timeline.flares(ClientSun.state.pos().asLong(), (int) elapsed, max)) {
            float age = f.age + elapsed - (int) elapsed;
            float head = Math.min(1, age / Timeline.FLARE_GROW);
            float alpha = Math.min(1, (Timeline.FLARE_LIFE - age) / 18);
            float[] prev = f.point(0);
            int parts = 24;
            for (int i = 1; i <= parts; i++) {
                float s0 = (i - 1) / (float) parts, s1 = i / (float) parts;
                float[] next = f.point(s1);
                ribbon(b, x + prev[0], y + prev[1], z + prev[2], x + next[0], y + next[1], z + next[2],
                        width(s0, stage), width(s1, stage), s0, s1, (int) (head * 255), (int) (255 * alpha));
                prev = next;
            }
        }
        draw(b, SunShaders.flare, view, time, blue);

        // ударная волна, которая отбрасывает игроков, и слабая пульсация между ними
        b = begin();
        float front = Timeline.front(elapsed, max);
        int start = Timeline.waveStart((int) elapsed);
        float wave = Timeline.waveRadius(elapsed - start), reach = Timeline.waveReach(start);
        if (wave < reach) {
            float strong = 1 - wave / reach;
            sphere(b, x, y, z, wave, 0.25f + 0.75f * strong);
            sphere(b, x, y, z, Math.max(0.1f, wave - 1.5f), 0.45f * strong);
        }
        float small = (elapsed % 80) / 80;
        sphere(b, x, y, z, 2 + small * front, (1 - small) * 0.45f);
        sphere(b, x, y, z, front + 1.5f, 0.12f + beat * 0.2f);
        draw(b, SunShaders.pulse, view, time, blue);

        float late = (elapsed - Timeline.DURATION + 600) / 600;
        if (late > 0) cracks(view, x, y, z, late * 40, late, time);
    }

    private static float width(float s, int stage) {
        return (0.5f + stage * 0.35f) * (0.35f + (float) Math.sin(Math.PI * s));
    }

    private static void eruption(Matrix4f view, float x, float y, float z, float elapsed) {
        float time = elapsed / 20;
        float t = elapsed / Timeline.ERUPTION;
        float reach = Math.max(24, ClientSun.state.radius());
        float ground = y - 3;

        cracks(view, x, y, z, 30 + reach * Math.min(1, time / 2), 1, time);

        // солнце поднимается из-под земли и раздувается
        float rise = smooth((time - 1.5f) / 4);
        float swell = smooth((time - 4) / 7);
        float radius = 3 + 14 * rise + reach * 1.6f * swell;
        BufferBuilder b = begin();
        ball(b, x, ground - radius * 0.8f + radius * 1.2f * rise, z, radius, 1);
        draw(b, SunShaders.fireball, view, time, 1);

        // столб плазмы из разлома
        b = begin();
        float height = 180 * smooth((time - 0.8f) / 2);
        float thick = 2 + 12 * smooth(time / 6);
        for (int i = 0; i < 16; i++) {
            float s0 = i / 16f, s1 = (i + 1) / 16f;
            ribbon(b, x, ground + height * s0, z, x, ground + height * s1, z, thick * (1.3f - s0), thick * (1.3f - s1),
                    s0, s1, 255, (int) (255 * (1 - smooth((t - 0.7f) / 0.3f))));
        }
        draw(b, SunShaders.flare, view, time, 1);
        b = begin();
        // выброшенная порода на баллистических траекториях
        Random random = new Random(11);
        for (int i = 0; i < 140; i++) {
            double turn = random.nextDouble() * Math.PI * 2;
            float out = 5 + random.nextFloat() * 22;
            float up = 18 + random.nextFloat() * 30;
            float age = time - 1.2f - random.nextFloat() * 2.5f;
            if (age <= 0) continue;
            float[] head = debris(x, ground, z, turn, out, up, age);
            float[] tail = debris(x, ground, z, turn, out, up, Math.max(0, age - 0.25f));
            if (head[1] < ground - 2) continue;
            ribbon(b, tail[0], tail[1], tail[2], head[0], head[1], head[2], 0.15f, 0.8f, 0.2f, 0.9f, 255, 255);
        }
        draw(b, SunShaders.flare, view, time, 0);

        b = begin();
        for (int i = 0; i < 3; i++) {
            float w = (time - 2 - i * 2.2f) / 4;
            if (w > 0 && w < 1) sphere(b, x, ground, z, 4 + w * reach * 2.5f, 1 - w);
        }
        float flash = smooth((t - 0.82f) / 0.18f);
        if (flash > 0) sphere(b, 0, 0, 0, 6, flash);
        draw(b, SunShaders.pulse, view, time, 1);
        if (flash > 0) {
            b = begin();
            billboard(b, x * 0.05f, y * 0.05f, z * 0.05f, 2 + flash * 20, (int) (255 * flash));
            draw(b, SunShaders.corona, view, time, 1);
        }
    }

    private static float[] debris(float x, float ground, float z, double turn, float out, float up, float age) {
        return new float[]{x + (float) Math.cos(turn) * out * age, ground + up * age - 7 * age * age, z + (float) Math.sin(turn) * out * age};
    }

    private static void cracks(Matrix4f view, float x, float y, float z, float length, float alpha, float time) {
        BufferBuilder b = begin();
        Random random = new Random(5);
        float level = y - 0.4f;
        for (int i = 0; i < 14; i++) {
            double angle = i * Math.PI * 2 / 14 + random.nextDouble() * 0.3;
            float px = x, pz = z;
            for (int j = 0; j < 8; j++) {
                angle += random.nextDouble() * 0.7 - 0.35;
                float nx = px + (float) Math.cos(angle) * length / 8;
                float nz = pz + (float) Math.sin(angle) * length / 8;
                ribbon(b, px, level, pz, nx, level, nz, 0.7f * (1 - j / 9f), 0.7f * (1 - (j + 1) / 9f),
                        j / 8f, (j + 1) / 8f, 255, (int) (255 * Math.min(1, alpha)));
                px = nx;
                pz = nz;
            }
        }
        draw(b, SunShaders.flare, view, time, 0);
    }

    private static float smooth(float v) {
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }

    private static BufferBuilder begin() {
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private static void draw(BufferBuilder builder, ShaderInstance shader, Matrix4f view, float time, float blue) {
        MeshData mesh = builder.build();
        if (mesh == null) return;
        shader.safeGetUniform("ViewMat").set(view);
        shader.safeGetUniform("Time").set(time);
        shader.safeGetUniform("Blue").set(blue);
        RenderSystem.setShader(() -> shader);
        BufferUploader.drawWithShader(mesh);
    }

    private static void vertex(BufferBuilder builder, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        VertexConsumer consumer = builder;
        consumer.addVertex(x, y, z).setUv(u, v).setColor(r, g, b, a);
    }

    private static void billboard(BufferBuilder b, float x, float y, float z, float size, int alpha) {
        float len = (float) Math.sqrt(x * x + y * y + z * z) + 1e-4f;
        float fx = x / len, fy = y / len, fz = z / len;
        float rx = -fz, rz = fx;
        float rl = (float) Math.sqrt(rx * rx + rz * rz);
        if (rl < 1e-3f) {
            rx = 1;
            rz = 0;
            rl = 1;
        }
        rx /= rl;
        rz /= rl;
        float ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;
        int[][] corners = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int[] c : corners) {
            vertex(b, x + (rx * c[0] + ux * c[1]) * size, y + uy * c[1] * size, z + (rz * c[0] + uz * c[1]) * size,
                    c[0], c[1], 255, 255, 255, alpha);
        }
    }

    /** Лента, развёрнутая к камере (камера в начале координат). */
    private static void ribbon(BufferBuilder b, float ax, float ay, float az, float bx, float by, float bz,
                               float wa, float wb, float ua, float ub, int head, int alpha) {
        float dx = bx - ax, dy = by - ay, dz = bz - az;
        float sx = dy * az - dz * ay, sy = dz * ax - dx * az, sz = dx * ay - dy * ax;
        float len = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-4f) return;
        sx /= len;
        sy /= len;
        sz /= len;
        vertex(b, ax - sx * wa, ay - sy * wa, az - sz * wa, ua, -1, head, 255, 255, alpha);
        vertex(b, ax + sx * wa, ay + sy * wa, az + sz * wa, ua, 1, head, 255, 255, alpha);
        vertex(b, bx + sx * wb, by + sy * wb, bz + sz * wb, ub, 1, head, 255, 255, alpha);
        vertex(b, bx - sx * wb, by - sy * wb, bz - sz * wb, ub, -1, head, 255, 255, alpha);
    }

    /** Полупрозрачная оболочка: яркость в цвете r растёт к краям (эффект Френеля). */
    private static void sphere(BufferBuilder b, float x, float y, float z, float radius, float alpha) {
        mesh(b, x, y, z, radius, alpha, false);
    }

    /** Огненный шар: нормаль точки передаётся в цвете для объёмного шума. */
    private static void ball(BufferBuilder b, float x, float y, float z, float radius, float alpha) {
        mesh(b, x, y, z, radius, alpha, true);
    }

    private static void mesh(BufferBuilder b, float x, float y, float z, float radius, float alpha, boolean normals) {
        int around = 40, down = 20;
        int a = (int) (255 * Math.max(0, Math.min(1, alpha)));
        for (int i = 0; i < around; i++) {
            for (int j = 0; j < down; j++) {
                int[][] corners = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
                for (int[] c : corners) {
                    double lon = c[0] * Math.PI * 2 / around, lat = c[1] * Math.PI / down - Math.PI / 2;
                    float nx = (float) (Math.cos(lat) * Math.cos(lon));
                    float ny = (float) Math.sin(lat);
                    float nz = (float) (Math.cos(lat) * Math.sin(lon));
                    float px = x + nx * radius, py = y + ny * radius, pz = z + nz * radius;
                    float u = c[0] / (float) around, v = c[1] / (float) down;
                    if (normals) {
                        vertex(b, px, py, pz, u, v, byteOf(nx), byteOf(ny), byteOf(nz), a);
                    } else {
                        float len = (float) Math.sqrt(px * px + py * py + pz * pz) + 1e-4f;
                        float rim = 1 - Math.abs(px * nx + py * ny + pz * nz) / len;
                        vertex(b, px, py, pz, u, v, (int) (255 * Math.max(0, Math.min(1, rim))), 255, 255, a);
                    }
                }
            }
        }
    }

    private static int byteOf(float n) {
        return (int) ((n * 0.5f + 0.5f) * 255);
    }

    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        float growing = ClientSun.elapsed(0, COUNTDOWN, Timeline.DURATION);
        float erupting = ClientSun.elapsed(0, ERUPTION, Timeline.ERUPTION);
        float power = 0;
        if (erupting >= 0) power = 1.8f;
        else if (growing >= 0) {
            // тряска в момент, когда волна проходит через игрока
            int start = Timeline.waveStart((int) growing);
            float distance = (float) event.getCamera().getPosition().distanceTo(Vec3.atCenterOf(ClientSun.state.pos()));
            float behind = (Timeline.waveRadius(growing - start) - distance) / Timeline.WAVE_SPEED;
            if (behind >= 0 && behind < 25 && distance < Timeline.waveReach(start)) {
                power = 0.7f * Timeline.wavePush(start, distance) * (1 - behind / 25);
            }
        }
        if (power <= 0) return;
        double t = System.nanoTime() / 1.0e9;
        event.setYaw(event.getYaw() + power * (float) Math.sin(t * 47));
        event.setPitch(event.getPitch() + power * (float) Math.sin(t * 59));
        event.setRoll(event.getRoll() + power * (float) Math.sin(t * 31));
    }
}
