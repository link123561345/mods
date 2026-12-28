package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.SpaceButton;
import dev.holyalt.pocketsun.mars.Flight;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Панель управления ракеты: слева запасы, справа карта. Карта показывает либо Марс со спутниками, либо всю систему. */
public class StarMapScreen extends Screen {
    /** Тело на карте: имя, радиус орбиты, размер, скорость, цвета, какая ракета долетит (0 - никакая), номер места посадки. */
    private record Body(String name, float orbit, int size, float speed, int dark, int light, int tier, int place) {
    }

    private static final Body[] NEAR = {new Body("mars", 0, 25, 0, 0xFF8E3524, 0xFFE09450, 1, 0), new Body("phobos", 0.52f, 7, 0.9f, 0xFF3E3C40, 0xFFA09C98, 1, 1), new Body("deimos", 0.90f, 5, 0.35f, 0xFF54463A, 0xFFC2AE92, 1, 2)};
    private static final Body[] SYSTEM = {new Body("sun", 0, 13, 0, 0xFFE07A18, 0xFFFFF2B0, 0, -1), new Body("mercury", 0.17f, 3, 2.0f, 0xFF5A524C, 0xFFB4A89C, 2, -1), new Body("venus", 0.26f, 5, 1.4f, 0xFF9C6A2C, 0xFFF4DCA0, 2, -1), new Body("earth", 0.36f, 5, 1.1f, 0xFF2A1A18, 0xFF8A4A34, 0, -1),
            new Body("mars", 0.46f, 4, 0.85f, 0xFF8E3524, 0xFFE09450, 1, 0), new Body("jupiter", 0.62f, 10, 0.45f, 0xFF8C5C3C, 0xFFF0D8B4, 3, -1), new Body("saturn", 0.76f, 8, 0.32f, 0xFF9C7C48, 0xFFF4E4B4, 3, -1), new Body("uranus", 0.88f, 6, 0.22f, 0xFF3C8C9C, 0xFFB4F0F4, 3, -1), new Body("neptune", 1.0f, 6, 0.17f, 0xFF20409C, 0xFF7CA8FF, 3, -1)};
    private static final int SIDE = 118;
    private MarsNetwork.ShipState state;
    private boolean wide;
    private int chosen = -1, age;
    private float zoom;
    private long last;
    private SpaceButton fly, view;
    private final SpaceButton[] fill = new SpaceButton[3];

    private StarMapScreen(MarsNetwork.ShipState state) {
        super(Component.translatable("block.pocketsun.flight_console"));
        this.state = state;
    }

    public static void accept(MarsNetwork.ShipState state) {
        Minecraft mc = Minecraft.getInstance();
        int[] v = state.values();
        Voyage.remember(v[1], v[0], v[5] / 1000f);
        if (mc.screen instanceof StarMapScreen screen) screen.state = state;
        else if (state.open()) mc.setScreen(new StarMapScreen(state));
    }

    private int tier() {
        return state.values()[0] >= 8 ? 2 : 1;
    }

    private Body[] bodies() {
        return wide ? SYSTEM : NEAR;
    }

    @Override
    protected void init() {
        for (int i = 0; i < 3; i++) {
            int kind = i;
            fill[i] = addRenderableWidget(new SpaceButton(SIDE - 26, 62 + i * 38, 22, 14, Component.literal("+"), () -> PacketDistributor.sendToServer(new MarsNetwork.Action(10 + kind))));
        }
        fly = addRenderableWidget(new SpaceButton(width - 98, height - 28, 90, 20, Component.translatable("pocketsun.flight.go"), () -> {
            int place = chosen < 0 ? -1 : bodies()[chosen].place;
            if (place < 0) return;
            onClose();
            PacketDistributor.sendToServer(new MarsNetwork.Action(20 + place));
        }));
        view = addRenderableWidget(new SpaceButton(width - 128, 8, 120, 16, Component.empty(), () -> turn(!wide)));
    }

    private void turn(boolean to) {
        if (wide == to) return;
        wide = to;
        zoom = 0;
        chosen = -1;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, wide ? 0.7f : 1.2f));
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) PacketDistributor.sendToServer(new MarsNetwork.Action(6));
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

    private float time() {
        return age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    private int midX() {
        return SIDE + (width - SIDE) / 2;
    }

    private int midY() {
        return 26 + (height - 100) / 2;
    }

    /** Где тело сейчас на экране. */
    private float[] at(Body body) {
        float rx = (width - SIDE) * 0.46f, ry = (height - 100) * 0.46f, open = 1 - (1 - zoom) * (1 - zoom);
        double a = time() * 0.01 * body.speed + body.orbit * 23;
        return new float[]{midX() + (float) Math.cos(a) * rx * body.orbit * open, midY() + (float) Math.sin(a) * ry * body.orbit * open};
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        Body[] all = bodies();
        int best = -1;
        double near = 1e9;
        for (int i = 0; i < all.length; i++) {
            float[] p = at(all[i]);
            double d = Math.hypot(mouseX - p[0], mouseY - p[1]);
            if (d < all[i].size + 7 && d < near) {
                near = d;
                best = i;
            }
        }
        if (best < 0 || mouseX < SIDE) return false;
        // повторный щелчок по Марсу приближает его спутники
        if (wide && best == chosen && all[best].name.equals("mars")) turn(false);
        else {
            chosen = best;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5f));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        turn(dy < 0);
        return true;
    }

    private static int mix(int a, int b, float k) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) out |= (int) Mth.lerp(k, a >> s & 255, b >> s & 255) << s;
        return out;
    }

    private static float rnd(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 1023) / 1023f;
    }

    private static float smooth(float x, float y, int seed) {
        int ix = Mth.floor(x), iy = Mth.floor(y);
        float fx = x - ix, fy = y - iy;
        return Mth.lerp(fy, Mth.lerp(fx, rnd(ix, iy, seed), rnd(ix + 1, iy, seed)), Mth.lerp(fx, rnd(ix, iy + 1, seed), rnd(ix + 1, iy + 1, seed)));
    }

    /** Шар из пикселей, освещённый от sx, sy. */
    private void ball(GuiGraphics g, Body body, float px, float py, int r, float sx, float sy) {
        float t = time(), len = Math.max(1, (float) Math.hypot(sx - px, sy - py)), lx = (sx - px) / len, ly = (sy - py) / len;
        int seed = body.name.hashCode() & 63, cx = Math.round(px), cy = Math.round(py), step = r > 16 ? 2 : 1;
        boolean sun = body.name.equals("sun"), moon = body.name.equals("phobos") || body.name.equals("deimos"), giant = body.tier == 3, mars = body.name.equals("mars");
        float green = state.values()[5] / 1000f;
        for (int y = -r; y <= r; y += step) for (int x = -r; x <= r; x += step) {
            // спутники - неровные глыбы
            float edge = moon ? 0.82f + 0.30f * smooth((float) Math.atan2(y, x) * 1.4f + 9, seed, 3) : 1, d = (float) Math.sqrt(x * x + y * y) / (r * edge + 0.4f);
            if (d > 1) continue;
            float z = (float) Math.sqrt(1 - d * d), lon = (x / (float) r) * 2.6f + t * 0.012f, lat = y / (float) r * 2.6f;
            float land = giant ? 0.5f + 0.5f * Mth.sin(lat * 5 + smooth(lon * 2, lat * 2, seed) * 2.2f) : smooth(lon * 1.8f + seed, lat * 1.8f + 5, seed) * 0.65f + smooth(lon * 4 + seed, lat * 4, seed + 1) * 0.35f;
            int tone = mix(body.dark, body.light, land);
            if (mars && r > 5) {
                if (land < 0.26f + 0.24f * green && green > 0.3f) tone = 0xFF2C68B8;
                else if (green > 0.45f && smooth(lon * 3, lat * 3, 8) < (green - 0.45f) * 1.7f) tone = mix(0xFF2E6A2C, 0xFF7CB04A, land);
                if (Math.abs(lat) > 2.2f + 0.25f * green) tone = 0xFFECF4FA;
            }
            float light = sun ? 1.1f : Mth.clamp(0.20f + 0.95f * (z * 0.55f + (x * lx + y * ly) / r * 0.75f), 0.10f, 1.1f);
            g.fill(cx + x, cy + y, cx + x + step, cy + y + step, mix(0xFF04050A, tone, Math.min(1, light)));
        }
        // обломки Земли и кольца Сатурна
        if (body.name.equals("earth")) for (int k = 0; k < 14; k++) {
            double a = k * 0.9 + t * 0.01, far = r + 2 + k % 5;
            g.fill(cx + (int) (Math.cos(a) * far), cy + (int) (Math.sin(a) * far * 0.6), cx + (int) (Math.cos(a) * far) + 1, cy + (int) (Math.sin(a) * far * 0.6) + 1, k % 3 == 0 ? 0xFFE8793A : 0xFF6A5A54);
        }
        if (body.name.equals("saturn")) for (int k = 0; k < 70; k++) {
            double a = k * Math.PI * 2 / 70;
            int rx = (int) (Math.cos(a) * r * 1.9), ry = (int) (Math.sin(a) * r * 0.55);
            if (ry > 0 || Math.abs(rx) > r) g.fill(cx + rx, cy + ry, cx + rx + 1, cy + ry + 1, 0xFFCDB684);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long clock = System.nanoTime();
        zoom = Math.min(1, zoom + (last == 0 ? 0 : (clock - last) / 0.45e9f));
        last = clock;
        int[] v = state.values();
        float t = time();
        // космос
        g.fillGradient(0, 0, width, height, 0xFF05060E, 0xFF0B0A18);
        for (int k = 0; k < 150; k++) {
            float tw = 0.55f + 0.45f * Mth.sin(t * 0.05f + k * 1.7f);
            g.fill((int) (rnd(k, 1, 2) * width), (int) (rnd(k, 2, 2) * height), (int) (rnd(k, 1, 2) * width) + 1, (int) (rnd(k, 2, 2) * height) + 1, (int) (190 * tw * (0.3f + 0.7f * rnd(k, 3, 2))) << 24 | (k % 5 == 0 ? 0xFFD8B0 : 0xDCE8FF));
        }
        map(g, mouseX, mouseY, t);
        side(g, v, t);
        card(g, v);
        view.setMessage(Component.translatable(wide ? "pocketsun.flight.near" : "pocketsun.flight.system"));
    }

    private void map(GuiGraphics g, int mouseX, int mouseY, float t) {
        Body[] all = bodies();
        float rx = (width - SIDE) * 0.46f, ry = (height - 100) * 0.46f, open = 1 - (1 - zoom) * (1 - zoom);
        for (int i = 0; i < all.length; i++) {
            if (all[i].orbit == 0) continue;
            int n = (int) (60 + 130 * all[i].orbit), tone = i == chosen ? 0xC07CE8FF : 0x506C7A98;
            for (int k = 0; k < n; k++) {
                double a = k * Math.PI * 2 / n;
                int px = midX() + (int) (Math.cos(a) * rx * all[i].orbit * open), py = midY() + (int) (Math.sin(a) * ry * all[i].orbit * open);
                g.fill(px, py, px + 1, py + 1, tone);
            }
        }
        // свет приходит от солнца в центре, а у Марса - слева сверху
        float sx = wide ? midX() : midX() - 400, sy = wide ? midY() : midY() - 260;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < all.length; i++) {
            float[] p = at(all[i]);
            if ((p[1] >= midY()) != (pass == 1) && all[i].orbit > 0 || all[i].orbit == 0 && pass == 1) continue;
            int r = Math.max(2, Math.round(all[i].size * (0.4f + 0.6f * open)));
            if (all[i].name.equals("sun")) for (int k = 5; k > 0; k--) g.fill((int) p[0] - r - k * 2, (int) p[1] - r - k * 2, (int) p[0] + r + k * 2, (int) p[1] + r + k * 2, 0x0CFFB040);
            ball(g, all[i], p[0], p[1], r, sx, sy);
            boolean hot = Math.hypot(mouseX - p[0], mouseY - p[1]) < r + 7 && mouseX > SIDE;
            if (i == chosen || hot) {
                // уголки прицела медленно вращаются
                for (int k = 0; k < 4; k++) for (int q = -3; q <= 3; q++) {
                    double a = k * Math.PI / 2 + t * 0.03 + q * 0.09;
                    int qx = (int) (p[0] + Math.cos(a) * (r + 6)), qy = (int) (p[1] + Math.sin(a) * (r + 6));
                    g.fill(qx, qy, qx + 1, qy + 1, i == chosen ? 0xFF7CE8FF : 0xA0FFFFFF);
                }
            }
            if (i == chosen || hot || !wide) {
                Component name = Component.translatable("pocketsun.body." + all[i].name);
                g.drawString(font, name, (int) p[0] - font.width(name) / 2, (int) p[1] + r + 5, i == chosen ? 0xFFBFF4FF : 0xFFB4B2BE, true);
            }
            // метка: ракета здесь
            boolean here = all[i].place == state.values()[1] || wide && all[i].name.equals("mars");
            if (here && (int) (t / 8) % 3 != 0) {
                int hx = (int) p[0], hy = (int) p[1] - r - 8;
                for (int k = 0; k < 4; k++) g.fill(hx - 3 + k, hy + k, hx + 4 - k, hy + k + 1, 0xFF58FF8C);
            }
        }
    }

    private void side(GuiGraphics g, int[] v, float t) {
        MarsUi.panel(g, 4, 4, SIDE - 4, height - 8);
        g.drawString(font, title, 12, 11, 0xFFE4E4EA, false);
        g.drawString(font, Component.translatable("pocketsun.flight.tier", tier()), 12, 24, 0xFFF8B456, false);
        g.drawString(font, Component.translatable("pocketsun.flight.here", Component.translatable("pocketsun.body." + dev.holyalt.pocketsun.mars.Space.NAMES.get(v[1]))), 12, 35, 0xFF93B6D0, false);
        int place = chosen < 0 ? -1 : bodies()[chosen].place, cost = place >= 0 && place != v[1] ? Flight.spend(v[1], place) : 0;
        String[] names = {"air", "food", "fuel"};
        int[][] tones = {{0xFF3C8CD0, 0xFF9CD8FF}, {0xFFB07A2C, 0xFFF4CC78}, {0xFFC0502C, 0xFFFFA468}};
        for (int i = 0; i < 3; i++) {
            int y = 52 + i * 38, have = v[2 + i];
            g.drawString(font, Component.translatable("pocketsun.flight." + names[i]), 12, y, 0xFF8B8994, false);
            String text = have / 10 + "%";
            g.drawString(font, text, 12, y + 11, have < 300 ? 0xFFFF7A5C : 0xFFE4E4EA, false);
            MarsUi.box(g, 12, y + 22, SIDE - 26, 9);
            int w = SIDE - 30, full = Math.round(w * MenuMotion.smooth("ship" + i, have / 1000f, 0.9f)), left = Math.round(w * Math.max(0, have - cost) / 1000f);
            g.fill(14, y + 24, 14 + full, y + 29, tones[i][0]);
            g.fill(14, y + 24, 14 + full, y + 25, tones[i][1]);
            // часть, которую заберёт полёт, мигает
            if (cost > 0 && full > left) g.fill(14 + left, y + 24, 14 + full, y + 29, (int) (t / 6) % 2 == 0 ? 0xFFFF5040 : 0xFF6A1C18);
            fill[i].active = have < 1000;
        }
        int y = 170;
        for (FormattedCharSequence row : font.split(Component.translatable(tier() == 2 ? "pocketsun.flight.fill2" : "pocketsun.flight.fill"), SIDE - 22)) {
            if (y > height - 20) break;
            g.drawString(font, row, 12, y, 0xFF6A7480, false);
            y += 9;
        }
    }

    private void card(GuiGraphics g, int[] v) {
        int x = SIDE + 4, y = height - 70, w = width - SIDE - 8;
        MarsUi.panel(g, x, y, w, 66);
        fly.active = false;
        if (chosen < 0) {
            int ty = y + 10;
            for (FormattedCharSequence row : font.split(Component.translatable(tier() == 2 ? "pocketsun.flight.pick2" : "pocketsun.flight.pick"), w - 24)) {
                g.drawString(font, row, x + 12, ty, 0xFF93B6D0, false);
                ty += 10;
            }
            return;
        }
        Body body = bodies()[chosen];
        g.drawString(font, Component.translatable("pocketsun.body." + body.name), x + 12, y + 9, 0xFFF8B456, false);
        Component note;
        int tone = 0xFFFF7A5C;
        int[] supply = {v[2], v[3], v[4]};
        int low = Math.min(supply[0], Math.min(supply[1], supply[2]));
        if (body.place == v[1]) {
            note = Component.translatable("pocketsun.flight.already");
            tone = 0xFF58FF8C;
        } else if (body.place >= 0) {
            int spend = Flight.spend(v[1], body.place), need = Flight.need(v[1], body.place);
            if (low < need) note = Component.translatable("pocketsun.flight.need", need / 10);
            else {
                note = Component.translatable("pocketsun.flight.cost", spend / 10);
                tone = 0xFFFFD27A;
                fly.active = true;
            }
        } else if (body.tier == 0) note = Component.translatable("pocketsun.flight.never." + body.name);
        else if (body.tier > tier()) note = Component.translatable("pocketsun.flight.locked", body.tier);
        else note = Component.translatable("pocketsun.flight.later");
        int ty = y + 21;
        for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.body." + body.name + ".about"), w - 116)) {
            if (ty > y + 42) break;
            g.drawString(font, row, x + 12, ty, 0xFFB4B2BE, false);
            ty += 10;
        }
        g.drawString(font, font.plainSubstrByWidth(note.getString(), w - 116), x + 12, y + 52, tone, false);
    }
}
