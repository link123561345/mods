package dev.holyalt.pocketsun.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.holyalt.pocketsun.PocketSun;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** Пар над испаряющейся водой и тлеющие хлопья пепла. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class HeatParticles {
    private static final ParticleRenderType SOFT = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "POCKETSUN_HEAT";
        }
    };

    @SubscribeEvent
    static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(PocketSun.STEAM.get(), sprites -> (type, level, x, y, z, dx, dy, dz) -> new Steam(level, x, y, z, dx, dy, dz, sprites));
        event.registerSpriteSet(PocketSun.EMBER.get(), sprites -> (type, level, x, y, z, dx, dy, dz) -> new Ember(level, x, y, z, dx, dy, dz, sprites));
    }

    private abstract static class Base extends TextureSheetParticle {
        final float spin;

        Base(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, float spin) {
            super(level, x, y, z);
            xd = dx;
            yd = dy;
            zd = dz;
            hasPhysics = false;
            roll = oRoll = random.nextFloat() * Mth.TWO_PI;
            this.spin = (random.nextFloat() - 0.5f) * spin;
            pickSprite(sprites);
        }

        @Override
        public void tick() {
            super.tick();
            oRoll = roll;
            roll += spin;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return SOFT;
        }
    }

    private static class Steam extends Base {
        private final float size, thick;

        Steam(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z, dx, dy, dz, sprites, 0.04f);
            lifetime = 50 + random.nextInt(50);
            friction = 0.975f;
            size = 0.6f + random.nextFloat() * 1.3f;
            thick = 0.35f + random.nextFloat() * 0.3f;
            float tone = 0.90f + random.nextFloat() * 0.10f;
            setColor(tone, tone, Math.min(1, tone + 0.03f));
            alpha = 0;
            quadSize = size * 0.3f;
        }

        @Override
        public void tick() {
            super.tick();
            float k = age / (float) lifetime;
            quadSize = size * (0.35f + 1.3f * (1 - (1 - k) * (1 - k)));
            alpha = thick * Math.min(1, Math.min(k * 8, (1 - k) * 1.6f));
            var eye = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            alpha *= Mth.clamp((float) (Math.sqrt(eye.distanceToSqr(x, y, z)) - 3) / 9, 0, 1);
            // снизу пар подсвечен звездой
            gCol = Math.min(gCol, rCol - 0.08f * (1 - k));
            bCol = Math.min(1, rCol - 0.20f * (1 - k) * (1 - k));
        }
    }

    private static class Ember extends Base {
        private final float phase;

        Ember(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z, dx, dy, dz, sprites, 0.35f);
            lifetime = 45 + random.nextInt(60);
            friction = 0.985f;
            phase = random.nextFloat() * 6;
            quadSize = 0.05f + random.nextFloat() * 0.09f;
        }

        @Override
        public void tick() {
            super.tick();
            float k = age / (float) lifetime, hot = Math.max(0, 1 - k * 1.9f);
            xd += Math.sin(age * 0.2 + phase) * 0.004;
            zd += Math.cos(age * 0.17 + phase) * 0.004;
            yd += 0.0012 * hot - 0.0016 * k;
            // белый, рыжий, серый
            setColor(0.24f + 0.76f * Math.min(1, hot * 1.6f), 0.22f + 0.66f * hot * hot, 0.22f + 0.40f * hot * hot * hot);
            alpha = Math.min(1, (1 - k) * 3);
        }

        @Override
        protected int getLightColor(float partial) {
            return age < lifetime * 0.5f ? LightTexture.FULL_BRIGHT : super.getLightColor(partial);
        }
    }
}
