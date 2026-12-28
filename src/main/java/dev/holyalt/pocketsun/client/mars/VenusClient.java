package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Radiation;
import dev.holyalt.pocketsun.mars.Space;
import dev.holyalt.pocketsun.mars.Venus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Венера глазами игрока: небо, туман, погода, приборы шлема. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class VenusClient {
    /** Плавная сила кислотного дождя, грозы, урагана и извержения. */
    private static float acid, storm, gale, fire, flash, open, under;
    private static BlockPos volcano;
    private static int burning, wind, creak = 200, rumble;

    static boolean here(Minecraft mc) {
        return mc.level != null && mc.level.dimension() == Space.VENUS;
    }

    /** Сколько жары дрожит в воздухе перед глазами. */
    public static float haze() {
        return open;
    }

    static void erupt(BlockPos at, int ticks) {
        volcano = at;
        burning = ticks;
        Tremor.start(new MarsNetwork.Shake(at, 1, 160));
    }

    static void off() {
        acid = storm = gale = fire = flash = 0;
        burning = 0;
    }

    private static float follow(float now, boolean on, float speed) {
        return now + Mth.clamp((on ? 1 : 0) - now, -speed, speed);
    }

    static void tick(Minecraft mc, MarsNetwork.Status status) {
        int now = status == null ? Venus.CALM : status.weather();
        acid = follow(acid, now == Venus.ACID, 0.008f);
        storm = follow(storm, now == Venus.STORM, 0.008f);
        gale = follow(gale, now == Venus.GALE, 0.010f);
        if (burning > 0) burning--;
        fire = follow(fire, burning > 0, 0.012f);
        flash = mc.level.getSkyFlashTime() > 0 ? 1 : flash * 0.72f;
        BlockPos eye = BlockPos.containing(mc.player.getEyePosition());
        boolean safe = status != null && status.safe();
        open += ((safe ? 0 : mc.level.getBrightness(LightLayer.SKY, eye) / 15f) - open) * 0.05f;
        // в трубке туман темнее и краснее, а вместо ветра гудит лава
        under += ((safe ? 0 : 1 - mc.level.getBrightness(LightLayer.SKY, eye) / 15f) - under) * 0.06f;
        if (under > 0.8f && mc.player.getY() < 50 && --rumble <= 0) {
            Sounds.play("tube_rumble", SoundSource.AMBIENT, 0.5f * under, 0.9f + 0.2f * mc.level.random.nextFloat());
            rumble = 210;
        }
        RandomSource random = mc.level.random;
        // пепел и искры в горячем воздухе
        if (open > 0.2f) for (int i = 0; i < 2 + 5 * fire; i++) mc.level.addParticle(fire > 0.3f && i % 2 == 0 ? ParticleTypes.ASH : ParticleTypes.WHITE_ASH, at(mc, random, 26), mc.player.getY() + random.nextDouble() * 14 - 2, mc.player.getZ() + (random.nextDouble() - 0.5) * 26, 0, 0, 0);
        rain(mc, random, eye);
        if (gale > 0.05f) gust(mc, random);
        if (--wind <= 0 && gale > 0.1f) {
            Sounds.play("storm", SoundSource.WEATHER, 0.3f + 0.7f * gale * open, 0.7f);
            wind = 150;
        }
        // корпус и стены потрескивают под давлением
        if (safe && --creak <= 0) {
            Sounds.play("hull_creak", SoundSource.AMBIENT, 0.35f + 0.3f * random.nextFloat(), 0.8f + 0.4f * random.nextFloat());
            creak = 260 + random.nextInt(420);
        }
    }

    private static double at(Minecraft mc, RandomSource random, int wide) {
        return mc.player.getX() + (random.nextDouble() - 0.5) * wide;
    }

    private static void rain(Minecraft mc, RandomSource random, BlockPos eye) {
        if (acid < 0.05f) return;
        for (int i = 0; i < 22 * acid; i++) {
            int x = eye.getX() + random.nextInt(25) - 12, z = eye.getZ() + random.nextInt(25) - 12, y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (Math.abs(y - eye.getY()) > 14) continue;
            // капля шипит на раскалённом камне и уходит паром
            mc.level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.CLOUD : ParticleTypes.SMOKE, x + random.nextDouble(), y + 0.05, z + random.nextDouble(), 0, 0.03, 0);
        }
        if (mc.level.getGameTime() % 9 == 0) {
            boolean under = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ()) > eye.getY() + 1;
            mc.level.playLocalSound(eye, SoundEvents.FIRE_EXTINGUISH, SoundSource.WEATHER, (under ? 0.03f : 0.07f) * acid, 1.6f + random.nextFloat() * 0.4f, false);
            mc.level.playLocalSound(eye, under ? SoundEvents.WEATHER_RAIN_ABOVE : SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, (under ? 0.08f : 0.2f) * acid, 0.7f, false);
        }
    }

    private static void gust(Minecraft mc, RandomSource random) {
        double angle = mc.level.getGameTime() / 1400.0;
        for (int i = 0; i < 28 * gale; i++) {
            double x = at(mc, random, 28), y = mc.player.getY() + random.nextDouble() * 9 - 2, z = mc.player.getZ() + (random.nextDouble() - 0.5) * 28;
            if (mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(x, y, z)) < 14) continue;
            double v = 0.45 + random.nextDouble() * 0.45;
            if (i % 4 == 0) mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Mars.VENUS_REGOLITH.get().defaultBlockState()), x, y, z, Math.cos(angle) * 11, 0.6, Math.sin(angle) * 11);
            else mc.level.addParticle(Mars.DUST.get(), x, y, z, Math.cos(angle) * v, (random.nextDouble() - 0.4) * 0.05, Math.sin(angle) * v);
        }
    }

    @SubscribeEvent
    public static void level(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || !here(Minecraft.getInstance())) return;
        Fountain.render(event, volcano, fire);
        Rain.render(event, acid * 0.9f, 1, 0.86f, 0.42f);
    }

    // ------------------------------------------------------------------ туман

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (!here(Minecraft.getInstance()) || event.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        float deep = under * (float) Mth.clamp((70 - event.getCamera().getPosition().y) / 24, 0, 1), dark = (1 - 0.66f * deep) * (1 - 0.42f * storm) * (1 - 0.22f * acid) * (1 - 0.30f * fire), light = flash * (0.25f + 0.5f * storm);
        event.setRed(Math.min(1, event.getRed() * dark * (1 + 0.10f * fire) + light * 0.5f));
        event.setGreen(Math.min(1, event.getGreen() * dark * (1 - 0.18f * fire) * (1 - 0.35f * deep) + light * 0.5f));
        event.setBlue(Math.min(1, event.getBlue() * dark * (1 - 0.25f * fire) * (1 - 0.55f * deep) + light * 0.65f));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (!here(Minecraft.getInstance()) || event.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        double y = event.getCamera().getPosition().y;
        // внизу воздух гуще, на вершинах видно дальше
        float base = (float) Mth.clamp(118 + (y - 70) * 0.9, 84, 230), far = Mth.lerp(gale, Mth.lerp(Math.max(acid, storm * 0.7f), base, base * 0.68f), 30);
        event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), far));
        event.setNearPlaneDistance(event.getFarPlaneDistance() * 0.04f);
        event.setCanceled(true);
    }

    // ------------------------------------------------------------------ приборы

    /** Температура, давление и сколько ещё выдержит скафандр. */
    static void hud(Minecraft mc, GuiGraphics g, MarsNetwork.Status status, int x, int y) {
        // скафандр третьего уровня тратит охлаждение вчетверо медленнее
        int left = Math.max(0, status.shield()) / 20 * (Radiation.tier(mc.player) >= 3 ? 4 : 1);
        float k = MenuMotion.smooth("venus_suit", status.shield() / (float) Radiation.FULL, 0.92f);
        boolean blink = left < 60 && mc.level.getGameTime() / 6 % 2 == 0;
        int tone = left == 0 || blink ? 0xFFFF5040 : left < 60 ? 0xFFFFA83C : k > 0.6f ? 0xFF7CE8FF : 0xFFF8E04A;
        // столбик охлаждения
        g.fill(x, y, x + 44, y + 5, 0xC014121A);
        g.fill(x + 1, y + 1, x + 1 + Math.round(42 * Mth.clamp(k, 0, 1)), y + 4, tone);
        String time = String.format("%d:%02d", left / 60, left % 60);
        g.drawString(mc.font, time, x + (44 - mc.font.width(time)) / 2, y + 8, tone);
        g.drawString(mc.font, status.terra() + " °C", x, y + 20, 0xFFFFB060);
        g.drawString(mc.font, status.mirrors() / 10 + " " + net.minecraft.client.resources.language.I18n.get("pocketsun.venus.atm"), x, y + 30, 0xFFD8C8A8);
        if (status.weather() == Venus.ACID) g.drawString(mc.font, net.minecraft.client.resources.language.I18n.get("pocketsun.venus.acid"), x, y + 40, mc.level.getGameTime() / 8 % 2 == 0 ? 0xFFE8F060 : 0xFF9CA83C);
    }

    /** Капли кислоты ползут по стеклу шлема. */
    static void visor(GuiGraphics g, Minecraft mc) {
        if (acid * open < 0.05f) return;
        float t = mc.level.getGameTime() % 100000 + mc.getTimer().getGameTimeDeltaPartialTick(false);
        for (int i = 0; i < 26; i++) {
            float life = 90 + i * 37 % 70, k = (t + i * 53) % life / life;
            int turn = (int) ((t + i * 53) / life), seed = i * 7919 + turn * 104729;
            float x = (seed * 31 & 1023) / 1023f * g.guiWidth(), y = (seed * 17 >> 3 & 1023) / 1023f * g.guiHeight() * 0.8f + k * k * 46;
            int size = 2 + (seed >> 5 & 1), a = (int) (90 * acid * open * Math.min(1, 6 * k) * (1 - k));
            g.fill((int) x, (int) y, (int) x + size, (int) y + size + 1, a << 24 | 0xF0E890);
            g.fill((int) x, (int) y, (int) x + 1, (int) y + 1, a * 3 / 2 << 24 | 0xFFFFFF);
            if (k > 0.35f) g.fill((int) x, (int) (y - 9 * k), (int) x + 1, (int) y, a / 3 << 24 | 0xF0E890);
        }
    }

    // ------------------------------------------------------------------ небо

    static class Sky extends DimensionSpecialEffects {
        Sky() {
            super(Float.NaN, true, SkyType.NORMAL, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
            return color;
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
            ShaderInstance shader = SunShaders.venusSky;
            if (shader == null || foggy) return true;
            float[] fog = RenderSystem.getShaderFogColor();
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            shader.safeGetUniform("Look").set((1 - 0.25f * acid) * (1 - 0.35f * fire), Math.max(storm, acid * 0.35f), flash, gale);
            Vec3 to = volcano == null ? new Vec3(0, 0, 1) : Vec3.atCenterOf(volcano).subtract(camera.getPosition());
            double flat = Math.max(1, Math.hypot(to.x, to.z));
            shader.safeGetUniform("Fire").set((float) (to.x / flat), (float) Mth.clamp(to.y / flat, -0.1, 0.8), (float) (to.z / flat), fire);
            RenderSystem.setShader(() -> shader);
            MarsClient.Sky.cube((int) (255 * Mth.clamp(fog[0], 0, 1)), (int) (255 * Mth.clamp(fog[1], 0, 1)), (int) (255 * Mth.clamp(fog[2], 0, 1)));
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            // свет приходит рассеянным и рыжим; в грозу темнеет, молния на миг возвращает белый
            float k = y / 15f, dark = 1 - k * (0.12f + 0.32f * storm + 0.16f * acid + 0.22f * fire) * (1 - flash);
            colors.set(Math.min(1, colors.x * dark * (1 + 0.03f * k)), colors.y * dark * (1 - k * (0.13f + 0.08f * fire) * (1 - flash)), colors.z * dark * (1 - k * (0.36f + 0.10f * fire) * (1 - flash)));
        }
    }
}
