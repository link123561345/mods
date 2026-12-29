package dev.holyalt.pocketsun.landing;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunRenderer;
import dev.holyalt.pocketsun.client.SunShaders;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Посадка в самом мире: ракета опускается на площадку, открывается люк, игрок выходит по трапу. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class LandingScene {
    private static final int DOWN = RedNetwork.DESCENT;
    private static final int EXIT = DOWN + 55;
    private static final int END = EXIT + 158;
    /** Вход в атмосферу из кабины и моменты склеек. */
    private static final int ENTRY = 134;
    private static final int BURN = 50, LOW = 66, LEGS = 152;
    private static final int[] CUTS = {LOW, LEGS, DOWN + 24, EXIT + 7, EXIT + 58};

    private record Piece(int x, int h, int z, BlockState state) {
    }

    private static RedNetwork.Scene pending;
    private static BlockPos base;
    private static int time = -1;
    private static int waited;
    private static Marker camera;
    private static boolean hidden, entered;
    /** Сколько тиков настоящая ракета уже стоит. */
    private static int stood;
    /** Поворот точки съёмки, при котором вид не закрыт скалой. */
    private static double turn;
    private static final double[] TURNS = {0, -0.35, -0.7, -1.1, -1.5, 0.3, -1.9, -2.3};
    private static final List<Piece> pieces = new ArrayList<>();

    public static void expect(RedNetwork.Scene scene) {
        pending = scene;
        waited = 0;
        entered = false;
    }

    /** Чёрный экран между катсценой и загрузкой Марса. */
    public static void fade() {
        Minecraft.getInstance().setScreen(new Curtain());
    }

    static boolean running() {
        return time >= 0;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (running()) stop(false);
            pending = null;
            return;
        }
        if (pending != null) {
            boolean ready = mc.level.dimension() == RedLanding.LEVEL && !(mc.screen instanceof ReceivingLevelScreen) && mc.level.hasChunkAt(pending.base());
            // даём чанкам вокруг прогрузиться
            if (ready && ++waited > 25) {
                if (pending.full() && !entered && SunShaders.entry != null) {
                    entered = true;
                    mc.setScreen(new Entry());
                } else if (!(mc.screen instanceof Entry entry) || entry.age >= ENTRY) start(mc);
            }
            return;
        }
        if (!running() || mc.isPaused()) return;
        if (!(mc.screen instanceof Letterbox) || mc.level.dimension() != RedLanding.LEVEL || !mc.player.isAlive()) {
            stop(true);
            return;
        }
        time++;
        stood = mc.level.getBlockState(base.offset(0, 2, 0)).is(Blocks.POLISHED_DEEPSLATE) ? stood + 1 : 0;
        if (stood > 8 && time < DOWN - 20) time = DOWN - 1;
        sounds();
        particles(mc);
        move(mc.player);
        aim(mc, false);
        if (time >= END) stop(true);
    }

    private static void start(Minecraft mc) {
        base = pending.base();
        // другой игрок мог посадить ракету раньше
        boolean landed = mc.level.getBlockState(base.offset(0, 2, 0)).is(Blocks.POLISHED_DEEPSLATE);
        time = pending.full() && !landed ? 0 : DOWN + 25;
        pending = null;
        pieces.clear();
        stood = 0;
        for (int h = 0; h < RocketShape.HEIGHT; h++)
            for (int x = -5; x <= 5; x++)
                for (int z = -5; z <= 5; z++) {
                    BlockState state = RocketShape.part(4, x, h, z, false);
                    if (state != null && !state.isAir() && !state.is(Blocks.SEA_LANTERN)) pieces.add(new Piece(x, h, z, state));
                }
        hidden = mc.options.hideGui;
        mc.options.hideGui = true;
        camera = new Marker(EntityType.MARKER, mc.level);
        mc.setScreen(new Letterbox());
        aim(mc, true);
        mc.setCameraEntity(camera);
        PacketDistributor.sendToServer(new RedNetwork.Action(2));
    }

    private static void stop(boolean tell) {
        Minecraft mc = Minecraft.getInstance();
        time = -1;
        mc.options.hideGui = hidden;
        if (mc.screen instanceof Letterbox) mc.setScreen(null);
        if (mc.player != null) {
            if (!tell || base == null) mc.setCameraEntity(mc.player);
            if (tell && base != null) {
                mc.player.moveTo(base.getX() - 7.5, base.getY(), base.getZ() + 0.5, 90, 0);
                mc.player.setDeltaMovement(Vec3.ZERO);
                PacketDistributor.sendToServer(new RedNetwork.Action(3));
                mc.setScreen(new Ending());
            }
        }
    }

    /** Высота ракеты над площадкой: быстро сверху, мягко у земли. */
    private static float altitude(float t) {
        float left = Math.max(0, 1 - t / DOWN);
        return 150 * (float) Math.pow(left, 2.3);
    }

    private static void sounds() {
        // звук двигателя записан под последние 170 тиков спуска
        if (time == DOWN - 170) Sounds.play("rocket_land", SoundSource.MASTER, 0.9f);
        if (time == LEGS + 10) Sounds.play("hatch", SoundSource.MASTER, 0.5f);
        if (time == DOWN + 34) Sounds.play("hatch", SoundSource.MASTER, 1);
    }

    private static void particles(Minecraft mc) {
        RandomSource random = mc.level.random;
        float up = altitude(time);
        double x = base.getX() + 0.5, y = base.getY(), z = base.getZ() + 0.5;
        if (time < DOWN) {
            boolean burn = time >= BURN;
            // до включения двигателя корпус горит от воздуха, и хвост тянется вверх
            if (!burn) for (int i = 0; i < 14; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 2.6 + random.nextDouble() * 1.6;
                mc.level.addAlwaysVisibleParticle(i < 10 ? ParticleTypes.FLAME : ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + Math.cos(a) * r, y + up + random.nextDouble() * 24, z + Math.sin(a) * r, Math.cos(a) * 0.05, 0.15 + random.nextDouble() * 0.3, Math.sin(a) * 0.05);
            }
            if (time == BURN) for (int i = 0; i < 70; i++) mc.level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x, y + up - 1, z, random.nextGaussian() * 0.35, -0.2 - random.nextDouble() * 0.5, random.nextGaussian() * 0.35);
            if (burn) for (int i = 0; i < 6; i++) {
                mc.level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x + random.nextGaussian() * 0.6, y + up - 0.5, z + random.nextGaussian() * 0.6, random.nextGaussian() * 0.04, -0.5, random.nextGaussian() * 0.04);
                if (i < 2) mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + random.nextGaussian(), y + up - 2, z + random.nextGaussian(), 0, -0.05, 0);
            }
        }
        // при касании по равнине расходится пылевой вал
        if (time >= DOWN - 6 && time < DOWN + 16) for (int i = 0; i < 46; i++) {
            double a = random.nextDouble() * Math.PI * 2, push = 0.55 + random.nextDouble() * 0.45, r = 3 + random.nextDouble() * 3;
            mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + Math.cos(a) * r, y + 0.2 + random.nextDouble() * 1.4, z + Math.sin(a) * r, Math.cos(a) * push, 0.03 + random.nextDouble() * 0.05, Math.sin(a) * push);
        }
        // струя поднимает кольцо пыли
        float near = time < DOWN ? Math.max(0, 1 - up / 28) : Math.max(0, 1 - (time - DOWN) / 30f);
        for (int i = 0; i < 34 * near; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 2 + random.nextDouble() * 3, push = 0.35 + random.nextDouble() * 0.5;
            if (i % 3 != 0) mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + Math.cos(a) * r, y + 0.3, z + Math.sin(a) * r, Math.cos(a) * push * 0.5, 0.02, Math.sin(a) * push * 0.5);
            else mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_SAND.defaultBlockState()), true, x + Math.cos(a) * r, y + 0.4, z + Math.sin(a) * r, Math.cos(a) * 12 * push, 2, Math.sin(a) * 12 * push);
        }
        // пар из открывшегося люка
        if (time > DOWN + 34 && time < DOWN + 60) for (int i = 0; i < (time < DOWN + 42 ? 3 : 1); i++) mc.level.addParticle(ParticleTypes.CLOUD, x - 3.4, y + 3.2 + random.nextDouble() * 1.6, z + random.nextGaussian() * 0.3, -0.14 - random.nextDouble() * 0.1, -0.02, random.nextGaussian() * 0.04);
    }

    private static void move(LocalPlayer player) {
        double z = base.getZ() + 0.5;
        if (time < EXIT) {
            player.setPos(base.getX() - 1.4, base.getY() + 3, z);
            player.setDeltaMovement(Vec3.ZERO);
        } else if (player.getX() > base.getX() - 7.4) player.setDeltaMovement(-0.125, Math.min(0, player.getDeltaMovement().y), (z - player.getZ()) * 0.2);
        // на пороге игрок останавливается и осматривается
        float look = time > EXIT + 62 ? (float) Math.sin((time - EXIT - 62) * 0.09f) * 35 : 0;
        player.setYRot(90 + look * 0.3f);
        player.yBodyRot = 90 + look * 0.3f;
        player.yHeadRot = 90 + look;
        player.setXRot(time > EXIT + 62 ? -12 : 4);
    }

    private static float ease(float v) {
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }

    private static void aim(Minecraft mc, boolean cut) {
        Vec3 o = Vec3.atBottomCenterOf(base), at = mc.player.position();
        for (int c : CUTS) cut |= time == c;
        float up = altitude(time);
        if (time < LOW) {
            // рядом с горящей ракетой: сверху видно равнину, потом камера соскальзывает ниже
            float k = Shots.ease(time / (float) LOW);
            Shots.place(camera, Shots.around(o, 1.1 + k * 0.7, 25 - 7 * k, up + 36 - 32 * k), o.add(0, up + 11 - 3 * k, 0), cut);
            Shots.lens(72 - 8 * k, 22, 0.35f, cut);
            Shots.body(0.5f, time < BURN ? 0.45f : 0.9f * Math.max(0.2f, 1 - (time - BURN) / 14f), 9 - 9 * k, cut);
        } else if (time < LEGS) {
            // с земли в длинный объектив, понемногу раскрываясь
            float k = Shots.ease((time - LOW) / (float) (LEGS - LOW));
            if (time == LOW) turn = Shots.pick(TURNS, a -> new Vec3[]{Shots.around(o, 2.05 + a, 47, 1.8), o.add(0, altitude(LOW) + 10, 0), Shots.around(o, 2.16 + a, 44, 1.8), o.add(0, altitude(LOW + 45) + 10, 0), Shots.around(o, 2.27 + a, 42, 1.8), o.add(0, altitude(LEGS) + 8, 0)});
            Shots.place(camera, Shots.around(o, 2.05 + turn + k * 0.22, 47 - 5 * k, 1.8), o.add(0, up + 10, 0), cut);
            Shots.lens(30 + 14 * k, 48, 0.55f, cut);
            Shots.body(0.45f, 0.10f + 0.16f * k, 0, cut);
        } else if (time < DOWN + 24) {
            // у самой площадки: раскрываются опоры, камеру накрывает пылью
            float k = Shots.ease((time - LEGS) / (float) (DOWN - LEGS)), hit = time < DOWN ? 0 : 1 - (time - DOWN) / 24f;
            if (time == LEGS) turn = Shots.pick(TURNS, a -> new Vec3[]{Shots.around(o, 2.5 + a, 17, 1.1), o.add(0, 14, 0), Shots.around(o, 2.27 + a, 15.7, 1.3), o.add(0, 8, 0), Shots.around(o, 2.05 + a, 14.5, 1.6), o.add(0, 4, 0)});
            Shots.place(camera, Shots.around(o, 2.5 + turn - k * 0.45, 17 - 2.5 * k, 1.1 + 0.5 * k), o.add(0, up * 0.85 + 4.5, 0), cut);
            Shots.lens(74 - 8 * k, 14, 0.4f, cut);
            Shots.body(0.35f, time < DOWN ? 0.15f + 0.75f * k : 2.1f * hit * hit, -3 * (1 - k), cut);
        } else if (time < EXIT + 7) {
            // дверь люка крупно
            float k = Shots.glide((time - DOWN - 24) / 38f);
            Shots.place(camera, o.add(-9.4 + k * 0.9, 3.1 - k * 0.2, 4.6 - k * 1.5), o.add(-3.2, 4.0 - 0.2 * k, 0), cut);
            Shots.lens(46 - 5 * k, 7.2f - 1.2f * k, 0.9f, cut);
            Shots.body(0.35f, 0, 0, cut);
        } else if (time < EXIT + 58) {
            // низко у трапа, камера отступает перед игроком
            float k = Shots.ease((time - EXIT - 7) / 51f);
            Vec3 eye = new Vec3(Math.min(at.x - 3.6, o.x - 9.6 + 0.4 * k) - 0.7 * k, o.y + 0.8 + 0.35 * k, o.z + 2.6 - 1.0 * k);
            Shots.place(camera, eye, at.add(0, 1.35, 0), cut);
            Shots.lens(54, (float) eye.distanceTo(at), 0.9f, cut);
            Shots.body(0.6f, 0, 0, cut);
        } else {
            // облёт игрока с подъёмом: за ним открывается ракета и равнина
            float k = Shots.glide((time - EXIT - 58) / 96f);
            Vec3 middle = at.lerp(o, 0.55 * k);
            if (time == EXIT + 58) turn = Shots.pick(TURNS, a -> new Vec3[]{Shots.around(at, 1.45 + a * 0.6, 18.4, 8), at.add(0, 1, 0), Shots.around(at, 1.45 + a * 0.6, 18.4, 8), o.add(0, 9, 0), Shots.around(at, 1.9 + a * 0.4, 13, 5.5), at.add(0, 1, 0)});
            Shots.place(camera, Shots.around(at, 2.95 + k * (turn * 0.6 - 1.5), 3.4 + 15 * k, 1.5 + 6.5 * k), middle.add(0, 1.5 + 5.5 * k, 0), cut);
            Shots.lens(52 + 18 * k, 3.6f + 15 * k, 0.8f * (1 - k), cut);
            Shots.body(0.4f * (1 - 0.6f * k), 0, 0, cut);
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (!running() || base == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || time > DOWN + 60) return;
        Minecraft mc = Minecraft.getInstance();
        // настоящая ракета уже на месте, рисуем только дверь люка
        if (time >= DOWN && stood > 8) {
            door(event, mc);
            return;
        }
        if (time > DOWN + 24) return;
        float t = time + event.getPartialTick().getGameTimeDeltaPartialTick(false), up = altitude(t);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(base.getX() - cam.x, base.getY() + up - cam.y, base.getZ() - cam.z);
        float sway = (float) Math.sin(t * 0.09f) * Math.min(1, up / 40) * 2.2f;
        pose.rotateAround(com.mojang.math.Axis.ZP.rotationDegrees(sway), 0.5f, 0, 0.5f);
        for (Piece p : pieces) {
            pose.pushPose();
            boolean fin = p.h < 6 && Math.sqrt(p.x * p.x + p.z * p.z) > 3.5;
            // опоры прижаты к корпусу и раскрываются перед землёй
            float shut = fin ? 1 - Shots.ease((t - LEGS - 8) / 26) : 0;
            pose.translate(p.x - Integer.signum(p.x) * 1.3f * shut, p.h + 2.6f * shut, p.z - Integer.signum(p.z) * 1.3f * shut);
            // блоки уже стоят, но игра ещё перестраивает их рисунок: нарисованная ракета чуть меньше и прячется внутри
            if (stood > 0) {
                pose.translate(0.004, 0.004, 0.004);
                pose.scale(0.992f, 0.992f, 0.992f);
            }
            mc.getBlockRenderer().renderSingleBlock(p.state, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        buffers.endBatch();
    }

    /** Огонь рисуется после дымки: он прозрачный, и без этого дымка закрывает его цветом далёкого неба. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void fire(RenderLevelStageEvent event) {
        if (!running() || base == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || time >= DOWN) return;
        float t = time + event.getPartialTick().getGameTimeDeltaPartialTick(false), up = altitude(t);
        Vec3 cam = event.getCamera().getPosition();
        float px = (float) (base.getX() + 0.5 - cam.x), py = (float) (base.getY() + up - cam.y), pz = (float) (base.getZ() + 0.5 - cam.z);
        // горящий воздух обтекает корпус снизу вверх и гаснет, когда включается двигатель
        float heat = Math.max(0, 1 - Math.max(0, t - BURN + 12) / 26);
        if (heat > 0.02f) SunRenderer.plume(event.getModelViewMatrix(), px, py - 1.5f, pz, -40 * heat, 7.5f * heat, t / 20);
        if (t > BURN && time < DOWN) SunRenderer.plume(event.getModelViewMatrix(), px, py, pz, Math.min(18 * Math.min(1, (t - BURN) / 5), up + 3), 1.9f + 1.4f * Math.max(0, 1 - (t - BURN) / 12), t / 20);
    }

    /** Створка люка: вздрагивает, выходит из проёма и уезжает вверх. */
    private static void door(RenderLevelStageEvent event, Minecraft mc) {
        float t = time + event.getPartialTick().getGameTimeDeltaPartialTick(false), out = Shots.ease((t - DOWN - 34) / 7), rise = Shots.ease((t - DOWN - 42) / 16);
        if (rise > 0.99f) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (int h = 3; h < 5; h++) {
            pose.pushPose();
            // чуть меньше проёма, чтобы грани не мерцали
            pose.translate(base.getX() - 3 - 0.28 * out + 0.02 - cam.x, base.getY() + h + 2.02 * rise + 0.01 - cam.y, base.getZ() + 0.01 - cam.z);
            pose.scale(1, 0.99f, 0.98f);
            mc.getBlockRenderer().renderSingleBlock(RocketShape.part(4, -3, h, 0, false), pose, buffers, net.minecraft.client.renderer.LevelRenderer.getLightColor(mc.level, base.offset(-5, 5, 0)), OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buffers.endBatch();
    }

    /** До выхода из люка игрока не видно. */
    @SubscribeEvent
    public static void player(RenderPlayerEvent.Pre event) {
        if ((running() && time < DOWN + 40 || pending != null) && event.getEntity() == Minecraft.getInstance().player) event.setCanceled(true);
    }

    private static class Curtain extends Screen {
        private int age;

        Curtain() {
            super(Component.empty());
        }

        @Override
        public void tick() {
            if (++age > 160 && pending == null || age > 400) onClose();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            g.fill(0, 0, width, height, 0xFF000000);
        }
    }

    /** Вход в атмосферу: вид из кабины. Клавиша Esc или пробел пропускают. */
    private static class Entry extends Screen {
        private final ScaledScene view = new ScaledScene();
        private int age;
        private float lookX, lookY;
        private long last;

        Entry() {
            super(Component.empty());
        }

        @Override
        public void tick() {
            if (++age == 1) Sounds.play("entry", SoundSource.MASTER, 0.9f);
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE || key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                if (age > 10) age = Math.max(age, ENTRY);
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void removed() {
            view.close();
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            long now = System.nanoTime();
            float dt = last == 0 ? 0 : Math.min(0.1f, (now - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
            last = now;
            view.measure(dt);
            lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
            lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
            g.fill(0, 0, width, height, 0xFF000000);
            g.flush();
            view.draw(SunShaders.entry, width, height, (age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20, lookX, lookY);
        }
    }

    /** Кинополосы; пока экран открыт, управление у сцены. */
    private static class Letterbox extends Screen {
        Letterbox() {
            super(Component.empty());
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return time > 10;
        }

        @Override
        public void onClose() {
            stop(true);
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            float t = time + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            Shots.bars(g, width, height, ease(Math.min(t / 12, (END - t) / 14)));
            // склейки короткие; начало - из белого света входа в атмосферу или из темноты
            float dark = Math.max(entered ? 0 : 1 - t / 22, 1 - (END - t) / 8);
            for (int c : CUTS) if (c >= DOWN) dark = Math.max(dark, 1 - Math.abs(t - c) / 3);
            if (entered && t < 24) g.fill(0, 0, width, height, (int) (255 * (1 - t / 24)) << 24 | 0xFFE4BE);
            if (dark > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
        }
    }

    /** Последний кадр: игрок у ракеты и надпись. На этом первая часть кончается, дальше только главное меню. */
    private static class Ending extends Screen {
        private int age;

        Ending() {
            super(Component.translatable("pocketsun.finale.to_be_continued"));
        }

        @Override
        public void tick() {
            if (++age == 90) button();
        }

        @Override
        protected void init() {
            Minecraft.getInstance().options.hideGui = true;
            if (age >= 90) button();
        }

        @Override
        public void removed() {
            Minecraft.getInstance().options.hideGui = hidden;
        }

        private void button() {
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 90, height - 46, 180, 24, Component.translatable("pocketsun.prologue.menu"), () -> {
                minecraft.level.disconnect();
                minecraft.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("menu.savingLevel")));
                minecraft.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            }));
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            float t = (age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20f, in = ease(t / 1.4f);
            g.fillGradient(0, 0, width, height, (int) (150 * in) << 24, (int) (70 * in) << 24);
            int bars = (int) (height * 0.11f);
            g.fill(0, 0, width, bars, 0xFF000000);
            g.fill(0, height - bars, width, height, 0xFF000000);
            String text = title.getString();
            float gap = 2.2f, total = -gap;
            for (int i = 0; i < text.length(); i++) total += font.width(text.substring(i, i + 1)) + gap;
            float scale = Math.min(3, width * 0.82f / total), x = width / 2f - total * scale / 2;
            for (int i = 0; i < text.length(); i++) {
                String letter = text.substring(i, i + 1);
                float k = ease((t - 0.5f - i * 0.08f) / 0.8f), w = font.width(letter), size = scale * (1 + 0.9f * (1 - k));
                int alpha = (int) (255 * k);
                if (alpha > 8) {
                    g.pose().pushPose();
                    g.pose().translate(x + w * scale / 2, height * 0.42f, 0);
                    g.pose().scale(size, size, 1);
                    g.drawString(font, letter, (int) (-w / 2), -4, alpha << 24 | 0xFFD9A8, true);
                    g.pose().popPose();
                }
                x += (w + gap) * scale;
            }
        }
    }
}
