package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.EarthFragment;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Meteor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Небо, буря, кислород на экране и внешний вид существ Марса. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class MarsClient {
    private static final ResourceLocation OXYGEN = Mars.id("textures/gui/oxygen.png");
    private static final ResourceLocation VISOR = Mars.id("textures/gui/visor.png");
    private static MarsNetwork.Status status;
    private static float storm;
    private static int wind;

    public static void accept(MarsNetwork.Status next) {
        status = next;
    }

    static MarsNetwork.Status status() {
        return status;
    }

    private static boolean onMars() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == Mars.LEVEL;
    }

    /** Марс и его спутники: здесь работают скафандр и приборы. */
    private static boolean inSpace() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && dev.holyalt.pocketsun.mars.Space.harsh(mc.level);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Haze.tick(mc, onMars() && mc.player != null);
        ItemMotion.tick(mc);
        if (inSpace() && !onMars() && mc.player != null) {
            Tracks.clear();
            storm = 0;
            terra = -1;
            wet = 0;
            if (mc.isPaused()) return;
            if (status != null) shown = shown < 0 || Math.abs(status.air() - shown) < 60 ? status.air() : shown + (status.air() - shown) * 0.12f;
            SuitSound.tick(mc, status);
            alarm(mc);
            if (VenusClient.here(mc)) VenusClient.tick(mc, status);
            else VenusClient.off();
            if (MercuryClient.here(mc)) MercuryClient.tick(mc, status);
            else MercuryClient.off();
            return;
        }
        VenusClient.off();
        MercuryClient.off();
        if (!onMars() || mc.player == null) {
            Tracks.clear();
            shown = -1;
            status = null;
            storm = 0;
            SuitSound.off();
            terra = -1;
            wet = 0;
            return;
        }
        if (mc.isPaused()) return;
        // в пещере и под крышей буря почти не видна
        BlockPos eye = BlockPos.containing(mc.player.getEyePosition());
        float open = mc.level.getBrightness(LightLayer.SKY, eye) / 15f;
        Haze.open += (Math.min(1, open * 1.6f) - Haze.open) * 0.06f;
        Tracks.tick(mc);
        if (status != null) shown = shown < 0 || Math.abs(status.air() - shown) < 60 ? status.air() : shown + (status.air() - shown) * 0.12f;
        float want = status != null && status.storm() ? open * open : 0;
        storm += (want - storm) * 0.03f;
        if (storm > 0.05f) {
            RandomSource random = mc.level.random;
            double angle = mc.level.getGameTime() / 900.0;
            for (int i = 0; i < 26 * storm; i++) {
                double x = mc.player.getX() + (random.nextDouble() - 0.5) * 26, y = mc.player.getY() + random.nextDouble() * 9 - 2, z = mc.player.getZ() + (random.nextDouble() - 0.5) * 26;
                if (mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(x, y, z)) < 14) continue;
                double gust = 0.35 + random.nextDouble() * 0.35;
                if (i % 5 == 0) mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Mars.SAND.get().defaultBlockState()), x, y, z, Math.cos(angle) * 9, 0.6, Math.sin(angle) * 9);
                else mc.level.addParticle(Mars.DUST.get(), x, y, z, Math.cos(angle) * gust, (random.nextDouble() - 0.4) * 0.05, Math.sin(angle) * gust);
            }
        }
        if (status != null) terra = terra < 0 ? status.terra() / 1000f : terra + Mth.clamp((status.terra() / 1000f - terra) * 0.02f, -0.004f, 0.004f);
        wet += Mth.clamp((status != null && status.weather() == dev.holyalt.pocketsun.mars.Weather.RAIN ? 1 : 0) - wet, -0.006f, 0.006f);
        Rain.tick(mc, wet);
        weather(mc, open);
        SuitSound.tick(mc, status);
        eclipse(mc, open);
        if (status != null && status.charge() > 350 && mc.level.getGameTime() % 22 == 0 && random(mc) < status.charge() / 1000f) Sounds.play("static", SoundSource.PLAYERS, 0.12f + status.charge() / 4000f, 0.9f + random(mc) * 0.3f);
        if (blue() < 0.5f) {
            DustMote.around(mc, open, storm);
            snakes(mc, open);
        }
        ambience(mc);
        if (--wind <= 0 && status != null && status.storm()) {
            Sounds.play("storm", SoundSource.WEATHER, 0.25f + 0.75f * Math.max(storm, open * 0.6f));
            wind = 150;
        }
    }

    /** Запас воздуха на экране: после вдоха столбик поднимается плавно. */
    private static float shown = -1;

    @SubscribeEvent
    public static void level(net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        if (!onMars()) return;
        if (event.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) Tracks.render(event);
        if (event.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) Haze.render(event, storm, air(2) * 0.9f + air(1) * 0.25f + wet * 0.12f, flash);
        if (event.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) Rain.render(event, wet);
    }

    /** Прогресс терраформирования для картинки, от 0 до 1; -1, пока сервер не сообщил. */
    private static float terra = -1, wet;

    private static float step(float from, float to) {
        float k = Mth.clamp((terra - from) / (to - from), 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** Насколько небо уже голубое. */
    static float blue() {
        return step(0.28f, 0.82f);
    }

    /** Сцена новой ступени начинается со старого неба, и оно меняется на глазах. */
    static void rewind(float to) {
        terra = Math.min(terra, to);
    }

    /** Плавная сила погоды: снег, туман, сияние, метеоры; отдельно вспышка. */
    private static final float[] air = new float[5];
    private static float flash;

    private static void weather(Minecraft mc, float open) {
        int now = status == null ? 0 : status.weather();
        for (int k = 1; k < 5; k++) air[k] += Mth.clamp((now == k ? 1 : 0) - air[k], -0.004f, 0.004f);
        flash = mc.level.getSkyFlashTime() > 0 && now == dev.holyalt.pocketsun.mars.Weather.LIGHTNING ? 0.55f : flash * 0.75f;
        RandomSource random = mc.level.random;
        if (air[1] > 0.02f && open > 0.05f) for (int i = 0; i < 14 * air[1]; i++) {
            double x = mc.player.getX() + (random.nextDouble() - 0.5) * 30, y = mc.player.getY() + random.nextDouble() * 14 - 1, z = mc.player.getZ() + (random.nextDouble() - 0.5) * 30;
            if (mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(x, y, z)) >= 14) mc.level.addParticle(Mars.DRY_SNOW.get(), x, y, z, 0.02 + random.nextDouble() * 0.02, -0.05 - random.nextDouble() * 0.03, 0.01);
        }
        // лёгкие порывы поднимают пыль и в ясный день
        if (storm < 0.05f && open > 0.9f && blue() < 0.4f && random.nextInt(3) == 0) {
            double x = mc.player.getX() + (random.nextDouble() - 0.5) * 36, z = mc.player.getZ() + (random.nextDouble() - 0.5) * 36;
            int y = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (Math.abs(y - mc.player.getY()) < 9 && mc.level.getBlockState(BlockPos.containing(x, y - 0.5, z)).is(Mars.GROUND)) mc.level.addParticle(Mars.DUST.get(), x, y + 0.15, z, 0.10 + random.nextDouble() * 0.08, 0.012, 0.05);
        }
    }

    /** Уровень скафандра, топлива и ракеты в подсказке предмета. */
    @SubscribeEvent
    public static void tier(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        int tier = event.getItemStack().is(Mars.TIER_1) ? 1 : event.getItemStack().is(Mars.TIER_2) ? 2 : event.getItemStack().is(Mars.TIER_3) ? 3 : event.getItemStack().is(Mars.TIER_4) ? 4 : event.getItemStack().is(Mars.TIER_5) ? 5 : event.getItemStack().is(Mars.TIER_6) ? 6 : event.getItemStack().is(Mars.TIER_7) ? 7 : event.getItemStack().is(Mars.TIER_8) ? 8 : event.getItemStack().is(Mars.TIER_9) ? 9 : 0;
        if (tier > 0) event.getToolTip().add(1, Component.translatable("pocketsun.tier", tier).withStyle(tier == 1 ? net.minecraft.ChatFormatting.GOLD : tier == 2 ? net.minecraft.ChatFormatting.LIGHT_PURPLE : tier == 3 ? net.minecraft.ChatFormatting.RED : tier == 4 ? net.minecraft.ChatFormatting.YELLOW : tier == 5 ? net.minecraft.ChatFormatting.AQUA : tier == 6 ? net.minecraft.ChatFormatting.WHITE : tier == 7 ? net.minecraft.ChatFormatting.DARK_AQUA : tier == 8 ? net.minecraft.ChatFormatting.BLUE : net.minecraft.ChatFormatting.GOLD));
    }

    private static boolean dark;

    private static float random(Minecraft mc) {
        return mc.level.random.nextFloat();
    }

    /** Затмение случается раз в несколько суток и длится секунды: предупреждаем, чтобы успели поднять голову. */
    private static void eclipse(Minecraft mc, float open) {
        float now = dev.holyalt.pocketsun.mars.Moons.eclipse(mc.level, 0);
        if (now > 0.02f && !dark && open > 0.5f) mc.player.displayClientMessage(Component.translatable("pocketsun.eclipse"), true);
        dark = now > 0.02f;
    }

    /** Поземка: струйки пыли змеятся по равнине по ветру. Для каждой - место и остаток жизни. */
    private static final double[][] snakes = new double[6][];

    private static void snakes(Minecraft mc, float open) {
        if (open < 0.6f || !PocketSun.DUST_DEVILS.get()) return;
        RandomSource random = mc.level.random;
        long now = mc.level.getGameTime();
        double wind = now / 900.0;
        int count = mc.options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST ? 2 : storm > 0.2f ? 6 : 4;
        for (int i = 0; i < count; i++) {
            double[] s = snakes[i];
            if (s == null || s[2]-- <= 0 || mc.player.distanceToSqr(s[0], mc.player.getY(), s[1]) > 40 * 40) {
                if (random.nextInt(50) != 0) {
                    snakes[i] = null;
                    continue;
                }
                double a = random.nextDouble() * Math.PI * 2, far = 6 + random.nextDouble() * 20;
                s = snakes[i] = new double[]{mc.player.getX() + Math.cos(a) * far, mc.player.getZ() + Math.sin(a) * far, 90 + random.nextInt(80), random.nextDouble() * 6};
            }
            double turn = wind + 0.75 * Math.sin(now * 0.11 + s[3]), v = 0.30 + 0.25 * storm;
            for (int step = 0; step < 2; step++) {
                s[0] += Math.cos(turn) * v / 2;
                s[1] += Math.sin(turn) * v / 2;
                int y = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(s[0]), Mth.floor(s[1]));
                if (Math.abs(y - mc.player.getY()) > 10 || !mc.level.getBlockState(BlockPos.containing(s[0], y - 0.5, s[1])).is(Mars.GROUND)) continue;
                mc.level.addParticle(Mars.DUST.get(), s[0] + random.nextGaussian() * 0.12, y + 0.08, s[1] + random.nextGaussian() * 0.12, Math.cos(turn) * 0.07, 0.004, Math.sin(turn) * 0.07);
                if (random.nextInt(9) == 0) mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Mars.SAND.get().defaultBlockState()), s[0], y + 0.1, s[1], Math.cos(turn) * 3, 0.8, Math.sin(turn) * 3);
            }
        }
    }

    /** Значения для шейдеров неба. */
    private static float air(int kind) {
        return air[kind] * air[kind] * (3 - 2 * air[kind]);
    }

    private static long guardian;
    private static final net.minecraft.sounds.Music BATTLE = new net.minecraft.sounds.Music(net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(Mars.id("music_guardian"))), 0, 0, true);

    /** Пока на экране полоса Верховного стража, играет его тема. */
    @SubscribeEvent
    public static void bossBar(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (event.getBossEvent().getName().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents name && name.getKey().equals("entity.pocketsun.high_sentinel")) guardian = net.minecraft.Util.getMillis();
    }

    @SubscribeEvent
    public static void music(net.neoforged.neoforge.client.event.SelectMusicEvent event) {
        if (net.minecraft.Util.getMillis() - guardian < 3000) event.setMusic(BATTLE);
        else if (net.minecraft.Util.getMillis() - folk < 4000) event.setMusic(SHORE);
    }

    private static long folk;
    private static final net.minecraft.sounds.Music SHORE = new net.minecraft.sounds.Music(net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(Mars.id("music_shore"))), 200, 1200, true);

    /** В посёлке у реки играет своя мелодия. */
    private static void shore(Minecraft mc) {
        if (mc.level.getGameTime() % 20 != 0) return;
        for (var martian : mc.level.getEntitiesOfClass(dev.holyalt.pocketsun.mars.Martian.class, mc.player.getBoundingBox().inflate(34, 16, 34))) if (martian.act() != dev.holyalt.pocketsun.mars.Martian.FROZEN && !Director.running()) folk = net.minecraft.Util.getMillis();
    }

    // пылевой смерч: положение, направление, остаток жизни
    private static double devilX, devilZ, devilAngle;
    private static int devil;

    private static void ambience(Minecraft mc) {
        RandomSource random = mc.level.random;
        alarm(mc);
        shore(mc);
        devil(mc, random);
    }

    private static void alarm(Minecraft mc) {
        if (status != null && !status.safe() && !mc.player.isCreative() && !mc.player.isSpectator()) {
            long time = mc.level.getGameTime();
            if (status.air() < 1200 && time % (status.air() < 400 ? 12 : 30) == 0) Sounds.play("air_alarm", SoundSource.PLAYERS, 0.35f);
            if (!PocketSun.SUIT_SOUND.get() && status.air() < 2400 && time % 70 == 0 && dev.holyalt.pocketsun.mars.Oxygen.hasHelmet(mc.player)) Sounds.play("breath", SoundSource.PLAYERS, 0.6f);
        }
    }

    private static void devil(Minecraft mc, RandomSource random) {
        if (!PocketSun.DUST_DEVILS.get()) return;
        if (devil <= 0) {
            if (random.nextInt(900) != 0 || !mc.level.isDay() || storm > 0.1f || blue() > 0.4f) return;
            double angle = random.nextDouble() * Math.PI * 2, far = 24 + random.nextDouble() * 30;
            devilX = mc.player.getX() + Math.cos(angle) * far;
            devilZ = mc.player.getZ() + Math.sin(angle) * far;
            devilAngle = random.nextDouble() * Math.PI * 2;
            devil = 400;
        }
        devil--;
        devilAngle += (random.nextDouble() - 0.5) * 0.12;
        devilX += Math.cos(devilAngle) * 0.11;
        devilZ += Math.sin(devilAngle) * 0.11;
        int ground = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) devilX, (int) devilZ);
        boolean fast = mc.options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST;
        float life = Math.min(1, Math.min(devil, 400 - devil) / 60f);
        for (int i = 0; i < (fast ? 7 : 20); i++) {
            double h = random.nextDouble(), turn = mc.level.getGameTime() * 0.55 + h * 9 + i * Math.PI * 2 / 3;
            double r = (0.5 + 2.6 * h * h) * (0.8 + 0.4 * random.nextDouble());
            // клубы закручиваются по спирали вверх
            mc.level.addAlwaysVisibleParticle(Mars.DUST.get(), true, devilX + Math.cos(turn) * r, ground + h * 15 * life, devilZ + Math.sin(turn) * r, -Math.sin(turn) * (0.16 + 0.2 * h), 0.08 + 0.05 * random.nextDouble(), Math.cos(turn) * (0.16 + 0.2 * h));
        }
    }

    /** Стекло шлема: рамка, блик и пыль в бурю. Рисуется под интерфейсом. */
    @SubscribeEvent
    public static void visor(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!inSpace() || mc.player == null || !PocketSun.VISOR.get() || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson() || !dev.holyalt.pocketsun.mars.Oxygen.hasHelmet(mc.player)) return;
        GuiGraphics g = event.getGuiGraphics();
        RenderSystem.enableBlend();
        g.blit(VISOR, 0, 0, g.guiWidth(), g.guiHeight(), 0, 0, 256, 144, 256, 144);
        if (storm > 0.02f) g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (46 * storm) << 24 | 0xB0683A);
        if (VenusClient.here(mc)) VenusClient.visor(g, mc);
        if (MercuryClient.here(mc)) MercuryClient.visor(g, mc);
        if (status != null && !status.safe() && status.air() < 1200) {
            int a = (int) (50 + 40 * Math.sin(mc.level.getGameTime() * 0.35)) << 24 | 0xC02A1C;
            int e = g.guiHeight() / 7;
            g.fillGradient(0, 0, g.guiWidth(), e, a, 0x00C02A1C);
            g.fillGradient(0, g.guiHeight() - e, g.guiWidth(), g.guiHeight(), 0x00C02A1C, a);
        }
        RenderSystem.disableBlend();
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (!onMars()) return;
        float clear = blue();
        if (clear > 0.01f) {
            Minecraft mc = Minecraft.getInstance();
            float up = Mth.cos(mc.level.getSunAngle((float) event.getPartialTick())), day = Mth.clamp(up * 2.6f + 0.42f, 0, 1), low = Mth.clamp(1 - Math.abs(up - 0.04f) * 3.2f, 0, 1) * 0.75f, gray = 1 - 0.45f * wet;
            float r = Mth.lerp(day, 0.030f, Mth.lerp(low, 0.60f, 0.86f) * gray), g = Mth.lerp(day, 0.042f, Mth.lerp(low, 0.76f, 0.62f) * gray), b = Mth.lerp(day, 0.085f, Mth.lerp(low, 0.94f, 0.52f) * (1 - 0.52f * wet));
            event.setRed(Mth.lerp(clear, event.getRed(), r));
            event.setGreen(Mth.lerp(clear, event.getGreen(), g));
            event.setBlue(Mth.lerp(clear, event.getBlue(), b));
        }
        if (storm < 0.01f) return;
        float light = 0.25f + 0.75f * Math.min(1, event.getRed() * 1.4f);
        event.setRed(event.getRed() + (0.62f * light - event.getRed()) * storm);
        event.setGreen(event.getGreen() + (0.36f * light - event.getGreen()) * storm);
        event.setBlue(event.getBlue() + (0.20f * light - event.getBlue()) * storm);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (!onMars()) return;
        // без своего шейдера дымку изображает обычный туман
        if (storm < 0.01f && Haze.on() && Haze.open > 0.5f && Haze.shaderpack()) {
            event.setNearPlaneDistance(event.getFarPlaneDistance() * 0.3f);
            event.setCanceled(true);
            return;
        }
        if (storm < 0.01f) return;
        float far = event.getFarPlaneDistance(), near = event.getNearPlaneDistance();
        event.setFarPlaneDistance(far + (Math.min(far, 26) - far) * storm);
        event.setNearPlaneDistance(near + (Math.min(near, 1) - near) * storm);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!inSpace() || status == null || mc.options.hideGui || mc.player == null || mc.player.isCreative() || mc.player.isSpectator()) return;
        GuiGraphics g = event.getGuiGraphics();
        // пара баллонов слева: пустые, поверх них заполненная часть
        int x = 6, y = 22, w = 44, h = 26;
        int air = shown < 0 ? status.air() : Math.round(shown);
        float f = Math.min(1, air / (float) Math.max(1, status.max()));
        boolean filling = status.air() - air > 60;
        boolean alarm = !status.safe() && status.air() < 1200;
        boolean blink = alarm && mc.level.getGameTime() / 6 % 2 == 0;
        int full = Math.round((h - 8) * f) + (f > 0 ? 3 : 0);
        g.blit(OXYGEN, x, y, 0, 0, w, h, 60, 52);
        g.blit(OXYGEN, x, y + h - full, 0, 26 + h - full, w, full, 60, 52);
        // при вдохе по баллонам бегут пузырьки
        if (filling) for (int k = 0; k < 6; k++) {
            int rise = (int) ((mc.level.getGameTime() * 2 + k * 9) % Math.max(4, h - 8)), bx = x + (k % 2 == 0 ? 6 : 28) + k * 5 % 11;
            g.fill(bx, y + h - 4 - rise, bx + 1, y + h - 3 - rise, 0xE0F2FFFF);
        }
        int seconds = air / 20;
        String text = status.safe() ? Math.round(f * 100) + "%" : String.format("%d:%02d", seconds / 60, seconds % 60);
        int color = blink ? 0xFFFF5040 : filling ? 0xFF7CE8FF : status.safe() ? 0xFF58FF8C : 0xFFC0FBFF;
        g.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + h + 2, color);
        if (status.storm() && !VenusClient.here(mc) && !MercuryClient.here(mc)) g.fill(x + 8, y + h + 13, x + w - 8, y + h + 15, mc.level.getGameTime() / 8 % 2 == 0 ? 0xFFF0A830 : 0xFF6A4A18);
        // радиация: знак и время, которое ещё держит защита
        if (VenusClient.here(mc)) VenusClient.hud(mc, g, status, x, y + h + 14);
        else if (MercuryClient.here(mc)) MercuryClient.hud(mc, g, status, x, y + h + 14);
        else if (FarClient.here(mc)) FarClient.hud(mc, g, status, x, y + h + 14);
        else if (status.shield() >= 0) {
            int left = status.shield() / 20, ry = y + h + (status.storm() ? 18 : 14);
            boolean bad = left < 60, flash = bad && mc.level.getGameTime() / 6 % 2 == 0;
            int tone = status.shield() == 0 ? 0xFFFF5040 : flash ? 0xFFFFFFFF : bad ? 0xFFFFA83C : 0xFFF8E04A;
            g.fill(x + 4, ry, x + 13, ry + 9, 0xC014121A);
            for (int[] b : new int[][]{{4, 4}, {2, 1}, {3, 2}, {6, 1}, {5, 2}, {1, 5}, {2, 5}, {6, 5}, {7, 5}, {4, 7}, {3, 7}, {5, 7}, {2, 2}, {6, 2}, {4, 6}}) g.fill(x + 4 + b[0], ry + b[1], x + 5 + b[0], ry + b[1] + 1, tone);
            g.drawString(mc.font, String.format("%d:%02d", left / 60, left % 60), x + 17, ry + 1, tone);
        }
        // заряд скафандра: молния и столбик справа от баллонов
        if (status.charge() > 60) {
            float k = MenuMotion.smooth("charge", status.charge() / 1000f, 0.9f);
            boolean hot = k > 0.7f && mc.level.getGameTime() / 4 % 2 == 0;
            int cx = x + w + 4, tone = hot ? 0xFFFFFFFF : k > 0.35f ? 0xFFFFE04A : 0xFF8FB4FF;
            g.fill(cx, y, cx + 7, y + h, 0xC014121A);
            g.fill(cx + 1, y + h - 1 - (int) ((h - 2) * k), cx + 6, y + h - 1, tone);
            for (int[] b : new int[][]{{4, 0}, {3, 1}, {2, 2}, {3, 2}, {4, 2}, {3, 3}, {2, 4}}) g.fill(cx + b[0], y + h + 3 + b[1], cx + b[0] + 1, y + h + 4 + b[1], tone);
        }
        if (alarm && status.air() > 0 || status.air() == 0) {
            Component warn = Component.translatable("pocketsun.air.low");
            g.drawString(mc.font, warn, (g.guiWidth() - mc.font.width(warn)) / 2, g.guiHeight() / 2 + 24, blink ? 0xFFFF5040 : 0xFFFFD0C0);
        }
    }

    /** Небо: пыльный день, голубой закат, звёзды, две луны и то, что осталось от Земли. */
    static class Sky extends DimensionSpecialEffects {
        Sky() {
            super(Float.NaN, true, SkyType.NORMAL, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
            return color.multiply(brightness * 0.93 + 0.07, brightness * 0.93 + 0.07, brightness * 0.91 + 0.09);
        }

        @Override
        public boolean isFoggyAt(int x, int z) {
            return false;
        }

        @Override
        public float[] getSunriseColor(float time, float partial) {
            return null;
        }

        @Override
        public boolean renderClouds(ClientLevel level, int ticks, float partial, PoseStack pose, double x, double y, double z, Matrix4f view, Matrix4f projection) {
            return true;
        }

        @Override
        public boolean renderSnowAndRain(ClientLevel level, int ticks, float partial, LightTexture light, double x, double y, double z) {
            return true;
        }

        @Override
        public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
            return true;
        }

        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
            ShaderInstance shader = SunShaders.marsSky;
            if (shader == null || foggy) return true;
            float[] fog = RenderSystem.getShaderFogColor();
            int r = (int) (255 * clamp(fog[0])), gr = (int) (255 * clamp(fog[1])), bl = (int) (255 * clamp(fog[2]));
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            shader.safeGetUniform("Look").set(level.getTimeOfDay(partial), storm);
            float[] moons = dev.holyalt.pocketsun.mars.Moons.places(level, partial);
            shader.safeGetUniform("Moons").set(moons[0], moons[1], moons[2], moons[3]);
            shader.safeGetUniform("Air").set(air(3), air(4), Math.max(air(1), air(2) * 0.5f), flash);
            shader.safeGetUniform("Terra").set(blue(), step(0.40f, 0.95f), wet, status == null ? 0f : (float) status.mirrors());
            RenderSystem.setShader(() -> shader);
            cube(r, gr, bl);
            return true;
        }

        /** Куб вокруг камеры, на котором шейдер рисует небо. */
        static void cube(int r, int gr, int bl) {
            RenderSystem.depthMask(false);
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            float s = 64;
            float[][] cube = {{-1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1, -1}, {-1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1}, {-1, -1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1},
                    {1, -1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1}, {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1}, {-1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1}};
            for (float[] q : cube) for (int k = 0; k < 12; k += 3) b.addVertex(q[k] * s, q[k + 1] * s, q[k + 2] * s).setUv(0, 0).setColor(r, gr, bl, 255);
            BufferUploader.drawWithShader(b.buildOrThrow());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }

        private static float clamp(float v) {
            return Math.max(0, Math.min(1, v));
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            // во время затмения открытая равнина темнеет
            float left = 1 - 0.55f * dev.holyalt.pocketsun.mars.Moons.eclipse(level, partial) * y / 15f;
            float red = 1 - blue();
            left *= 1 - 0.22f * wet * y / 15f;
            colors.set(Math.min(1, colors.x * (1 + 0.04f * red)) * left, colors.y * (1 - 0.015f * red) * left, colors.z * (1 - 0.07f * red) * left);
        }
    }

    /** Небо спутника: воздуха нет, поэтому звёзды видны и днём, а полнеба занимает Марс. */
    static class MoonSky extends DimensionSpecialEffects {
        MoonSky() {
            super(Float.NaN, true, SkyType.NORMAL, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
            return Vec3.ZERO;
        }

        @Override
        public boolean isFoggyAt(int x, int z) {
            return false;
        }

        @Override
        public float[] getSunriseColor(float time, float partial) {
            return null;
        }

        @Override
        public boolean renderClouds(ClientLevel level, int ticks, float partial, PoseStack pose, double x, double y, double z, Matrix4f view, Matrix4f projection) {
            return true;
        }

        @Override
        public boolean renderSnowAndRain(ClientLevel level, int ticks, float partial, LightTexture light, double x, double y, double z) {
            return true;
        }

        @Override
        public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
            return true;
        }

        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera, Matrix4f projection, boolean foggy, Runnable setupFog) {
            ShaderInstance shader = SunShaders.moonSky;
            if (shader == null || foggy) return true;
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            // время суток, какой это спутник, насколько ожил Марс
            shader.safeGetUniform("Look").set(level.getTimeOfDay(partial), level.dimension() == dev.holyalt.pocketsun.mars.Space.PHOBOS ? 0f : 1f, status == null ? 0f : status.terra() / 1000f, 0f);
            RenderSystem.setShader(() -> shader);
            Sky.cube(255, 255, 255);
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            // ночью поверхность подсвечивает Марс
            float glow = 0.13f * y / 15f * (1 - Math.min(1, darken));
            colors.set(Math.min(1, colors.x + glow), Math.min(1, colors.y + glow * 0.62f), Math.min(1, colors.z + glow * 0.45f));
        }
    }

    static class MeteorRenderer extends EntityRenderer<Meteor> {
        MeteorRenderer(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 0;
        }

        @Override
        public void render(Meteor meteor, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            pose.translate(0, 1.5, 0);
            float t = meteor.tickCount + partial;
            pose.mulPose(Axis.YP.rotationDegrees(t * 7));
            pose.mulPose(Axis.XP.rotationDegrees(t * 11));
            int part = 0;
            for (int x = -2; x <= 2; x++)
                for (int y = -2; y <= 2; y++)
                    for (int z = -2; z <= 2; z++) {
                        int d = x * x + y * y + z * z;
                        if (d > 5 || d < 2) continue;
                        part++;
                        pose.pushPose();
                        pose.translate(x - 0.5, y - 0.5, z - 0.5);
                        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(meteor.variant() == Meteor.IRON ? (part % 4 == 0 ? Mars.IRIDIUM_ORE : part % 4 == 1 ? Mars.CRUST : Mars.METEORITE).get().defaultBlockState() : part % 3 == 0 ? Mars.CRUST.get().defaultBlockState() : EarthFragment.face(meteor.variant(), part * 7 / 3),
                                pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                        pose.popPose();
                    }
            pose.popPose();
            super.render(meteor, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Meteor meteor) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }

    @EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {

        @SubscribeEvent
        public static void effects(RegisterDimensionSpecialEffectsEvent event) {
            event.register(Mars.id("mars"), new Sky());
            event.register(Mars.id("moon"), new MoonSky());
            event.register(Mars.id("venus"), new VenusClient.Sky());
            event.register(Mars.id("mercury"), new MercuryClient.Sky());
            event.register(Mars.id("belt"), new FarClient.Sky(0));
            event.register(Mars.id("jupiter"), new FarClient.Sky(1));
            event.register(Mars.id("saturn"), new FarClient.Sky(7));
            for (int i = 0; i < dev.holyalt.pocketsun.mars.Galilean.NAMES.size(); i++) event.register(Mars.id(dev.holyalt.pocketsun.mars.Galilean.NAMES.get(i)), new FarClient.Sky(i < 5 ? 2 + i : i < 8 ? 3 + i : new int[]{12, 14, 15, 17, 18, 19, 20, 21, 22, 23}[i - 8]));
            event.register(Mars.id("uranus"), new FarClient.Sky(13));
            event.register(Mars.id("neptune"), new FarClient.Sky(16));
            event.register(Mars.id("station"), new OutpostClient.Sky());
            event.register(Mars.id("earth"), new EndingClient.Sky());
        }

        /** Если стоит Ad Astra, марсианские блоки берут текстуры прямо из него. */
        @SubscribeEvent
        public static void packs(net.neoforged.neoforge.event.AddPackFindersEvent event) {
            if (event.getPackType() != net.minecraft.server.packs.PackType.CLIENT_RESOURCES || !net.neoforged.fml.ModList.get().isLoaded("ad_astra")) return;
            event.addPackFinders(Mars.id("resourcepacks/ad_astra_mars"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES, Component.literal("Collapse planet: Ad Astra Mars"),
                    net.minecraft.server.packs.repository.PackSource.BUILT_IN, true, net.minecraft.server.packs.repository.Pack.Position.TOP);
        }

        @SubscribeEvent
        public static void particles(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(Mars.MOTE.get(), DustMote.Provider::new);
            event.registerSpriteSet(Mars.FIREFLY.get(), DustMote.Glow::new);
            event.registerSpriteSet(Mars.DUST.get(), sprites -> new DustPuff.Provider(sprites, false));
            event.registerSpriteSet(Mars.DRY_SNOW.get(), sprites -> new DustPuff.Provider(sprites, true));
        }

        @SubscribeEvent
        public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
            event.enqueueWork(ItemMotion::properties);
            event.enqueueWork(() -> {
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(Mars.METHANE.get(), net.minecraft.client.renderer.RenderType.translucent());
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(Mars.METHANE_FLOW.get(), net.minecraft.client.renderer.RenderType.translucent());
            });
        }

        @SubscribeEvent
        public static void motions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
            ItemMotion.register(event);
            SuitModels.register(event);
        }

        @SubscribeEvent
        public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
            event.register(Mars.MACHINE_MENU.get(), MachineScreen::new);
            event.register(Mars.CARGO_MENU.get(), CargoScreen::new);
            event.register(Mars.GRAND_MENU.get(), GrandScreen::new);
            event.register(Mars.MINER_MENU.get(), MinerScreen::new);
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            LifeRenderer.layers(event);
            event.registerLayerDefinition(MaglevRenderer.ENGINE, MobShapes::maglevEngine);
            event.registerLayerDefinition(MaglevRenderer.CARGO, MobShapes::maglevCargo);
            SuitModels.layers(event);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.SPARK), RoverShapes::spark);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.TWIN), RoverShapes::twin);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.ATLAS), RoverShapes::atlas);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.NOMAD), RoverShapes::nomad);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.SALAMANDER), RoverShapes::salamander);
            event.registerLayerDefinition(RoverRenderer.layer(dev.holyalt.pocketsun.mars.Rover.Kind.NAUTILUS), RoverShapes::nautilus);
        }

        @SubscribeEvent
        public static void worn(EntityRenderersEvent.AddLayers event) {
            JetpackClient.attach(event);
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            Mars.ROVERS.forEach((kind, type) -> event.registerEntityRenderer(type.get(), context -> new RoverRenderer(context, kind)));
            event.registerEntityRenderer(Mars.CREWMATE.get(), EndingClient.Crew::new);
            event.registerEntityRenderer(Mars.METEOR.get(), MeteorRenderer::new);
            event.registerEntityRenderer(Mars.SHIP.get(), ShipRenderer::new);
            event.registerEntityRenderer(Mars.ENGINE_CAR.get(), MaglevRenderer::new);
            event.registerEntityRenderer(Mars.CARGO_CAR.get(), MaglevRenderer::new);
            LifeRenderer.register(event);
            event.registerBlockEntityRenderer(Mars.TABLE_ENTITY.get(), context -> new Hologram());
            event.registerBlockEntityRenderer(Mars.MINER_ENTITY.get(), context -> new MinerScreen.Craft());
            event.registerBlockEntityRenderer(Mars.YARD_ENTITY.get(), context -> new OutpostClient.Yard());
            event.registerBlockEntityRenderer(Mars.MACHINE_ENTITY.get(), context -> new BaseRenderers.Drill());
            event.registerBlockEntityRenderer(Mars.TITAN_ENTITY.get(), context -> new BaseRenderers.Blueprint());
            event.registerBlockEntityRenderer(Mars.SEISMOGRAPH_ENTITY.get(), context -> new BaseRenderers.Needle());
            event.registerBlockEntityRenderer(Mars.STATION_ENTITY.get(), context -> new BaseRenderers.Station());
            event.registerBlockEntityRenderer(Mars.CARGO_ENTITY.get(), context -> new BaseRenderers.Port());
            event.registerBlockEntityRenderer(Mars.PROBE_ENTITY.get(), context -> new BaseRenderers.Probe());
            event.registerBlockEntityRenderer(Mars.SYSTEM_CORE_ENTITY.get(), context -> new BaseRenderers.Orrery());
        }

        @SubscribeEvent
        public static void models(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
            event.register(BaseRenderers.BIT);
            event.register(BaseRenderers.MINER);
            for (var part : OutpostClient.PARTS) event.register(part);
            event.register(BaseRenderers.ROTOR);
            event.register(BaseRenderers.CUPS);
            event.register(BaseRenderers.VANE);
            event.register(BaseRenderers.DRONE);
            event.register(BaseRenderers.PROBE);
            event.register(BaseRenderers.VOYAGER);
            event.register(BaseRenderers.TUBE);
            event.register(BaseRenderers.NOSE);
        }
    }
}
