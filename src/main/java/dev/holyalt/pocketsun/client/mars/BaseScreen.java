package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Base;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Пульт базы: план сверху, воздух, энергия, растения и прогноз. */
public class BaseScreen extends Screen {
    private static final int W = 292, H = 176, CELL = 2;
    private static final int[] TONES = {0, 0xFF1E5C78, 0xFFB090FF, 0xFFF0A830, 0xFF58C860, 0xFFF8D860, 0xFF6A6875};
    private MarsNetwork.BaseState state;
    private int age;

    private BaseScreen(MarsNetwork.BaseState state) {
        super(Component.translatable("block.pocketsun.base_monitor"));
        this.state = state;
    }

    public static void accept(MarsNetwork.BaseState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof BaseScreen screen) screen.state = state;
        else if (state.open()) mc.setScreen(new BaseScreen(state));
    }

    @Override
    protected void init() {
        addRenderableWidget(new Glass.Button((width + W) / 2 - 74, (height - H) / 2 + 3, 64, 15, Component.translatable("pocketsun.hub.open"), Glass.CYAN, () -> PacketDistributor.sendToServer(new MarsNetwork.HubAct(8, 0, 0))));
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) PacketDistributor.sendToServer(new MarsNetwork.Action(4));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private static String clock(int seconds) {
        return seconds >= 3600 ? String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60) : String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        int[] v = state.values();
        MarsUi.panel(g, x, y, W, H);
        Glass.write(g, Glass.text(title), x + 13, y + 7, 0xFFFFE9CC);
        // план базы
        int mx = x + 10, my = y + 22, size = Base.MAP * CELL;
        Glass.panel(g, mx - 3, my - 3, size + 6, size + 6, 6, 0.3f, 0xE0081824, 0xFF3E7896);
        for (int k = 0; k < Base.MAP; k += 8) {
            g.fill(mx + k * CELL, my, mx + k * CELL + 1, my + size, 0x60205068);
            g.fill(mx, my + k * CELL, mx + size, my + k * CELL + 1, 0x60205068);
        }
        // план проявляется сверху вниз лучом, дальше луч медленно ходит по кругу
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        int shown = Math.min(Base.MAP, (int) (t * 4.4f));
        for (int z = 0; z < shown; z++) for (int c = 0; c < Base.MAP; c++) {
            int tone = TONES[state.map()[z * Base.MAP + c]];
            if (tone == 0) continue;
            int px = mx + c * CELL, py = my + z * CELL;
            g.fill(px, py, px + CELL, py + CELL, tone);
        }
        int beam = my + (int) (t * 2.2f * CELL % (size + 60));
        if (beam < my + size) g.fill(mx, beam, mx + size, beam + 1, 0x907CE8FF);
        // вы здесь
        int half = Base.MAP / 2 * CELL;
        if ((age / 8 & 1) == 0) g.fill(mx + half - 1, my + half - 1, mx + half + CELL + 1, my + half + CELL + 1, 0xFFFFFFFF);
        // показания
        int tx = x + 152, ty = y + 22, w = W - 162;
        MarsUi.inset(g, tx, ty, w, size);
        tx += 6;
        ty += 5;
        ty = line(g, tx, ty, "air", state.sealed() ? Component.translatable("pocketsun.base.sealed") : Component.translatable("pocketsun.base.open"), state.sealed() ? 0xFF58FF8C : 0xFFFF7A5C);
        if (state.sealed()) ty = line(g, tx, ty, "space", Component.literal(v[0] + " м³"), 0xFFE4E4EA);
        ty = line(g, tx, ty, "ice", Component.literal(v[1] > 0 ? clock(v[1]) : "0:00"), v[1] > 600 ? 0xFFC0FBFF : 0xFFFF7A5C);
        float full = v[3] == 0 ? 0 : v[2] / (float) v[3];
        Glass.write(g, Glass.small(Component.translatable("pocketsun.base.power")), tx, ty, Glass.DIM);
        Glass.bar(g, tx + 50, ty + 1, 70, 6, MenuMotion.smooth("base_power", full, 0.85f), Glass.CYAN);
        ty += 12;
        int flow = v[4] - v[5];
        ty = line(g, tx, ty, "flow", Component.literal("+" + v[4] + " / -" + v[5]), flow >= 0 ? 0xFF58FF8C : 0xFFF8B456);
        if (flow < 0 && v[2] > 0) ty = line(g, tx, ty, "left", Component.literal(clock(v[2] * 5 / -flow)), 0xFFF8B456);
        ty = line(g, tx, ty, "machines", Component.literal("" + v[6]), 0xFFE4E4EA);
        ty = line(g, tx, ty, "plants", Component.translatable("pocketsun.base.ripe", v[7], v[8]), v[8] > 0 ? 0xFF58FF8C : 0xFFE4E4EA);
        if (v[9] >= -1) ty = line(g, tx, ty, "storm", v[9] == 0 ? Component.translatable("pocketsun.base.now") : Component.translatable("pocketsun.base.minutes", Math.max(1, v[9] / 60)), v[9] < 60 ? 0xFFFF7A5C : 0xFFE4E4EA);
        // на Венере важнее всего, держат ли стены
        if (v.length > 11 && v[11] >= 0) line(g, tx, ty, "pressure", v[11] == 0 ? Component.translatable("pocketsun.base.holds") : Component.literal(v[11] + "%"), v[11] == 0 ? 0xFF58FF8C : v[11] < 50 ? 0xFFF8B456 : 0xFFFF7A5C);
        else line(g, tx, ty, "quake", v[10] < 0 ? Component.translatable("pocketsun.base.no_seismo") : v[10] == 0 ? Component.translatable("pocketsun.base.now") : Component.translatable("pocketsun.base.minutes", Math.max(1, v[10] / 60)), v[10] >= 0 && v[10] < 60 ? 0xFFFF7A5C : v[10] < 0 ? 0xFF6A6875 : 0xFFE4E4EA);
    }

    private int line(GuiGraphics g, int x, int y, String key, Component value, int color) {
        Component name = Glass.small(Component.translatable("pocketsun.base." + key)), text = Glass.text(value);
        Glass.write(g, name, x, y, Glass.DIM);
        // длинное значение сжимается, а не обрезается
        float wide = font.width(text), fit = Math.min(1, (W - 176 - font.width(name)) / wide);
        g.pose().pushPose();
        g.pose().translate(x + W - 172 - wide * fit, y - 1 + 4 * (1 - fit), 0);
        g.pose().scale(fit, fit, 1);
        Glass.write(g, text, 0, 0, color);
        g.pose().popPose();
        return y + 12;
    }
}
