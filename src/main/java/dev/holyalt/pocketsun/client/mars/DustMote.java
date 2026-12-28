package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.mars.Mars;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Пылинка: один светлый пиксель, который долго и плавно опускается, покачиваясь. */
class DustMote extends TextureSheetParticle {
    private final float phase, sway, thick, fall;

    private DustMote(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        lifetime = 170 + random.nextInt(140);
        hasPhysics = false;
        gravity = 0;
        phase = random.nextFloat() * Mth.TWO_PI;
        sway = 0.004f + random.nextFloat() * 0.006f;
        fall = 0.010f + random.nextFloat() * 0.016f;
        // мелких много, крупные редки
        float k = random.nextFloat();
        quadSize = 0.022f + 0.036f * k * k;
        thick = 0.70f + random.nextFloat() * 0.30f;
        float warm = random.nextFloat() * 0.16f;
        setColor(1, 0.95f - warm * 0.5f, 0.86f - warm);
        alpha = 0;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        float t = age * 0.045f + phase;
        x += Math.sin(t) * sway + 0.004;
        y -= fall * (0.8 + 0.35 * Math.sin(t * 1.7));
        z += Math.cos(t * 0.8) * sway + 0.002;
        // едва заметное мерцание, когда пылинка поворачивается к свету
        alpha = thick * Math.min(1, Math.min(age / 25f, (lifetime - age) / 35f)) * (0.8f + 0.2f * Mth.sin(t * 2.6f));
        if (age % 5 == 0 && !level.getBlockState(BlockPos.containing(x, y - 0.05, z)).getCollisionShape(level, BlockPos.containing(x, y - 0.05, z)).isEmpty()) lifetime = Math.min(lifetime, age + 20);
    }

    /** В темноте пылинки тоже чуть видны. */
    @Override
    protected int getLightColor(float partial) {
        int light = super.getLightColor(partial);
        return Math.max(light & 0xFFFF, 80) | Math.max(light >> 16 & 0xFFFF, 96) << 16;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return DustPuff.SOFT;
    }

    /** Светлячок: кружит у растения и мигает бирюзовым. */
    static class Firefly extends TextureSheetParticle {
        private final double homeX, homeY, homeZ;
        private final float phase, pace, wide;

        Firefly(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            homeX = x;
            homeY = y;
            homeZ = z;
            lifetime = 90 + random.nextInt(110);
            hasPhysics = false;
            phase = random.nextFloat() * Mth.TWO_PI;
            pace = 0.05f + random.nextFloat() * 0.06f;
            wide = 0.35f + random.nextFloat() * 0.9f;
            quadSize = 0.035f + random.nextFloat() * 0.025f;
            if (random.nextInt(4) == 0) setColor(1, 0.80f, 0.42f);
            else setColor(0.45f, 1, 0.88f);
            alpha = 0;
            pickSprite(sprites);
        }

        @Override
        public void tick() {
            xo = x;
            yo = y;
            zo = z;
            if (age++ >= lifetime) {
                remove();
                return;
            }
            // восьмёрка вокруг места, радиус растёт с первых тиков
            float t = age * pace, r = wide * Math.min(1, age / 30f);
            x = homeX + Math.sin(t + phase) * r;
            y = homeY + 0.25 * r + Math.sin(t * 1.7f + phase) * 0.35 * r + age * 0.002;
            z = homeZ + Math.sin(t * 2 + phase) * 0.6 * r;
            float glow = Math.max(0, Mth.sin(age * 0.16f + phase * 3));
            alpha = Math.min(1, Math.min(age / 15f, (lifetime - age) / 20f)) * (0.25f + 0.75f * glow);
        }

        @Override
        protected int getLightColor(float partial) {
            return 0xF000F0;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return DustPuff.SOFT;
        }
    }

    record Glow(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Firefly createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new Firefly(level, x, y, z, sprites);
        }
    }

    /** Поддерживает облако пылинок вокруг игрока. */
    static void around(Minecraft mc, float open, float storm) {
        if (!PocketSun.MOTES.get()) return;
        RandomSource random = mc.level.random;
        int count = mc.options.graphicsMode().get() == GraphicsStatus.FAST ? 4 : 11;
        if (open < 0.3f) count = Math.max(1, count / 3);
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        for (int i = 0; i < count * (1 - 0.6f * storm); i++) {
            // ближе к игроку гуще
            double far = 2 + 15 * Math.sqrt(random.nextDouble()), turn = random.nextDouble() * Math.PI * 2;
            double x = eye.x + Math.cos(turn) * far, y = eye.y - 2 + random.nextDouble() * 9, z = eye.z + Math.sin(turn) * far;
            if (mc.level.getBlockState(BlockPos.containing(x, y, z)).isAir()) mc.level.addParticle(Mars.MOTE.get(), x, y, z, 0, 0, 0);
        }
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public DustMote createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new DustMote(level, x, y, z, sprites);
        }
    }
}
