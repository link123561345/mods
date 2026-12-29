package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Venus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Экран метеостанции: слева радар с вулканом, входом в трубку и ветром, справа прогноз и приборы. */
public class StationScreen extends Screen implements MarsScreens.Smooth {
    private static final int W = 312, H = 186, R = 66;
    private MarsNetwork.Forecast state;
    private int age;

    private StationScreen(MarsNetwork.Forecast state) {
        super(Component.translatable("block.pocketsun.weather_station"));
        this.state = state;
    }

    public static void accept(MarsNetwork.Forecast next) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof StationScreen screen) {
            // вход в трубку станция ищет только при открытии
            int[] v = next.values();
            if (v[16] == 0 && screen.state.values()[16] == 1) System.arraycopy(screen.state.values(), 16, v, 16, 3);
            screen.state = next;
        } else if (next.open()) mc.setScreen(new StationScreen(next));
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) PacketDistributor.sendToServer(new MarsNetwork.Action(7));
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
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private static Component kind(boolean venus, int code) {
        return Component.translatable("pocketsun.station.kind." + (venus ? Venus.NAMES[Math.max(0, Math.min(4, code - Venus.CALM))] : code >= dev.holyalt.pocketsun.mars.Mercury.CALM ? dev.holyalt.pocketsun.mars.Mercury.NAMES.get(Math.min(2, code - dev.holyalt.pocketsun.mars.Mercury.CALM)) : code == 0 ? "clear" : "storm"));
    }

    private static int tone(int code) {
        return switch (code) {
            case Venus.ACID -> 0xFFD8E45C;
            case Venus.STORM -> 0xFFB8A8FF;
            case Venus.GALE, 1 -> 0xFFFFC070;
            case Venus.ERUPTION, dev.holyalt.pocketsun.mars.Mercury.FLARE -> 0xFFFF6A40;
            default -> Glass.GREEN;
        };
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int w = Math.min(W, width - 6), x = (width - w) / 2, y = (height - H) / 2;
        int[] v = state.values();
        boolean venus = v[0] == 3, works = v[1] == 1;
        float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        Glass.panel(g, x, y, w, H, 10, 0.3f);
        Glass.write(g, Glass.text(title), x + 14, y + 9, Glass.WHITE);
        radar(g, x + 14 + R, y + 28 + R, v, venus, works, t);
        int tx = x + 26 + R * 2, tw = w - (R * 2 + 38);
        if (!works) {
            Glass.block(g, Glass.text(Component.translatable("pocketsun.station.blind")), tx, y + 34, tw, 11, y + H - 14, Glass.RED);
            return;
        }
        // сейчас
        boolean calm = v[2] == 0 || v[2] == Venus.CALM || v[2] == dev.holyalt.pocketsun.mars.Mercury.CALM;
        Glass.panel(g, tx, y + 26, tw, 36, 7, calm ? 0 : 0.5f, 0xA0142030, calm ? 0xFF2F5468 : tone(v[2]));
        Glass.write(g, Glass.small(Component.translatable("pocketsun.station.now")), tx + 8, y + 31, Glass.DIM);
        Glass.write(g, Glass.text(kind(venus, v[2])), tx + 8, y + 43, tone(v[2]));
        if (!calm) right(g, clock(v[3]), tx + tw - 8, y + 43, Glass.WHITE);
        // дальше
        boolean known = v[4] >= 0;
        Glass.panel(g, tx, y + 68, tw, 36, 7, known ? 0.4f + 0.4f * Mth.sin(t * 0.3f) : 0, 0xA0142030, known ? tone(v[4]) : 0xFF2F5468);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.station.next")), tx + 8, y + 73, Glass.DIM);
        Glass.write(g, Glass.text(known ? kind(venus, v[4]) : Component.translatable("pocketsun.station.unknown")), tx + 8, y + 85, known ? tone(v[4]) : 0xFFB4C4D2);
        if (calm) right(g, clock(v[5]), tx + tw - 8, y + 85, known && v[5] <= 10 ? Glass.RED : Glass.WHITE);
        // приборы
        int ly = y + 112;
        ly = line(g, tx, ly, tw, "temperature", v[6] + " °C", 0xFFFFB060);
        ly = line(g, tx, ly, tw, "pressure", venus ? v[7] / 10 + " " + Component.translatable("pocketsun.venus.atm").getString() : v[0] == 4 ? "0 " + Component.translatable("pocketsun.venus.atm").getString() : "0.006 " + Component.translatable("pocketsun.venus.atm").getString(), 0xFFD8C8A8);
        ly = line(g, tx, ly, tw, "wind", Component.translatable("pocketsun.station.speed", v[9]).getString(), 0xFFB8E4F8);
        if (v[10] == 1) line(g, tx, ly, tw, "fire", Component.translatable("pocketsun.station.metres", (int) Math.hypot(v[11], v[12])).getString(), Glass.RED);
        else if (v[16] == 1) line(g, tx, ly, tw, "tube", Component.translatable("pocketsun.station.metres", (int) Math.hypot(v[17], v[18])).getString(), Glass.CYAN);
    }

    private void right(GuiGraphics g, String text, float x, float y, int color) {
        Component c = Glass.text(text);
        Glass.write(g, c, x - font.width(c), y, color);
    }

    private int line(GuiGraphics g, int x, int y, int w, String key, String value, int color) {
        Glass.write(g, Glass.small(Component.translatable("pocketsun.station." + key)), x + 2, y, Glass.DIM);
        right(g, value, x + w - 4, y - 1, color);
        return y + 14;
    }

    /** Радар: станция посередине, край - четыреста метров, дальние отметки прижаты к краю. Север сверху. */
    private void radar(GuiGraphics g, int cx, int cy, int[] v, boolean venus, boolean works, float t) {
        for (int k = 3; k > 0; k--) Glass.panel(g, cx - R * k / 3f, cy - R * k / 3f, R * 2 * k / 3f, R * 2 * k / 3f, R * k / 3f, k == 3 ? 0.25f : 0, k == 3 ? 0xD0081420 : 0x00081420, k == 3 ? 0xFF3E7896 : 0x60305C74);
        Glass.centre(g, Glass.small(Component.translatable("pocketsun.station.north")), cx, cy - R + 4, Glass.DIM);
        if (!works) return;
        // луч развёртки
        double sweep = t * 0.06;
        for (int k = 0; k < 26; k++) {
            double a = sweep - k * 0.022;
            Glass.glow(g, cx + (float) Math.cos(a) * R * (0.28f + k % 5 * 0.16f), cy + (float) Math.sin(a) * R * (0.28f + k % 5 * 0.16f), 5, (int) (0x38 * (1 - k / 26f)) << 24 | 0x6CDCFF);
        }
        // ветер: стрелки плывут через весь круг
        double wind = Math.toRadians(v[8]);
        for (int k = 0; k < 9; k++) {
            double along = ((t * (0.25 + v[9] * 0.05) + k * 47) % 116) - 58, side = (k * 29 % 90 - 45) * 1.1;
            double px = Math.cos(wind) * along - Math.sin(wind) * side, py = Math.sin(wind) * along + Math.cos(wind) * side;
            if (px * px + py * py > (R - 8) * (R - 8)) continue;
            for (int j = 0; j < 5; j++) Glass.glow(g, cx + (float) (px - Math.cos(wind) * j * 1.6), cy + (float) (py - Math.sin(wind) * j * 1.6), 1.9f, (0x90 - j * 0x1A) << 24 | 0xB8E4F8);
        }
        if (v[13] > 0) {
            float[] p = spot(cx, cy, v[14], v[15]);
            Glass.glow(g, p[0], p[1], Math.max(8, v[13] * R / 400f), 0x60C08050);
            Glass.glow(g, p[0], p[1], 6, 0xD0FFA050);
            Glass.centre(g, Glass.small(Component.translatable("pocketsun.station.volcano")), p[0], p[1] + 5, 0xFFE0A070);
        }
        if (v[16] == 1) {
            float[] p = spot(cx, cy, v[17], v[18]);
            Glass.glow(g, p[0], p[1], 6, 0xD06CDCFF);
            Glass.centre(g, Glass.small(Component.translatable("pocketsun.station.tube")), p[0], p[1] + 5, 0xFF9CE0F8);
        }
        if (v[10] == 1) {
            float[] p = spot(cx, cy, v[11], v[12]);
            float beat = t * 0.08f % 1;
            Glass.glow(g, p[0], p[1], 6 + 16 * beat, (int) (0xD0 * (1 - beat)) << 24 | 0xFF5030);
            Glass.glow(g, p[0], p[1], 6, 0xFFFF6040);
        }
        Glass.glow(g, cx, cy, 5, 0xFF7CF0A8);
        Glass.glow(g, cx, cy, 2, 0xFFFFFFFF);
    }

    private static float[] spot(int cx, int cy, int dx, int dz) {
        double far = Math.hypot(dx, dz), k = Math.min(1, 400 / Math.max(1, far)) * (R - 10) / 400;
        return new float[]{cx + (float) (dx * k), cy + (float) (dz * k)};
    }
}
