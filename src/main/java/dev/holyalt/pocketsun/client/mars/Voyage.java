package dev.holyalt.pocketsun.client.mars;

import com.mojang.math.Axis;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Flight;
import dev.holyalt.pocketsun.mars.Space;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Перелёт в космосе. Экран закрывает и смену мира, и загрузку чанков, поэтому шва между взлётом и посадкой не видно. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class Voyage extends Screen {
    private static Voyage now;
    private static int from, stage = 4;
    private static float terra;
    private final int to, way;
    private final ScaledScene view = new ScaledScene();
    private int age;
    private float lookX, lookY;
    private long last;

    private Voyage(int to) {
        super(Component.empty());
        this.to = to;
        way = Flight.way(from, to);
    }

    /** Что показать: откуда летим, какой собрана ракета и насколько ожил Марс. */
    static void remember(int place, int ship, float green) {
        from = place;
        stage = ship;
        terra = green;
    }

    static void begin(int to) {
        now = new Voyage(to);
        Sounds.play("entry", SoundSource.MASTER, 0.5f);
        Minecraft.getInstance().setScreen(now);
    }

    static boolean running() {
        return now != null;
    }

    static void end() {
        now = null;
    }

    /** Экран загрузки мира подменяется перелётом. */
    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (now != null && (event.getNewScreen() instanceof ReceivingLevelScreen || event.getNewScreen() == null)) event.setNewScreen(now);
    }

    /** Сервер или игра могли закрыть экран: возвращаем его. */
    @SubscribeEvent
    public static void keep(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (now == null) return;
        if (mc.level == null || mc.player == null || !mc.player.isAlive()) end();
        else if (mc.screen != now) mc.setScreen(now);
    }

    @Override
    public void tick() {
        age++;
        if (Flight.rocks(from, to)) steer();
        // если посадка так и не началась, возвращаем управление
        if (age > way + 240) {
            end();
            minecraft.options.hideGui = false;
            minecraft.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        view.close();
    }

    private boolean planet() {
        return from == Flight.JUPITER || to == Flight.JUPITER;
    }

    /** Как далеко место от Солнца: по этому видно, туда мы летим или обратно. */
    private static int rank(int place) {
        return place == Flight.JUPITER ? 2 : Flight.asteroid(place) ? 1 : 0;
    }

    private boolean moons() {
        return Flight.orbit(from) || Flight.orbit(to);
    }

    /** Между спутниками Юпитера. Обратно на платформу - через облака и мимо красных смерчей. */
    private void orbit(float k, float t) {
        if (SunShaders.beyond == null) return;
        boolean home = to == Flight.JUPITER;
        if (home && k > 0.72f) SunShaders.beyond.safeGetUniform("Path").set(4f, (k - 0.72f) / 0.28f, terra, 1f);
        else SunShaders.beyond.safeGetUniform("Path").set(6f, home ? 1 - k / 0.72f : k, (float) ((home ? from : to) - Flight.IO + 1), 1f);
        view.draw(SunShaders.beyond, width, height, t / 20, lookX, lookY);
    }

    /** Насколько глубоко ракета в облаках Венеры. */
    private float dive(float k) {
        return to == Flight.VENUS ? net.minecraft.util.Mth.clamp((k - 0.68f) / 0.32f, 0, 1) : net.minecraft.util.Mth.clamp(1 - k / 0.30f, 0, 1);
    }

    // ------------------------------------------------------------------ дорога через пояс

    /** Камень летит навстречу: место на экране, глубина от 1 до 0, размер, вращение, вид. */
    private static final class Rock {
        float x, y, z = 1, size, spin;
        int kind;
        boolean past;
    }

    private final java.util.List<Rock> rocks = new java.util.ArrayList<>();
    private final java.util.Random dice = new java.util.Random();
    /** Сдвиг ракеты пилотом, её скорость, крен и сколько тиков ещё трясёт после удара. */
    private float shipX, shipY, wasX, wasY, vx, vy, jolt;
    private int hits;

    /** Когда камни опасны: доли пути. */
    private boolean field(float k) {
        return Flight.rocks(from, to) && k > 0.24f && k < (to == Flight.JUPITER || from == Flight.JUPITER ? 0.62f : 0.86f);
    }

    private boolean down(int a, int b) {
        long window = minecraft.getWindow().getWindow();
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, a) || com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, b);
    }

    private void steer() {
        wasX = shipX;
        wasY = shipY;
        float k = age / (float) way;
        vx += ((down(68, 262) ? 1 : 0) - (down(65, 263) ? 1 : 0)) * 0.0085f;
        vy += ((down(83, 264) ? 1 : 0) - (down(87, 265) ? 1 : 0)) * 0.0085f;
        vx *= 0.86f;
        vy *= 0.86f;
        shipX = net.minecraft.util.Mth.clamp(shipX + vx, -0.34f, 0.40f);
        shipY = net.minecraft.util.Mth.clamp(shipY + vy, -0.34f, 0.26f);
        jolt = Math.max(0, jolt - 0.06f);
        // каждый третий камень нацелен прямо в ракету, остальные летят мимо
        if (field(k) && age % 7 == 0) {
            Rock rock = new Rock();
            boolean aimed = dice.nextInt(3) == 0;
            rock.x = aimed ? shipX : dice.nextFloat() * 1.1f - 0.55f;
            rock.y = aimed ? shipY : dice.nextFloat() * 0.9f - 0.45f;
            rock.size = 0.7f + dice.nextFloat() * 1.3f;
            rock.spin = dice.nextFloat() * 360;
            rock.kind = dice.nextInt(4);
            rocks.add(rock);
        }
        for (Rock rock : rocks) {
            rock.z -= 0.021f;
            if (rock.past || rock.z > 0.16f) continue;
            rock.past = true;
            if (Math.hypot((rock.x - shipX) * width / height, rock.y - shipY) < 0.055 + 0.045 * rock.size) {
                jolt = 1;
                hits++;
                vx += (shipX - rock.x) * 0.5f + (dice.nextFloat() - 0.5f) * 0.03f;
                vy += (shipY - rock.y) * 0.5f;
                Sounds.play("earth_crack", SoundSource.MASTER, 0.7f, 1.1f + dice.nextFloat() * 0.3f);
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.holyalt.pocketsun.mars.MarsNetwork.Action(8));
            }
        }
        rocks.removeIf(rock -> rock.z < 0.03f);
    }

    /** Камни собраны из блоков пояса: дальние рисуются до ракеты, ближние поверх неё. */
    private void stones(GuiGraphics g, float partial, boolean front, float cx, float cy) {
        var pose = g.pose();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        for (Rock rock : rocks) {
            float z = rock.z - 0.021f * partial;
            if (z < 0.03f || z < 0.16f != front) continue;
            // у ракеты камень в своём месте, вдали сходится к точке, откуда летит
            float near = Math.min(2.3f, 0.16f / z), px = cx + (rock.x * near) * width, py = cy + (rock.y * near) * height, s = height * 0.075f * rock.size * near;
            if (px < -s * 3 || px > width + s * 3 || py < -s * 3 || py > height + s * 3) continue;
            pose.pushPose();
            pose.translate(px, py, front ? 700 : 100 + 200 * near);
            pose.scale(s, -s, s);
            pose.mulPose(Axis.ZP.rotationDegrees(rock.spin + (age + partial) * 1.7f));
            pose.mulPose(Axis.YP.rotationDegrees(rock.spin * 2 + (age + partial) * 2.6f));
            var state = (rock.kind == 0 ? dev.holyalt.pocketsun.mars.Mars.ASTEROID_CARBON : rock.kind == 1 ? dev.holyalt.pocketsun.mars.Mars.ASTEROID_METAL : dev.holyalt.pocketsun.mars.Mars.ASTEROID_STONE).get().defaultBlockState();
            for (float[] b : LUMP) {
                pose.pushPose();
                pose.translate(b[0] - b[3] / 2, b[1] - b[3] / 2, b[2] - b[3] / 2);
                pose.scale(b[3], b[3], b[3]);
                minecraft.getBlockRenderer().renderSingleBlock(state, pose, g.bufferSource(), LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            pose.popPose();
        }
        g.flush();
    }

    private static final float[][] LUMP = {{0, 0, 0, 1.1f}, {0.45f, 0.2f, 0.1f, 0.8f}, {-0.4f, -0.25f, 0.2f, 0.85f}, {0.05f, 0.42f, -0.25f, 0.75f}, {-0.1f, -0.4f, -0.35f, 0.7f}, {0.15f, 0.05f, 0.5f, 0.75f}, {-0.35f, 0.3f, -0.1f, 0.65f}};

    /** Пояс и Юпитер: Марс позади, камни, планета растёт на весь экран, спуск в облака. Обратно - в другом порядке. */
    private void far(float k, float t) {
        if (SunShaders.beyond == null) return;
        boolean planet = from == Flight.JUPITER || to == Flight.JUPITER, out = rank(to) > rank(from) || rank(to) == rank(from) && to == Flight.CERES, near = rank(to) == rank(from);
        float p = out ? k : 1 - k, part, at;
        if (planet) {
            part = p < 0.62f ? 5 : p < 0.84f ? 3 : 4;
            at = p < 0.62f ? p / 0.62f : p < 0.84f ? (p - 0.62f) / 0.22f : (p - 0.84f) / 0.16f;
        } else {
            // от камня до Цереры Марса не видно: летим сразу между камнями
            part = p < 0.24f && !near ? 0 : 5;
            at = near ? p * 0.7f : p < 0.24f ? p / 0.24f : (p - 0.24f) / 0.76f * 0.7f;
        }
        SunShaders.beyond.safeGetUniform("Path").set(part, at, terra, part == 5 && !planet && (from == Flight.CERES || to == Flight.CERES) ? 2f : 1f);
        view.draw(SunShaders.beyond, width, height, t / 20, lookX + shipX, lookY - shipY);
    }

    /** Дорога к Венере и обратно: Марс, сама планета, облака. Обратно - те же места в другом порядке. */
    private void venus(float k, float t) {
        if (SunShaders.beyond == null) return;
        float part, at;
        if (from == Flight.MERCURY || to == Flight.MERCURY) {
            // от Венеры к Меркурию и обратно: облаков на пути нет
            boolean out = to == Flight.MERCURY;
            float half = k < 0.46f ? k / 0.46f : (k - 0.46f) / 0.54f;
            SunShaders.beyond.safeGetUniform("Path").set(k < 0.46f == out ? 1f : 2f, out ? half : 1 - half, terra, 0f);
            view.draw(SunShaders.beyond, width, height, t / 20, lookX, lookY);
            return;
        }
        if (to == Flight.VENUS) {
            part = k < 0.26f ? 0 : k < 0.68f ? 1 : 4;
            at = k < 0.26f ? k / 0.26f : k < 0.68f ? (k - 0.26f) / 0.42f : dive(k);
        } else {
            part = k < 0.30f ? 4 : k < 0.62f ? 1 : 0;
            at = k < 0.30f ? dive(k) : k < 0.62f ? 1 - (k - 0.30f) / 0.32f : 1 - (k - 0.62f) / 0.38f;
        }
        SunShaders.beyond.safeGetUniform("Path").set(part, at, terra, 0f);
        view.draw(SunShaders.beyond, width, height, t / 20, lookX, lookY);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = time;
        view.measure(dt);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), k = Math.min(1, t / way);
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        boolean near = from == Flight.MERCURY || to == Flight.MERCURY, far = near || from == Flight.VENUS || to == Flight.VENUS;
        boolean belt = Flight.rocks(from, to);
        if (moons()) orbit(k, t);
        else if (belt) far(k, t);
        else if (far) venus(k, t);
        else if (SunShaders.voyage != null) {
            // x - откуда, y - куда, z - какая доля пути пройдена, w - насколько Марс ожил
            SunShaders.voyage.safeGetUniform("Path").set((float) from, (float) to, Shots.glide(k), terra);
            view.draw(SunShaders.voyage, width, height, t / 20, lookX, lookY);
        }
        // сама ракета, собранная из блоков, проплывает перед планетой; в облаках её трясёт
        float shake = far && !near ? dive(k) : 0;
        var pose = g.pose();
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), sx = net.minecraft.util.Mth.lerp(partialTick, wasX, shipX), sy = net.minecraft.util.Mth.lerp(partialTick, wasY, shipY);
        float cx = width * (0.30f + 0.16f * k), cy = height * (0.66f - 0.10f * k);
        if (belt) stones(g, partialTick, false, cx, cy);
        pose.pushPose();
        float s = height / 62f * (belt ? 0.62f : 1);
        if (belt) pose.translate(sx * width + jolt * (float) Math.sin(t * 3.7f) * 5, sy * height + jolt * (float) Math.cos(t * 4.3f) * 5, 0);
        pose.translate(width * (0.30f + 0.16f * k) + lookX * 6, height * (0.66f - 0.10f * k) - lookY * 4 + (float) Math.sin(t * 0.05f) * 3 + shake * (float) Math.sin(t * 2.9f) * 2.2f, 400);
        pose.scale(s, -s, s);
        pose.mulPose(Axis.ZP.rotationDegrees(-62 + 6 * (float) Math.sin(t * 0.02f) - vx * 420));
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.7f));
        pose.translate(0, -12, 0);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        ShipRenderer.draw(pose, g.bufferSource(), stage, LightTexture.FULL_BRIGHT);
        g.flush();
        pose.popPose();
        if (belt) {
            stones(g, partialTick, true, cx, cy);
            pose.pushPose();
            pose.translate(0, 0, 860);
            if (jolt > 0.02f) g.fill(0, 0, width, height, (int) (90 * jolt) << 24 | 0xFF5030);
            if (k > 0.10f && k < 0.40f) dev.holyalt.pocketsun.client.Glass.centre(g, dev.holyalt.pocketsun.client.Glass.text(Component.translatable("pocketsun.flight.steer")), width / 2f, height * 0.16f, 0xFFBFF0FF);
            if (hits > 0 && !rocks.isEmpty()) dev.holyalt.pocketsun.client.Glass.centre(g, dev.holyalt.pocketsun.client.Glass.small(Component.translatable("pocketsun.flight.hits", hits)), width / 2f, height * 0.21f, 0xFFFF8060);
            pose.popPose();
        }
        Shots.bars(g, width, height, 1);
        Component name = Component.translatable("pocketsun.body." + Space.NAMES.get(to));
        // название поверх ракеты
        pose.pushPose();
        pose.translate(0, 0, 880);
        dev.holyalt.pocketsun.client.Glass.name(g, width, height * 7 / 10, name.getString(), Component.translatable("pocketsun.flight.way").getString(), t / 20 - 2, belt ? 7.5f - t / 20 : (way - t) / 20 - 0.5f);
        pose.popPose();
        float dark = Math.max(1 - t / 14, (t - way + 12) / 12);
        if (moons() && to == Flight.JUPITER) dark = Math.max(dark, 1 - Math.abs(k - 0.72f) * way / 9);
        if (belt && rank(to) != rank(from)) for (float cut : planet() ? new float[]{0.62f, 0.84f} : new float[]{0.24f}) dark = Math.max(dark, 1 - Math.abs((rank(to) > rank(from) ? k : 1 - k) - cut) * way / 9);
        else if (far) for (float cut : near ? new float[]{0.46f} : to == Flight.VENUS ? new float[]{0.26f, 0.68f} : new float[]{0.30f, 0.62f}) dark = Math.max(dark, 1 - Math.abs(k - cut) * way / 9);
        if (dark > 0.02f) {
            pose.pushPose();
            pose.translate(0, 0, 900);
            g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            pose.popPose();
        }
    }
}
