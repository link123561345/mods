package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Mercury;
import dev.holyalt.pocketsun.mars.Radiation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Меркурий глазами игрока: огромное Солнце в чёрном небе, ползущий рассвет, вспышки и сбитые приборы у ядра. */
final class MercuryClient {
    /** Сила вспышки, предупреждения, полярной тени и сколько неба над головой. */
    private static float flare, warn, shade, open;
    private static int shift, hum, crackle, core;

    static boolean here(Minecraft mc) {
        return mc.level != null && Mercury.here(mc.level);
    }

    static void off() {
        flare = warn = shade = 0;
    }

    private static float follow(float now, boolean on, float speed) {
        return now + Mth.clamp((on ? 1 : 0) - now, -speed, speed);
    }

    static void tick(Minecraft mc, MarsNetwork.Status status) {
        if (status != null) shift = status.mirrors();
        int now = status == null ? Mercury.CALM : status.weather();
        flare = follow(flare, now == Mercury.FLARE, 0.02f);
        warn = follow(warn, now != Mercury.CALM, 0.02f);
        BlockPos eye = BlockPos.containing(mc.player.getEyePosition());
        shade += ((mc.level.getBiome(eye).is(Mercury.SHADOW) ? 1 : 0) - shade) * 0.04f;
        open += (mc.level.getBrightness(LightLayer.SKY, eye) / 15f - open) * 0.06f;
        RandomSource random = mc.level.random;
        if (flare > 0.05f && open > 0.3f) {
            // частицы летят от Солнца, на ночной стороне сверху
            Vector3f to = sun(mc.player.getX(), mc.player.getZ(), mc.level.getGameTime());
            Vec3 way = new Vec3(-to.x, Math.min(-0.25, -to.y), -to.z).normalize().scale(1.1);
            for (int i = 0; i < 14 * flare; i++) mc.level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD, mc.player.getX() + (random.nextDouble() - 0.5) * 30 - way.x * 8, mc.player.getY() + random.nextDouble() * 14, mc.player.getZ() + (random.nextDouble() - 0.5) * 30 - way.z * 8, way.x, way.y, way.z);
            if (--crackle <= 0) {
                Sounds.play("static", SoundSource.PLAYERS, 0.35f * flare * open);
                crackle = 14 + random.nextInt(40);
            }
        }
        core = status == null ? 0 : status.charge();
        if (core == 2 && Mercury.magnetic(mc.level, mc.player.getY())) pull(mc, random);
        if (Mercury.magnetic(mc.level, mc.player.getY())) {
            if (--hum <= 0) {
                Sounds.play("core_hum", SoundSource.AMBIENT, core == 2 ? 1.4f : core == 1 ? 1 : 0.6f, (core == 2 ? 1.35f : core == 1 ? 1.15f : 0.95f) + 0.1f * random.nextFloat());
                hum = core > 0 ? 90 : 230;
            }
            if (random.nextInt(4) == 0) mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, mc.player.getX() + random.nextGaussian() * 6, mc.player.getY() + random.nextDouble() * 4, mc.player.getZ() + random.nextGaussian() * 6, 0, 0.05, 0);
        }
    }

    /** Магнитная буря: железо скафандра тянет к ближайшей стене, волнами. */
    private static void pull(Minecraft mc, RandomSource random) {
        var player = mc.player;
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        double near = 13;
        net.minecraft.core.Direction to = null;
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            if (side == net.minecraft.core.Direction.DOWN) continue;
            for (int k = 1; k < near; k++) if (!mc.level.getBlockState(eye.relative(side, k)).isAir()) {
                near = k;
                to = side;
            }
        }
        if (to == null) return;
        for (int i = 0; i < 5; i++) mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, player.getX() + random.nextGaussian() * 2, player.getY() + 1 + random.nextGaussian(), player.getZ() + random.nextGaussian() * 2, to.getStepX() * 0.9, to.getStepY() * 0.9, to.getStepZ() * 0.9);
        if (player.isCreative() || player.isSpectator() || near < 2) return;
        double wave = Math.max(0, Math.sin(mc.level.getGameTime() * 0.09)), force = (to == net.minecraft.core.Direction.UP ? 0.075 : 0.085) * wave;
        player.setDeltaMovement(player.getDeltaMovement().add(to.getStepX() * force, to.getStepY() * force, to.getStepZ() * force));
    }

    /** Направление на Солнце. К полюсам оно ходит низко над горизонтом. */
    private static Vector3f sun(double x, double z, double time) {
        double a = Mercury.angle(x, time, shift), lat = Mercury.latitude(z);
        return new Vector3f((float) Math.cos(a), (float) (Math.sin(a) * Math.cos(lat)), (float) (-Math.signum(z) * Math.sin(a) * Math.sin(lat)));
    }

    /** Освещённость местности: ночь, рассвет, день. */
    private static float day(double x, double z, double time) {
        float e = (float) Mercury.sun(x, z, time, shift), k = Mth.clamp((e + 0.05f) / 0.20f, 0, 1);
        return k * k * (3 - 2 * k) * (1 - 0.94f * shade);
    }

    // ------------------------------------------------------------------ приборы

    static void hud(Minecraft mc, GuiGraphics g, MarsNetwork.Status status, int x, int y) {
        boolean mad = Mercury.magnetic(mc.level, mc.player.getY());
        long tick = mc.level.getGameTime();
        int left = Math.max(0, status.shield()) / 20 * (Radiation.tier(mc.player) >= 3 ? 4 : 1), heat = status.terra();
        float k = MenuMotion.smooth("mercury_suit", status.shield() / (float) Radiation.FULL, 0.92f);
        boolean blink = left < 60 && tick / 6 % 2 == 0;
        int tone = left == 0 || blink ? 0xFFFF5040 : left < 60 ? 0xFFFFA83C : k > 0.6f ? 0xFF7CE8FF : 0xFFF8E04A;
        if (mad) {
            // магнитное железо сбивает датчики: стрелки мечутся
            RandomSource noise = RandomSource.create(tick / 3 * 7919);
            k = noise.nextFloat();
            left = noise.nextInt(1200);
            heat = noise.nextInt(1400) - 400;
        }
        g.fill(x, y, x + 44, y + 5, 0xC014121A);
        g.fill(x + 1, y + 1, x + 1 + Math.round(42 * Mth.clamp(k, 0, 1)), y + 4, tone);
        String time = mad && tick / 4 % 3 == 0 ? "-:--" : String.format("%d:%02d", left / 60, left % 60);
        g.drawString(mc.font, time, x + (44 - mc.font.width(time)) / 2, y + 8, tone);
        g.drawString(mc.font, (heat > 0 ? "+" : "") + heat + " °C", x, y + 20, heat > Mercury.HOT ? 0xFFFFB060 : heat < Mercury.COLD ? 0xFF80C8FF : 0xFF9CF0B0);
        // куда идти к сумеркам
        double far = Mercury.twilight(mc.player.getX(), tick, shift);
        float turn = (float) (Math.atan2(0, far) * 180 / Math.PI) - 90 - mc.player.getYRot();
        if (mad) turn = tick * 37 % 360;
        g.pose().pushPose();
        g.pose().translate(x + 6, y + 35, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
        for (int i = 0; i < 5; i++) g.fill(-i, -5 + i, i + 1, -4 + i, 0xFFFFD890);
        g.fill(0, 0, 1, 5, 0xFFFFD890);
        g.pose().popPose();
        g.drawString(mc.font, mad ? "???" : Math.abs(far) < 120 ? I18n.get("pocketsun.mercury.twilight") : (int) Math.abs(far) + " " + I18n.get("pocketsun.mercury.metres"), x + 14, y + 31, 0xFFE8D8B8);
        // глубина: зелёная в жилом слое, сверху и снизу жить нельзя
        int depth = Mercury.depth(mc.level, mc.player.blockPosition());
        if (depth > 3) {
            g.drawString(mc.font, mad ? "???" : I18n.get("pocketsun.mercury.depth", depth), x, y + 43, Mercury.habitable(depth) ? 0xFF7CF0A0 : depth < Mercury.SHALLOW ? 0xFFB8C8D8 : 0xFFFF9050);
            y += 11;
        }
        if (core > 0) {
            g.drawString(mc.font, I18n.get(core == 2 ? "pocketsun.core.hud" : "pocketsun.core.hud.soon"), x, y + 43, tick / 5 % 2 == 0 ? 0xFFFF6040 : 0xFF9CE8FF);
            y += 11;
        }
        if (status.weather() != Mercury.CALM) g.drawString(mc.font, I18n.get(status.weather() == Mercury.FLARE ? "pocketsun.mercury.flare" : "pocketsun.mercury.soon"), x, y + 43, tick / 6 % 2 == 0 ? 0xFFFF6040 : 0xFFFFC060);
    }

    /** Помехи на стекле шлема во время вспышки. */
    static void visor(GuiGraphics g, Minecraft mc) {
        float power = Math.max(flare * open, core == 2 && Mercury.magnetic(mc.level, mc.player.getY()) ? 0.7f : 0);
        if (power < 0.05f) return;
        RandomSource noise = RandomSource.create(mc.level.getGameTime() * 31);
        for (int i = 0; i < 40 * power; i++) {
            int px = noise.nextInt(Math.max(1, g.guiWidth())), py = noise.nextInt(Math.max(1, g.guiHeight()));
            g.fill(px, py, px + 1 + noise.nextInt(3), py + 1, (int) (170 * power) << 24 | 0xFFF0D0);
        }
        if (noise.nextInt(5) == 0) {
            int py = noise.nextInt(Math.max(1, g.guiHeight()));
            g.fill(0, py, g.guiWidth(), py + 1 + noise.nextInt(3), (int) (40 * power) << 24 | 0xFFD090);
        }
    }

    // ------------------------------------------------------------------ небо

    static class Sky extends DimensionSpecialEffects {
        Sky() {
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
            ShaderInstance shader = SunShaders.mercurySky;
            if (shader == null || foggy) return true;
            Vec3 at = camera.getPosition();
            Vector3f to = sun(at.x, at.z, level.getGameTime() + partial);
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            // в полярной тени Солнце прячется за краем кратера
            shader.safeGetUniform("Look").set(flare, warn, day(at.x, at.z, level.getGameTime() + partial), shade);
            shader.safeGetUniform("Fire").set(to.x, to.y - 0.5f * shade, to.z, 0f);
            RenderSystem.setShader(() -> shader);
            MarsClient.Sky.cube(255, 255, 255);
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            var player = Minecraft.getInstance().player;
            if (player == null) return;
            // текстура света одна на весь мир, поэтому ночь считаем для места, где стоит игрок
            float day = day(player.getX(), player.getZ(), level.getGameTime() + partial), k = y / 15f, lamp = (float) Math.pow(x / 15f, 1.4), low = Math.max(lamp, 0.045f + 0.10f * flare);
            float dim = 1 - k * (1 - day) * (1 - low), dawn = k * day * (1 - day) * 4 * 0.10f;
            colors.set(Math.min(1, colors.x * dim * (1 + dawn)), colors.y * dim * (1 - dawn * 0.4f), colors.z * dim * (1 - dawn * 1.4f) + 0.015f * k * (1 - day));
        }
    }

    private MercuryClient() {
    }
}
