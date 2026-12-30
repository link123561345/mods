package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Flight;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Space;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Пульт ракеты: слева запасы, вокруг космос. Карта показывает либо планету, у которой стоит ракета, либо всю систему. */
public class StarMapScreen extends Screen {
    /** Тело на карте: имя, вид в шейдере, радиус орбиты, размер, скорость, какая ракета долетит (0 - никакая), номер места посадки. */
    private record Body(String name, int kind, float orbit, float size, float speed, int tier, int place) {
    }

    /** Орбита пояса астероидов: её рисует шейдер россыпью точек, а не линией. */
    private static final float RING = 0.440f, OUTER = 0.930f;
    private static final Body[] MARS = {new Body("mars", 4, 0, 0.38f, 0, 1, 0), new Body("phobos", 9, 0.60f, 0.078f, 0.9f, 1, 1), new Body("deimos", 10, 0.97f, 0.056f, 0.35f, 1, 2)};
    private static final Body[] VENUS = {new Body("venus", 2, 0, 0.39f, 0, 2, Flight.VENUS)};
    private static final Body[] MERCURY = {new Body("mercury", 1, 0, 0.34f, 0, 3, Flight.MERCURY)};
    private static final Body[] BELT = {new Body("belt", 9, 0, 0.17f, 0, 4, Flight.BELT), new Body("ceres", 11, 0.66f, 0.30f, 0.10f, 4, Flight.CERES)},
            JUPITER = {new Body("jupiter", 5, 0, 0.30f, 0, 4, Flight.JUPITER), new Body("io", 12, 0.44f, 0.052f, 1.6f, 4, Flight.IO), new Body("europa", 13, 0.60f, 0.046f, 0.9f, 4, Flight.EUROPA), new Body("ganymede", 14, 0.79f, 0.072f, 0.5f, 4, Flight.GANYMEDE), new Body("callisto", 15, 1.0f, 0.066f, 0.26f, 4, Flight.CALLISTO)};
    private static final Body[] SATURN = {new Body("saturn", 6, 0, 0.23f, 0, 5, Flight.SATURN), new Body("rhea", 17, 0.60f, 0.050f, 1.0f, 5, Flight.RHEA), new Body("titan", 16, 0.80f, 0.080f, 0.55f, 5, Flight.TITAN), new Body("iapetus", 18, 1.0f, 0.048f, 0.22f, 5, Flight.IAPETUS), new Body("enceladus", 20, 0.46f, 0.034f, 1.5f, 5, Flight.ENCELADUS)};
    private static final Body[] URANUS = {new Body("uranus", 7, 0, 0.30f, 0, 6, Flight.URANUS), new Body("miranda", 30, 0.56f, 0.050f, 1.2f, 6, Flight.MIRANDA), new Body("titania", 33, 0.92f, 0.072f, 0.45f, 6, Flight.TITANIA)};
    private static final Body[] NEPTUNE = {new Body("neptune", 8, 0, 0.30f, 0, 7, Flight.NEPTUNE), new Body("proteus", 36, 0.56f, 0.046f, 1.1f, 7, Flight.PROTEUS), new Body("triton", 35, 0.92f, 0.082f, -0.5f, 7, Flight.TRITON)};
    private static final Body[] PLUTO = {new Body("pluto", 42, 0, 0.30f, 0, 8, Flight.PLUTO), new Body("charon", 43, 0.62f, 0.150f, 0.6f, 8, Flight.CHARON)}, HAUMEA = {new Body("haumea", 44, 0, 0.32f, 0, 8, Flight.HAUMEA)}, MAKEMAKE = {new Body("makemake", 45, 0, 0.32f, 0, 8, Flight.MAKEMAKE)}, ERIS = {new Body("eris", 46, 0, 0.32f, 0, 8, Flight.ERIS)};
    /** Разрушенная Земля вблизи и станция над ней. */
    private static final Body[] EARTH = {new Body("earth", 3, 0, 0.40f, 0, 0, -1), new Body("station", 50, 0.62f, 0.100f, 0.7f, 4, Flight.STATION)};
    /** Обзорные карты по номеру системы. */
    private static final String[] HOSTS = {"mars", "belt", "jupiter", "saturn", "uranus", "neptune", "kuiper"};
    private static final Body[] SYSTEM = {new Body("sun", 0, 0, 0.068f, 0, 0, -1), new Body("mercury", 1, 0.150f, 0.018f, 2.0f, 3, Flight.MERCURY), new Body("venus", 2, 0.224f, 0.030f, 1.4f, 2, Flight.VENUS), new Body("earth", 3, 0.300f, 0.030f, 1.1f, 0, -1),
            new Body("mars", 4, 0.374f, 0.027f, 0.85f, 1, 0), new Body("belt", 9, RING, 0.014f, 0.62f, 4, Flight.BELT), new Body("ceres", 11, RING, 0.018f, 0.62f, 4, Flight.CERES), new Body("jupiter", 5, 0.530f, 0.062f, 0.45f, 4, Flight.JUPITER), new Body("saturn", 6, 0.648f, 0.046f, 0.32f, 5, Flight.SATURN), new Body("uranus", 7, 0.744f, 0.034f, 0.22f, 6, Flight.URANUS), new Body("neptune", 8, 0.836f, 0.034f, 0.17f, 7, Flight.NEPTUNE),
            new Body("pluto", 42, OUTER, 0.026f, 0.10f, 8, Flight.PLUTO), new Body("haumea", 44, OUTER, 0.024f, 0.10f, 8, Flight.HAUMEA), new Body("makemake", 45, OUTER, 0.022f, 0.10f, 8, Flight.MAKEMAKE), new Body("eris", 46, OUTER + 0.055f, 0.024f, 0.07f, 8, Flight.ERIS), new Body("station", 50, 0.300f, 0.013f, 1.1f, 4, Flight.STATION)};
    private static final Body[] EMPTY = Arrays.copyOf(SYSTEM, SYSTEM.length - 1);
    private static final int SIDE = 130, CARD = 64;
    private static final int[] TONES = {0xFF58C8FF, 0xFFFFC45C, 0xFFFF7A48};
    private static final String[] SUPPLY = {"air", "food", "fuel"};
    private MarsNetwork.ShipState state;
    private boolean wide;
    private int chosen = -1, age;
    private float zoom = 0.12f, mark, lookX, lookY;
    private long last;
    private Glass.Button fly, view;
    private final Glass.Button[] fill = new Glass.Button[3];
    private final ScaledScene scene = new ScaledScene();

    private StarMapScreen(MarsNetwork.ShipState state) {
        super(Component.translatable("block.pocketsun.flight_console"));
        this.state = state;
        wide = tier() > 1 && state.values()[1] == 0;
    }

    public static void accept(MarsNetwork.ShipState state) {
        Minecraft mc = Minecraft.getInstance();
        int[] v = state.values();
        Voyage.remember(v[1], v[0], v[5] / 1000f);
        if (mc.screen instanceof StarMapScreen screen) screen.state = state;
        else if (state.open()) mc.setScreen(new StarMapScreen(state));
    }

    private int tier() {
        return dev.holyalt.pocketsun.mars.Rocket.tier(state.values()[0]);
    }

    private int here() {
        return state.values()[1];
    }

    private Body[] bodies() {
        // станции нет на карте, пока её не запустили
        return wide ? state.values().length > 8 && state.values()[8] != 0 ? SYSTEM : EMPTY : here() == Flight.STATION ? EARTH : here() == Flight.VENUS ? VENUS : here() == Flight.MERCURY ? MERCURY : here() == Flight.HAUMEA ? HAUMEA : here() == Flight.MAKEMAKE ? MAKEMAKE : here() == Flight.ERIS ? ERIS : new Body[][]{MARS, BELT, JUPITER, SATURN, URANUS, NEPTUNE, PLUTO}[Flight.system(here())];
    }

    // ------------------------------------------------------------------ раскладка

    /** Высота одного прибора. */
    private int step() {
        return Mth.clamp((height - 12 - 44 - 30) / 3, 38, 56);
    }

    private int gauge(int i) {
        return 50 + i * step();
    }

    @Override
    protected void init() {
        for (int i = 0; i < 3; i++) {
            int kind = i;
            fill[i] = addRenderableWidget(new Glass.Button(SIDE - 28, gauge(i) + step() / 2 - 12, 20, 16, Component.literal("+"), TONES[i], () -> PacketDistributor.sendToServer(new MarsNetwork.Action(10 + kind))));
        }
        fly = addRenderableWidget(new Glass.Button(width - 100, height - CARD + 3, 84, 19, Component.translatable("pocketsun.flight.go"), 0xFFFF9A48, () -> {
            int place = chosen < 0 ? -1 : bodies()[chosen].place;
            if (place < 0) return;
            onClose();
            PacketDistributor.sendToServer(new MarsNetwork.Action(20 + place));
        }));
        view = addRenderableWidget(new Glass.Button(width - 142, 10, 132, 18, Component.empty(), 0xFF58C8FF, () -> turn(!wide)));
    }

    private void turn(boolean to) {
        if (wide == to) return;
        wide = to;
        zoom = 0.12f;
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
    public void removed() {
        scene.close();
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

    private float midX() {
        return SIDE + 6 + (width - SIDE - 6) / 2f;
    }

    private float midY() {
        return 18 + (height - CARD - 26) / 2f;
    }

    private float flat() {
        return wide ? 0.46f : 0.36f;
    }

    /** Большая полуось самой дальней орбиты в точках интерфейса. */
    private float reach() {
        return Math.min((width - SIDE) * 0.47f, (height - CARD - 26) * 0.485f / flat());
    }

    private float open() {
        return 1 - (1 - zoom) * (1 - zoom) * (1 - zoom);
    }

    private float radius(Body body) {
        return body.size * (wide ? reach() * 1.12f : (height - CARD - 10) * 0.92f) * (0.55f + 0.45f * open());
    }

    /** Где тело сейчас на экране. */
    private float[] at(Body body) {
        if (body.kind == 50 && wide) {
            // станция кружит вокруг Земли, а не вокруг Солнца
            for (Body earth : SYSTEM) if (earth.name.equals("earth")) {
                float[] e = at(earth);
                double b = time() * 0.02;
                float far = radius(earth) + 9;
                return new float[]{e[0] + (float) Math.cos(b) * far, e[1] + (float) Math.sin(b) * far * 0.55f};
            }
        }
        double a = time() * 0.006 * body.speed + body.orbit * 23 + (body.kind == 11 && wide ? 2.4 : 0) + (body.kind > 42 && wide ? (body.kind - 42) * 1.45 : 0) + (wide ? 0 : 1.2);
        return new float[]{midX() + (float) Math.cos(a) * reach() * body.orbit * open(), midY() + (float) Math.sin(a) * reach() * flat() * body.orbit * open()};
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int best = under(mouseX, mouseY);
        if (best < 0) return false;
        // повторный щелчок по планете с ракетой приближает её
        if (wide && best == chosen && home(bodies()[best])) turn(false);
        else {
            chosen = best;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5f));
        }
        return true;
    }

    /** На карте системы: это планета, у которой стоит ракета, даже если сама ракета на её спутнике. */
    private boolean home(Body body) {
        if (body.place == here()) return true;
        int system = Flight.system(here());
        return here() == Flight.STATION ? false : system == 0 ? body.name.equals("mars") && here() < 3 : system == 1 ? Flight.asteroid(body.place) : system == Flight.KUIPER ? here() == Flight.CHARON && body.place == Flight.PLUTO : body.name.equals(HOSTS[system]);
    }

    private int under(double mouseX, double mouseY) {
        Body[] all = bodies();
        int best = -1;
        double near = 1e9;
        if (mouseX < SIDE + 6 || mouseY > height - CARD - 4) return -1;
        for (int i = 0; i < all.length; i++) {
            float[] p = at(all[i]);
            double d = Math.hypot(mouseX - p[0], mouseY - p[1]), r = radius(all[i]);
            if (d < r + 7 && d / r < near) {
                near = d / r;
                best = i;
            }
        }
        return best;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        turn(dy < 0);
        return true;
    }

    // ------------------------------------------------------------------ рисунок

    private float sceneX(float x) {
        return (x / width * 2 - 1) * width / height;
    }

    private float sceneY(float y) {
        return 1 - y / height * 2;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long clock = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (clock - last) / 1e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = clock;
        zoom = Math.min(1, zoom + dt / 0.8f);
        mark += ((chosen >= 0 ? 1 : 0) - mark) * Math.min(1, dt * 8);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        scene.measure(dt);
        g.fill(0, 0, width, height, 0xFF05060E);
        g.flush();
        map();
        Body[] all = bodies();
        int hot = under(mouseX, mouseY);
        float t = time();
        List<float[]> taken = new ArrayList<>();
        // подписи: сначала важные, остальные только там, где для них есть место
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < all.length; i++) {
            float[] p = at(all[i]);
            float r = radius(all[i]);
            boolean stands = wide ? home(all[i]) && !(Flight.asteroid(here()) && all[i].place != here()) : all[i].place == here(), first = i == chosen || i == hot || !wide;
            if (pass == 0 && stands) {
                // метка ракеты
                Glass.glow(g, p[0], p[1] - r - 7, 7 + 2 * Mth.sin(t * 0.15f), 0xE07CF0A8);
                Glass.glow(g, p[0], p[1] - r - 7, 2.6f, 0xFFFFFFFF);
            }
            if (first == (pass == 1) || zoom < 1 && !first || all[i].kind == 0 && !first) continue;
            Component name = Glass.small(Component.translatable("pocketsun.body." + all[i].name));
            float half = font.width(name) / 2f + 2, top = p[1] + r + 4;
            boolean busy = false;
            if (!first) {
                for (float[] o : taken) busy |= Math.abs(o[0] - p[0]) < o[1] + half && Math.abs(o[2] - top) < 9;
                for (int k = 0; k < all.length && !busy; k++) {
                    float[] q = at(all[k]);
                    busy = k != i && Math.abs(q[0] - p[0]) < half + radius(all[k]) && Math.abs(q[1] - top - 4) < radius(all[k]) + 4;
                }
            }
            if (busy) continue;
            taken.add(new float[]{p[0], half, top});
            // тёмная подложка: подпись читается и на фоне Солнца
            for (int s = 0; s < 4; s++) Glass.centre(g, name, p[0] + (s % 2 == 0 ? 0.7f : -0.7f), top + (s < 2 ? 0.7f : -0.7f), 0x90000000);
            Glass.centre(g, name, p[0], top, i == chosen ? 0xFFBFF0FF : i == hot ? 0xFFFFFFFF : stands ? 0xFFA8E8C0 : 0xC0B8CCDC);
        }
        side(g, t);
        card(g);
        view.setMessage(Component.translatable(wide ? here() == Flight.VENUS ? "pocketsun.flight.near.venus" : here() == Flight.STATION ? "pocketsun.body.earth" : here() == Flight.MERCURY ? "pocketsun.body.mercury" : here() >= Flight.BELT ? "pocketsun.flight.near." + HOSTS[Flight.system(here())] : "pocketsun.flight.near" : "pocketsun.flight.system"));
    }

    private void map() {
        var shader = SunShaders.starMap;
        if (shader == null) return;
        Body[] all = bodies();
        float aspect = width / (float) Math.max(1, height), unit = 2f / height;
        // дальние рисуются раньше ближних, солнце - между ними
        Integer[] order = new Integer[all.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingDouble(i -> at(all[i])[1]));
        for (int k = 0; k < 16; k++) {
            if (k < order.length) {
                Body body = all[order[k]];
                float[] p = at(body);
                shader.safeGetUniform("Body" + k).set(sceneX(p[0]), sceneY(p[1]), radius(body) * unit, (float) body.kind);
            } else shader.safeGetUniform("Body" + k).set(0f, 0f, 0f, 0f);
        }
        float[] orbits = new float[8];
        int line = -1;
        for (int i = 0, n = 0; i < all.length; i++) if (all[i].orbit > 0 && !(wide && all[i].kind == 50) && all[i].orbit != RING && !(wide && all[i].orbit >= OUTER)) {
            if (i == chosen) line = n;
            orbits[n++] = all[i].orbit * reach() * open() * unit;
        }
        shader.safeGetUniform("OrbA").set(orbits[0], orbits[1], orbits[2], orbits[3]);
        shader.safeGetUniform("OrbB").set(orbits[4], orbits[5], orbits[6], orbits[7]);
        boolean picked = chosen >= 0 && (all[chosen].name.equals("belt") || all[chosen].name.equals("ceres"));
        shader.safeGetUniform("Belt").set(wide ? (RING - 0.026f) * reach() * open() * unit : 0f, (RING + 0.026f) * reach() * open() * unit, picked ? 1f : 0f, 0f);
        shader.safeGetUniform("Kuiper").set(wide ? (OUTER - 0.045f) * reach() * open() * unit : 0f, (OUTER + 0.070f) * reach() * open() * unit, wide && chosen >= 0 && all[chosen].place >= Flight.PLUTO && all[chosen].place != Flight.STATION ? 1f : 0f, 0f);
        shader.safeGetUniform("Core").set(sceneX(midX()), sceneY(midY()), flat(), (float) line);
        shader.safeGetUniform("Star").set(sceneX(midX()), sceneY(midY()), wide ? 1f : 0f, here() >= Flight.VENUS && !wide ? 0f : terra());
        if (chosen >= 0) {
            float[] p = at(all[chosen]);
            shader.safeGetUniform("Pick").set(sceneX(p[0]), sceneY(p[1]), (radius(all[chosen]) * 1.18f + 6) * unit, mark);
            Body from = null;
            for (Body body : all) if (wide ? home(body) : body.place == here()) from = body;
            if (from != null && from != all[chosen] && Flight.route(here(), all[chosen].place, state.values()[0]) && all[chosen].place >= 0) {
                float[] s = at(from);
                shader.safeGetUniform("Path").set(sceneX(s[0]), sceneY(s[1]), sceneX(p[0]), sceneY(p[1]));
            } else shader.safeGetUniform("Path").set(-99f, 0f, 0f, 0f);
        } else {
            shader.safeGetUniform("Pick").set(0f, 0f, 0f, 0f);
            shader.safeGetUniform("Path").set(-99f, 0f, 0f, 0f);
        }
        scene.draw(shader, width, height, (System.currentTimeMillis() % 1000000) / 1000f, lookX, lookY);
    }

    private float terra() {
        return state.values()[5] / 1000f;
    }

    private void side(GuiGraphics g, float t) {
        int[] v = state.values();
        Glass.panel(g, 6, 6, SIDE - 6, height - 12, 9, 0.25f);
        Glass.write(g, Glass.text(title), 16, 13, Glass.WHITE);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.flight.tier", tier())), 16, 25, tier() == 9 ? 0xFFFFD8B8 : tier() == 8 ? 0xFF8CA8FF : tier() == 7 ? 0xFF7CF0FF : tier() == 6 ? 0xFFFFE27A : tier() == 5 ? 0xFF90FFE8 : tier() == 4 ? 0xFFFFF0A0 : tier() == 3 ? 0xFFFFB060 : tier() == 2 ? 0xFFE8A8FF : Glass.AMBER);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.flight.here", Component.translatable("pocketsun.body." + Space.NAMES.get(v[1])))), 16, 35, Glass.DIM);
        int place = chosen < 0 ? -1 : bodies()[chosen].place, cost = place >= 0 && Flight.route(v[1], place, v[0]) ? Flight.spend(v[1], place, v[0]) : 0;
        int step = step(), size = Math.min(step - 4, 46);
        for (int i = 0; i < 3; i++) {
            int y = gauge(i), have = v[2 + i];
            float now = MenuMotion.smooth("ship" + i, have / 1000f, 0.9f);
            boolean low = have < Math.max(300, cost);
            Glass.ring(g, 13, y, size, Math.max(3.4f, size * 0.10f), now, Math.min(now, cost / 1000f), low ? 0xFFFF6048 : TONES[i]);
            Component number = Glass.text(have / 10 + "%");
            Glass.centre(g, number, 13 + size / 2f, y + size / 2f - 4.5f, low ? Glass.RED : Glass.WHITE);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.flight." + SUPPLY[i])), 18 + size, y + size / 2f + 9, Glass.DIM);
            fill[i].active = have < 1000;
        }
        Glass.block(g, Glass.small(Component.translatable(tier() >= 8 ? "pocketsun.flight.fill8" : tier() >= 7 ? "pocketsun.flight.fill7" : tier() >= 4 ? "pocketsun.flight.fill4" : tier() == 3 ? "pocketsun.flight.fill3" : tier() == 2 ? "pocketsun.flight.fill2" : "pocketsun.flight.fill")), 16, gauge(3) + 2, SIDE - 26, 8, height - 18, 0xFF6C8294);
    }

    private void card(GuiGraphics g) {
        int[] v = state.values();
        int x = SIDE + 6, y = height - CARD - 4, w = width - SIDE - 12;
        Glass.panel(g, x, y, w, CARD - 2, 9, chosen >= 0 ? 0.35f * mark + 0.15f : 0.15f);
        fly.active = false;
        fly.visible = chosen >= 0;
        if (chosen < 0) {
            Glass.block(g, Glass.text(Component.translatable(tier() >= 4 ? tier() >= 8 ? "pocketsun.flight.pick9" : tier() >= 7 ? "pocketsun.flight.pick8" : here() >= Flight.URANUS ? "pocketsun.flight.pick7" : here() >= Flight.SATURN ? "pocketsun.flight.pick6" : Flight.orbit(here()) || here() == Flight.JUPITER ? "pocketsun.flight.pick5" : "pocketsun.flight.pick4" : tier() == 3 ? "pocketsun.flight.pick3" : tier() == 2 ? "pocketsun.flight.pick2" : "pocketsun.flight.pick")), x + 14, y + 13, w - 28, 11, y + CARD - 14, Glass.DIM);
            return;
        }
        Body body = bodies()[chosen];
        Glass.write(g, Glass.title(Component.translatable("pocketsun.body." + body.name)), x + 14, y + 11, Glass.AMBER);
        String key;
        Object host = Component.translatable("pocketsun.body." + HOSTS[body.place < 0 ? 0 : Flight.system(body.place)]);
        int tone = Glass.RED, number = 0, low = Math.min(v[2], Math.min(v[3], v[4]));
        if (body.place == v[1]) {
            key = "pocketsun.flight.already";
            tone = Glass.GREEN;
        } else if (body.kind == 50 && !Flight.route(v[1], body.place, v[0])) key = "pocketsun.flight.tostation";
        else if (body.name.equals("mercury") && !Flight.route(v[1], body.place, v[0])) key = v[1] == Flight.VENUS ? "pocketsun.flight.third" : "pocketsun.flight.viavenus";
        else if (body.place >= Flight.SATURN && tier() < Flight.system(body.place) + 2) {
            key = "pocketsun.flight.locked";
            number = Flight.system(body.place) + 2;
        } else if (body.place >= Flight.SATURN && !Flight.route(v[1], body.place, v[0])) key = Flight.ringed(body.place) ? "pocketsun.flight.viahost" : body.place == Flight.SATURN && v[1] < Flight.SATURN ? "pocketsun.flight.fromjovian" : "pocketsun.flight.fromgiant";
        else if (Flight.orbit(body.place) && !Flight.route(v[1], body.place, v[0])) key = "pocketsun.flight.viajupiter";
        else if (body.place == Flight.JUPITER && !Flight.route(v[1], body.place, v[0])) {
            key = tier() < 4 ? "pocketsun.flight.locked" : "pocketsun.flight.viabelt";
            number = 4;
        } else if (body.place == Flight.JUPITER && v.length > 7 && v[7] == 0) key = "pocketsun.flight.noshield";
        else if (body.tier == 0) key = "pocketsun.flight.never." + body.name;
        else if (body.place < 0 || body.tier > tier()) {
            key = body.place < 0 ? "pocketsun.flight.later" : "pocketsun.flight.locked";
            number = body.tier;
        } else if (!Flight.route(v[1], body.place, v[0])) key = v[1] >= Flight.URANUS ? "pocketsun.flight.frombeyond" : v[1] >= Flight.SATURN ? "pocketsun.flight.fromsaturn" : v[1] == Flight.MERCURY ? "pocketsun.flight.frommercury" : Flight.orbit(v[1]) ? "pocketsun.flight.frommoon" : v[1] == Flight.JUPITER ? "pocketsun.flight.fromjupiter" : Flight.asteroid(v[1]) ? "pocketsun.flight.frombelt" : "pocketsun.flight.viamars";
        else {
            int need = Flight.need(v[1], body.place, v[0]);
            key = low < need ? "pocketsun.flight.need" : "pocketsun.flight.cost";
            number = (low < need ? need : Flight.spend(v[1], body.place, v[0])) / 10;
            tone = low < need ? Glass.RED : 0xFFFFDCA0;
            fly.active = low >= need;
        }
        Glass.block(g, Glass.small(Component.translatable("pocketsun.body." + body.name + ".about")), x + 14, y + 29, w - 28, 9, y + 38, 0xFFB4C4D2);
        Component line = key.equals("pocketsun.flight.viahost") ? Component.translatable(key, host) : Component.translatable(key, number), big = Glass.text(line);
        Glass.write(g, font.width(big) > w - 24 ? Glass.small(line) : big, x + 14, y + 48, tone);
    }
}
