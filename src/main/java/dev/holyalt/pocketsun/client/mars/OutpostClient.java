package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Outpost;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Орбитальная станция глазами игрока: небо с разрушенной Землёй, стапель и ролик запуска. */
final class OutpostClient {
    static final List<ModelResourceLocation> PARTS = java.util.stream.IntStream.rangeClosed(1, 4).mapToObj(i -> ModelResourceLocation.standalone(Mars.id("block/station_part_" + i))).toList();

    // ------------------------------------------------------------------ небо

    static class Sky extends DimensionSpecialEffects {
        /** 0 - орбита, 1 - у самой раны, 2 - рана успокоилась. */
        float near() {
            return 0;
        }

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
            ShaderInstance shader = SunShaders.stationSky;
            if (shader == null || foggy) return true;
            shader.safeGetUniform("ViewMat").set(view);
            shader.safeGetUniform("Time").set((level.getGameTime() % 240000 + partial) / 20);
            Vec3 at = camera.getPosition();
            shader.safeGetUniform("Fire").set((float) at.x, (float) at.y, (float) at.z, near());
            RenderSystem.setShader(() -> shader);
            MarsClient.Sky.cube(255, 255, 255);
            return true;
        }

        /** Солнце светит в полную силу, а снизу подсвечивает раскалённая Земля. */
        @Override
        public void adjustLightmapColors(ClientLevel level, float partial, float darken, float flicker, float sky, int x, int y, Vector3f colors) {
            float k = y / 15f, lamp = x / 15f, keep = 1 - k * 0.10f * (1 - lamp);
            colors.set(Math.min(1, colors.x * keep * (1 + 0.05f * k)), colors.y * keep, colors.z * keep * (1 - 0.06f * k));
        }
    }

    // ------------------------------------------------------------------ стапель

    /** То, что собрано на стапеле: ступень, батареи, жилой отсек, обтекатель. */
    static class Yard implements BlockEntityRenderer<Outpost.YardEntity> {
        @Override
        public void render(Outpost.YardEntity yard, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            capsule(yard.stage, pose, buffers, light);
        }

        @Override
        public int getViewDistance() {
            return 128;
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(Outpost.YardEntity yard) {
            return new net.minecraft.world.phys.AABB(yard.getBlockPos()).inflate(2).expandTowards(0, 6, 0);
        }
    }

    /** Капсула растёт снизу вверх, а последним под неё подводят разгонный блок. */
    private static void capsule(int stage, PoseStack pose, MultiBufferSource buffers, int light) {
        float up = 0.375f + (stage >= 4 ? 1.25f : 0);
        for (int i = 0; i < Math.min(4, stage); i++) {
            pose.pushPose();
            pose.translate(0, i == 3 ? 0.375f : up + i, 0);
            BaseRenderers.spin(PARTS.get(i), 0, pose, buffers, light);
            pose.popPose();
        }
    }

    // ------------------------------------------------------------------ станция из блоков

    private record Piece(int module, int x, int y, int z, BlockState state) {
    }

    private static final List<Piece> PIECES = new ArrayList<>();

    /** Снаружи видна только обшивка, поэтому внутренности не берём. */
    private static void station(PoseStack pose, MultiBufferSource buffers, float open) {
        if (PIECES.isEmpty()) for (int x = Outpost.X0; x <= Outpost.X1; x++) for (int y = Outpost.Y0; y <= Outpost.Y1; y++) for (int z = Outpost.Z0; z <= Outpost.Z1; z++) {
            BlockState state = Outpost.part(Outpost.CORE, 1, x, y, z);
            if (state != null && !state.isAir()) PIECES.add(new Piece(y > 5 && Math.abs(z) > 1 ? 1 : 0, x, y, z, state));
        }
        var renderer = Minecraft.getInstance().getBlockRenderer();
        for (Piece p : PIECES) {
            // крылья раскладываются от мачты в стороны
            if (p.module == 1 && Math.abs(p.z) > 1 + 14 * open) continue;
            pose.pushPose();
            pose.translate(p.x + 20, p.y, p.z);
            renderer.renderSingleBlock(p.state, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    // ------------------------------------------------------------------ ролик запуска

    static void launch() {
        Minecraft mc = Minecraft.getInstance();
        if (dev.holyalt.pocketsun.PocketSun.SCENES.get() && !Director.running()) mc.setScreen(new Scene());
    }

    private static final class Scene extends Screen {
        /** Отрыв от Марса, дорога, раскрытие, титр. */
        private static final int[] CUTS = {0, 130, 270, 430, 580};
        private final ScaledScene view = new ScaledScene();
        private int age;
        private float lookX, lookY;
        private long last;
        private SimpleSoundInstance music;

        Scene() {
            super(Component.empty());
        }

        @Override
        protected void init() {
            if (music != null) return;
            music = SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(Mars.id("music_beyond")));
            minecraft.getMusicManager().stopPlaying();
            minecraft.getSoundManager().play(music);
        }

        @Override
        public void tick() {
            if (++age >= CUTS[4]) onClose();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return age > 30;
        }

        @Override
        public void removed() {
            view.close();
            if (music != null) minecraft.getSoundManager().stop(music);
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            long time = net.minecraft.Util.getNanos();
            float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
            last = time;
            view.measure(dt);
            lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
            lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
            float t = age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            int part = 0;
            while (part < 3 && t >= CUTS[part + 1]) part++;
            float k = (t - CUTS[part]) / (CUTS[part + 1] - CUTS[part]);
            g.fill(0, 0, width, height, 0xFF000000);
            g.flush();
            if (SunShaders.orbit != null) {
                SunShaders.orbit.safeGetUniform("Path").set((float) part, k, 0f, 0f);
                view.draw(SunShaders.orbit, width, height, t / 20, lookX, lookY);
            }
            var pose = g.pose();
            pose.pushPose();
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            if (part < 2) {
                float s = height * (part == 0 ? 0.17f - 0.05f * k : 0.075f + 0.02f * k);
                pose.translate(width * (part == 0 ? 0.42f + 0.10f * k : 0.30f + 0.16f * k) + lookX * 5, height * (part == 0 ? 0.66f - 0.22f * k : 0.62f - 0.10f * k) - lookY * 4 + Mth.sin(t * 0.05f) * 2, 400);
                pose.scale(s, -s, s);
                pose.mulPose(Axis.ZP.rotationDegrees(part == 0 ? -24 - 26 * k : -64 + 4 * Mth.sin(t * 0.03f)));
                pose.mulPose(Axis.YP.rotationDegrees(t * 0.9f));
                pose.translate(-0.5, -2.6, -0.5);
                capsule(4, pose, g.bufferSource(), LightTexture.FULL_BRIGHT);
            } else {
                float open = part == 2 ? Shots.ease(Mth.clamp((k - 0.12f) / 0.62f, 0, 1)) : 1, s = height / (part == 2 ? 62 - 6 * k : 60 + 10 * k);
                pose.translate(width * (part == 2 ? 0.50f : 0.52f) + lookX * 5, height * (part == 2 ? 0.44f : 0.36f) - lookY * 4 + Mth.sin(t * 0.04f) * 2, 500);
                pose.scale(s, -s, s);
                pose.mulPose(Axis.XP.rotationDegrees(26));
                pose.mulPose(Axis.YP.rotationDegrees((part == 2 ? 24 : 40) + 16 * k));
                station(pose, g.bufferSource(), open);
            }
            g.flush();
            pose.popPose();
            Shots.bars(g, width, height, 1);
            float dark = 0;
            for (int i = 0; i < CUTS.length; i++) dark = Math.max(dark, 1 - Math.abs(t - CUTS[i]) / (i == 0 || i == 4 ? 24 : 12));
            pose.pushPose();
            pose.translate(0, 0, 900);
            if (dark > 0.02f) g.fill(0, 0, width, height, (int) (255 * Math.min(1, dark)) << 24);
            if (part == 3) Glass.name(g, width, height * 7 / 10, Component.translatable("pocketsun.body.station").getString(), Component.translatable("pocketsun.outpost.scene.end").getString(), (t - CUTS[3]) / 20 - 0.8f, (CUTS[4] - t) / 20 - 0.5f);
            else {
                float show = Shots.ease(Math.min((t - CUTS[part] - 16) / 16, (CUTS[part + 1] - 8 - t) / 12));
                int alpha = (int) (255 * show), y = height - (int) (height * 0.11f) - 34;
                if (alpha > 8) for (FormattedCharSequence row : font.split(Glass.text(Component.translatable("pocketsun.outpost.scene." + (part + 1))), Math.min(width - 40, 380))) {
                    g.drawCenteredString(font, row, width / 2, y, alpha << 24 | 0xFFEFD8);
                    y += 12;
                }
            }
            pose.popPose();
        }
    }

    private OutpostClient() {
    }
}
