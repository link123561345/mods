package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.Quads;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Voyager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Планшет «Вояджера»: большой снимок, рассказ о нём и лента всех остальных. */
public final class VoyagerScreen extends Screen {
    private static final int CELL_W = 48, CELL_H = 27, GAP = 4;
    /** Какой снимок уже показывали с передачей строк: второй раз он открывается сразу. */
    private static int seen;
    private final MarsNetwork.Photos state;
    private int chosen, age;
    private float scroll, reveal, big;
    private long last;

    private VoyagerScreen(MarsNetwork.Photos state) {
        super(Component.translatable("item.pocketsun.voyager_tablet"));
        this.state = state;
        chosen = state.count() - 1;
        reveal = state.count() > seen ? 0 : 1;
        seen = state.count();
        scroll = 1e6f;
    }

    public static void accept(MarsNetwork.Photos state) {
        Minecraft.getInstance().setScreen(new VoyagerScreen(state));
    }

    @Override
    public void tick() {
        age++;
        if (chosen >= 0 && reveal < 1 && age % 3 == 0) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.6f + 0.3f * Mth.sin(age), 0.12f));
    }

    private int side() {
        return Mth.clamp(width / 4, 104, 170);
    }

    private int strip() {
        return height - CELL_H - 14;
    }

    private void pick(int to) {
        if (to < 0 || to >= state.count() || to == chosen) return;
        chosen = to;
        reveal = 1;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5f));
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (big < 0.5f && y > strip() - 2) {
            pick((int) Math.floor((x - 10 + scroll) / (CELL_W + GAP)));
            return true;
        }
        // щелчок по снимку раскрывает его на весь экран
        if (chosen >= 0 && (big > 0.5f || x < width - side() - 10 && y > 24)) {
            big = big > 0.5f ? 0 : 1;
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        pick(chosen - (int) Math.signum(dy));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 262 || key == 263) {
            pick(chosen + (key == 262 ? 1 : -1));
            return true;
        }
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void photo(GuiGraphics g, float x, float y, float w, float h, int shot, float lines, boolean small) {
        if (SunShaders.voyager == null) return;
        g.flush();
        SunShaders.voyager.safeGetUniform("Path").set((float) shot, lines, small ? 1f : 0f, 0f);
        Quads.draw(SunShaders.voyager, x, y, x + w, y + h, 0, 1, 1, 0, 255, (net.minecraft.Util.getMillis() % 1000000) / 1000f, w / h, 0, 0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = net.minecraft.Util.getNanos();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1e9f);
        last = time;
        reveal = Math.min(1, reveal + dt / 4);
        g.fill(0, 0, width, height, 0xFF06080E);
        if (big > 0.5f) {
            photo(g, 0, 0, width, height, chosen, reveal, false);
            return;
        }
        int side = side(), w = width - side - 30, h = Math.min(strip() - 34, w * 9 / 16);
        w = Math.min(w, h * 16 / 9);
        int x = 10 + (width - side - 30 - w) / 2, y = 26 + (strip() - 34 - h) / 2;
        // корпус планшета
        g.fill(x - 4, y - 4, x + w + 4, y + h + 4, 0xFF1C222C);
        g.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF0A0D13);
        photo(g, x, y, w, h, chosen, reveal, false);
        Glass.write(g, Glass.title(title), 12, 8, 0xFF9CE8FF);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.voyager.count", state.count(), Voyager.SHOTS.length)), width - side - 8, 12, Glass.DIM);
        int px = width - side - 10, tall = strip() - 34;
        Glass.panel(g, px, 26, side, tall, 9, 0.2f);
        if (chosen >= 0) {
            Glass.block(g, Glass.text(Component.translatable("pocketsun.shot." + Voyager.SHOTS[chosen])), px + 10, 36, side - 20, 11, 60, 0xFFFFE0A0);
            Glass.block(g, Glass.small(Component.translatable("pocketsun.shot." + Voyager.SHOTS[chosen] + ".about")), px + 10, 64, side - 20, 10, 26 + tall - 40, 0xFFB4C4D2);
        } else Glass.block(g, Glass.small(Component.translatable(state.launched() ? "pocketsun.voyager.waiting" : "pocketsun.voyager.none")), px + 10, 36, side - 20, 10, 26 + tall - 40, 0xFFB4C4D2);
        int left = Math.max(0, state.left() - age) / 20;
        if (state.left() >= 0) Glass.block(g, Glass.small(Component.translatable("pocketsun.voyager.next", String.format("%d:%02d", left / 60, left % 60))), px + 10, 26 + tall - 26, side - 20, 9, 26 + tall - 4, 0xFF7CF0A8);
        else if (state.launched()) Glass.block(g, Glass.small(Component.translatable("pocketsun.voyager.end")), px + 10, 26 + tall - 26, side - 20, 9, 26 + tall - 4, Glass.DIM);
        // лента
        float full = Voyager.SHOTS.length * (CELL_W + GAP) - GAP - (width - 20), want = Mth.clamp(chosen * (CELL_W + GAP) - width / 2f + CELL_W, 0, Math.max(0, full));
        scroll = scroll > 1e5f ? want : scroll + (want - scroll) * Math.min(1, dt * 9);
        for (int i = 0; i < Voyager.SHOTS.length; i++) {
            float cx = 10 + i * (CELL_W + GAP) - scroll;
            if (cx < -CELL_W || cx > width) continue;
            boolean mine = i == chosen, hot = mouseY > strip() - 2 && mouseX >= cx && mouseX < cx + CELL_W;
            int edge = mine ? 0xFF9CE8FF : hot && i < state.count() ? 0xFFE8F4FF : 0xFF2A323E, sx = Math.round(cx), sy = strip();
            g.fill(sx - 1, sy - 1, sx + CELL_W + 1, sy + CELL_H + 1, edge);
            g.fill(sx, sy, sx + CELL_W, sy + CELL_H, 0xFF0C1016);
            if (i < state.count()) photo(g, sx, sy, CELL_W, CELL_H, i, 1, true);
            else Glass.centre(g, Glass.small(Component.literal("?")), sx + CELL_W / 2f, sy + CELL_H / 2f - 4, 0xFF3C4654);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
