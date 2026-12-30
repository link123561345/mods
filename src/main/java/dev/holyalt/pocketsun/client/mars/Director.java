package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.mars.Flight;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsMobs;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Rocket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Короткие сцены на Марсе: сборка ракеты, пробуждение стража, облёт подземелья. Esc или пробел пропускают. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class Director {
    /** Деталь ракеты в полёте: откуда, когда вылетает и как повёрнута в начале. */
    private record Part(BlockPos to, Vec3 from, int start, float spin, float tilt, BlockState state) {
    }

    private static final int FLY = 24;
    private static MarsNetwork.Cut scene;
    private static Marker camera;
    private static boolean hidden;
    private static int time, length;
    private static double angle;
    /** Облёт ждёт, пока вокруг прогрузятся чанки. */
    private static MarsNetwork.Cut later;
    private static int patience;
    private static Vec3 center = Vec3.ZERO;

    // детали и печати живут отдельно от камеры: их видят и те, кто пропустил сцену
    private static final List<Part> parts = new ArrayList<>();
    private static int flying;
    private static final Map<BlockPos, Integer> seals = new HashMap<>();

    /** Идёт ли любая сцена: сервер на это время делает игрока бессмертным. */
    @SubscribeEvent
    public static void safe(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null || mc.player.tickCount % 10 != 0) return;
        if (running() || LandingScene.running() || Voyage.running() || mc.screen instanceof Beyond || mc.screen instanceof dev.holyalt.pocketsun.client.FinaleScreen) net.neoforged.neoforge.network.PacketDistributor.sendToServer(new MarsNetwork.Action(9));
    }

    public static boolean running() {
        return scene != null;
    }

    public static void play(MarsNetwork.Cut cut) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (cut.kind() == 4) {
            seals.put(cut.pos().immutable(), 0);
            return;
        }
        if (cut.kind() == 1) launch(mc, cut);
        if (cut.kind() == 11) {
            VenusClient.erupt(cut.pos(), cut.a());
            return;
        }
        if (cut.kind() == 12) {
            OutpostClient.launch();
            return;
        }
        if (cut.kind() == 13) {
            RebirthScreen.open();
            return;
        }
        if (cut.kind() == 9) {
            Beyond.expect(cut.a());
            return;
        }
        boolean flight = cut.kind() == 7 || cut.kind() == 8;
        if (flight) {
            fly(mc, cut);
            return;
        }
        if (!PocketSun.SCENES.get() || running() || LandingScene.running() || mc.player.isSpectator() || cut.kind() == 1 && !mc.player.blockPosition().closerThan(cut.pos(), 40)) return;
        if (cut.kind() == 3 && !loaded(mc, cut)) {
            if (later != cut) patience = 200;
            later = cut;
            return;
        }
        later = null;
        scene = cut;
        time = 0;
        length = cut.kind() == 1 ? Rocket.BUILD + 34 : cut.kind() == 2 ? MarsMobs.Sentinel.WAKE + 16 : cut.kind() == 5 ? 150 : cut.kind() == 6 ? 190 : cut.kind() == 10 ? dev.holyalt.pocketsun.mars.Awake.SCENE - 6 : 120;
        center = Vec3.atBottomCenterOf(cut.pos());
        if (cut.kind() == 3) center = new Vec3(center.x, mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, cut.pos().getX(), cut.pos().getZ()), center.z);
        angle = Math.atan2(mc.player.getZ() - center.z, mc.player.getX() - center.x);
        if (cut.kind() == 1) angle = 0.75 + Shots.pick(new double[]{0, 0.5, -0.5, 1, -1, 3.2, 3.8, -1.6}, a -> new Vec3[]{Shots.around(center, 0.75 + a, 18, 2.5), center.add(0, 5, 0), Shots.around(center, 1.5 + a, 16.5, 7.5), center.add(0, 8, 0), Shots.around(center, 2.25 + a, 15, 12.5), center.add(0, 13, 0)});
        if (cut.kind() == 5) {
            // сбоку от трещины, с той стороны, где вид свободнее
            double line = Math.toRadians(cut.a() / 100), far = cut.a() % 100 * 0.75 + 13;
            angle = Shots.pick(new double[]{line + 1.25, line - 1.9, line + 1.9, line - 1.25, line + 0.8, line - 2.35}, a -> new Vec3[]{Shots.around(center, a, far, 9), center.add(0, 2, 0), Shots.around(center, a + 0.15, far * 0.95, 10), center.add(0, 2, 0), Shots.around(center, a + 0.4, far * 0.8, 13), center.add(0, 1, 0)});
        }
        if (cut.kind() == 6) {
            // спиной к светилу, туда, где дальше видно; небо меняется прямо в кадре
            angle = Shots.pick(new double[]{0.6, 1.4, 2.2, 3.0, 3.8, 4.6, 5.4, 6.2}, a -> new Vec3[]{Shots.around(center, a, 9, 4), Shots.around(center, a + Math.PI, 30, 6), Shots.around(center, a + 0.5, 11, 12), Shots.around(center, a + 0.5 + Math.PI, 40, 8)});
            MarsClient.rewind(new float[]{0, 0, 0.18f, 0.42f, 0.60f, 0.74f}[Mth.clamp(cut.a(), 0, 5)]);
        }
        camera = new Marker(EntityType.MARKER, mc.level);
        hidden = mc.options.hideGui;
        mc.options.hideGui = true;
        mc.setScreen(new Frame());
        stage = mc.level;
        safely(() -> aim(mc, true));
        if (camera == null) return;
        mc.setCameraEntity(camera);
    }

    /** Взлёт и посадка показываются всегда: внутри закрытой ракеты смотреть не на что. */
    private static void fly(Minecraft mc, MarsNetwork.Cut cut) {
        // посадка ждёт, пока появятся земля и сама ракета
        if (cut.kind() == 8 && (!loaded(mc, new MarsNetwork.Cut(8, cut.pos(), 30, "")) || !(mc.level.getEntity(cut.a() / 100) instanceof Flight.Ship))) {
            if (later != cut) patience = 160;
            later = cut;
            return;
        }
        later = null;
        if (running()) stop();
        scene = cut;
        time = 0;
        length = cut.kind() == 7 ? Flight.UP - 6 : Flight.DOWN + 4;
        center = Vec3.atBottomCenterOf(cut.pos());
        double[] sides = {2.5, 3.1, 1.9, 3.7, 1.3, 4.3, 0.7, 5.5};
        angle = Shots.pick(sides, a -> new Vec3[]{Shots.around(center, a, 34, 1.8), center.add(0, 4, 0), Shots.around(center, a, 34, 1.8), center.add(0, 14, 0), Shots.around(center, a + 0.2, 32, 1.8), center.add(0, 5, 0), Shots.around(center, a + 0.35, 31, 1.8), center.add(0, 5, 0)});
        camera = new Marker(EntityType.MARKER, mc.level);
        if (!Voyage.running()) hidden = mc.options.hideGui;
        Voyage.end();
        mc.options.hideGui = true;
        mc.setScreen(new Frame());
        stage = mc.level;
        safely(() -> aim(mc, true));
        if (camera == null) return;
        mc.setCameraEntity(camera);
        if (cut.kind() == 8) dev.holyalt.pocketsun.client.Sounds.play("rocket_land", SoundSource.MASTER, 0.9f);
        else dev.holyalt.pocketsun.client.Sounds.play("hatch", SoundSource.MASTER, 0.9f);
    }

    private static boolean loaded(Minecraft mc, MarsNetwork.Cut cut) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!mc.level.hasChunkAt(cut.pos().offset(x * cut.a(), 0, z * cut.a()))) return false;
        return true;
    }

    /** Взлёт и посадку пропустить нельзя: за это время меняется мир. */
    private static boolean forced() {
        return scene.kind() >= 7 && scene.kind() < 10;
    }

    private static void stop() {
        Minecraft mc = Minecraft.getInstance();
        MarsNetwork.Cut was = scene;
        scene = null;
        camera = null;
        stage = null;
        Shots.clear();
        mc.options.hideGui = hidden;
        if (mc.screen instanceof Frame) mc.setScreen(null);
        if (mc.player != null) mc.setCameraEntity(mc.player);
        // после взлёта сразу космос, и так до самой посадки
        if (was != null && was.kind() == 7 && mc.level != null && mc.player != null) {
            // откуда и на какой ракете: пассажир мог и не открывать пульт
            String[] told = was.text().split(" ");
            try {
                if (told.length == 3) Voyage.remember(Integer.parseInt(told[0]), Integer.parseInt(told[1]), (float) Double.parseDouble(told[2]) / 100);
            } catch (NumberFormatException e) {
                PocketSun.LOG.warn("Не разобрать данные перелёта: {}", was.text());
            }
            Voyage.begin(was.a() % 100);
        }
    }

    // ------------------------------------------------------------------ сборка ракеты

    private static void launch(Minecraft mc, MarsNetwork.Cut cut) {
        parts.clear();
        flying = 0;
        RandomSource random = RandomSource.create(cut.pos().asLong() + cut.a());
        for (int h = 0; h < Rocket.HEIGHT; h++)
            for (int x = -6; x <= 5; x++)
                for (int z = -5; z <= 5; z++) {
                    BlockState state = Rocket.part(cut.a(), x, h, z, true), old = Rocket.part(cut.a() - 1, x, h, z, true);
                    if (state == null || state.isAir() || state.equals(old)) continue;
                    double a = Math.atan2(z, x) + random.nextGaussian() * 0.5, far = 13 + random.nextDouble() * 9;
                    BlockPos to = cut.pos().offset(x, h, z);
                    double fx = cut.pos().getX() + Math.cos(a) * far, fz = cut.pos().getZ() + Math.sin(a) * far;
                    int ground = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(fx), Mth.floor(fz));
                    // снизу вверх, последние встают к концу сцены
                    int start = (int) ((Rocket.BUILD - FLY - 14) * (h / (float) Rocket.HEIGHT * 0.75f + random.nextFloat() * 0.25f));
                    parts.add(new Part(to, new Vec3(fx, ground - 0.8, fz), start, random.nextFloat() * 720 - 360, random.nextFloat() * 360 - 180, state));
                }
    }

    /** Путь детали: дугой вверх, затем плавно на место. */
    private static Vec3 fly(Part p, float k) {
        float in = Shots.ease(k), arc = Mth.sin(k * Mth.PI) * (3.5f + p.start % 5);
        return p.from.lerp(Vec3.atLowerCornerOf(p.to), in).add(0, arc, 0);
    }

    private static void assembly(Minecraft mc) {
        if (parts.isEmpty() && flying == 0) return;
        flying++;
        RandomSource random = mc.level.random;
        int clicks = 0, dust = 0, sparks = 0;
        for (Part p : parts) {
            int t = flying - p.start;
            if (t == 0) mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Mars.SAND.get().defaultBlockState()), p.from.x + 0.5, p.from.y + 1, p.from.z + 0.5, 0, 0.3, 0);
            // деталей бывает несколько сотен: пыль оставляем только у части, иначе частицы забивают кадр
            if (t > 0 && t < FLY && (t + p.start) % 4 == 0 && dust++ < 24) {
                Vec3 at = fly(p, t / (float) FLY);
                mc.level.addAlwaysVisibleParticle(Mars.DUST.get(), true, at.x + 0.5, at.y + 0.3, at.z + 0.5, 0, -0.01, 0);
            }
            if (t != FLY) continue;
            for (int i = 0; i < 4 && sparks < 60; i++, sparks++) mc.level.addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, true, p.to.getX() + random.nextDouble(), p.to.getY() + random.nextDouble(), p.to.getZ() + random.nextDouble(), random.nextGaussian() * 0.12, random.nextDouble() * 0.12, random.nextGaussian() * 0.12);
            if (clicks++ < 2) mc.level.playLocalSound(p.to, clicks == 1 ? SoundEvents.NETHERITE_BLOCK_PLACE : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 0.75f + p.to.getY() % 24 * 0.03f, false);
        }
        // последний этап почти не меняет корпус, зато впервые пробует двигатель
        if (parts.size() < 12 && flying > 18 && flying < Rocket.BUILD - 6 && scene != null) {
            double x = scene.pos().getX() + 0.5, y = scene.pos().getY() + 0.4, z = scene.pos().getZ() + 0.5;
            for (int i = 0; i < 9; i++) {
                double a = random.nextDouble() * Math.PI * 2, v = 0.10 + random.nextDouble() * 0.22;
                mc.level.addAlwaysVisibleParticle(i < 4 ? ParticleTypes.FLAME : i < 6 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : Mars.DUST.get(), true, x + Math.cos(a) * 1.8, y, z + Math.sin(a) * 1.8, Math.cos(a) * v, 0.02, Math.sin(a) * v);
            }
            if (flying % 5 == 0) mc.level.playLocalSound(scene.pos(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8f, 0.5f, false);
        }
        // настоящие блоки уже должны стоять; небольшой запас на задержку сети
        if (flying > Rocket.BUILD + 40 || flying > Rocket.BUILD && built(mc)) {
            parts.clear();
            flying = 0;
        }
    }

    private static boolean built(Minecraft mc) {
        return parts.isEmpty() || mc.level.getBlockState(parts.get(parts.size() - 1).to).is(parts.get(parts.size() - 1).state.getBlock());
    }

    // ------------------------------------------------------------------ время и камера

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (running()) stop();
            parts.clear();
            flying = 0;
            seals.clear();
            later = null;
            return;
        }
        if (mc.isPaused()) return;
        assembly(mc);
        ShipRenderer.smoke(mc);
        if (later != null && --patience <= 0) later = null;
        if (later != null && patience % 5 == 0 && (mc.screen == null || later.kind() == 8)) play(later);
        seals.replaceAll((pos, age) -> age + 1);
        for (var seal : seals.entrySet()) {
            BlockPos at = seal.getKey();
            for (int i = 0; i < 2; i++) mc.level.addParticle(i == 0 ? ParticleTypes.END_ROD : new BlockParticleOption(ParticleTypes.BLOCK, Mars.SEAL.get().defaultBlockState()), at.getX() + mc.level.random.nextDouble(), at.getY() + mc.level.random.nextDouble(), at.getZ() + mc.level.random.nextDouble(), 0, 0.05, 0);
        }
        seals.values().removeIf(age -> age > 16);
        if (!running()) return;
        if (!(mc.screen instanceof Frame) || !mc.player.isAlive() || ++time >= length || mc.level != stage) stop();
        else safely(() -> aim(mc, false));
    }

    /** Мир, в котором идёт сцена: после смены измерения камера и сущности чужие. */
    private static net.minecraft.client.multiplayer.ClientLevel stage;

    /** Ошибка в постановке не должна ронять игру: сцена обрывается, причина остаётся в логе. */
    private static void safely(Runnable step) {
        try {
            step.run();
        } catch (RuntimeException e) {
            PocketSun.LOG.error("Сцена {} прервана", scene == null ? -1 : scene.kind(), e);
            stop();
        }
    }

    /** Не даёт камере уйти за стену: придвигает её к тому, на что она смотрит. */
    private static Vec3 clear(Minecraft mc, Vec3 look, Vec3 eye) {
        var hit = mc.level.clip(new ClipContext(look, eye, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? eye : hit.getLocation().add(look.subtract(eye).normalize().scale(0.4));
    }

    private static void aim(Minecraft mc, boolean cut) {
        if (scene.kind() == 1) {
            float k = Shots.glide(time / (float) length), boom = Math.max(0, 1 - Math.abs(time - Rocket.BUILD) / 14f);
            Vec3 look = center.add(0, 4 + 9 * k, 0);
            Shots.place(camera, Shots.around(center, angle + k * 1.5, 18 - 3 * k, 2.5 + 10 * k), look, cut);
            Shots.lens(62 - 6 * k, 18, 0.35f, cut);
            Shots.body(0.35f, boom * 0.8f + (parts.size() < 12 && time > 18 && time < Rocket.BUILD ? 0.35f : 0), 0, cut);
        } else if (scene.kind() == 2) {
            var guard = mc.level.getEntity(scene.a());
            if (guard == null) {
                stop();
                return;
            }
            Vec3 at = guard.position();
            double front = Math.toRadians(guard.getYRot() + 90);
            if (time < 38) {
                // снизу в лицо: загораются глаза
                float k = Shots.glide(time / 38f);
                float up = guard instanceof MarsMobs.Sentinel s ? s.rise : 1;
                Vec3 look = at.add(0, 1.78 - 0.55 * (1 - Shots.ease(up * 1.5f)), 0);
                Shots.point(camera, clear(mc, look, Shots.around(at, front + 0.55 - 0.3 * k, 3.1 - 0.4 * k, 0.95)), look, cut);
                Shots.lens(48 - 6 * k, 2.5f, 1, cut);
                Shots.body(0.25f, 0.12f, 3 - 3 * k, cut);
            } else {
                boolean first = time == 38;
                float k = Shots.ease((time - 38) / (float) (length - 38)), roar = Math.max(0, 1 - Math.abs(time - MarsMobs.Sentinel.WAKE + 4) / 12f);
                Vec3 look = at.add(0, 1.45 + 0.2 * k, 0);
                Shots.point(camera, clear(mc, look, Shots.around(at, front - 0.5 + 0.25 * k, 5.2 - 1.5 * k, 0.8 + 0.4 * k)), look, first);
                Shots.lens(58, 4.5f, 0.6f, first);
                Shots.body(0.3f, roar * 0.9f, 0, first);
            }
        } else if (scene.kind() == 5) {
            float k = Shots.glide(time / (float) length);
            double far = scene.a() % 100 * 0.75 + 13;
            // сначала низко над равниной, потом вверх, чтобы заглянуть в глубину
            Shots.place(camera, Shots.around(center, angle + 0.45 * k, far * (1 - 0.42 * k), 12 + 13 * k), center.add(0, -3 - 5 * k, 0), cut);
            Shots.lens(64 - 6 * k, (float) far, 0.25f, cut);
            Shots.body(0.35f, 0, 0, cut);
        } else if (scene.kind() == 10) {
            // вперёд от саркофагов - это угол a, вбок - поперёк ряда
            double front = Math.toRadians(scene.a() + 90), side = front + Math.PI / 2;
            Vec3 ahead = new Vec3(Math.cos(front), 0, Math.sin(front)), along = new Vec3(Math.cos(side), 0, Math.sin(side));
            if (time < 62) {
                // вдоль крышек: внутри кто-то стучит
                float k = Shots.glide(time / 62f);
                Vec3 look = center.add(along.scale(-3.4 + 6.4 * k)).add(0, 0.7, 0);
                Shots.point(camera, center.add(along.scale(-4.6 + 6.6 * k)).add(ahead.scale(1.95 - 0.15 * k)).add(0, 1.75 - 0.2 * k, 0), look, cut);
                Shots.lens(64, 2.6f, 0.7f, cut);
                Shots.body(0.3f, time % 14 > 4 && time % 14 < 9 ? 0.25f : 0.05f, 3 - 6 * k, cut);
            } else if (time < 146) {
                // лёд трескается, пятеро поднимаются
                float k = Shots.ease((time - 62) / 84f);
                Vec3 look = center.add(0, 0.9 + 0.5 * k, 0);
                Shots.point(camera, clear(mc, look, center.add(ahead.scale(6.6 - 1.4 * k)).add(along.scale(2.2 - 3.4 * k)).add(0, 0.8 + 0.5 * k, 0)), look, time == 62);
                Shots.lens(62 - 4 * k, 6, 0.35f, time == 62);
                Shots.body(0.3f, Math.max(0, 0.6f - Math.abs(time - 74) / 40f), 0, time == 62);
            } else {
                // лицо хранителя: загораются глаза
                float k = Shots.glide((time - 146) / (float) (length - 146));
                Vec3 look = center.add(0, 2.0, 0);
                Shots.point(camera, clear(mc, look, center.add(ahead.scale(2.7 - 0.7 * k)).add(along.scale(0.9 - 0.5 * k)).add(0, 1.75 + 0.25 * k, 0)), look, time == 146);
                Shots.lens(50 - 5 * k, 2.2f, 1, time == 146);
                Shots.body(0.25f, 0, -2 + 2 * k, time == 146);
            }
        } else if (scene.kind() == 7) {
            var ship = mc.level.getEntity(scene.a() / 100);
            double up = ship == null ? 0 : ship.getY() - center.y;
            float k = Shots.ease(time / (float) length), roar = Mth.clamp((time - 30) / 16f, 0, 1) * Math.max(0.12f, 1 - (float) up / 70);
            if (time < 84) {
                // с земли: двигатель разгорается, ракета отрывается
                Shots.place(camera, Shots.around(center, angle + 0.18 * k, 34 - 4 * k, 1.7), center.add(0, 12 + up * 0.92, 0), cut);
                Shots.lens(66 - 4 * k, 33, 0.35f, cut);
                Shots.body(0.45f, 0.95f * roar, 0, cut);
            } else {
                // рядом с набирающей высоту ракетой, внизу уходит поверхность
                float m = Shots.ease((time - 84) / (float) (length - 84));
                Vec3 at = center.add(0, up, 0);
                Shots.point(camera, Shots.around(at, angle + 1.3 + 0.5 * m, 29 + 9 * m, 30 - 8 * m), at.add(0, 10, 0), time == 84);
                Shots.lens(68, 34, 0.25f, time == 84);
                Shots.body(0.5f, 0.55f, 5 - 5 * m, time == 84);
            }
        } else if (scene.kind() == 8) {
            var ship = mc.level.getEntity(scene.a() / 100);
            double up = ship == null ? 0 : ship.getY() - center.y;
            float k = Shots.ease(time / (float) length), hit = time < Flight.DOWN - 6 ? 0 : 1 - (time - Flight.DOWN + 6) / 10f;
            if (time < 62) {
                Vec3 at = center.add(0, up, 0);
                Shots.point(camera, Shots.around(at, angle - 0.9 + 0.5 * k, 33, 28 - 8 * k), at.add(0, 9, 0), cut);
                Shots.lens(70, 34, 0.25f, cut);
                Shots.body(0.45f, time > 24 ? 0.4f : 0.05f, 4, cut);
            } else {
                Shots.place(camera, Shots.around(center, angle + 0.35 * k, 35 - 4 * k, 1.8), center.add(0, 11 + up * 0.9, 0), time == 62);
                Shots.lens(56 + 10 * k, 33, 0.35f, time == 62);
                Shots.body(0.4f, (float) (0.8 * Math.max(0, 1 - up / 40)) + 1.4f * Math.max(0, hit), 0, time == 62);
            }
        } else if (scene.kind() == 6) {
            float k = Shots.glide(time / (float) length);
            double turn = angle + 0.9 * k;
            Shots.place(camera, Shots.around(center, turn, 8 + 5 * k, 2.6 + 13 * k), Shots.around(center, turn + Math.PI, 30, 5 + 9 * k), cut);
            Shots.lens(72 - 8 * k, 40, 0.1f, cut);
            Shots.body(0.35f, 0, 0, cut);
        } else {
            float k = Shots.glide(time / (float) length);
            double span = scene.a();
            Shots.place(camera, Shots.around(center, angle - 0.6 + k * 1.7, span * (1.25 - 0.30 * k), span * (0.85 - 0.45 * k) + 4), center.add(0, -span * 0.28, 0), cut);
            Shots.lens(66 - 8 * k, (float) span * 1.2f, 0.3f, cut);
            Shots.body(0.25f, 0, 0, cut);
        }
    }

    // ------------------------------------------------------------------ рисунок

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || parts.isEmpty() && seals.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (Part p : parts) {
            float k = (flying + partial - p.start) / FLY;
            if (k <= 0) continue;
            Vec3 at = k >= 1 ? Vec3.atLowerCornerOf(p.to) : fly(p, k);
            float left = 1 - Shots.ease(k), size = k >= 1 ? 1.003f : 0.35f + 0.65f * Math.min(1, k * 3);
            block(mc, pose, buffers, p.state, at.subtract(cam), p.spin * left, p.tilt * left, size, LevelRenderer.getLightColor(mc.level, k >= 1 ? p.to.above(0) : BlockPos.containing(at).above()));
        }
        for (var seal : seals.entrySet()) {
            float k = Math.min(1, (seal.getValue() + partial) / 16), left = 1 - k * k;
            if (left <= 0.01f) continue;
            int turn = seal.getKey().hashCode() % 2 == 0 ? 1 : -1;
            block(mc, pose, buffers, Mars.SEAL.get().defaultBlockState(), Vec3.atLowerCornerOf(seal.getKey()).add(0, 0.5 * k, 0).subtract(cam), turn * 200 * k * k, turn * 60 * k, left, 0xF000F0);
        }
        buffers.endBatch();
    }

    private static void block(Minecraft mc, PoseStack pose, MultiBufferSource buffers, BlockState state, Vec3 at, float spin, float tilt, float size, int light) {
        pose.pushPose();
        pose.translate(at.x + 0.5, at.y + 0.5, at.z + 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.mulPose(Axis.XP.rotationDegrees(tilt));
        pose.scale(size, size, size);
        pose.translate(-0.5, -0.5, -0.5);
        mc.getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static class Frame extends Screen {
        Frame() {
            super(Component.empty());
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (scene != null && forced()) return true;
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE && time > 8) {
                stop();
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return scene == null || !forced();
        }

        @Override
        public void onClose() {
            stop();
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            if (scene == null) return;
            float t = time + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), left = length - t;
            Shots.bars(g, width, height, Shots.ease(Math.min(t / 8, left / 8)));
            // перед облётом темнота держится дольше: дальние холмы успевают прорисоваться
            float dark = Math.max(scene.kind() == 3 ? 1.8f - t / 11 : 1 - t / 6, 1 - left / 5);
            if (dark > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            // у взлёта в тексте служебные числа для карты перелёта, на экран они не идут
            if (scene.text().isEmpty() || scene.kind() == 7) return;
            String name = Component.translatable(scene.text()).getString(), under = scene.kind() != 2 ? Component.translatable(scene.text() + ".sub").getString() : "";
            float from = scene.kind() == 2 ? 1.9f : scene.kind() == 5 ? 3.2f : scene.kind() == 6 ? 2.2f : scene.kind() == 10 ? 7.4f : 1;
            Shots.name(g, font, width, height * 7 / 10, name, under, t / 20 - from, left / 20);
        }
    }
}
