package dev.holyalt.pocketsun.client;

import dev.holyalt.pocketsun.Timeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Движением игрока управляет его клиент, поэтому твёрдая поверхность звезды живёт здесь. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SunCollision {
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || player.isPassenger() || player.level().dimension() != Level.OVERWORLD) return;
        float elapsed = ClientSun.elapsed(0, 1, Timeline.DURATION);
        if (elapsed < 0) return;
        Vec3 away = player.position().add(0, player.getBbHeight() * 0.5, 0).subtract(Vec3.atCenterOf(ClientSun.state.pos()));
        double depth = Timeline.starRadius(elapsed) + player.getBbHeight() * 0.45 - away.length();
        if (depth <= 0) return;
        Vec3 out = away.lengthSqr() < 1.0E-3 ? new Vec3(1, 0, 0) : away.normalize();
        // если звезда давит сверху на стоящего игрока, выпускаем его вбок
        if (out.y < 0 && player.onGround()) {
            Vec3 flat = new Vec3(out.x, 0, out.z);
            out = flat.lengthSqr() < 1.0E-3 ? new Vec3(1, 0, 0) : flat.normalize();
        }
        player.move(MoverType.SELF, out.scale(Math.min(depth, 0.8)));
        Vec3 speed = player.getDeltaMovement();
        double inward = Math.min(0, speed.dot(out));
        player.setDeltaMovement(speed.subtract(out.scale(inward)).add(out.scale(0.12)));
        player.resetFallDistance();
    }
}
