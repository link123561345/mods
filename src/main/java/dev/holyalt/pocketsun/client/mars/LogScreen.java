package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Space;
import dev.holyalt.pocketsun.mars.Story;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Планшет первой экспедиции: запись печатается на глазах, стрелками листаются все найденные. */
public final class LogScreen extends Screen implements MarsScreens.Held {
    private int log;
    private long found, opened = net.minecraft.Util.getMillis();
    private Glass.Button back, next;

    private LogScreen(int log, long found) {
        super(Component.translatable("block.pocketsun.expedition_log"));
        this.log = log;
        this.found = found;
    }

    public static void accept(MarsNetwork.LogState state) {
        Minecraft.getInstance().setScreen(new LogScreen(state.log(), state.found()));
    }

    /** Соседняя найденная запись или ноль. */
    private int near(int step) {
        for (int n = log + step; n > 0 && n <= Story.COUNT; n += step) if ((found & 1L << n) != 0) return n;
        return 0;
    }

    private void turn(int step) {
        int to = near(step);
        if (to == 0) return;
        log = to;
        opened = net.minecraft.Util.getMillis();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), step > 0 ? 1.2f : 0.9f));
        buttons();
    }

    private void buttons() {
        back.active = near(-1) != 0;
        next.active = near(1) != 0;
    }

    @Override
    protected void init() {
        int y = height / 2 + 74;
        back = addRenderableWidget(new Glass.Button(width / 2 - 100, y, 28, 18, Component.literal("◀"), 0xFFFFC890, () -> turn(-1)));
        addRenderableWidget(new Glass.Button(width / 2 - 50, y, 100, 18, net.minecraft.network.chat.CommonComponents.GUI_DONE, 0xFFFFC890, this::onClose));
        next = addRenderableWidget(new Glass.Button(width / 2 + 72, y, 28, 18, Component.literal("▶"), 0xFFFFC890, () -> turn(1)));
        buttons();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), 0.8f));
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 262 || key == 263) {
            turn(key == 262 ? 1 : -1);
            return true;
        }
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int w = Math.min(320, width - 12), x = (width - w) / 2, y = height / 2 - 96;
        float t = (net.minecraft.Util.getMillis() - opened) / 1000f;
        Glass.panel(g, x, y, w, 194, 10, 0.35f, 0xF0141018, 0xFFFFC890);
        g.fillGradient(x + 8, y + 40, x + w - 8, y + 162, 0xFF1C1410, 0xFF120C0C);
        Glass.write(g, Glass.title(Component.translatable("pocketsun.log." + log + ".title")), x + 14, y + 10, 0xFFFFD8A8);
        Component where = Component.translatable("pocketsun.log.where", Component.translatable("pocketsun.body." + Space.NAMES.get(Story.place(log))), Component.translatable("pocketsun.log." + log + ".who"));
        Glass.write(g, Glass.small(where), x + 14, y + 27, 0xFFB89C84);
        Component number = Glass.small(Component.literal(Long.bitCount(found) + "/" + Story.COUNT));
        Glass.write(g, number, x + w - 14 - font.width(number), y + 12, 0xFFB89C84);
        // живая линия голоса
        for (int i = 0; i < 44; i++) {
            float loud = Mth.abs(Mth.sin(i * 1.7f + t * 5) * Mth.sin(i * 0.6f - t * 2.3f)) * Math.min(1, t);
            int bx = x + w - 104 + i * 2, h = 1 + (int) (7 * loud);
            g.fill(bx, y + 31 - h / 2, bx + 1, y + 32 + h / 2, 0xA0FFC890);
        }
        String text = Component.translatable("pocketsun.log." + log + ".text").getString();
        int shown = Math.min(text.length(), (int) (t * 70)), line = y + 48;
        for (FormattedCharSequence row : font.split(Glass.text(text.substring(0, shown)), w - 36)) {
            g.drawString(font, row, x + 18, line, 0xFFF0E0D0);
            line += 11;
        }
        for (int s = y + 40; s < y + 162; s += 3) g.fill(x + 8, s, x + w - 8, s + 1, 0x14000000);
    }
}
