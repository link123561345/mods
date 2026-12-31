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
        float radius = Timeline.starRadius(elapsed) + beat * 0.12f;
        ball(b, x, y, z, radius, 1);
        solid(b, view, time, blue);

        b = begin();
        billboard(b, x, y, z, radius / 0.38f + beat * 0.8f, 255);
        draw(b, SunShaders.corona, view, time, blue);

        b = begin();
        for (Timeline.Flare f : Timeline.flares(ClientSun.state.pos().asLong(), (int) elapsed, max)) {
            float age = f.age + elapsed - (int) elapsed;
            float head = Math.min(1, age / Timeline.FLARE_GROW);
            float alpha = Math.min(1, (Timeline.FLARE_LIFE - age) / 18);
            float[] prev = f.point(0);
            int parts = fast() ? 10 : 20;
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
            if (!fast()) sphere(b, x, y, z, Math.max(0.1f, wave - 1.5f), 0.45f * strong);
            // плоское кольцо у земли
            disk(b, x, y - 0.5f, z, wave * 0.86f, wave * 1.04f, strong);
        }
        float small = (elapsed % 80) / 80;
        sphere(b, x, y, z, 2 + small * front, (1 - small) * 0.45f);
        sphere(b, x, y, z, front + 1.5f, 0.12f + beat * 0.2f);
        draw(b, SunShaders.pulse, view, time, blue);

        float late = (elapsed - Timeline.DURATION + 600) / 600;
        if (late > 0) cracks(view, x, y, z, late * 40, late, time, blue);
        inside(view, x, y, z, radius, time, blue);
    }

    private static float width(float s, int stage) {
        return (0.5f + stage * 0.35f) * (0.35f + (float) Math.sin(Math.PI * s));
    }

    private static void eruption(Matrix4f view, float x, float y, float z, float elapsed) {
        float time = elapsed / 20;
        float t = elapsed / Timeline.ERUPTION;
        float reach = Math.max(24, ClientSun.state.radius());
        float ground = y - 3;

        cracks(view, x, y, z, 30 + reach * Math.min(1, time / 2), 1, time, 1);

        // коллапс, вспышка и расширение
        float radius = Timeline.eruptionRadius(elapsed, reach);
        float heart = y + (ground - y) * smooth(time / 1.5f) + Math.min(radius * 0.35f, 9) * smooth((time - 1.5f) / 3);
        BufferBuilder b = begin();
        ball(b, x, heart, z, radius, 1);
        solid(b, view, time, 1);
        b = begin();
        billboard(b, x, heart, z, radius / 0.38f, 255);
        draw(b, SunShaders.corona, view, time, 1);
        if (time < 1.5f) {
            // вещество втягивается внутрь
            b = begin();
            for (int i = 0; i < 3; i++) {
                float in = (time / 1.5f + i / 3f) % 1;
                sphere(b, x, heart, z, 2 + 26 * (1 - in), in * 0.6f);
            }
            draw(b, SunShaders.pulse, view, time, 1);
        }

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
        draw(b, SunShaders.flare, view, time, 1);

        b = begin();
        for (int i = 0; i < 3; i++) {
            float w = (time - 2 - i * 2.2f) / 4;
            if (w > 0 && w < 1) {
                sphere(b, x, ground, z, 4 + w * reach * 2.5f, 1 - w);
                disk(b, x, ground + 1.5f, z, w * reach * 2.6f, 5 + w * reach * 3, 1 - w);
            }
        }
        float flash = smooth((t - 0.82f) / 0.18f);
        if (flash > 0) sphere(b, 0, 0, 0, 6, flash);
        draw(b, SunShaders.pulse, view, time, 1);
        if (flash > 0) {
            b = begin();
            billboard(b, x * 0.05f, y * 0.05f, z * 0.05f, 2 + flash * 20, (int) (255 * flash));
            draw(b, SunShaders.corona, view, time, 1);
        }
        inside(view, x, heart, z, radius, time, 1);
    }

    private static float[] debris(float x, float ground, float z, double turn, float out, float up, float age) {
        return new float[]{x + (float) Math.cos(turn) * out * age, ground + up * age - 7 * age * age, z + (float) Math.sin(turn) * out * age};
    }

    private static void cracks(Matrix4f view, float x, float y, float z, float length, float alpha, float time, float blue) {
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
        draw(b, SunShaders.flare, view, time, blue);
    }

    private static boolean fast() {
        return Minecraft.getInstance().options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST;
    }

    /** Непрозрачное тело звезды: пишет глубину и закрывает всё, что внутри и за ним. */
    private static void solid(BufferBuilder b, Matrix4f view, float time, float blue) {
        RenderSystem.depthMask(true);
        draw(b, SunShaders.fireball, view, time, blue);
        RenderSystem.depthMask(false);
    }

    /** Камера внутри звезды или у самой поверхности: вместо пустоты плотная плазма. */
    private static void inside(Matrix4f view, float x, float y, float z, float radius, float time, float blue) {
        float outside = (float) Math.sqrt(x * x + y * y + z * z) - radius;
        float edge = 0.6f + radius * 0.04f;
        float alpha = 1 - smooth((outside - 0.25f) / edge);
        if (alpha <= 0.01f || SunShaders.plasma == null) return;
        RenderSystem.disableDepthTest();
        BufferBuilder b = begin();
        ball(b, 0, 0, 0, 4, alpha);
        draw(b, SunShaders.plasma, view, time, blue);
        RenderSystem.enableDepthTest();
    }

    private static float smooth(float v) {
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }

    /** Факел ракетного двигателя: две скрещённые ленты плазмы вниз от сопла. */
    public static void plume(Matrix4f view, float x, float y, float z, float length, float width, float time) {
        if (SunShaders.flare == null || Math.abs(length) < 0.2f) return;
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder b = begin();
        for (int i = 0; i < 8; i++) {
            float s0 = i / 8f, s1 = (i + 1) / 8f;
            ribbon(b, x, y - length * s0, z, x, y - length * s1, z, width * (1 - s0 * 0.45f), width * (1 - s1 * 0.45f), s0, s1, 255, (int) (255 * (1 - s0 * 0.75f)));
            ribbon(b, x, y - length * 0.6f * s0, z, x, y - length * 0.6f * s1, z, width * 0.45f, width * 0.35f, s0, s1, 255, 255);
        }
        draw(b, SunShaders.flare, view, time, 0.12f);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /**
     * Последний осколок солнца над раной Земли. Всё в координатах от камеры. anchors - по пять чисел на якорь: место, горит ли,
     * сколько его держат; strikes - по четыре: куда бьёт протуберанец и доля пути до удара.
     */
    public static void shard(Matrix4f view, float x, float y, float z, float ground, float radius, float blue, float time, float wave, float[][] anchors, float[][] strikes) {
        if (SunShaders.corona == null || radius < 0.05f) return;
        prepare();
        float beat = (float) Math.pow(Math.max(0, Math.sin(time * Math.PI * 1.4)), 6), size = radius + beat * 0.10f * radius * 0.3f;
        BufferBuilder b = begin();
        ball(b, x, y, z, size, 1);
        solid(b, view, time, blue);
        b = begin();
        billboard(b, x, y, z, size / 0.38f + beat * 0.6f, 255);
        draw(b, SunShaders.corona, view, time, blue);
        // протуберанцы: сперва круг на земле, потом дуга с неба
        b = begin();
        for (float[] s : strikes) {
            if (s[3] < 0.45f) continue;
            float head = Math.min(1, (s[3] - 0.45f) / 0.5f), px = x, py = y, pz = z;
            for (int i = 1; i <= 14; i++) {
                float k = i / 14f, up = (float) Math.sin(Math.PI * k) * (6 + radius);
                float nx = x + (s[0] - x) * k, ny = y + (s[1] - y) * k + up, nz = z + (s[2] - z) * k;
                if (k <= head + 0.07f) ribbon(b, px, py, pz, nx, ny, nz, 0.7f, 0.7f, k - 0.07f, k, (int) (head * 255), 255);
                px = nx;
                py = ny;
                pz = nz;
            }
        }
        // лучи горящих якорей держат осколок
        for (float[] a : anchors) if (a[3] > 0.5f) for (int i = 0; i < 8; i++) {
            float s0 = i / 8f, s1 = (i + 1) / 8f, w = 0.16f + 0.05f * (float) Math.sin(time * 6 + i);
            ribbon(b, a[0] + (x - a[0]) * s0, a[1] + 1.2f + (y - a[1] - 1.2f) * s0, a[2] + (z - a[2]) * s0, a[0] + (x - a[0]) * s1, a[1] + 1.2f + (y - a[1] - 1.2f) * s1, a[2] + (z - a[2]) * s1, w, w, 0.4f, 0.6f, 255, 210);
        }
        draw(b, SunShaders.flare, view, time, 1);
        b = begin();
        if (wave > 0) {
            float strong = Math.max(0.15f, 1 - wave / 40);
            disk(b, x, ground + 0.35f, z, wave * 0.90f, wave + 0.9f, strong);
            disk(b, x, ground + 1.0f, z, wave * 0.96f, wave + 0.4f, strong * 0.7f);
        }
        for (float[] s : strikes) disk(b, s[0], s[1] + 0.08f, s[2], 2.3f * (1 - s[3] * 0.85f), 2.5f, 0.35f + 0.65f * s[3]);
        for (float[] a : anchors) {
            disk(b, a[0], a[1] + 0.07f, a[2], 3.15f, 3.4f, a[3] > 0.5f ? 0.5f : 0.45f + 0.2f * (float) Math.sin(time * 4));
            if (a[4] > 0 && a[3] < 0.5f) disk(b, a[0], a[1] + 0.09f, a[2], 0.5f, 0.5f + 2.7f * a[4], 0.9f);
        }
        sphere(b, x, y, z, radius * (1.5f + 0.5f * (time * 0.7f % 1)), (1 - time * 0.7f % 1) * 0.5f);
        draw(b, SunShaders.pulse, view, time, blue);
        inside(view, x, y, z, radius, time, blue);
        finish();
    }

    /** Огонь в небе с хвостом: садится чей-то корабль. */
    public static void lander(Matrix4f view, float x, float y, float z, float size, float tail, float time) {
        if (SunShaders.corona == null) return;
        prepare();
        BufferBuilder b = begin();
        billboard(b, x, y, z, size, 255);
        draw(b, SunShaders.corona, view, time, 0.15f);
        if (tail > 0.1f) plume(view, x, y, z, -tail, size * 0.16f, time);
        finish();
    }

    private static void prepare() {
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
    }

    private static void finish() {
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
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

    /** Кольцо на плоскости: ударная волна по земле. */
    private static void disk(BufferBuilder b, float x, float y, float z, float inner, float outer, float alpha) {
        int a = (int) (255 * Math.max(0, Math.min(1, alpha))), parts = 48;
        for (int i = 0; i < parts; i++) {
            float c0 = COS[i], s0 = SIN[i], c1 = COS[i + 1], s1 = SIN[i + 1];
            float u0 = i / (float) parts, u1 = (i + 1) / (float) parts;
            vertex(b, x + c0 * inner, y, z + s0 * inner, u0, 0, 0, 255, 255, 0);
            vertex(b, x + c1 * inner, y, z + s1 * inner, u1, 0, 0, 255, 255, 0);
            vertex(b, x + c1 * outer, y, z + s1 * outer, u1, 0.2f, 255, 255, 255, a);
            vertex(b, x + c0 * outer, y, z + s0 * outer, u0, 0.2f, 255, 255, 255, a);
        }
    }

    // тригонометрия сетки считается один раз
    private static final int AROUND = 48, DOWN = 24;
    private static final float[] COS = new float[AROUND + 1], SIN = new float[AROUND + 1];
    private static final float[] RING = new float[DOWN + 1], RISE = new float[DOWN + 1];

    static {
        for (int i = 0; i <= AROUND; i++) {
            COS[i] = (float) Math.cos(i * Math.PI * 2 / AROUND);
            SIN[i] = (float) Math.sin(i * Math.PI * 2 / AROUND);
        }
        for (int j = 0; j <= DOWN; j++) {
            RING[j] = (float) Math.cos(j * Math.PI / DOWN - Math.PI / 2);
            RISE[j] = (float) Math.sin(j * Math.PI / DOWN - Math.PI / 2);
        }
    }

    private static void mesh(BufferBuilder b, float x, float y, float z, float radius, float alpha, boolean normals) {
        if (alpha < 0.02f) return;
        // дальние и слабые оболочки рисуются вдвое грубее
        int step = normals || !fast() ? 1 : 2;
        int a = (int) (255 * Math.max(0, Math.min(1, alpha)));
        for (int i = 0; i < AROUND; i += step) {
            for (int j = 0; j < DOWN; j += step) {
                for (int k = 0; k < 4; k++) {
                    int ci = k == 1 || k == 2 ? i + step : i, cj = k >= 2 ? j + step : j;
                    float nx = RING[cj] * COS[ci], ny = RISE[cj], nz = RING[cj] * SIN[ci];
                    float px = x + nx * radius, py = y + ny * radius, pz = z + nz * radius;
                    float u = ci / (float) AROUND, v = cj / (float) DOWN;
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
        double t = net.minecraft.Util.getNanos() / 1.0e9;
        event.setYaw(event.getYaw() + power * (float) Math.sin(t * 47));
        event.setPitch(event.getPitch() + power * (float) Math.sin(t * 59));
        event.setRoll(event.getRoll() + power * (float) Math.sin(t * 31));
    }
}
