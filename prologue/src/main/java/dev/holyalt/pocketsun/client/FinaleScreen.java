package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.glfw.GLFW;

public class FinaleScreen extends Screen {
    /** Секунды: конец наземной части; дальше space.fsh отсчитывает своё время от этого момента. */
    private static final int SPACE = 12;
    private static final int END = (SPACE + 73) * 20;
    private static final int HOLD = 30;
    private int age;
    private int held;
    private boolean buttonAdded;
    private SoundInstance music;
    private final ScaledScene scene = new ScaledScene();
    // сглаженный взгляд, от -1 до 1
    private float lookX, lookY;
    private long lastFrame;

    public FinaleScreen() {
        super(Component.translatable("pocketsun.finale.title"));
    }

    public void tick() {
        age++;
        this.minecraft.getMusicManager().stopPlaying();
        if (age == 1) music = Sounds.play("finale", SoundSource.RECORDS);
        if (age == 40) Sounds.play("earth_boom", SoundSource.MASTER);
        if (age == (SPACE + 9) * 20) Sounds.play("earth_crack", SoundSource.MASTER);
        if (age == (SPACE + 14) * 20) Sounds.play("earth_boom", SoundSource.MASTER);
        if (age == SPACE * 20 + 312) Sounds.play("moon_boom", SoundSource.MASTER);
        if (age >= END) addContinueButton();
        else if (com.mojang.blaze3d.platform.InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_SPACE)) {
            if (++held >= HOLD) finish();
        } else held = 0;
    }

    /** Закрывает катсцену и просит сервер высадить игрока на Марс. */
    private void finish() {
        dev.holyalt.pocketsun.landing.LandingScene.fade();
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.holyalt.pocketsun.landing.RedNetwork.Action(0));
    }

    /** Подсказка о пропуске: видна в начале и пока зажат пробел. */
    private void skipHint(GuiGraphics g, float time) {
        if (buttonAdded) return;
        int alpha = held > 0 ? 255 : (int) (170 * clamp(Math.min(time - 1, 7 - time), 0, 1));
        if (alpha < 8) return;
        Component text = Component.translatable("pocketsun.finale.skip");
        int w = font.width(text), x = width - w - 10, y = height - 20;
        g.drawString(font, text, x, y, alpha << 24 | 0xFFFFFF);
        g.fill(x, y + 11, x + w, y + 12, alpha / 4 << 24 | 0xFFFFFF);
        g.fill(x, y + 11, x + w * Math.min(held, HOLD) / HOLD, y + 12, alpha << 24 | 0x8FD0FF);
    }

    protected void init() {
        buttonAdded = false;
        if (age >= END) addContinueButton();
        else cursor(GLFW.GLFW_CURSOR_HIDDEN);
    }

    public void removed() {
        cursor(GLFW.GLFW_CURSOR_NORMAL);
        scene.close();
        if (music != null) this.minecraft.getSoundManager().stop(music);
    }

    private void cursor(int mode) {
        GLFW.glfwSetInputMode(this.minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, mode);
    }

    private void addContinueButton() {
        if (!buttonAdded) {
            buttonAdded = true;
            cursor(GLFW.GLFW_CURSOR_NORMAL);
            addRenderableWidget(new SpaceButton(width / 2 - 115, height - 48, 230, 32, Component.translatable("pocketsun.finale.continue"), true, this::finish));
        }
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean isPauseScreen() {
        return false;
    }

    /** Камера плавно тянется за мышью и чуть «дышит», даже если мышь стоит. */
    private void look(int mouseX, int mouseY, float time) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        scene.measure(dt);
        float targetX = clamp(mouseX * 2f / Math.max(1, width) - 1, -1, 1) + 0.05f * (float) Math.sin(time * 0.43);
        float targetY = clamp(1 - mouseY * 2f / Math.max(1, height), -1, 1) + 0.05f * (float) Math.sin(time * 0.61);
        float follow = 1 - (float) Math.exp(-dt * 3.5);
        lookX += (targetX - lookX) * follow;
        lookY += (targetY - lookY) * follow;
    }

    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // partialTick здесь - время кадра, доля тика берётся из таймера игры
        float time = (age + this.minecraft.getTimer().getGameTimeDeltaPartialTick(false)) / 20;
        look(mouseX, mouseY, time);
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        if (time < SPACE) {
            if (SunShaders.finale != null) scene.draw(SunShaders.finale, width, height, time, lookX, lookY);
        } else if (SunShaders.space != null) {
            scene.draw(SunShaders.space, width, height, time - SPACE, lookX, lookY);
        }
        // вспышка на стыке двух частей
        float flash = 1 - Math.abs(time - SPACE) / (time < SPACE ? 2.5f : 2.0f);
        if (flash > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, flash * 1.2f)) << 24 | 0xF2F8FF);
        caption(g, "pocketsun.finale.earth_gone", height / 6, time - SPACE - 25.5f, 5);
        caption(g, "pocketsun.finale.universe_lives", height * 4 / 5, time - SPACE - 35.5f, 5);
        skipHint(g, time);
    }

    private void caption(GuiGraphics g, String key, int y, float since, float hold) {
        int alpha = (int) (255 * clamp(Math.min(since, hold - since), 0, 1));
        if (alpha > 8) {
            g.drawCenteredString(font, Component.translatable(key), width / 2, y, alpha << 24 | 0xFFFFFF);
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
