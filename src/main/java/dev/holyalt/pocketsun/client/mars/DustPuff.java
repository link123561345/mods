package dev.holyalt.pocketsun.client.mars;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Пиксельный клуб пыли: растёт, медленно поворачивается и тает. Снег из углекислоты - он же, но мелкий и белый. */
class DustPuff extends TextureSheetParticle {
    private final float thick, size, spin;
    private final boolean snow;

    DustPuff(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, boolean snow) {
        super(level, x, y, z);
        this.snow = snow;
        xd = dx;
        yd = dy;
        zd = dz;
        lifetime = snow ? 90 + random.nextInt(60) : 26 + random.nextInt(26);
        friction = snow ? 0.99f : 0.95f;
        gravity = snow ? 0.004f : -0.002f;
        hasPhysics = snow;
        size = snow ? 0.045f + random.nextFloat() * 0.05f : 0.18f + random.nextFloat() * 0.45f;
        thick = snow ? 0.9f : 0.16f + random.nextFloat() * 0.20f;
        spin = (random.nextFloat() - 0.5f) * (snow ? 0.10f : 0.035f);
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        float tone = 0.86f + random.nextFloat() * 0.20f;
        if (snow) setColor(0.93f, 0.97f, 1);
        else setColor(Math.min(1, 0.90f * tone), 0.60f * tone, 0.37f * tone);
        quadSize = size * 0.4f;
        alpha = 0;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += spin;
        float k = age / (float) lifetime;
        quadSize = snow ? size : size * (0.45f + 0.95f * (1 - (1 - k) * (1 - k)));
        alpha = thick * Math.min(1, Math.min(k * 7, (1 - k) * 2.2f));
        // вплотную к глазам клуб прозрачен, иначе он закрывает весь экран
        var eye = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (!snow) alpha *= Mth.clamp((float) (Math.sqrt(eye.distanceToSqr(x, y, z)) - 1.6f) / 3.5f, 0, 1);
        if (snow) {
            xd += Math.sin(age * 0.11 + spin * 90) * 0.0009;
            if (onGround) spinless();
        }
    }

    private void spinless() {
        roll = oRoll;
        xd = zd = 0;
    }

    /** Как обычные прозрачные частицы, но без записи глубины: сквозь пыль видно, и дымка её не обводит. */
    private static final ParticleRenderType SOFT = new ParticleRenderType() {
        @Override
        public com.mojang.blaze3d.vertex.BufferBuilder begin(com.mojang.blaze3d.vertex.Tesselator tesselator, net.minecraft.client.renderer.texture.TextureManager textures) {
            com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
            com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            return tesselator.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "POCKETSUN_DUST";
        }
    };

    @Override
    public ParticleRenderType getRenderType() {
        return SOFT;
    }

    record Provider(SpriteSet sprites, boolean snow) implements ParticleProvider<SimpleParticleType> {
        @Override
        public DustPuff createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new DustPuff(level, x, y, z, dx, dy, dz, sprites, snow);
        }
    }
}
