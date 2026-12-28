package dev.holyalt.pocketsun.landing;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.SunRenderer;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Посадка в самом мире: ракета опускается на площадку, открывается люк, игрок выходит по трапу. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class LandingScene {
    private static final int DOWN = RedNetwork.DESCENT;
    private static final int EXIT = DOWN + 55;
    private static final int END = EXIT + 105;

    private record Piece(int x, int h, int z, BlockState state) {
    }

    private static RedNetwork.Scene pending;
    private static BlockPos base;
    private static int time = -1;
    private static int waited;
    private static Marker camera;
    private static boolean hidden;
    private static final List<Piece> pieces = new ArrayList<>();

    public static void expect(RedNetwork.Scene scene) {
        pending = scene;
        waited = 0;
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
            if (ready && ++waited > 25) start(mc);
            return;
        }
        if (!running() || mc.isPaused()) return;
        if (!(mc.screen instanceof Letterbox) || mc.level.dimension() != RedLanding.LEVEL || !mc.player.isAlive()) {
            stop(true);
            return;
        }
        time++;
        sounds();
        particles(mc);
        move(mc.player);
        aim(mc, false);
        if (time >= END) stop(true);
    }

    private static void start(Minecraft mc) {
        base = pending.base();
        time = pending.full() ? 0 : DOWN + 25;
        pending = null;
        pieces.clear();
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
        if (time == 0) Sounds.play("rocket_land", SoundSource.MASTER, 0.9f);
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
        if (time == DOWN + 34) Sounds.play("hatch", SoundSource.MASTER, 1);
    }

    private static void particles(Minecraft mc) {
        RandomSource random = mc.level.random;
        float up = altitude(time);
        double x = base.getX() + 0.5, y = base.getY(), z = base.getZ() + 0.5;
        if (time < DOWN) {
            for (int i = 0; i < 6; i++) {
                mc.level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x + random.nextGaussian() * 0.6, y + up - 0.5, z + random.nextGaussian() * 0.6, random.nextGaussian() * 0.04, -0.5, random.nextGaussian() * 0.04);
                if (i < 2) mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + random.nextGaussian(), y + up - 2, z + random.nextGaussian(), 0, -0.05, 0);
            }
        }
        // струя поднимает кольцо пыли
        float near = time < DOWN ? Math.max(0, 1 - up / 28) : Math.max(0, 1 - (time - DOWN) / 30f);
        for (int i = 0; i < 34 * near; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 2 + random.nextDouble() * 3, push = 0.35 + random.nextDouble() * 0.5;
            if (i % 3 != 0) mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + Math.cos(a) * r, y + 0.3, z + Math.sin(a) * r, Math.cos(a) * push * 0.5, 0.02, Math.sin(a) * push * 0.5);
            else mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_SAND.defaultBlockState()), true, x + Math.cos(a) * r, y + 0.4, z + Math.sin(a) * r, Math.cos(a) * 12 * push, 2, Math.sin(a) * 12 * push);
        }
        // пар из открывшегося люка
        if (time > DOWN + 34 && time < DOWN + 60) for (int i = 0; i < 5; i++) mc.level.addParticle(ParticleTypes.CLOUD, x - 3.4, y + 3.2 + random.nextDouble() * 1.6, z + random.nextGaussian() * 0.3, -0.14 - random.nextDouble() * 0.1, -0.02, random.nextGaussian() * 0.04);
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
        Vec3 o = Vec3.atBottomCenterOf(base), eye, look;
        if (time < DOWN + 22) {
            // издалека за спуском, понемногу обходя площадку
            float k = time / (float) DOWN;
            double a = 2.45 + k * 0.75, far = 31 - 9 * ease(k);
            eye = o.add(Math.cos(a) * far, 4 + 3 * ease(k), Math.sin(a) * far);
            look = o.add(0, Math.min(62, altitude(time)) + 9, 0);
        } else if (time < EXIT + 48) {
            // люк и трап
            float k = ease((time - DOWN - 22) / 90f);
            eye = o.add(-11.5 + k * 1.2, 2.6 + k * 0.5, 6.2 - k * 1.4);
            look = o.add(-3.6 - k * 1.4, 3.6 - k * 0.9, 0);
            cut |= time == DOWN + 22;
        } else {
            // игрок на фоне ракеты, камера уходит вверх
            float k = ease((time - EXIT - 48) / 57f);
            eye = o.add(-13.5 - k * 3.5, 1.5 + k * 5, 5.5 + k * 3);
            look = o.add(-7 + k * 3, 1.6 + k * 7, 0);
            cut |= time == EXIT + 48;
        }
        // не под землёй
        int ground = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(eye.x), (int) Math.floor(eye.z));
        eye = new Vec3(eye.x, Math.max(eye.y, ground + 1.2), eye.z);
        Vec3 d = look.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        camera.xo = camera.xOld = cut ? eye.x : camera.getX();
        camera.yo = camera.yOld = cut ? eye.y : camera.getY();
        camera.zo = camera.zOld = cut ? eye.z : camera.getZ();
        float old = camera.getYRot();
        yaw = cut ? yaw : old + net.minecraft.util.Mth.wrapDegrees(yaw - old);
        camera.yRotO = cut ? yaw : old;
        camera.xRotO = cut ? pitch : camera.getXRot();
        camera.setPos(eye);
        camera.setYRot(yaw);
        camera.setXRot(pitch);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (!running() || base == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || time > DOWN + 2) return;
        Minecraft mc = Minecraft.getInstance();
        // настоящая ракета уже на месте
        if (time >= DOWN && mc.level.getBlockState(base.offset(0, 2, 0)).is(Blocks.POLISHED_DEEPSLATE)) return;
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
            pose.translate(p.x, p.h, p.z);
            mc.getBlockRenderer().renderSingleBlock(p.state, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        buffers.endBatch();
        if (time < DOWN) SunRenderer.plume(event.getModelViewMatrix(), (float) (base.getX() + 0.5 - cam.x), (float) (base.getY() + up - cam.y), (float) (base.getZ() + 0.5 - cam.z), Math.min(16, up + 3), 1.9f, t / 20);
    }

    /** До выхода из люка игрока не видно. */
    @SubscribeEvent
    public static void player(RenderPlayerEvent.Pre event) {
        if ((running() && time < DOWN + 40 || pending != null) && event.getEntity() == Minecraft.getInstance().player) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        if (!running()) return;
        float power = time < DOWN ? 0.7f * Math.max(0, 1 - altitude(time) / 60) : time < DOWN + 22 ? 1.6f * (1 - (time - DOWN) / 22f) : 0;
        double n = System.nanoTime() / 1.0e9;
        event.setYaw(event.getYaw() + power * (float) Math.sin(n * 47));
        event.setPitch(event.getPitch() + power * (float) Math.sin(n * 59));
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
            float t = time + partial;
            float bars = ease(Math.min(t / 12, (END - t) / 14));
            int h = (int) (height * 0.11f * bars);
            g.fill(0, 0, width, h, 0xFF000000);
            g.fill(0, height - h, width, height, 0xFF000000);
            float dark = Math.max(1 - t / 22, Math.max(1 - Math.abs(t - DOWN - 22) / 5, Math.max(1 - Math.abs(t - EXIT - 48) / 4, 1 - (END - t) / 8)));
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
