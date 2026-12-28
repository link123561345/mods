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
    private final int to;
    private final ScaledScene view = new ScaledScene();
    private int age;
    private float lookX, lookY;
    private long last;

    private Voyage(int to) {
        super(Component.empty());
        this.to = to;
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
        if (age > Flight.VOYAGE + 240) {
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

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = time;
        view.measure(dt);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), k = Math.min(1, t / Flight.VOYAGE);
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        if (SunShaders.voyage != null) {
            // x - откуда, y - куда, z - какая доля пути пройдена, w - насколько Марс ожил
            SunShaders.voyage.safeGetUniform("Path").set((float) from, (float) to, Shots.glide(k), terra);
            view.draw(SunShaders.voyage, width, height, t / 20, lookX, lookY);
        }
        // сама ракета, собранная из блоков, проплывает перед планетой
        var pose = g.pose();
        pose.pushPose();
        float s = height / 62f;
        pose.translate(width * (0.30f + 0.16f * k) + lookX * 6, height * (0.66f - 0.10f * k) - lookY * 4 + (float) Math.sin(t * 0.05f) * 3, 400);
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
        Shots.name(g, font, width, height * 7 / 10, name.getString(), Component.translatable("pocketsun.flight.way").getString(), t / 20 - 2, (Flight.VOYAGE - t) / 20 - 0.5f);
        float dark = Math.max(1 - t / 14, (t - Flight.VOYAGE + 12) / 12);
        if (dark > 0.02f) {
            pose.pushPose();
            pose.translate(0, 0, 900);
            g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            pose.popPose();
        }
    }
}
