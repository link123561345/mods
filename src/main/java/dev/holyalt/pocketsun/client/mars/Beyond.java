package dev.holyalt.pocketsun.client.mars;

import com.mojang.math.Axis;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunShaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Ракета второго уровня готова: сразу после сборки рассказываем о Венере, Меркурии и газовых гигантах. После третьего уровня рассказ короче: только о Меркурии. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class Beyond extends Screen {
    /** Начало каждой части в тиках: Марс, Венера, Меркурий, Юпитер, титр. */
    private static final int[] SECOND = {0, 130, 270, 400, 560, 700}, THIRD = {0, 150, 300, 460}, FOURTH = {0, 150, 320, 480}, FIFTH = {0, 170, 340, 520}, SIXTH = {0, 180, 360, 540, 720}, SEVENTH = {0, 180, 360, 540, 720}, EIGHTH = {0, 180, 360, 540, 740}, NINTH = {0, 190, 380, 580, 800};
    private static boolean waiting;
    private static int tier = 2;
    private final int[] parts = tier == 9 ? NINTH : tier == 8 ? EIGHTH : tier == 7 ? SEVENTH : tier == 6 ? SIXTH : tier == 5 ? FIFTH : tier == 4 ? FOURTH : tier == 3 ? THIRD : SECOND;
    private final ScaledScene view = new ScaledScene();
    private int age;
    private float lookX, lookY;
    private long last;
    private SimpleSoundInstance music;

    private Beyond() {
        super(Component.empty());
    }

    static void expect(int ready) {
        waiting = true;
        tier = ready;
    }

    /** Ждёт, пока закончится сцена сборки. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) waiting = false;
        if (!waiting || Director.running() || mc.player == null) return;
        // открытый стол или пульт рассказу не помеха
        if (mc.screen instanceof MarsScreens.TableScreen || mc.screen instanceof MarsScreens.RocketScreen || mc.screen instanceof StarMapScreen) mc.setScreen(null);
        if (mc.screen != null) return;
        waiting = false;
        mc.setScreen(new Beyond());
    }

    @Override
    protected void init() {
        if (music != null) return;
        music = SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(dev.holyalt.pocketsun.mars.Mars.id("music_beyond")));
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(music);
    }

    @Override
    public void tick() {
        if (++age >= parts[parts.length - 1]) onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return age > 30;
    }

    @Override
    public void removed() {
        view.close();
        if (music != null) minecraft.getSoundManager().stop(music);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = net.minecraft.Util.getNanos();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = time;
        view.measure(dt);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        int part = 0, last = parts.length - 2, end = parts[last + 1];
        while (part < last && t >= parts[part + 1]) part++;
        float k = (t - parts[part]) / (parts[part + 1] - parts[part]);
        // что на экране: после третьего уровня Венера, дальше Меркурий
        boolean title = part == last;
        int place = parts == FIFTH ? title || part == 1 ? 3 : 6 : parts == FOURTH ? Math.min(3, part + 2) : parts == THIRD ? Math.min(2, part + 1) : title ? 1 : part;
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        if ((parts == EIGHTH || parts == NINTH) && SunShaders.kuiper != null) {
            // восьмая ракета уходит от Нептуна к карликам, девятая собрана у Эриды и смотрит на Землю
            SunShaders.kuiper.safeGetUniform("Path").set((float) (parts == EIGHTH ? new int[]{6, 0, 3, 4} : new int[]{4, 2, 7, 7})[part], title ? 0.3f + 0.7f * k : k, 0f, 0f);
            view.draw(SunShaders.kuiper, width, height, t / 20, lookX, lookY);
            place = part == 0 ? 2 : part == 1 ? 1 : 4;
        } else if ((parts == SIXTH || parts == SEVENTH) && SunShaders.voyager != null) {
            // после Сатурна показываем снимки дальних миров: их уже видел «Вояджер»
            SunShaders.voyager.safeGetUniform("Path").set((float) new int[]{parts == SEVENTH ? 17 : 8, parts == SEVENTH ? 26 : 18, parts == SEVENTH ? 28 : 25, parts == SEVENTH ? 29 : 25}[part], 1f, 1f, title ? 1 + k : k);
            view.draw(SunShaders.voyager, width, height, t / 20, 0, 0);
            place = part == 0 ? 2 : part == 1 ? 1 : 4;
        } else if (SunShaders.beyond != null) {
            // последний титр: снова та планета, к которой лететь
            SunShaders.beyond.safeGetUniform("Path").set((float) place, title ? 0.05f + k * 0.4f : k, place == 6 ? 2f : 0f, 0f);
            view.draw(SunShaders.beyond, width, height, t / 20, lookX, lookY);
        }
        ship(g, place, title ? k * 0.6f : k, t);
        Shots.bars(g, width, height, 1);
        // склейки через темноту
        float dark = 0;
        for (int i = 0; i < parts.length; i++) dark = Math.max(dark, 1 - Math.abs(t - parts[i]) / (i == 0 || i == parts.length - 1 ? 26 : 12));
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, 0, 900);
        if (dark > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
        String key = parts == NINTH ? "pocketsun.beyond9." : parts == EIGHTH ? "pocketsun.beyond8." : parts == SEVENTH ? "pocketsun.beyond7." : parts == SIXTH ? "pocketsun.beyond6." : parts == FIFTH ? "pocketsun.beyond5." : parts == FOURTH ? "pocketsun.beyond4." : parts == THIRD ? "pocketsun.beyond3." : "pocketsun.beyond.";
        if (!title) caption(g, key + (part + 1), t - parts[part] - 18, parts[part + 1] - 10 - t);
        else dev.holyalt.pocketsun.client.Glass.name(g, width, height * 6 / 10, Component.translatable(key + "title").getString(), Component.translatable(key + "end").getString(), (t - parts[last]) / 20, (end - t) / 20);
        pose.popPose();
    }

    private void caption(GuiGraphics g, String key, float since, float left) {
        float show = Shots.ease(Math.min(since / 16, left / 12));
        int alpha = (int) (255 * show);
        if (alpha < 8) return;
        int y = height - (int) (height * 0.11f) - 34;
        for (FormattedCharSequence row : font.split(dev.holyalt.pocketsun.client.Glass.text(Component.translatable(key)), Math.min(width - 40, 380))) {
            g.drawCenteredString(font, row, width / 2, y, alpha << 24 | 0xFFEFD8);
            y += 12;
        }
    }

    /** Ракета второго уровня из блоков: крупно у Марса, потом всё дальше. */
    private void ship(GuiGraphics g, int part, float k, float t) {
        float[][] place = {{0.30f, 0.62f, 40}, {0.24f, 0.44f, 96}, {0.70f, 0.60f, 110}, {0.36f, 0.56f, 150}, {0.44f, 0.52f, 210}};
        float[] p = place[Math.min(part, 4)];
        float s = height / (p[2] * (part == 0 ? 1 + 0.5f * k : 1 + 0.35f * k)), roll = part == 2 ? 58 : -64;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(width * (p[0] + 0.10f * k * (part == 2 ? -1 : 1)) + lookX * 5, height * (p[1] - 0.08f * k) - lookY * 4 + (float) Math.sin(t * 0.05f) * 2, 400);
        pose.scale(s, -s, s);
        pose.mulPose(Axis.ZP.rotationDegrees(roll + 5 * (float) Math.sin(t * 0.02f)));
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.6f));
        pose.translate(0, -12, 0);
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        ShipRenderer.draw(pose, g.bufferSource(), parts == NINTH ? 36 : parts == EIGHTH ? 32 : parts == SEVENTH ? 28 : parts == SIXTH ? 24 : parts == FIFTH ? 20 : parts == FOURTH ? 16 : parts == THIRD ? 12 : 8, LightTexture.FULL_BRIGHT);
        g.flush();
        pose.popPose();
    }
}
