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

    /** Насколько глубоко ракета в облаках Венеры. */
    private float dive(float k) {
        return to == Flight.VENUS ? net.minecraft.util.Mth.clamp((k - 0.68f) / 0.32f, 0, 1) : net.minecraft.util.Mth.clamp(1 - k / 0.30f, 0, 1);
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
        if (far) venus(k, t);
        else if (SunShaders.voyage != null) {
            // x - откуда, y - куда, z - какая доля пути пройдена, w - насколько Марс ожил
            SunShaders.voyage.safeGetUniform("Path").set((float) from, (float) to, Shots.glide(k), terra);
            view.draw(SunShaders.voyage, width, height, t / 20, lookX, lookY);
        }
        // сама ракета, собранная из блоков, проплывает перед планетой; в облаках её трясёт
        float shake = far && !near ? dive(k) : 0;
        var pose = g.pose();
        pose.pushPose();
        float s = height / 62f;
        pose.translate(width * (0.30f + 0.16f * k) + lookX * 6, height * (0.66f - 0.10f * k) - lookY * 4 + (float) Math.sin(t * 0.05f) * 3 + shake * (float) Math.sin(t * 2.9f) * 2.2f, 400);
        pose.scale(s, -s, s);
        pose.mulPose(Axis.ZP.rotationDegrees(-62 + 6 * (float) Math.sin(t * 0.02f)));
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.7f));
        pose.translate(0, -12, 0);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        ShipRenderer.draw(pose, g.bufferSource(), stage, LightTexture.FULL_BRIGHT);
        g.flush();
        pose.popPose();
        Shots.bars(g, width, height, 1);
        Component name = Component.translatable("pocketsun.body." + Space.NAMES.get(to));
        // название поверх ракеты
        pose.pushPose();
        pose.translate(0, 0, 880);
        dev.holyalt.pocketsun.client.Glass.name(g, width, height * 7 / 10, name.getString(), Component.translatable("pocketsun.flight.way").getString(), t / 20 - 2, (way - t) / 20 - 0.5f);
        pose.popPose();
        float dark = Math.max(1 - t / 14, (t - way + 12) / 12);
        if (far) for (float cut : near ? new float[]{0.46f} : to == Flight.VENUS ? new float[]{0.26f, 0.68f} : new float[]{0.30f, 0.62f}) dark = Math.max(dark, 1 - Math.abs(k - cut) * way / 9);
        if (dark > 0.02f) {
            pose.pushPose();
            pose.translate(0, 0, 900);
            g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            pose.popPose();
        }
    }
}
