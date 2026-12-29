package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunRenderer;
import dev.holyalt.pocketsun.client.SunShaders;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * Полёт в настоящем пространстве: у сцены есть камера, перспектива и глубина. Ракета стоит в начале координат носом к -Z,
 * камни - сетки с освещением от того же Солнца, планеты рисует шейдер неба по осям той же камеры.
 */
final class Deep {
    /** Каменная глыба: место, размер, ось и скорость вращения, форма, вид (0 уголь, 1 камень, 2 железо, 3 лёд). */
    static final class Rock {
        float x, y, z, r, spin, speed, drift;
        final Vector3f axis = new Vector3f();
        int shape, kind;
        boolean past;
    }

    private static final int SHAPES = 7;
    static final float FAR = 620;
    private static final VertexBuffer[][] MESH = new VertexBuffer[SHAPES][];
    final List<Rock> rocks = new ArrayList<>();
    private final Random dice = new Random();
    private final float[][] dust = new float[190][3];
    /** Где ракета, её скорость вбок и крен. Прошлые значения - для плавности между тиками. */
    float x, y, vx, vy, jolt, speed = 2.2f;
    private float wasX, wasY, wasVx, wasVy, wasGone, gone;
    int hits;

    Deep() {
        for (float[] d : dust) place(d, -FAR * 0.5f * dice.nextFloat() + 40);
    }

    private void place(float[] d, float z) {
        d[0] = (dice.nextFloat() - 0.5f) * 150;
        d[1] = (dice.nextFloat() - 0.5f) * 96;
        d[2] = z;
    }

    // ------------------------------------------------------------------ движение

    /** Один тик: поток камней несётся навстречу, пилот уводит ракету. thick - насколько густ пояс, ice - летим через кольца. */
    void tick(float thick, boolean ice, float left, float up, boolean active, Runnable hit) {
        wasX = x;
        wasY = y;
        wasVx = vx;
        wasVy = vy;
        wasGone = gone;
        gone += speed;
        vx = (vx + left * 0.17f) * 0.89f;
        vy = (vy + up * 0.15f) * 0.89f;
        x = Mth.clamp(x + vx, -30, 30);
        y = Mth.clamp(y + vy, -17, 19);
        jolt = Math.max(0, jolt - 0.05f);
        for (int i = 0; i < 4; i++) if (rocks.size() < 210 && dice.nextFloat() < thick) rocks.add(make(ice));
        for (Rock rock : rocks) {
            rock.z += speed;
            rock.x += rock.drift;
            rock.spin += rock.speed;
            // ракета - цилиндр вдоль пути: восемь блоков в стороны и двенадцать вперёд и назад
            if (active && !rock.past && Math.abs(rock.z) < 12 + rock.r && Math.hypot(rock.x - x, rock.y - y) < rock.r * 0.92f + 3.4f) {
                rock.past = true;
                jolt = 1;
                hits++;
                float d = (float) Math.max(0.1, Math.hypot(rock.x - x, rock.y - y));
                vx += (x - rock.x) / d * 0.9f;
                vy += (y - rock.y) / d * 0.9f;
                hit.run();
            }
        }
        rocks.removeIf(rock -> rock.z > 90 + rock.r);
        for (float[] d : dust) if ((d[2] += speed * 1.0f) > 60) place(d, -FAR * 0.5f);
    }

    /** Камни вокруг дороги ещё до того, как камера повернётся вперёд. */
    void fill(int count, boolean ice) {
        for (int i = 0; i < count; i++) {
            Rock rock = make(ice);
            rock.z = -FAR * dice.nextFloat() - 60;
            // рядом с кораблём пусто
            if (Math.hypot(rock.x - x, rock.y - y) > rock.r + 8) rocks.add(rock);
        }
    }

    /** Камень, на который садимся: железная гора прямо по курсу. */
    void land() {
        Rock rock = new Rock();
        rock.r = 74;
        rock.x = 66;
        rock.y = -34;
        rock.z = -FAR - 60;
        rock.axis.set(0.2f, 0.95f, 0.1f).normalize();
        rock.speed = 0.10f;
        rock.shape = 2;
        rock.kind = 1;
        rock.past = true;
        rocks.add(rock);
    }

    private Rock make(boolean ice) {
        Rock rock = new Rock();
        float roll = dice.nextFloat();
        // много мелочи, изредка глыба величиной с дом, совсем редко - гора в стороне
        rock.r = roll < 0.62f ? 0.9f + 2.6f * dice.nextFloat() : roll < 0.92f ? 3.5f + 6.5f * dice.nextFloat() : 13 + 26 * dice.nextFloat();
        if (ice) rock.r *= 0.55f;
        boolean aimed = rock.r < 10 && dice.nextInt(9) == 0;
        if (aimed) {
            rock.x = x + (dice.nextFloat() - 0.5f) * 7;
            rock.y = y + (dice.nextFloat() - 0.5f) * 7;
        } else {
            double a = dice.nextDouble() * Math.PI * 2, far = rock.r > 12 ? rock.r + 46 + 150 * dice.nextDouble() : rock.r + 9 + 150 * Math.pow(dice.nextDouble(), 1.3);
            rock.x = (float) (Math.cos(a) * far);
            rock.y = (float) (Math.sin(a) * far * (ice ? 0.22 : 0.62));
        }
        rock.z = -FAR - rock.r;
        rock.drift = (dice.nextFloat() - 0.5f) * 0.04f;
        rock.axis.set(dice.nextFloat() - 0.5f, dice.nextFloat() - 0.5f, dice.nextFloat() - 0.5f).normalize();
        rock.speed = (0.4f + 2.2f * dice.nextFloat()) / (1 + rock.r * 0.22f);
        rock.spin = dice.nextFloat() * 360;
        rock.shape = dice.nextInt(SHAPES);
        rock.kind = ice ? 3 : dice.nextInt(20) < 9 ? 0 : dice.nextInt(11) < 8 ? 1 : 2;
        return rock;
    }

    // ------------------------------------------------------------------ рисунок

    private static final float[][] TONES = {{0.20f, 0.18f, 0.17f, 0}, {0.50f, 0.41f, 0.32f, 0}, {0.44f, 0.45f, 0.49f, 1}, {0.90f, 0.95f, 1, 2}};

    /** Тело на фоне: вид из deep.fsh, место в мире сцены и радиус. */
    record Body(int kind, float x, float y, float z, float r) {
    }

    /**
     * Кадр целиком. eye и aim - камера относительно ракеты, roll - её наклон, fov - угол зрения по вертикали, sun - откуда свет,
     * shipTurn - поворот ракеты вокруг вертикали. Возвращает управление рисунку интерфейса.
     */
    void draw(GuiGraphics g, ScaledScene view, int stage, float partial, float t, Vector3f eye, Vector3f aim, float roll, float fov, Vector3f sun, float shine, List<Body> bodies, float terra, float[] glow, float shipTurn, Runnable backdrop) {
        Minecraft mc = Minecraft.getInstance();
        int width = g.guiWidth(), height = g.guiHeight();
        float sx = Mth.lerp(partial, wasX, x), sy = Mth.lerp(partial, wasY, y), px = Mth.lerp(partial, wasVx, vx), py = Mth.lerp(partial, wasVy, vy);
        float shake = jolt * 0.55f;
        Vector3f at = new Vector3f(eye).add(sx * 0.82f + shake * Mth.sin(t * 3.9f), sy * 0.82f + shake * Mth.cos(t * 4.7f), 0), to = new Vector3f(aim).add(sx * 0.90f, sy * 0.90f, 0);
        Matrix4f look = new Matrix4f().rotateZ(roll - px * 0.035f).lookAt(at, to, new Vector3f(0, 1, 0)), turn = new Matrix4f(look).setTranslation(0, 0, 0);
        Matrix4f back = new Matrix4f(turn).transpose();
        Vector3f right = back.transformDirection(new Vector3f(1, 0, 0)), up = back.transformDirection(new Vector3f(0, 1, 0)), ahead = back.transformDirection(new Vector3f(0, 0, -1));
        float half = (float) Math.tan(Math.toRadians(fov) / 2);
        // небо и планеты
        ShaderInstance sky = SunShaders.deep;
        if (backdrop != null) backdrop.run();
        else if (sky != null) {
            sky.safeGetUniform("CamR").set(right.x, right.y, right.z, 0);
            sky.safeGetUniform("CamU").set(up.x, up.y, up.z, 0);
            sky.safeGetUniform("CamF").set(ahead.x, ahead.y, ahead.z, half);
            sky.safeGetUniform("Sun").set(sun.x, sun.y, sun.z, shine);
            sky.safeGetUniform("Path").set(0f, 0f, terra, 0f);
            float[] kinds = new float[4];
            for (int i = 0; i < 4; i++) {
                Body body = i < bodies.size() ? bodies.get(i) : null;
                kinds[i] = body == null ? 0 : body.kind;
                if (body == null) sky.safeGetUniform("Body" + i).set(0f, 0f, 0f, 0f);
                else sky.safeGetUniform("Body" + i).set(body.x - at.x, body.y - at.y, body.z - at.z, body.r);
            }
            sky.safeGetUniform("Kinds").set(kinds[0], kinds[1], kinds[2], kinds[3]);
            view.draw(sky, width, height, t / 20, 0, 0);
        }
        g.flush();
        // своя проекция поверх интерфейсной
        Matrix4f projection = new Matrix4f().setPerspective((float) Math.toRadians(fov), width / (float) Math.max(1, height), 0.3f, FAR * 1.6f);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        stones(look, projection, partial, turn.transformDirection(new Vector3f(sun)), glow);
        streaks(look, partial);
        ship(mc, look, stage, t, sx, sy, px, py, sun, shipTurn);
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    private void stones(Matrix4f look, Matrix4f projection, float partial, Vector3f light, float[] glow) {
        ShaderInstance shader = SunShaders.rock;
        if (shader == null || rocks.isEmpty()) return;
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // ближние первыми: дальние за ними не считаются зря
        rocks.sort((a, b) -> Float.compare(b.z, a.z));
        for (Rock rock : rocks) {
            float z = rock.z + speed * (partial - 1);
            Matrix4f model = new Matrix4f(look).translate(rock.x, rock.y, z).rotate(new Quaternionf().rotateAxis((float) Math.toRadians(rock.spin + rock.speed * (partial - 1)), rock.axis)).scale(rock.r);
            float[] tone = TONES[rock.kind];
            float vary = 0.82f + 0.36f * ((rock.shape * 37 + (int) (rock.r * 90)) % 100) / 100f;
            shader.safeGetUniform("Sun").set(light.x, light.y, light.z, 0);
            shader.safeGetUniform("Tone").set(tone[0] * vary, tone[1] * vary, tone[2] * vary, tone[3]);
            shader.safeGetUniform("Glow").set(glow[0], glow[1], glow[2], glow[3]);
            shader.safeGetUniform("Fade").set(FAR);
            VertexBuffer mesh = mesh(rock.shape, rock.r / Math.max(8, Math.abs(z)) > 0.05f ? 0 : 1);
            mesh.bind();
            mesh.drawWithShader(model, projection, shader);
        }
        VertexBuffer.unbind();
    }

    /** Пылинки: чем быстрее летим, тем длиннее их след. */
    private void streaks(Matrix4f look, float partial) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (float[] d : dust) {
            float z = d[2] + speed * (partial - 1), w = 0.035f, len = speed * 1.6f;
            int a = (int) (110 * Mth.clamp((z + FAR * 0.5f) / 120, 0, 1));
            b.addVertex(look, d[0] - w, d[1], z).setColor(190, 205, 235, a);
            b.addVertex(look, d[0] + w, d[1], z).setColor(190, 205, 235, a);
            b.addVertex(look, d[0] + w, d[1], z - len).setColor(190, 205, 235, 0);
            b.addVertex(look, d[0] - w, d[1], z - len).setColor(190, 205, 235, 0);
            b.addVertex(look, d[0], d[1] - w, z).setColor(190, 205, 235, a);
            b.addVertex(look, d[0], d[1] + w, z).setColor(190, 205, 235, a);
            b.addVertex(look, d[0], d[1] + w, z - len).setColor(190, 205, 235, 0);
            b.addVertex(look, d[0], d[1] - w, z - len).setColor(190, 205, 235, 0);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
    }

    private void ship(Minecraft mc, Matrix4f look, int stage, float t, float sx, float sy, float px, float py, Vector3f sun, float shipTurn) {
        // нос модели смотрит вверх: кладём её вдоль пути, потом крен и увод от руля
        Matrix4f model = new Matrix4f().translate(sx, sy, 0).rotateY((float) Math.toRadians(shipTurn) - px * 0.20f).rotateX(py * 0.20f).rotateZ(-px * 0.42f + 0.04f * Mth.sin(t * 0.03f)).rotateX((float) -Math.PI / 2).rotateY(t * 0.006f).translate(0, -12, 0);
        // блоки освещены тем же Солнцем, с тёмной стороны остаётся слабый свет звёзд
        RenderSystem.setShaderLights(new Vector3f(sun).normalize(), new Vector3f(-sun.x, 0.2f, -sun.z).normalize().mul(0.22f));
        PoseStack pose = new PoseStack();
        pose.last().pose().set(model);
        pose.last().normal().set(model);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(look);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableBlend();
        var buffers = mc.renderBuffers().bufferSource();
        ShipRenderer.draw(pose, buffers, stage, LightTexture.FULL_BRIGHT);
        buffers.endBatch();
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        Matrix4f tail = new Matrix4f(look).mul(model);
        float beat = 1 + 0.10f * Mth.sin(t * 1.9f) + 0.06f * Mth.sin(t * 4.3f);
        SunRenderer.plume(tail, 0, 0, 0, (17 + speed * 3) * beat, 2.3f, t / 20);
        // сзади струя видна с торца, поэтому у сопла ещё и круглый свет
        Vector3f at = tail.transformPosition(new Vector3f(0, -1.2f, 0));
        glow(at, 7.5f * beat, 0xFF7A28, 120);
        glow(at, 3.4f * beat, 0xFFD890, 210);
        glow(at, 1.5f, 0xFFFFFF, 255);
        for (int i = 0; i < 4; i++) {
            at = tail.transformPosition(new Vector3f(i < 2 ? -3 : 3, -0.4f, i % 2 == 0 ? -3 : 3));
            glow(at, 2.2f * beat, 0xFFA040, 150);
        }
        for (int i = 0; i < 4; i++) SunRenderer.plume(tail, i < 2 ? -3 : 3, 0.4f, i % 2 == 0 ? -3 : 3, 8 * beat, 0.8f, t / 20 + i * 0.3f);
    }

    /** Мягкое круглое пятно света, повёрнутое к камере. at уже в её осях. */
    private static void glow(Vector3f at, float r, int color, int alpha) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f none = new Matrix4f();
        // сдвигаем к камере, чтобы корма не срезала половину круга
        Vector3f p = new Vector3f(at).add(new Vector3f(at).normalize().mul(-1.6f));
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        int red = color >> 16 & 255, green = color >> 8 & 255, blue = color & 255, n = 28;
        for (int ring = 0; ring < 3; ring++) {
            // яркость спадает не по прямой: середина плотная, край еле виден
            float r0 = r * new float[]{0, 0.28f, 0.60f}[ring], r1 = r * new float[]{0.28f, 0.60f, 1}[ring];
            int a0 = (int) (alpha * new float[]{1, 0.42f, 0.11f}[ring]), a1 = (int) (alpha * new float[]{0.42f, 0.11f, 0}[ring]);
            for (int i = 0; i < n; i++) {
                float u = Mth.TWO_PI * i / n, v = Mth.TWO_PI * (i + 1) / n;
                float[][] q = {{Mth.cos(u) * r0, Mth.sin(u) * r0, a0}, {Mth.cos(u) * r1, Mth.sin(u) * r1, a1}, {Mth.cos(v) * r1, Mth.sin(v) * r1, a1}, {Mth.cos(v) * r0, Mth.sin(v) * r0, a0}};
                for (int k : new int[]{0, 1, 2, 0, 2, 3}) b.addVertex(none, p.x + q[k][0], p.y + q[k][1], p.z).setColor(red, green, blue, (int) q[k][2]);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------ сетки камней

    /** Сетка формы: 0 - подробная для ближних, 1 - простая для дальних. */
    private static VertexBuffer mesh(int shape, int level) {
        if (MESH[shape] == null) MESH[shape] = new VertexBuffer[]{build(shape, 5), build(shape, 3)};
        return MESH[shape][level];
    }

    private static double hash(int x, int y, int z, int seed) {
        long h = x * 374761393L + y * 668265263L + z * 2147483647L + seed * 1274126177L;
        h = (h ^ h >>> 13) * 1274126177L;
        return ((h ^ h >>> 16) & 0xFFFFFF) / (double) 0xFFFFFF;
    }

    private static double noise(double x, double y, double z, int seed) {
        int i = Mth.floor(x), j = Mth.floor(y), k = Mth.floor(z);
        double u = x - i, v = y - j, w = z - k;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        w = w * w * (3 - 2 * w);
        double sum = 0;
        for (int c = 0; c < 8; c++) sum += hash(i + (c & 1), j + (c >> 1 & 1), k + (c >> 2), seed) * ((c & 1) == 0 ? 1 - u : u) * ((c >> 1 & 1) == 0 ? 1 - v : v) * (c >> 2 == 0 ? 1 - w : w);
        return sum;
    }

    /** Расстояние от середины до поверхности: бугры, сколы и кратеры. y - тень на дне рытвин. */
    private static double[] relief(double x, double y, double z, int shape) {
        double r = 0.72 + 0.62 * (noise(x * 1.3 + 9, y * 1.3, z * 1.3, shape) - 0.3) + 0.22 * (noise(x * 3.1, y * 3.1, z * 3.1, shape + 40) - 0.5) + 0.09 * (noise(x * 7, y * 7, z * 7, shape + 80) - 0.5), shade = 1;
        Random cut = new Random(shape * 977L + 5);
        // сколы: плоские грани
        for (int i = 0; i < 5; i++) {
            double a = cut.nextDouble() * 6.283, b = cut.nextDouble() * 2 - 1, c = Math.sqrt(1 - b * b), d = x * Math.cos(a) * c + y * b + z * Math.sin(a) * c, limit = 0.66 + 0.22 * cut.nextDouble();
            if (d > 0.05) r = Math.min(r, limit / d + 0.02);
        }
        for (int i = 0; i < 11; i++) {
            double a = cut.nextDouble() * 6.283, b = cut.nextDouble() * 2 - 1, c = Math.sqrt(1 - b * b), size = 0.10 + 0.34 * Math.pow(cut.nextDouble(), 2);
            double far = Math.acos(Mth.clamp(x * Math.cos(a) * c + y * b + z * Math.sin(a) * c, -1, 1)) / size;
            if (far < 1) {
                r += size * 0.34 * (far * far - 1);
                shade *= 0.62 + 0.38 * far;
            } else if (far < 1.5) r += size * 0.10 * (1.5 - far) * 2;
        }
        return new double[]{r, shade};
    }

    private static VertexBuffer build(int shape, int cuts) {
        // икосаэдр, поделённый несколько раз
        double p = (1 + Math.sqrt(5)) / 2;
        List<double[]> at = new ArrayList<>();
        for (double[] v : new double[][]{{-1, p, 0}, {1, p, 0}, {-1, -p, 0}, {1, -p, 0}, {0, -1, p}, {0, 1, p}, {0, -1, -p}, {0, 1, -p}, {p, 0, -1}, {p, 0, 1}, {-p, 0, -1}, {-p, 0, 1}}) at.add(unit(v));
        int[] faces = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        for (int n = 0; n < cuts; n++) {
            Map<Long, Integer> mids = new HashMap<>();
            int[] next = new int[faces.length * 4];
            for (int i = 0, o = 0; i < faces.length; i += 3) {
                int a = faces[i], b = faces[i + 1], c = faces[i + 2], ab = mid(at, mids, a, b), bc = mid(at, mids, b, c), ca = mid(at, mids, c, a);
                for (int v : new int[]{a, ab, ca, b, bc, ab, c, ca, bc, ab, bc, ca}) next[o++] = v;
            }
            faces = next;
        }
        int count = at.size();
        double[][] spot = new double[count][], normal = new double[count][3];
        float[] shade = new float[count];
        for (int i = 0; i < count; i++) {
            double[] v = at.get(i), h = relief(v[0], v[1], v[2], shape);
            spot[i] = new double[]{v[0] * h[0], v[1] * h[0], v[2] * h[0]};
            shade[i] = (float) h[1];
        }
        for (int i = 0; i < faces.length; i += 3) {
            double[] a = spot[faces[i]], b = spot[faces[i + 1]], c = spot[faces[i + 2]];
            double ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2], wx = c[0] - a[0], wy = c[1] - a[1], wz = c[2] - a[2], nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
            for (int k = 0; k < 3; k++) {
                double[] n = normal[faces[i + k]];
                n[0] += nx;
                n[1] += ny;
                n[2] += nz;
            }
        }
        for (double[] n : normal) System.arraycopy(unit(n), 0, n, 0, 3);
        try (ByteBufferBuilder memory = new ByteBufferBuilder(faces.length * DefaultVertexFormat.POSITION_COLOR_NORMAL.getVertexSize() + 256)) {
            BufferBuilder b = new BufferBuilder(memory, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
            for (int f : faces) {
                int s = (int) (255 * shade[f]);
                b.addVertex((float) spot[f][0], (float) spot[f][1], (float) spot[f][2]).setColor(s, s, s, 255).setNormal((float) normal[f][0], (float) normal[f][1], (float) normal[f][2]);
            }
            MeshData mesh = b.buildOrThrow();
            VertexBuffer made = new VertexBuffer(VertexBuffer.Usage.STATIC);
            made.bind();
            made.upload(mesh);
            VertexBuffer.unbind();
            return made;
        }
    }

    private static double[] unit(double[] v) {
        double l = Math.max(1e-9, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
        return new double[]{v[0] / l, v[1] / l, v[2] / l};
    }

    private static int mid(List<double[]> at, Map<Long, Integer> mids, int a, int b) {
        return mids.computeIfAbsent((long) Math.min(a, b) << 32 | Math.max(a, b), key -> {
            double[] p = at.get(a), q = at.get(b);
            at.add(unit(new double[]{p[0] + q[0], p[1] + q[1], p[2] + q[2]}));
            return at.size() - 1;
        });
    }
}
