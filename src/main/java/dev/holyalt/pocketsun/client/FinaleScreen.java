package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

public class FinaleScreen extends Screen {
    /** Секунди: кінець наземної частини; далі space.fsh відлічує свій час від цього моменту. */
    private static final int SPACE = 12;
    private static final int END = (SPACE + 47) * 20;
    private int age;
    private boolean buttonAdded;

    public FinaleScreen() {
        super(Component.translatable("pocketsun.finale.title"));
    }

    public void tick() {
        age++;
        this.minecraft.getMusicManager().stopPlaying();
        if (age == 40) Sounds.play("earth_boom", SoundSource.MASTER);
        if (age == (SPACE + 1) * 20) Sounds.play("cosmos", SoundSource.RECORDS);
        if (age == (SPACE + 9) * 20) Sounds.play("earth_crack", SoundSource.MASTER);
        if (age == (SPACE + 14) * 20) Sounds.play("earth_boom", SoundSource.MASTER);
        if (age == SPACE * 20 + 312) Sounds.play("moon_boom", SoundSource.MASTER);
        if (age >= END) addContinueButton();
    }

    protected void init() {
        buttonAdded = false;
        if (age >= END) addContinueButton();
    }

    private void addContinueButton() {
        if (!buttonAdded) {
            buttonAdded = true;
            addRenderableWidget(Button.builder(Component.translatable("pocketsun.finale.continue"), button -> this.minecraft.setScreen(null))
                    .bounds(width / 2 - 100, height - 32, 200, 20)
                    .build());
        }
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean isPauseScreen() {
        return false;
    }

    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float time = (age + partialTick) / 20;
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        float aspect = width / (float) Math.max(1, height);
        if (time < SPACE) {
            if (SunShaders.finale != null) Quads.draw(SunShaders.finale, 0, 0, width, height, 0, 1, 1, 0, 255, time, aspect);
        } else if (SunShaders.space != null) {
            Quads.draw(SunShaders.space, 0, 0, width, height, 0, 1, 1, 0, 255, time - SPACE, aspect);
        }
        // біла вспышка на стику двох частин
        float flash = 1 - Math.abs(time - SPACE) / (time < SPACE ? 2.5f : 2.0f);
        if (flash > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, flash * 1.2f)) << 24 | 0xFFF6E6);
        caption(g, "pocketsun.finale.earth_gone", height / 6, time - SPACE - 26, 5.5f);
        caption(g, "pocketsun.finale.universe_lives", height * 4 / 5, time - SPACE - 36, 5);
    }

    private void caption(GuiGraphics g, String key, int y, float since, float hold) {
        int alpha = (int) (255 * Math.max(0, Math.min(1, Math.min(since, hold - since))));
        if (alpha > 8) {
            g.drawCenteredString(font, Component.translatable(key), width / 2, y, alpha << 24 | 0xFFFFFF);
        }
    }
}
