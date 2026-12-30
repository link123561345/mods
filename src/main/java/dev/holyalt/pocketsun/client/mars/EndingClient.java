package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.SunRenderer;
import dev.holyalt.pocketsun.mars.Ending;
import dev.holyalt.pocketsun.mars.Mars;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Концовка глазами игрока: последний осколок солнца, небо над раной, возвращение домой и титры. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class EndingClient {
    private static final Ending.State EMPTY = new Ending.State(0, 0, new int[5], BlockPos.ZERO, 0, 0, -1, BlockPos.ZERO);
    private static final int HOLD = 130;
    private static Ending.State state = EMPTY;
    private static float radius, oldRadius, blue, calm, wave = -1;
    /** Куда бьёт протуберанец, сколько тиков осталось и сколько было. */
    private static final List<int[]> strikes = new ArrayList<>();
    private static int credits = -1;
    static boolean homecoming;
    private static SimpleSoundInstance battle;

    public static void accept(Ending.State next) {
        state = next;
        wave = next.wave();
    }

    public static void strike(Ending.Strike strike) {
        strikes.add(new int[]{strike.pos().getX(), strike.pos().getY(), strike.pos().getZ(), strike.left(), strike.left()});
    }

    /** Земля снова живая. */
    static boolean healed() {
        return state.phase() == Ending.HOME;
    }

    private static SimpleSoundInstance song(String name, boolean loop) {
        return new SimpleSoundInstance(Mars.id(name), SoundSource.MUSIC, 1, 1, RandomSource.create(), loop, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE, 0, 0, 0, true);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            if (mc.getConnection() == null) {
                state = EMPTY;
                radius = oldRadius = calm = 0;
                homecoming = false;
            }
            credits = -1;
            battle = null;
            strikes.clear();
            return;
        }
        if (mc.isPaused()) return;
        boolean here = Ending.here(mc.level);
        oldRadius = radius;
        radius += ((here ? state.radius() : 0) - radius) * 0.10f;
        blue += (state.blue() - blue) * 0.05f;
        calm += ((state.phase() == Ending.CALM ? 1 : 0) - calm) * 0.02f;
        if (wave >= 0 && ++wave * 0.85f > 38) wave = -1;
        strikes.removeIf(s -> --s[3] < -2);
        // музыка боя играет вместо обычной
        boolean fight = here && state.phase() == Ending.FIGHT;
        if (fight && (battle == null || !mc.getSoundManager().isActive(battle)) && mc.level.getGameTime() % 20 == 0) mc.getSoundManager().play(battle = song("music_shard", true));
        if (!fight && battle != null) {
            mc.getSoundManager().stop(battle);
            battle = null;
        }
        if (homecoming && mc.level.dimension() == Level.OVERWORLD && mc.screen == null) {
            homecoming = false;
            credits = 0;
            mc.getSoundManager().play(song("music_home", false));
        }
        if (credits >= 0 && ++credits > Ending.AFTER) credits = -1;
        if (fight || credits >= 0) mc.getMusicManager().stopPlaying();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false), time = (mc.level.getGameTime() % 240000 + partial) / 20;
        Vec3 cam = event.getCamera().getPosition();
        Matrix4f view = event.getModelViewMatrix();
        if (Ending.here(mc.level)) shard(view, cam, partial, time);
        else if (credits > 180 && credits < Ending.LANDED + 12 && mc.level.dimension() == Level.OVERWORLD) landers(mc, view, cam, credits + partial, time);
    }

    private static void shard(Matrix4f view, Vec3 cam, float partial, float time) {
        float size = Mth.lerp(partial, oldRadius, radius);
        if (state.phase() == Ending.NONE || state.phase() == Ending.HOME || size < 0.05f) return;
        BlockPos h = state.heart();
        float x = (float) (h.getX() + 0.5 - cam.x), ground = (float) (h.getY() - cam.y), z = (float) (h.getZ() + 0.5 - cam.z);
        float up = Mth.lerp(calm, 3.2f + size * 1.35f, 2.5f) + 0.25f * Mth.sin(time * 1.1f);
        float[][] anchors = new float[5][], hits = new float[strikes.size()][];
        for (int i = 0; i < 5; i++) {
            BlockPos a = h.offset(Ending.anchor(i));
            anchors[i] = new float[]{(float) (a.getX() + 0.5 - cam.x), (float) (a.getY() - cam.y), (float) (a.getZ() + 0.5 - cam.z), (state.lit() & 1 << i) != 0 ? 1 : 0, state.held()[i] / (float) HOLD};
        }
        for (int i = 0; i < hits.length; i++) {
            int[] s = strikes.get(i);
            hits[i] = new float[]{(float) (s[0] + 0.5 - cam.x), (float) (s[1] - cam.y), (float) (s[2] + 0.5 - cam.z), Mth.clamp(1 - (s[3] - partial) / s[4], 0, 1)};
        }
        SunRenderer.shard(view, x, ground + up, z, ground + 2, size, blue, time, wave < 0 ? -1 : (wave + partial) * 0.85f, anchors, hits);
    }

    /** Пять кораблей заходят на посадку прямо к столу. */
    private static void landers(Minecraft mc, Matrix4f view, Vec3 cam, float t, float time) {
        BlockPos home = state.home();
        for (int i = 0; i < 5; i++) {
            float k = Mth.clamp((t - 190 - i * 14) / 210, 0, 1), left = (1 - k) * (1 - k), fade = 1 - Mth.clamp((t - Ending.LANDED + 8) / 16, 0, 1);
            if (k <= 0 || fade <= 0) continue;
            double a = -2.2 + i * 0.35 + left * 0.8, far = left * (190 + i * 12);
            float x = (float) (home.getX() + Ending.SEATS[i][0] + 0.5 + Math.cos(a) * far - cam.x), y = (float) (home.getY() + 1.1 + left * 95 - cam.y), z = (float) (home.getZ() + Ending.SEATS[i][1] + 0.5 + Math.sin(a) * far - cam.z);
            SunRenderer.lander(view, x, y, z, (1.1f + left * 9) * fade, left * 26, time + i);
        }
    }

    // ------------------------------------------------------------------ титры

    private static float show(float t, int from, int to) {
        return Shots.ease(Math.min((t - from) / 18, (to - t) / 14));
    }

    private static void caption(GuiGraphics g, float t, int from, int to, String key) {
        int alpha = (int) (255 * Mth.clamp(show(t, from, to), 0, 1));
        if (t < from || t > to || alpha < 8) return;
        var font = Minecraft.getInstance().font;
        int y = g.guiHeight() - 72;
        for (FormattedCharSequence row : font.split(Glass.text(Component.translatable(key)), Math.min(g.guiWidth() - 40, 360))) {
            g.drawCenteredString(font, row, g.guiWidth() / 2, y, alpha << 24 | 0xFFF3DC);
            y += 12;
        }
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        if (credits < 0) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        float t = credits + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        // выходим из белого света
        int white = (int) (255 * (1 - Shots.ease(t / 70)));
        if (white > 4) g.fill(0, 0, w, h, white << 24 | 0xF4F6FA);
        Glass.name(g, w, h * 0.24f, Component.translatable("pocketsun.ending.home").getString(), "", (t - 50) / 20, (185 - t) / 20);
        caption(g, t, 60, 185, "pocketsun.ending.home.1");
        caption(g, t, 200, 320, "pocketsun.ending.home.2");
        caption(g, t, 480, 610, "pocketsun.ending.home.3");
        if (t > 620 && t < 890) {
            float left = (890 - t) / 20;
            for (int i = 0; i < 7; i++) {
                float in = Shots.ease((t - 624 - i * 20) / 16) * Shots.ease(left / 0.7f);
                int alpha = (int) (255 * Mth.clamp(in, 0, 1));
                if (alpha < 8) continue;
                Component row = i == 0 ? Component.translatable("pocketsun.ending.crew") : i < 6 ? Component.translatable("pocketsun.ending.credit." + i) : Component.translatable("pocketsun.ending.credit.6", mc.getUser().getName());
                float x = 22 - (1 - in) * 10, y = h * 0.22f + i * 14 + (i > 0 ? 4 : 0);
                Glass.write(g, Glass.text(row), x + 0.7f, y + 0.7f, alpha * 2 / 3 << 24);
                Glass.write(g, Glass.text(row), x, y, alpha << 24 | (i == 0 ? 0xFFB868 : i == 6 ? 0xFFE9A8 : 0xFFFFFF));
            }
        }
        caption(g, t, 900, Ending.AFTER, "pocketsun.ending.home.4");
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ небо и люди

    static final class Sky extends OutpostClient.Sky {
        @Override
        float near() {
            return 1 + calm;
        }
    }

    /** Пятеро за столом: обычные человеческие модели, всегда сидят. */
    static final class Crew extends MobRenderer<Ending.Friend, PlayerModel<Ending.Friend>> {
        Crew(EntityRendererProvider.Context context) {
            super(context, new Seated(context), 0.4f);
        }

        @Override
        public Vec3 getRenderOffset(Ending.Friend friend, float partial) {
            return new Vec3(0, -0.62, 0);
        }

        @Override
        protected void scale(Ending.Friend friend, PoseStack pose, float partial) {
            pose.scale(0.9375f, 0.9375f, 0.9375f);
        }

        @Override
        public ResourceLocation getTextureLocation(Ending.Friend friend) {
            return Mars.id("textures/entity/crew_" + friend.getEntityData().get(Ending.Friend.WHO) + ".png");
        }
    }

    private static final class Seated extends PlayerModel<Ending.Friend> {
        Seated(EntityRendererProvider.Context context) {
            super(context.bakeLayer(ModelLayers.PLAYER), false);
        }

        @Override
        public void setupAnim(Ending.Friend friend, float walk, float power, float time, float yaw, float pitch) {
            riding = true;
            super.setupAnim(friend, 0, 0, time, yaw, pitch);
            // руки на столе, дышат и чуть покачиваются
            float sway = Mth.sin(time * 0.06f + friend.getId()) * 0.04f;
            rightArm.xRot = -0.95f + sway;
            leftArm.xRot = -0.90f - sway;
            rightArm.yRot = -0.28f;
            leftArm.yRot = 0.28f;
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
        }
    }

    private EndingClient() {
    }
}
