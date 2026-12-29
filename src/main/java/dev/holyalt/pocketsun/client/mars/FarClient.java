package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Belt;
import dev.holyalt.pocketsun.mars.Galilean;
import dev.holyalt.pocketsun.mars.Jupiter;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Radiation;
import dev.holyalt.pocketsun.mars.Saturn;
import dev.holyalt.pocketsun.mars.TitanLife;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Пояс астероидов и Юпитер глазами игрока. */
@EventBusSubscriber(modid = "pocketsun", value = Dist.CLIENT)
public final class FarClient {
    /** Насколько камера ушла под кору Титана: 0 - снаружи, 1 - в пещерах. */
    private static float under(double y) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null || mc.level.dimension() != dev.holyalt.pocketsun.mars.Space.TITAN ? 0 : Mth.clamp((float) (TitanLife.CRUST + 4 - y) / 10, 0, 1);
    }

    /** Осадки: метановый дождь Титана, алмазный дождь Урана, метели Нептуна. Сила меняется плавно. */
    private static float wet;

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean titan = mc.level != null && mc.level.dimension() == dev.holyalt.pocketsun.mars.Space.TITAN, giant = mc.level != null && dev.holyalt.pocketsun.mars.IceGiant.here(mc.level), dwarf = mc.level != null && dev.holyalt.pocketsun.mars.Dwarfs.here(mc.level);
        if (!titan && !giant && !dwarf || mc.player == null) {
            wet = 0;
            return;
        }
        if (mc.isPaused()) return;
        wet += Mth.clamp((MarsClient.status() != null && MarsClient.status().storm() && under(mc.player.getEyeY()) < 0.5f ? 1 : 0) - wet, -0.008f, 0.008f);
        if (wet < 0.05f) return;
        var random = mc.level.random;
        net.minecraft.core.BlockPos eye = net.minecraft.core.BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition());
        if (titan) {
            Rain.tick(mc, wet * 0.7f);
            return;
        }
        if (dwarf) {
            // Плутон: позёмка стелется по ветру. Эрида: крупные хлопья воздуха опускаются почти отвесно
            boolean pluto = mc.level.dimension() == dev.holyalt.pocketsun.mars.Space.PLUTO;
            double turn = mc.level.getGameTime() * 0.004;
            for (int i = 0; i < 26 * wet; i++) {
                double x = eye.getX() + (random.nextDouble() - 0.5) * 34, z = eye.getZ() + (random.nextDouble() - 0.5) * 34;
                int ground = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
                double y = pluto ? ground + 0.1 + random.nextDouble() * random.nextDouble() * 5 : eye.getY() - 3 + random.nextDouble() * 14;
                if (y > ground) mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, x, y, z, pluto ? Math.cos(turn) * 0.55 : random.nextGaussian() * 0.02, pluto ? 0.03 : -0.06, pluto ? Math.sin(turn) * 0.55 : random.nextGaussian() * 0.02);
            }
            if (mc.level.getGameTime() % 150 == 0) dev.holyalt.pocketsun.client.Sounds.play("storm", net.minecraft.sounds.SoundSource.WEATHER, (pluto ? 0.22f : 0.10f) * wet);
            return;
        }
        // алмазы падают редкими искрами и звенят о палубу
        for (int i = 0; i < 7 * wet; i++) {
            double x = eye.getX() + (random.nextDouble() - 0.5) * 30, z = eye.getZ() + (random.nextDouble() - 0.5) * 30, y = eye.getY() + 4 + random.nextDouble() * 12;
            if (mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) < y) mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, x, y, z, 0.05, -0.55 - random.nextDouble() * 0.3, 0.02);
        }
        if (random.nextInt(5) == 0) mc.level.playLocalSound(eye, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.WEATHER, 0.30f * wet, 1.2f + random.nextFloat() * 0.8f, false);
        if (mc.level.getGameTime() % 150 == 0) dev.holyalt.pocketsun.client.Sounds.play("storm", net.minecraft.sounds.SoundSource.WEATHER, 0.35f * wet);
    }

    @SubscribeEvent
    public static void level(net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (wet < 0.03f || mc.level == null || event.getStage() != net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (mc.level.dimension() == dev.holyalt.pocketsun.mars.Space.TITAN) Rain.render(event, wet, 1, 0.62f, 0.28f);
    }

    /** В пещерах вместо рыжей дымки зелёная темнота. */
    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        float k = under(event.getCamera().getPosition().y);
        if (k <= 0 || event.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        event.setRed(Mth.lerp(k, event.getRed(), 0.022f));
        event.setGreen(Mth.lerp(k, event.getGreen(), 0.075f));
        event.setBlue(Mth.lerp(k, event.getBlue(), 0.080f));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        float k = under(event.getCamera().getPosition().y);
        if (k <= 0 || event.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        event.setFarPlaneDistance(Mth.lerp(k, event.getFarPlaneDistance(), Math.min(event.getFarPlaneDistance(), 104)));
        event.setNearPlaneDistance(Mth.lerp(k, event.getNearPlaneDistance(), 14));
        event.setCanceled(true);
    }

    static boolean here(Minecraft mc) {
        return mc.level != null && (Belt.here(mc.level) || Jupiter.here(mc.level) || Saturn.here(mc.level) || dev.holyalt.pocketsun.mars.IceGiant.here(mc.level) || Galilean.here(mc.level));
    }

    /** Приборы Юпитера: защита, температура и давление. В поясе радиации нет, поэтому прибор один - расстояние до ракеты. */
    static void hud(Minecraft mc, GuiGraphics g, MarsNetwork.Status status, int x, int y) {
        if (Belt.here(mc.level)) {
            double far = Math.sqrt(mc.player.distanceToSqr(0.5, Belt.TOP, 0.5));
            float turn = (float) (Math.atan2(-mc.player.getZ(), -mc.player.getX()) * 180 / Math.PI) - 90 - mc.player.getYRot();
            g.pose().pushPose();
            g.pose().translate(x + 6, y + 6, 0);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
            for (int i = 0; i < 5; i++) g.fill(-i, -5 + i, i + 1, -4 + i, 0xFF9CE8FF);
            g.fill(0, 0, 1, 5, 0xFF9CE8FF);
            g.pose().popPose();
            g.drawString(mc.font, (int) far + " " + I18n.get("pocketsun.mercury.metres"), x + 14, y + 2, 0xFFD8E8F0);
            // космические лучи грызут только старые скафандры
            if (status.shield() >= 0 && status.shield() < Radiation.FULL) {
                g.fill(x, y + 14, x + 44, y + 19, 0xC014121A);
                g.fill(x + 1, y + 15, x + 1 + Math.round(42 * Mth.clamp(status.shield() / (float) Radiation.FULL, 0, 1)), y + 18, status.shield() < 1200 ? 0xFFFF5040 : 0xFFF8E04A);
            }
            return;
        }
        long tick = mc.level.getGameTime();
        // без радиации, на Церере и Каллисто, остаётся один термометр
        boolean solid = Galilean.here(mc.level);
        if (solid && status.shield() < 0) {
            g.drawString(mc.font, status.terra() + " °C", x, y, 0xFFB8D8F0);
            return;
        }
        int left = Math.max(0, status.shield()) / 20, pressure = status.mirrors();
        float k = MenuMotion.smooth("jupiter_suit", status.shield() / (float) Radiation.FULL, 0.92f);
        boolean deep = mc.player.getY() < Jupiter.DEEP + 20;
        int tone = left == 0 || left < 60 && tick / 6 % 2 == 0 ? 0xFFFF5040 : left < 60 ? 0xFFFFA83C : k > 0.6f ? 0xFF7CE8FF : 0xFFF8E04A;
        g.fill(x, y, x + 44, y + 5, 0xC014121A);
        g.fill(x + 1, y + 1, x + 1 + Math.round(42 * Mth.clamp(k, 0, 1)), y + 4, tone);
        String time = String.format("%d:%02d", left / 60, left % 60);
        g.drawString(mc.font, time, x + (44 - mc.font.width(time)) / 2, y + 8, tone);
        g.drawString(mc.font, (status.terra() > 0 ? "+" : "") + status.terra() + " °C", x, y + 20, 0xFFB8D8F0);
        if (!solid) g.drawString(mc.font, pressure + " " + I18n.get("pocketsun.jupiter.atm"), x, y + 31, deep && tick / 5 % 2 == 0 ? 0xFFFF5040 : pressure > 4 ? 0xFFFFB060 : 0xFF9CF0B0);
    }

    static class Sky extends DimensionSpecialEffects {
        private final boolean jupiter;
        private final int world;
        private float near;

        /** 0 - пояс, 1 - Юпитер, дальше Церера и четыре спутника, 7 - Сатурн, 8 - Титан, 9 - Рея, 10 - Япет, 12 - Энцелад; 13 - Уран, 14 - Миранда, 15 - Титания, 16 - Нептун, 17 - Тритон, 18 - Протей; 19-23 - Плутон, Харон, Хаумеа, Макемаке, Эрида. */
        Sky(int world) {
            super(Float.NaN, true, SkyType.NORMAL, false, false);
            jupiter = world == 1;
            this.world = world;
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
            ShaderInstance shader = world > 18 ? SunShaders.dwarfSky : world > 12 ? SunShaders.iceSky : SunShaders.farSky;
            if (shader == null || foggy) return true;
            Vec3 at = camera.getPosition();
            // под корой неба нет: остаётся цвет тумана
            if (under(at.y) > 0.6f) return true;
            // и в подлёдном океане тоже: за дымкой только тёмная вода, а не звёзды
            if ((world == 12 || world == 3) && at.y < 60 && camera.getFluidInCamera() == net.minecraft.world.level.material.FogType.WATER) return true;
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            // куда смотрим, вспышка молнии; место камеры сдвигает облака под ногами
            // красная буря подходит и отступает плавно
            float aim = MarsClient.status() != null ? MarsClient.status().storm() ? 1 : MarsClient.status().weather() == 1 ? 0.35f : 0 : 0;
            near += (aim - near) * 0.004f;
            shader.safeGetUniform("Look").set((float) world, Math.max(0, level.getSkyFlashTime() - partial) > 0 ? 1f : 0f, near, world == 21 ? dev.holyalt.pocketsun.mars.Dwarfs.spin(level, partial) : level.getTimeOfDay(partial));
            shader.safeGetUniform("Fire").set((float) at.x, (float) at.y, (float) at.z, 0f);
            RenderSystem.setShader(() -> shader);
            MarsClient.Sky.cube(255, 255, 255);
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            // Солнце здесь слабое: в поясе свет холодный и резкий, у Юпитера тёплый, отражённый облаками
            float k = y / 15f, dim = jupiter ? 0.30f : world == 13 ? 0.30f : world == 16 ? 0.40f : world == 18 ? 0.50f : world > 13 ? 0.34f : world == 7 ? 0.34f : world == 8 ? 0.42f : world > 1 ? 0.22f : 0.12f;
            // на карликах Солнце лишь яркая звезда; на Хаумеа день и ночь меняются за четыре минуты
            if (world > 18) dim = world == 21 ? 0.40f + 0.38f * (1 - Mth.clamp(Mth.cos(dev.holyalt.pocketsun.mars.Dwarfs.spin(level, partial) * Mth.TWO_PI) * 2.2f + 0.4f, 0, 1)) : world == 23 ? 0.36f : world == 22 ? 0.44f : 0.42f;
            float lamp = x / 15f, keep = 1 - k * dim * (1 - lamp);
            if (jupiter) colors.set(Math.min(1, colors.x * keep), colors.y * keep * (1 - 0.07f * k), colors.z * keep * (1 - 0.20f * k));
            else if (world == 7) colors.set(Math.min(1, colors.x * keep), colors.y * keep * (1 - 0.05f * k), colors.z * keep * (1 - 0.22f * k));
            // Титан: рыжий полумрак
            else if (world == 8) colors.set(Math.min(1, colors.x * keep * (1 + 0.04f * k)), colors.y * keep * (1 - 0.16f * k), colors.z * keep * (1 - 0.45f * k));
            // Уран красит всё бирюзой, Нептун синевой
            else if (world == 13) colors.set(colors.x * keep * (1 - 0.20f * k), Math.min(1, colors.y * keep), Math.min(1, colors.z * keep));
            else if (world == 16) colors.set(colors.x * keep * (1 - 0.30f * k), colors.y * keep * (1 - 0.10f * k), Math.min(1, colors.z * keep * (1 + 0.10f * k)));
            else if (world == 17) colors.set(Math.min(1, colors.x * keep), colors.y * keep * (1 - 0.05f * k), Math.min(1, colors.z * keep * (1 + 0.03f * k)));
            else if (world == 19) colors.set(colors.x * keep, colors.y * keep, Math.min(1, colors.z * keep * (1 + 0.05f * k)));
            else if (world == 22) colors.set(Math.min(1, colors.x * keep * (1 + 0.05f * k)), colors.y * keep * (1 - 0.03f * k), colors.z * keep * (1 - 0.08f * k));
            else if (world == 3) colors.set(Math.min(1, colors.x * keep * (1 + 0.05f * k)), colors.y * keep, colors.z * keep * (1 - 0.12f * k));
            else colors.set(colors.x * keep * (1 - 0.05f * k), colors.y * keep, Math.min(1, colors.z * keep * (1 + 0.04f * k)));
        }
    }

    private FarClient() {
    }
}
