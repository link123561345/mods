package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.mars.Maglev;
import dev.holyalt.pocketsun.mars.Mars;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Вагон маглева: парит, покачивается и наклоняется от скорости. */
class MaglevRenderer extends EntityRenderer<Maglev.Car> {
    static final ModelLayerLocation ENGINE = new ModelLayerLocation(Mars.id("maglev_engine"), "main"), CARGO = new ModelLayerLocation(Mars.id("maglev_cargo"), "main");
    private final ModelPart engine, cargo;

    MaglevRenderer(EntityRendererProvider.Context context) {
        super(context);
        engine = context.bakeLayer(ENGINE);
        cargo = context.bakeLayer(CARGO);
        shadowRadius = 0.9f;
    }

    @Override
    public ResourceLocation getTextureLocation(Maglev.Car car) {
        return Mars.id("textures/entity/" + (car.engine ? "maglev_engine" : "maglev_cargo") + ".png");
    }

    @Override
    public void render(Maglev.Car car, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float t = car.tickCount + partial + car.getId() * 13, v = car.speed(), calm = 1 - Math.min(1, Math.abs(v));
        pose.pushPose();
        pose.translate(0, Mth.sin(t * 0.08f) * 0.025f * (0.4f + calm) + 0.02f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, car.yRotO, car.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, car.xRotO, car.getXRot())));
        // на кривых кузов кренится внутрь поворота
        float turn = Mth.wrapDegrees(car.getYRot() - car.yRotO);
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.clamp(turn * 1.2f, -9, 9) + Mth.sin(t * 0.05f) * 0.5f * calm));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.5f, 0);
        ModelPart model = car.engine ? engine : cargo;
        model.render(pose, buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(car))), light, OverlayTexture.NO_OVERLAY);
        model.render(pose, buffers.getBuffer(RenderType.eyes(Mars.id("textures/entity/" + (car.engine ? "maglev_engine" : "maglev_cargo") + "_glow.png"))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(car, yaw, partial, pose, buffers, light);
    }
}
