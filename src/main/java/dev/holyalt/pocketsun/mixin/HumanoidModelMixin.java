package dev.holyalt.pocketsun.mixin;

import dev.holyalt.pocketsun.client.mars.PlayerMotion;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Добавляет к обычным движениям игрока марсианские. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void pocketsun$move(LivingEntity entity, float walk, float power, float time, float yaw, float pitch, CallbackInfo info) {
        if ((Object) this instanceof PlayerModel<?> model && entity instanceof AbstractClientPlayer player) PlayerMotion.pose(model, player, walk, power, time);
    }
}
