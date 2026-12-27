package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;

public class FinaleScreen extends Screen {
    private static final int END = 420;
    private int age;
    private boolean buttonAdded;

    public FinaleScreen() {
        super(Component.translatable("pocketsun.finale.title"));
    }

    public void tick() {
        age++;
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
        float time = age + partialTick;
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        ShaderInstance shader = SunShaders.finale;
        if (shader != null) {
            shader.safeGetUniform("ViewMat").set(RenderSystem.getModelViewMatrix());
            shader.safeGetUniform("Time").set(time / 20);
            shader.safeGetUniform("Aspect").set(width / (float) Math.max(1, height));
            RenderSystem.setShader(() -> shader);
            RenderSystem.disableCull();
            BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            corner(builder, 0, 0, 0, 1);
            corner(builder, 0, height, 0, 0);
            corner(builder, width, height, 1, 0);
            corner(builder, width, 0, 1, 1);
            BufferUploader.drawWithShader(builder.build());
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
        }
        if (time > 260) caption(g, "pocketsun.finale.earth_gone", height / 5, time - 260);
        if (time > 340) caption(g, "pocketsun.finale.universe_lives", height * 4 / 5, time - 340);
    }

    private static void corner(BufferBuilder builder, float x, float y, float u, float v) {
        VertexConsumer consumer = builder;
        consumer.addVertex(x, y, 0).setUv(u, v).setColor(255, 255, 255, 255);
    }

    private void caption(GuiGraphics g, String key, int y, float since) {
        int alpha = (int) Math.min(255, since * 4);
        if (alpha > 8) {
            g.drawCenteredString(font, Component.translatable(key), width / 2, y, alpha << 24 | 0xFFFFFF);
        }
    }
}
