package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Общий рендер марсоходов: колёса крутятся, мачта осматривается, бур вращается. */
class RoverRenderer extends MobRenderer<Rover, RoverRenderer.Model> {
    static ModelLayerLocation layer(Rover.Kind kind) {
        return new ModelLayerLocation(Mars.id(kind.id), "main");
    }

    private final ResourceLocation fresh, old;
    private final Rover.Kind kind;

    RoverRenderer(EntityRendererProvider.Context context, Rover.Kind kind) {
        super(context, new Model(context.bakeLayer(layer(kind))), kind.width * 0.6f);
        this.kind = kind;
        fresh = Mars.id("textures/entity/" + kind.id + ".png");
        old = Mars.id("textures/entity/" + kind.id + "_old.png");
    }

    @Override
    public ResourceLocation getTextureLocation(Rover rover) {
        return rover.derelict() ? old : fresh;
    }

    @Override
    protected void setupRotations(Rover rover, PoseStack pose, float bob, float yaw, float partial, float scale) {
        super.setupRotations(rover, pose, bob, yaw, partial, scale);
        if (!rover.derelict()) return;
        // увяз в песке одним боком
        int seed = rover.getBlockX() * 31 + rover.getBlockZ();
        pose.translate(0, -0.12f * kind.width, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(Math.floorMod(seed, 2) == 0 ? 7 : -7));
        pose.mulPose(Axis.XP.rotationDegrees(Math.floorMod(seed, 9) - 4));
    }

    static class Model extends HierarchicalModel<Rover> {
        private final ModelPart root;

        Model(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Rover rover, float swing, float amount, float age, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            boolean dead = rover.derelict();
            for (int i = 0; root.hasChild("wheel" + i); i++) root.getChild("wheel" + i).xRot += dead ? i * 0.4f : swing * 1.1f;
            if (dead) {
                if (root.hasChild("mast")) root.getChild("mast").xRot += 0.35f;
                return;
            }
            // подвеска: корпус подпрыгивает и покачивается на ходу, а стоя тихо дрожит от моторов
            float bump = (float) (Math.sin(swing * 1.9f) + 0.6 * Math.sin(swing * 3.1f + 1)) * Math.min(1, amount), hum = rover.working() ? (float) Math.sin(age * 1.3f) * 0.06f : 0;
            for (String part : new String[]{"body", "mast", "wing_l", "wing_r", "tail", "dish", "rtg", "arm", "drill", "cage", "cabin", "fin_l", "fin_r", "prop"}) if (root.hasChild(part)) root.getChild(part).y += bump * 0.45f + hum;
            for (String wing : new String[]{"wing_l", "wing_r"}) if (root.hasChild(wing)) root.getChild(wing).zRot += (wing.endsWith("l") ? 1 : -1) * bump * 0.05f;
            if (root.hasChild("dish")) root.getChild("dish").yRot += (float) Math.sin(age * 0.02f) * 0.6f;
            if (root.hasChild("mast") && !rover.kind.rides()) root.getChild("mast").yRot += rover.working() ? (float) Math.sin(age * 0.05f) * 0.8f : 0;
            if (root.hasChild("prop")) root.getChild("prop").zRot += age * 0.05f + swing * 2.2f;
            if (rover.working() && root.hasChild("drill")) {
                root.getChild("drill").zRot += age * 0.9f;
                root.getChild("arm").xRot += 0.06f * (float) Math.sin(age * 0.2f);
            }
        }
    }
}
