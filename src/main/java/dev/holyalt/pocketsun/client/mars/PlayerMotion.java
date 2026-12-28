package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Движения игрока на Марсе в духе трейлеров: парящий прыжок, пружинящее приземление, наклон на бегу. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PlayerMotion {
    private static final class State {
        float air, airOld, lean, leanOld, squash, squashOld, spring, fall, drive, driveOld, steer, steerOld;
    }

    private static final Map<AbstractClientPlayer, State> states = new WeakHashMap<>();

    private static boolean on(AbstractClientPlayer player) {
        return PocketSun.MOTION.get() && dev.holyalt.pocketsun.mars.Space.harsh(player.level());
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || !dev.holyalt.pocketsun.mars.Space.harsh(mc.level)) return;
        for (AbstractClientPlayer player : mc.level.players()) {
            State s = states.computeIfAbsent(player, p -> new State());
            s.airOld = s.air;
            s.leanOld = s.lean;
            s.squashOld = s.squash;
            s.driveOld = s.drive;
            s.steerOld = s.steer;
            boolean free = !player.isPassenger() && !player.isFallFlying() && !player.isSwimming() && !player.getAbilities().flying;
            boolean up = free && !player.onGround() && !player.onClimbable();
            double dx = player.getX() - player.xo, dz = player.getZ() - player.zo, dy = player.getY() - player.yo;
            s.air += ((up ? 1 : 0) - s.air) * (up ? 0.16f : 0.34f);
            s.lean += ((free ? (float) Math.min(1, Math.sqrt(dx * dx + dz * dz) / 0.3) : 0) - s.lean) * 0.2f;
            if (up) s.fall = (float) Math.min(1.2, Math.max(s.fall, -dy * 1.6));
            else if (s.fall > 0) {
                // пружина: чем быстрее упал, тем глубже присел
                s.spring += s.fall * 0.45f;
                s.fall = 0;
            }
            s.spring += -s.squash * 0.38f;
            s.spring *= 0.66f;
            s.squash += s.spring;
            s.drive += ((player.getVehicle() instanceof Rover ? 1 : 0) - s.drive) * 0.25f;
            if (player.getVehicle() instanceof Rover rover) s.steer += (Mth.clamp(Mth.wrapDegrees(rover.getYRot() - rover.yRotO) / 7, -1, 1) - s.steer) * 0.25f;
        }
    }

    private static float ease(float v) {
        return v * v * (3 - 2 * v);
    }

    public static void pose(PlayerModel<?> m, AbstractClientPlayer player, float walk, float power, float time) {
        if (!on(player)) return;
        State s = states.get(player);
        if (s == null) return;
        float partial = Mth.clamp(time - player.tickCount, 0, 1), air = ease(Mth.clamp(Mth.lerp(partial, s.airOld, s.air), 0, 1)), run = Mth.lerp(partial, s.leanOld, s.lean) * (1 - air);
        float drive = Mth.lerp(partial, s.driveOld, s.drive), steer = Mth.lerp(partial, s.steerOld, s.steer);
        boolean busy = player.isUsingItem() || player.swinging;
        // в прыжке руки раскрываются, ноги мягко поджаты и отстают друг от друга
        float drift = Mth.sin(time * 0.13f);
        if (!busy) m.rightArm.zRot += air * (0.75f + drift * 0.12f);
        m.leftArm.zRot -= air * (0.75f - drift * 0.12f);
        if (!busy) m.rightArm.xRot = Mth.lerp(air * 0.7f, m.rightArm.xRot, -0.25f + drift * 0.1f);
        m.leftArm.xRot = Mth.lerp(air * 0.7f, m.leftArm.xRot, 0.15f - drift * 0.1f);
        m.rightLeg.xRot = Mth.lerp(air * 0.85f, m.rightLeg.xRot, -0.55f + drift * 0.08f);
        m.leftLeg.xRot = Mth.lerp(air * 0.85f, m.leftLeg.xRot, 0.30f - drift * 0.08f);
        // на бегу руки работают шире, корпус поворачивается за плечами
        float twist = Mth.cos(walk * 0.6662f) * 0.16f * run * power;
        m.body.yRot += twist;
        if (!busy) m.rightArm.zRot += run * 0.14f;
        m.leftArm.zRot -= run * 0.14f;
        // дыхание в покое
        float rest = (1 - run) * (1 - air) * (1 - drive), breath = Mth.sin(time * 0.075f);
        m.rightArm.zRot += rest * (0.05f + breath * 0.025f);
        m.leftArm.zRot -= rest * (0.05f + breath * 0.025f);
        m.head.xRot += rest * breath * 0.018f;
        // за рулём марсохода руки лежат на рычагах
        if (drive > 0.01f) {
            if (!busy) {
                m.rightArm.xRot = Mth.lerp(drive, m.rightArm.xRot, -0.95f - steer * 0.3f);
                m.rightArm.yRot = Mth.lerp(drive, m.rightArm.yRot, -0.18f);
            }
            m.leftArm.xRot = Mth.lerp(drive, m.leftArm.xRot, -0.95f + steer * 0.3f);
            m.leftArm.yRot = Mth.lerp(drive, m.leftArm.yRot, 0.18f);
            m.head.zRot += steer * 0.12f * drive;
        }
        m.hat.copyFrom(m.head);
    }

    @SubscribeEvent
    static void before(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player) || !on(player)) return;
        State s = states.get(player);
        if (s == null || player.isPassenger()) return;
        float partial = event.getPartialTick(), squash = Mth.clamp(Mth.lerp(partial, s.squashOld, s.squash), -0.25f, 0.3f);
        float lean = Mth.lerp(partial, s.leanOld, s.lean) * (player.isSprinting() ? 9 : 4), yaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        PoseStack pose = event.getPoseStack();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(lean));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.scale(1 + squash * 0.35f, 1 - squash * 0.6f, 1 + squash * 0.35f);
    }
}
