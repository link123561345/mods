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
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.joml.Vector3f;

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
        if (deep()) steer();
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

    /** Как далеко место от Солнца: по этому видно, туда мы летим или обратно. */
    private static int rank(int place) {
        return Flight.system(place);
    }

    /** Дорога дальше Марса рисуется настоящей объёмной сценой. */
    private boolean deep() {
        return from >= Flight.BELT || to >= Flight.BELT;
    }

    /** Каким шаром рисовать место: номера из deep.fsh. */
    private static int look(int place) {
        return place == Flight.EARTH && EndingClient.healed() ? 47 : place >= Flight.STATION ? 50 : place >= Flight.PLUTO ? 42 + place - Flight.PLUTO : place == Flight.ENCELADUS ? 19 : place >= Flight.URANUS ? new int[]{40, 30, 33, 41, 35, 36}[place - Flight.URANUS] : place < Flight.VENUS ? 0 : place == Flight.VENUS ? 3 : place == Flight.MERCURY ? 4 : place == Flight.JUPITER ? 1 : place == Flight.SATURN ? 2 : place == Flight.CERES ? 10 : place > Flight.SATURN ? place - Flight.SATURN + 14 : place - Flight.IO + 11;
    }

    private static boolean giant(int place) {
        return Flight.giant(place);
    }

    /** Насколько глубоко ракета в облаках Венеры. */
    private float dive(float k) {
        return to == Flight.VENUS ? net.minecraft.util.Mth.clamp((k - 0.68f) / 0.32f, 0, 1) : net.minecraft.util.Mth.clamp(1 - k / 0.30f, 0, 1);
    }

    // ------------------------------------------------------------------ объёмная сцена

    private final Deep space = new Deep();

    private boolean down(int a, int b) {
        long window = minecraft.getWindow().getWindow();
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, a) || com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, b);
    }

    /** Летим сквозь лёд колец: у Сатурна вместо каменного пояса. */
    private boolean rings() {
        return from == Flight.SATURN && rank(to) < 3 || to == Flight.SATURN && rank(from) < 3;
    }

    /** Когда вокруг камни: доли пути. */
    private boolean field(float k) {
        if (rings()) return to == Flight.SATURN ? k > 0.52f && k < 0.84f : k > 0.18f && k < 0.50f;
        return Flight.rocks(from, to) && k > 0.17f && k < 0.86f;
    }

    /** Конец пути к газовому гиганту и начало пути от него проходят в облаках. */
    private static final float CLOUDS = 0.13f;

    private float clouds(float k) {
        return giant(to) && k > 1 - CLOUDS ? (k - 1 + CLOUDS) / CLOUDS : giant(from) && k < CLOUDS * 0.8f ? 1 - k / (CLOUDS * 0.8f) : -1;
    }

    private void steer() {
        float k = age / (float) way;
        boolean on = field(k);
        if (age == 1 && Flight.rocks(from, to)) space.fill(150, false);
        if (rings() && Math.abs(k - (to == Flight.SATURN ? 0.52f : 0.18f)) < 0.6f / way) space.fill(150, true);
        space.speed = Mth.lerp(Shots.ease(Math.min(k / 0.2f, (1 - k) / 0.14f)), 1.2f, Flight.rocks(from, to) || rings() ? 4.4f : 2.6f);
        space.tick(on ? rings() ? 0.34f : 0.22f : 0, rings(), on ? (down(68, 262) ? 1 : 0) - (down(65, 263) ? 1 : 0) : -space.x * 0.05f, on ? (down(87, 265) ? 1 : 0) - (down(83, 264) ? 1 : 0) : -space.y * 0.05f, on, () -> {
            Sounds.play("earth_crack", SoundSource.MASTER, 0.7f, 1.0f + (float) Math.random() * 0.3f);
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.holyalt.pocketsun.mars.MarsNetwork.Action(8));
        });
    }

    private static Vector3f mix(Vector3f a, Vector3f b, float k) {
        return new Vector3f(a).lerp(b, k);
    }

    /**
     * Три плана без склеек: ракета уходит от планеты, камера обгоняет её и смотрит назад; потом повисает за кормой,
     * пока пилот ведёт ракету между камнями; под конец уходит вбок, чтобы показать, куда мы прилетели.
     */
    private void deep(GuiGraphics g, float k, float t, float partial) {
        boolean out = rank(to) > rank(from) || rank(to) == rank(from) && to > from, near = rank(to) == rank(from);
        float go = Shots.ease(Mth.clamp((k - 0.10f) / 0.14f, 0, 1)), come = Shots.ease(Mth.clamp((k - 0.80f) / 0.16f, 0, 1)), sway = t * 0.011f;
        Vector3f eye = mix(new Vector3f(19 + 3 * Mth.sin(sway), 7, -31), new Vector3f(2.2f * Mth.sin(sway * 1.7f), 8.5f + 1.2f * Mth.sin(sway), 37), go), aim = mix(new Vector3f(-4, 0, 12), new Vector3f(0, 2, -46), go);
        eye = mix(eye, new Vector3f(-27, 8, 25), come);
        aim = mix(aim, new Vector3f(9, 1, -40), come);
        eye.add(lookX * 2.5f, lookY * 1.8f, 0);
        // откуда летим - за кормой и уменьшается, куда - впереди и растёт
        java.util.List<Deep.Body> bodies = new java.util.ArrayList<>();
        float leave = (float) Math.pow(k, 1.5), reach = (float) Math.pow(1 - k, 2.2), size = giant(from) ? 420 : 170, big = giant(to) ? 420 : to == Flight.CERES || to == Flight.MERCURY ? 130 : 180;
        if (near && from >= Flight.JUPITER && from < Flight.PLUTO && !giant(from) && !giant(to)) bodies.add(new Deep.Body(new int[]{0, 0, 1, 2, 40, 41}[rank(from)], -900, 260, -1500, 420));
        else if (near && giant(from)) bodies.add(new Deep.Body(look(from), -700, 210, -900 + 900 * (1 - k), 420));
        else if (near && giant(to)) bodies.add(new Deep.Body(look(to), -120 + 300 * k, 60, -420 - 1500 * reach, 420));
        if (rank(to) != rank(from) && rank(from) < 2 && to != Flight.JUPITER && !out) bodies.add(new Deep.Body(1, 900, 300, 4200, 260));
        if (from != Flight.BELT && !(near && giant(from))) bodies.add(new Deep.Body(look(from), -size * 0.9f, -size * 0.30f, size * 1.25f + 9000 * leave, size));
        if (to != Flight.BELT && !(near && giant(to))) bodies.add(new Deep.Body(look(to), big * 0.66f, big * 0.10f, -big * (giant(to) ? 1.35f : 2.0f) - (giant(to) ? 9000 : 5200) * reach, big));
        else if (to == Flight.BELT && k > 1 - 150f / way && !landing) {
            landing = true;
            space.land();
        }
        // дальние раньше ближних
        Vector3f at = eye;
        bodies.sort(java.util.Comparator.comparingDouble(b -> -Math.hypot(Math.hypot(b.x() - at.x, b.y() - at.y), b.z() - at.z)));
        // от Солнца летим спиной к нему, к Солнцу - лицом
        // в первом плане свет падает сбоку, иначе и ракета, и планета были бы чёрными
        Vector3f sun = mix(new Vector3f(-0.80f, 0.40f, -0.40f), new Vector3f(-0.72f, 0.42f, out ? 0.42f : -0.34f), go).normalize();
        float cloud = clouds(k), warm = giant(to) ? come * 0.35f : giant(from) ? (1 - go) * 0.35f : 0;
        int last = Math.max(rank(from), rank(to));
        Runnable behind = cloud < 0 ? null : () -> {
            SunShaders.beyond.safeGetUniform("Path").set(4f, cloud, terra, (float) rank(k > 0.5f ? to : from) - 1);
            view.draw(SunShaders.beyond, width, height, t / 20, lookX, lookY);
        };
        if (cloud >= 0) {
            space.rocks.clear();
            eye = new Vector3f(-20 + 6 * Mth.sin(sway * 2), 5, 30);
            aim = new Vector3f(3, 1, -30);
            eye.add(0.35f * cloud * Mth.sin(t * 2.9f), 0.35f * cloud * Mth.cos(t * 3.7f), 0);
        }
        space.draw(g, view, stage, partial, t, eye, aim, 0.05f * Mth.sin(sway * 0.8f) + 0.10f * come, 58 + 8 * go * (1 - come), sun, Math.max(0.004f, 0.017f - 0.0027f * last), bodies, terra, last == 6 ? new float[]{0.42f, 0.50f, 0.66f, warm} : last == 5 ? new float[]{0.30f, 0.52f, 1.0f, warm} : last == 4 ? new float[]{0.55f, 0.92f, 0.95f, warm} : last == 3 ? new float[]{0.95f, 0.78f, 0.50f, warm} : new float[]{0.95f, 0.62f, 0.40f, warm}, 0, behind);
    }

    private boolean landing;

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
        long time = net.minecraft.Util.getNanos();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = time;
        view.measure(dt);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), k = Math.min(1, t / way);
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        boolean near = from == Flight.MERCURY || to == Flight.MERCURY, far = near || from == Flight.VENUS || to == Flight.VENUS, deep = deep();
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        var pose = g.pose();
        if (deep) {
            deep(g, k, t, partialTick);
            pose.pushPose();
            pose.translate(0, 0, 860);
            if (space.jolt > 0.02f) g.fill(0, 0, width, height, (int) (26 * space.jolt) << 24 | 0xFF5030);
            float hint = rings() && to == Flight.SATURN ? 0.52f : 0.17f;
            if ((Flight.rocks(from, to) || rings()) && k > hint - 0.03f && k < hint + 0.20f) dev.holyalt.pocketsun.client.Glass.centre(g, dev.holyalt.pocketsun.client.Glass.text(Component.translatable("pocketsun.flight.steer")), width / 2f, height * 0.16f, 0xFFBFF0FF);
            if (space.hits > 0 && field(k)) dev.holyalt.pocketsun.client.Glass.centre(g, dev.holyalt.pocketsun.client.Glass.small(Component.translatable("pocketsun.flight.hits", space.hits)), width / 2f, height * 0.21f, 0xFFFF8060);
            pose.popPose();
        } else {
            if (far) venus(k, t);
            else if (SunShaders.voyage != null) {
                // x - откуда, y - куда, z - какая доля пути пройдена, w - насколько Марс ожил
                SunShaders.voyage.safeGetUniform("Path").set((float) from, (float) to, Shots.glide(k), terra);
                view.draw(SunShaders.voyage, width, height, t / 20, lookX, lookY);
            }
            // сама ракета, собранная из блоков, проплывает перед планетой; в облаках её трясёт
            float shake = far && !near ? dive(k) : 0, s = height / 62f;
            pose.pushPose();
            pose.translate(width * (0.30f + 0.16f * k) + lookX * 6, height * (0.66f - 0.10f * k) - lookY * 4 + (float) Math.sin(t * 0.05f) * 3 + shake * (float) Math.sin(t * 2.9f) * 2.2f, 400);
            pose.scale(s, -s, s);
            pose.mulPose(Axis.ZP.rotationDegrees(-62 + 6 * (float) Math.sin(t * 0.02f)));
            pose.mulPose(Axis.YP.rotationDegrees(t * 0.7f));
            pose.translate(0, -12, 0);
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            ShipRenderer.draw(pose, g.bufferSource(), stage, LightTexture.FULL_BRIGHT);
            g.flush();
            pose.popPose();
        }
        Shots.bars(g, width, height, 1);
        Component name = Component.translatable("pocketsun.body." + Space.NAMES.get(to));
        // название поверх ракеты
        pose.pushPose();
        pose.translate(0, 0, 880);
        dev.holyalt.pocketsun.client.Glass.name(g, width, height * 7 / 10, name.getString(), Component.translatable("pocketsun.flight.way").getString(), t / 20 - 2, deep ? Math.min(6.5f, way / 40f) - t / 20 : (way - t) / 20 - 0.5f);
        pose.popPose();
        float dark = Math.max(1 - t / 14, (t - way + 12) / 12);
        if (deep && giant(to)) dark = Math.max(dark, 1 - Math.abs(k - 1 + CLOUDS) * way / 9);
        if (deep && giant(from)) dark = Math.max(dark, 1 - Math.abs(k - CLOUDS * 0.8f) * way / 9);
        if (far && !deep) for (float cut : near ? new float[]{0.46f} : to == Flight.VENUS ? new float[]{0.26f, 0.68f} : new float[]{0.30f, 0.62f}) dark = Math.max(dark, 1 - Math.abs(k - cut) * way / 9);
        if (dark > 0.02f) {
            pose.pushPose();
            pose.translate(0, 0, 900);
            g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            pose.popPose();
        }
    }
}
