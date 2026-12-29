package dev.holyalt.pocketsun.client.mars;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Создано tools/gen_life.py: модели и текстуры существ описаны там. */
final class MobShapes {

    static LayerDefinition dustCrawler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6f, -3f, -7f, 12, 5, 13, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 28).addBox(-5f, -5f, -6f, 10, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 28).addBox(-5f, -5f, 0f, 10, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(50, 0).addBox(-5f, 2f, -6f, 10, 1, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 18f, 2f, 0f, 0f, 0f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-4f, -2f, -5f, 8, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(38, 28).addBox(-3f, -3f, -4f, 6, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 28).addBox(-3.2f, -0.5f, -5.3f, 2, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 28).addBox(1.2f, -0.5f, -5.3f, 2, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(90, 28).addBox(-1.8f, -2f, -5.2f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(90, 28).addBox(0.8f, -2f, -5.2f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(-3f, 2f, -7f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(2f, 2f, -7f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 17f, -5f, 0f, 0f, 0f));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(26, 18).addBox(-3f, -2f, 0f, 6, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 17f, 7f, 0f, 0f, 0f));
        PartDefinition p_tail_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2f, -7f, -1f, 4, 8, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -1f, 5f, 0f, 0f, 0f));
        PartDefinition p_tail_tail2_sting = p_tail_tail2.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(50, 18).addBox(-1.5f, -2f, -6f, 3, 3, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(30, 28).addBox(-0.5f, -0f, -8f, 1, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -6f, 1f, 0f, 0f, 0f));
        PartDefinition p_claw_l = root.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(92, 18).addBox(0f, -1f, -4f, 3, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(70, 18).addBox(-1f, -1.5f, -10f, 5, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(-1f, -0.5f, -13f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(3f, -0.5f, -13f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, 18f, -5f, 0f, 0f, 0f));
        PartDefinition p_leg0 = root.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(66, 28).addBox(0f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(6f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, 18f, -2f, 0f, 0f, 0f));
        PartDefinition p_leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(66, 28).addBox(0f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(6f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, 18f, 2f, 0f, 0f, 0f));
        PartDefinition p_leg4 = root.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(66, 28).addBox(0f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(6f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, 18f, 6f, 0f, 0f, 0f));
        PartDefinition p_claw_r = root.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(92, 18).addBox(-3f, -1f, -4f, 3, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(70, 18).addBox(-4f, -1.5f, -10f, 5, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(0f, -0.5f, -13f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 28).addBox(-4f, -0.5f, -13f, 1, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, 18f, -5f, 0f, 0f, 0f));
        PartDefinition p_leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(66, 28).addBox(-7f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(-8f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, 18f, -2f, 0f, 0f, 0f));
        PartDefinition p_leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(66, 28).addBox(-7f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(-8f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, 18f, 2f, 0f, 0f, 0f));
        PartDefinition p_leg5 = root.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(66, 28).addBox(-7f, -1.5f, -1f, 7, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 18).addBox(-8f, -0f, -1f, 2, 6, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, 18f, 6f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition sentinel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-5f, -12f, -3f, 10, 11, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(18, 28).addBox(-4f, -1f, -2f, 8, 2, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(42, 28).addBox(-2f, -9f, -3.5f, 4, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(40, 18).addBox(-5.5f, -11f, -3.5f, 11, 2, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, -0.2f))
                .texOffs(76, 18).addBox(-3f, -0f, -2.6f, 6, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 0).addBox(-4f, -10f, 2f, 8, 17, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(90, 18).addBox(-3f, -9f, 3f, 6, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-4f, -7f, -4f, 8, 7, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 28).addBox(-3f, -4f, -4.3f, 6, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(64, 28).addBox(-0.5f, -4f, -4.3f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 18).addBox(-1f, -9f, -4.5f, 2, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 18).addBox(-5f, -8f, -1f, 1, 5, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 18).addBox(4f, -8f, -1f, 1, 5, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -12f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.5f, -0f, -2f, 4, 11, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(20, 18).addBox(-1.9f, -2f, -2.5f, 5, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(64, 28).addBox(2.1f, 4f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 28).addBox(-1.5f, 11f, -2.5f, 4, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(6.5f, -10f, 0f, 0f, 0f, 0f));
        PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.9f, -0f, -2f, 4, 12, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 28).addBox(-1.9f, 4f, -2.4f, 4, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f)),
                PartPose.offsetAndRotation(2.5f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-2.5f, -0f, -2f, 4, 11, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(20, 18).addBox(-3.1f, -2f, -2.5f, 5, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(64, 28).addBox(-3.1f, 4f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(114, 0).addBox(-1.5f, 11f, -1.5f, 1, 11, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-6.5f, -10f, 0f, 0f, 0f, 0f));
        PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-2.1f, -0f, -2f, 4, 12, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 28).addBox(-2.1f, 4f, -2.4f, 4, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f)),
                PartPose.offsetAndRotation(-2.5f, 12f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition dustRay() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4f, -1f, -8f, 8, 3, 15, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 18).addBox(-3f, -2f, -6f, 6, 1, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(86, 0).addBox(-3f, 2f, -6f, 6, 1, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 29).addBox(-4.3f, -0f, -7f, 1, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 29).addBox(3.3f, -0f, -7f, 1, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 29).addBox(-4f, -0f, -11f, 2, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 29).addBox(2f, -0f, -11f, 2, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 19f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-1f, -1f, 0f, 2, 2, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 7f, 0f, 0f, 0f));
        PartDefinition p_body_tail_tail2 = p_body_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(54, 18).addBox(-0.5f, -0.5f, 0f, 1, 1, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(24, 29).addBox(-1f, -1f, 9f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 9f, 0f, 0f, 0f));
        PartDefinition p_body_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(46, 0).addBox(0f, -0f, -7f, 8, 1, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 18).addBox(2f, -0.6f, -4f, 1, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(4f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_wing_l_tip_l = p_body_wing_l.addOrReplaceChild("tip_l", CubeListBuilder.create()
                .texOffs(74, 18).addBox(0f, -0f, -5f, 8, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(10, 29).addBox(8f, -0f, -2f, 3, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(8f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-8f, -0f, -7f, 8, 1, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 18).addBox(-3f, -0.6f, -4f, 1, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-4f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_wing_r_tip_r = p_body_wing_r.addOrReplaceChild("tip_r", CubeListBuilder.create()
                .texOffs(74, 18).addBox(-8f, -0f, -5f, 8, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(10, 29).addBox(-11f, -0f, -2f, 3, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-8f, 0f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition rustHopper() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3f, -3f, -4f, 6, 6, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(62, 0).addBox(-2f, -0.6f, -4.4f, 4, 4, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 18f, 2f, 0f, 0f, 0f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.5f, -4f, -5f, 5, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(34, 14).addBox(-1.5f, -1f, -6f, 3, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(42, 14).addBox(-0.5f, -1.6f, -6.2f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(24, 14).addBox(-2.8f, -3f, -4f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(24, 14).addBox(1.8f, -3f, -4f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, -2f, 0f, 0f, 0f));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-0.5f, -0f, 0f, 1, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 18f, 6f, 0f, 0f, 0f));
        PartDefinition p_tail_tuft = p_tail.addOrReplaceChild("tuft", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1.5f, -1.5f, -1f, 3, 3, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0.5f, 8f, 0f, 0f, 0f));
        PartDefinition p_head_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.2f, -8f, -1f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 14).addBox(-0.7f, -7f, -1.2f, 2, 6, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(1.8f, -4f, -2f, 0f, 0f, -0.2f));
        PartDefinition p_hind_l = root.addOrReplaceChild("hind_l", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-0.5f, -2f, -3f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 0).addBox(-0.5f, 4f, -6f, 2, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(30, 14).addBox(0f, 2f, 1.1f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(2.5f, 19f, 4f, 0f, 0f, 0f));
        PartDefinition p_fore_l = root.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(20, 14).addBox(-0.6f, -0f, -0.8f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0.2f)),
                PartPose.offsetAndRotation(2f, 20f, -1f, 0f, 0f, 0f));
        PartDefinition p_head_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.8f, -8f, -1f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 14).addBox(-1.3f, -7f, -1.2f, 2, 6, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-1.8f, -4f, -2f, 0f, 0f, 0.2f));
        PartDefinition p_hind_r = root.addOrReplaceChild("hind_r", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5f, -2f, -3f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 0).addBox(-1.5f, 4f, -6f, 2, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(30, 14).addBox(-1f, 2f, 1.1f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(-2.5f, 19f, 4f, 0f, 0f, 0f));
        PartDefinition p_fore_r = root.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(20, 14).addBox(-0.4f, -0f, -0.8f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0.2f)),
                PartPose.offsetAndRotation(-2f, 20f, -1f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition rockCrab() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8f, -6f, -7f, 16, 7, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(60, 0).addBox(-6f, -9f, -5f, 12, 3, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(88, 21).addBox(1f, -11f, -3f, 5, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(72, 21).addBox(-7f, -9f, 2f, 4, 5, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(44, 34).addBox(-4f, -9.4f, -4f, 3, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 21).addBox(-6f, 1f, -6f, 12, 1, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 19f, 0f, 0f, 0f, 0f));
        PartDefinition p_stalk_l = root.addOrReplaceChild("stalk_l", CubeListBuilder.create()
                .texOffs(18, 34).addBox(-0.5f, -4f, -1f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(22, 34).addBox(-1f, -6f, -1.5f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(2.5f, 17f, -7f, 0f, 0f, 0f));
        PartDefinition p_claw_l = root.addOrReplaceChild("claw_l", CubeListBuilder.create()
                .texOffs(108, 21).addBox(-1f, -0f, -4f, 2, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(48, 21).addBox(-2f, -2f, -10f, 6, 5, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 34).addBox(-1.25f, -1f, -13f, 2, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f)),
                PartPose.offsetAndRotation(8f, 18f, -5f, 0f, 0f, 0f));
        PartDefinition p_leg0 = root.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(30, 34).addBox(0f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(4f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(7f, 19f, -2f, 0f, 0f, 0f));
        PartDefinition p_leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(30, 34).addBox(0f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(4f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(7f, 19f, 2f, 0f, 0f, 0f));
        PartDefinition p_leg4 = root.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(30, 34).addBox(0f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(4f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(7f, 19f, 6f, 0f, 0f, 0f));
        PartDefinition p_stalk_r = root.addOrReplaceChild("stalk_r", CubeListBuilder.create()
                .texOffs(18, 34).addBox(-0.5f, -4f, -1f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(22, 34).addBox(-1f, -6f, -1.5f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-2.5f, 17f, -7f, 0f, 0f, 0f));
        PartDefinition p_claw_r = root.addOrReplaceChild("claw_r", CubeListBuilder.create()
                .texOffs(108, 21).addBox(-1f, -0f, -4f, 2, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(48, 21).addBox(-4f, -2f, -10f, 6, 5, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 34).addBox(-0.75f, -1f, -13f, 2, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f)),
                PartPose.offsetAndRotation(-8f, 18f, -5f, 0f, 0f, 0f));
        PartDefinition p_leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(30, 34).addBox(-5f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(-6f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-7f, 19f, -2f, 0f, 0f, 0f));
        PartDefinition p_leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(30, 34).addBox(-5f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(-6f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-7f, 19f, 2f, 0f, 0f, 0f));
        PartDefinition p_leg5 = root.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(30, 34).addBox(-5f, -1f, -1f, 5, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(-6f, -0f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-7f, 19f, 6f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition sandWorm() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_base = root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7f, -8f, -7f, 14, 14, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(40, 28).addBox(-7.5f, -8f, -7.5f, 15, 3, 15, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        PartDefinition p_base_mid = p_base.addOrReplaceChild("mid", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-6f, -12f, -6f, 12, 12, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 49).addBox(-6.5f, -12f, -6.5f, 13, 3, 13, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -8f, 0f, 0f, 0f, 0f));
        PartDefinition p_base_mid_top = p_base_mid.addOrReplaceChild("top", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-5f, -11f, -5f, 10, 11, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 49).addBox(-5.5f, -10f, -5.5f, 11, 3, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 65).addBox(-4f, -11.6f, -4f, 8, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -12f, 0f, 0f, 0f, 0f));
        PartDefinition p_base_mid_top_jaw0 = p_base_mid_top.addOrReplaceChild("jaw0", CubeListBuilder.create()
                .texOffs(112, 49).addBox(-3f, -8f, -1f, 6, 8, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 65).addBox(-0.5f, -7f, 1.1f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -11f, -5f, 0f, 0f, 0f));
        PartDefinition p_base_mid_top_jaw1 = p_base_mid_top.addOrReplaceChild("jaw1", CubeListBuilder.create()
                .texOffs(96, 49).addBox(-1f, -8f, -3f, 2, 8, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 65).addBox(-2.1f, -7f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, -11f, 0f, 0f, 0f, 0f));
        PartDefinition p_base_mid_top_jaw2 = p_base_mid_top.addOrReplaceChild("jaw2", CubeListBuilder.create()
                .texOffs(112, 49).addBox(-3f, -8f, -1f, 6, 8, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 65).addBox(-0.5f, -7f, -2.1f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -11f, 5f, 0f, 0f, 0f));
        PartDefinition p_base_mid_top_jaw3 = p_base_mid_top.addOrReplaceChild("jaw3", CubeListBuilder.create()
                .texOffs(96, 49).addBox(-1f, -8f, -3f, 2, 8, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 65).addBox(1.1f, -7f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, -11f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition shardWisp() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5f, -3f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 0).addBox(-1.5f, -6f, -1.5f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 0).addBox(-1.5f, 3f, -1.5f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(48, 0).addBox(-1.8f, -2f, -3f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(48, 0).addBox(0.8f, -2f, -3f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0f));
        PartDefinition p_orbit0 = root.addOrReplaceChild("orbit0", CubeListBuilder.create()
                .texOffs(28, 0).addBox(6f, -3f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0f));
        PartDefinition p_orbit1 = root.addOrReplaceChild("orbit1", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-8f, -3f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0f));
        PartDefinition p_orbit2 = root.addOrReplaceChild("orbit2", CubeListBuilder.create()
                .texOffs(20, 0).addBox(6f, -3f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0f));
        PartDefinition p_orbit3 = root.addOrReplaceChild("orbit3", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-8f, -3f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition tardigrade() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-7f, -7f, -9f, 14, 12, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(62, 19).addBox(-6.5f, -6.5f, -3f, 13, 11, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 0).addBox(-8f, -7.5f, -2f, 16, 13, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(62, 19).addBox(-6.5f, -6.5f, 4f, 13, 11, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 0).addBox(-7.5f, -7f, 5f, 15, 12, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 15f, 0f, 0f, 0f, 0f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-5f, -4f, -6f, 10, 9, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(110, 19).addBox(-2.5f, -1.5f, -9f, 5, 5, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 34).addBox(-1.5f, -0.5f, -9.6f, 3, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 34).addBox(-5.3f, -2f, -4.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 34).addBox(4.3f, -2f, -4.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 14f, -9f, 0f, 0f, 0f));
        PartDefinition p_rump = root.addOrReplaceChild("rump", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-5.5f, -4.5f, 0f, 11, 9, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 15f, 10f, 0f, 0f, 0f));
        PartDefinition p_leg0 = root.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-1f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(1.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(2.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(6f, 18f, -6f, 0f, 0f, 0f));
        PartDefinition p_leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-1f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(1.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(2.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(6f, 18f, 1f, 0f, 0f, 0f));
        PartDefinition p_leg4 = root.addOrReplaceChild("leg4", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-1f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(1.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(2.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(6f, 18f, 7.5f, 0f, 0f, 0f));
        PartDefinition p_leg6 = root.addOrReplaceChild("leg6", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-1.5f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-1f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(0.7f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(2.3f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(4f, 18f, 12f, 0f, 0f, 0f));
        PartDefinition p_leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-4f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-2.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-3.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-6f, 18f, -6f, 0f, 0f, 0f));
        PartDefinition p_leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-4f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-2.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-3.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-6f, 18f, 1f, 0f, 0f, 0f));
        PartDefinition p_leg5 = root.addOrReplaceChild("leg5", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-4f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-0.5f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-2.2f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-3.8f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-6f, 18f, 7.5f, 0f, 0f, 0f));
        PartDefinition p_leg7 = root.addOrReplaceChild("leg7", CubeListBuilder.create()
                .texOffs(90, 19).addBox(-3.5f, -1f, -2.5f, 5, 6, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(0f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-1.7f, 4f, -3.8f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(14, 34).addBox(-3.3f, 4f, -3.5f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-4f, 18f, 12f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition siliconWorm() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -4f, -9f, 9, 8, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 17).addBox(-1.5f, -6.6f, -6f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(82, 29).addBox(-3.8f, -2f, -9.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(82, 29).addBox(2.8f, -2f, -9.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(82, 29).addBox(-2f, -3f, -9.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(82, 29).addBox(1f, -3f, -9.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 20f, -14f, 0f, 0f, 0f));
        PartDefinition p_seg0_jaw_l = p_seg0.addOrReplaceChild("jaw_l", CubeListBuilder.create()
                .texOffs(76, 17).addBox(-1f, -1f, -5f, 2, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-3f, 2f, -9f, 0f, 0f, 0f));
        PartDefinition p_seg0_jaw_r = p_seg0.addOrReplaceChild("jaw_r", CubeListBuilder.create()
                .texOffs(76, 17).addBox(-1f, -1f, -5f, 2, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(3f, 2f, -9f, 0f, 0f, 0f));
        PartDefinition p_seg1 = root.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4f, -2.95f, 0f, 8, 7, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0.15f, -0.05f, 0f))
                .texOffs(90, 17).addBox(-3.5f, -2.35f, 7f, 7, 6, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.15f, -0.05f, 0f))
                .texOffs(16, 29).addBox(-0.9f, -5.3f, 2f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 29).addBox(-2.6f, -3.9f, 4.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 20f, -14f, 0f, 0f, 0f));
        PartDefinition p_seg1_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-4f, -2.1f, 0f, 8, 6, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0f))
                .texOffs(0, 29).addBox(-3.5f, -1.5f, 7f, 7, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0f))
                .texOffs(50, 29).addBox(-1.5f, -3.6f, 2f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 29).addBox(-2.6f, -3.2f, 4.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 8f, 0f, 0f, 0f));
        PartDefinition p_seg1_seg2_seg3 = p_seg1_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.5f, -1.75f, 0f, 7, 6, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.05f, -0.25f, 0f))
                .texOffs(24, 29).addBox(-3f, -0.65f, 7f, 6, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.05f, 0.25f, 0f))
                .texOffs(16, 29).addBox(-0.9f, -3.9f, 2f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 29).addBox(-2.6f, -2.5f, 4.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 8f, 0f, 0f, 0f));
        PartDefinition p_seg1_seg2_seg3_seg4 = p_seg1_seg2_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-3f, -0.9f, 0f, 6, 5, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.1f, 0f))
                .texOffs(38, 29).addBox(-2.5f, -0.3f, 7f, 5, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.1f, 0f))
                .texOffs(50, 29).addBox(-1.5f, -2.2f, 2f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 29).addBox(-2.6f, -1.8f, 4.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 8f, 0f, 0f, 0f));
        PartDefinition p_seg1_seg2_seg3_seg4_seg5 = p_seg1_seg2_seg3_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
                .texOffs(26, 17).addBox(-3f, -0.05f, 0f, 6, 4, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.05f, 0f))
                .texOffs(58, 29).addBox(-2f, 0.55f, 7f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.05f, 0f))
                .texOffs(16, 29).addBox(-0.9f, -2.5f, 2f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 29).addBox(-2.6f, -1.1f, 4.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 8f, 0f, 0f, 0f));
        PartDefinition p_seg1_seg2_seg3_seg4_seg5_seg6 = p_seg1_seg2_seg3_seg4_seg5.addOrReplaceChild("seg6", CubeListBuilder.create()
                .texOffs(52, 17).addBox(-2.5f, 0.8f, 0f, 5, 3, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(72, 29).addBox(-2f, 1.4f, 7f, 4, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 8f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition martian() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-4f, -9.8f, -2.5f, 8, 10, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(86, 46).addBox(-5.5f, -10.8f, -3f, 11, 3, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0.2f))
                .texOffs(0, 65).addBox(-4.5f, -11.5f, -2.5f, 9, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.1f, 0.1f))
                .texOffs(42, 56).addBox(-4.5f, -0.8f, -3f, 9, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(110, 71).addBox(-1f, -7.2f, -3f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 11f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_tabard = p_body.addOrReplaceChild("tabard", CubeListBuilder.create()
                .texOffs(96, 32).addBox(-2f, -0.5f, -0.6f, 4, 11, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.1f)),
                PartPose.offsetAndRotation(0f, -0.5f, -2.8f, 0f, 0f, 0f));
        PartDefinition p_body_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-4f, -0f, -0.2f, 8, 18, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.1f)),
                PartPose.offsetAndRotation(0f, -10f, 2.6f, 0f, 0f, 0f));
        PartDefinition p_body_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(28, 65).addBox(-1.5f, -2.6f, -1.5f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(66, 0).addBox(-3.5f, -8.6f, -4f, 7, 7, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(66, 32).addBox(-3f, -10.4f, -2f, 6, 4, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(40, 65).addBox(-2.5f, -10f, 6f, 5, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, 0f))
                .texOffs(72, 56).addBox(-4f, -8.1f, -4.3f, 8, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0f))
                .texOffs(78, 71).addBox(-3.8f, -6.2f, -4.35f, 3, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f))
                .texOffs(78, 71).addBox(0.8f, -6.2f, -4.35f, 3, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(0f, -11.4f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head_eyes = p_body_head.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(116, 71).addBox(-2.6f, -1.1f, -0.4f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.2f, -0.1f))
                .texOffs(116, 71).addBox(1.6f, -1.1f, -0.4f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.2f, -0.1f)),
                PartPose.offsetAndRotation(0f, -4.6f, -4.4f, 0f, 0f, 0f));
        PartDefinition p_body_head_p2 = p_body_head.addOrReplaceChild("p2", CubeListBuilder.create()
                .texOffs(0, 71).addBox(-4f, -4.6f, -4.8f, 8, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f))
                .texOffs(120, 71).addBox(-3f, -4.1f, -5.3f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f))
                .texOffs(120, 71).addBox(1f, -4.1f, -5.3f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -6.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head_p3 = p_body_head.addOrReplaceChild("p3", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4f, -4.8f, -4.1f, 8, 3, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(38, 32).addBox(-4.2f, -3f, -1f, 1, 8, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(38, 32).addBox(3.2f, -3f, -1f, 1, 8, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(110, 71).addBox(-1f, -4.4f, -4.6f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -6.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head_p4 = p_body_head.addOrReplaceChild("p4", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-4.5f, -1.1f, -3.6f, 9, 1, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.1f, 0f))
                .texOffs(0, 56).addBox(-3f, -4f, -2f, 6, 3, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(56, 65).addBox(-1.5f, -7f, 0.1f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f))
                .texOffs(86, 71).addBox(-1f, -8.8f, 0.8f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(0f, -9.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_p1 = p_body.addOrReplaceChild("p1", CubeListBuilder.create()
                .texOffs(36, 46).addBox(-3.5f, -6f, 0.4f, 7, 6, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(100, 56).addBox(-3f, -9.6f, 0.8f, 6, 4, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(94, 71).addBox(-2.4f, -10.4f, 1.4f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(94, 71).addBox(0.8f, -9.6f, 0.4f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 0f, 2.6f, 0f, 0f, 0f));
        PartDefinition p_body_p2b = p_body.addOrReplaceChild("p2b", CubeListBuilder.create()
                .texOffs(106, 32).addBox(-3f, -9f, 0.4f, 6, 9, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(68, 65).addBox(-1f, -7f, 2.8f, 2, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(20, 71).addBox(-3.5f, -8.1f, -0f, 7, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.2f)),
                PartPose.offsetAndRotation(0f, 0f, 2.6f, 0f, 0f, 0f));
        PartDefinition p_body_p3b = p_body.addOrReplaceChild("p3b", CubeListBuilder.create()
                .texOffs(58, 46).addBox(0f, -0.6f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 76).addBox(1.4f, 1f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0.2f)),
                PartPose.offsetAndRotation(4f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head_ear_l = p_body_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(72, 46).addBox(-0.1f, -2.2f, 0f, 1, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(4, 76).addBox(-0.1f, 1f, 1.1f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(3.5f, -5.6f, 0f, 0f, -0.35f, 0f));
        PartDefinition p_body_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 32).addBox(-0.6f, -1f, -2f, 3, 10, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.2f, 0f))
                .texOffs(42, 71).addBox(-1.1f, 8.4f, -2f, 4, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, 0.2f))
                .texOffs(118, 56).addBox(-0.1f, 8.6f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f)),
                PartPose.offsetAndRotation(5f, -9.4f, 0f, 0f, 0f, 0f));
        PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-2f, -0f, -2.5f, 4, 12, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, -0.1f))
                .texOffs(74, 65).addBox(-2f, 10.9f, -2.5f, 4, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0.1f))
                .texOffs(92, 65).addBox(-1.5f, 11.8f, -3.4f, 3, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(2f, 11f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_head_ear_r = p_body_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(72, 46).addBox(-0.9f, -2.2f, 0f, 1, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(4, 76).addBox(-0.9f, 1f, 1.1f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(-3.5f, -5.6f, 0f, 0f, 0.35f, 0f));
        PartDefinition p_body_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(52, 32).addBox(-2.4f, -1f, -2f, 3, 10, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.2f, 0f))
                .texOffs(42, 71).addBox(-2.9f, 8.4f, -2f, 4, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, 0.2f))
                .texOffs(118, 56).addBox(-1.9f, 8.6f, -1f, 2, 5, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f)),
                PartPose.offsetAndRotation(-5f, -9.4f, 0f, 0f, 0f, 0f));
        PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-2f, -0f, -2.5f, 4, 12, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, -0.1f))
                .texOffs(74, 65).addBox(-2f, 10.9f, -2.5f, 4, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0.1f))
                .texOffs(92, 65).addBox(-1.5f, 11.8f, -3.4f, 3, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(-2f, 11f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_arm_r_p0 = p_body_arm_r.addOrReplaceChild("p0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5f, -20.5f, -0.5f, 1, 31, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 76).addBox(-2.5f, -21.5f, -0.5f, 5, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(8, 76).addBox(-2.5f, -26.5f, -0.5f, 5, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 65).addBox(-3.1f, -25.9f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(108, 65).addBox(2.1f, -25.9f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(58, 71).addBox(-1f, -25f, -1f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.1f, 0.2f)),
                PartPose.offsetAndRotation(-0.9f, 11.9f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_arm_r_p2c = p_body_arm_r.addOrReplaceChild("p2c", CubeListBuilder.create()
                .texOffs(24, 56).addBox(-0.5f, -0.2f, -7f, 1, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(66, 71).addBox(-1.5f, -0.7f, -9.4f, 3, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0f)),
                PartPose.offsetAndRotation(-0.9f, 12.4f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_arm_l_orb = p_body_arm_l.addOrReplaceChild("orb", CubeListBuilder.create()
                .texOffs(102, 71).addBox(-1f, -1f, -1f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0.9f, 15.4f, -3f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition maglevEngine() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-9f, -4f, -16f, 18, 3, 32, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 0).addBox(-9f, -9f, -19f, 18, 5, 38, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 43).addBox(-9.5f, -7f, -17f, 19, 1, 34, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(106, 43).addBox(-8f, -1f, -14f, 2, 1, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(106, 43).addBox(6f, -1f, -14f, 2, 1, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(66, 78).addBox(-7f, -7.5f, -23f, 14, 4, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(66, 78).addBox(-7f, -7.5f, 19f, 14, 4, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(156, 78).addBox(-6f, -6f, -23.4f, 3, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(156, 78).addBox(3f, -6f, -23.4f, 3, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(164, 78).addBox(-6f, -6f, 22.4f, 3, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(164, 78).addBox(3f, -6f, 22.4f, 3, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(166, 43).addBox(-7f, -12f, -13f, 1, 3, 24, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(166, 43).addBox(6f, -12f, -13f, 1, 3, 24, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 78).addBox(-7f, -17f, -16f, 14, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 78).addBox(-7f, -15f, 10f, 14, 6, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(102, 78).addBox(-5f, -10.4f, 2f, 10, 2, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(216, 43).addBox(-5f, -19f, 7f, 10, 9, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(134, 78).addBox(-4f, -12f, -13f, 8, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(172, 78).addBox(-3f, -12.5f, -12f, 6, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition maglevCargo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-9f, -4f, -16f, 18, 3, 32, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 38).addBox(-8f, -1f, -14f, 2, 1, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 38).addBox(6f, -1f, -14f, 2, 1, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 0).addBox(-8.5f, -6f, -18f, 17, 2, 36, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(60, 38).addBox(-7.5f, -17f, -16f, 15, 11, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(60, 38).addBox(-7.5f, -17f, 2f, 15, 11, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(118, 38).addBox(-8f, -11f, -14f, 16, 2, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(118, 38).addBox(-8f, -11f, 4f, 16, 2, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(170, 38).addBox(-2f, -6f, -21f, 4, 2, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(170, 38).addBox(-2f, -6f, 17f, 4, 2, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition lumenJelly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_bell = root.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5f, -4f, -5f, 10, 4, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(88, 0).addBox(-4f, -6f, -4f, 8, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 14).addBox(-2f, -7f, -2f, 4, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(40, 0).addBox(-6f, -1f, -6f, 12, 2, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(56, 14).addBox(-0.5f, -5.5f, -4.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(56, 14).addBox(-4.5f, -5.5f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(56, 14).addBox(3.5f, -5.5f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(56, 14).addBox(-0.5f, -5.5f, 3.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f)),
                PartPose.offsetAndRotation(0f, 14f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_core = p_bell.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-1.5f, -1.6f, -1.5f, 3, 4, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(12, 14).addBox(-2.5f, -0.2f, -2.5f, 5, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 1f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm0 = p_bell.addOrReplaceChild("arm0", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 0.6f, -3.4f, 0f, 0f, 0f));
        PartDefinition p_bell_arm1 = p_bell.addOrReplaceChild("arm1", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(2.944f, 0.6f, -1.7f, 0f, 0f, 0f));
        PartDefinition p_bell_arm2 = p_bell.addOrReplaceChild("arm2", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(2.944f, 0.6f, 1.7f, 0f, 0f, 0f));
        PartDefinition p_bell_arm3 = p_bell.addOrReplaceChild("arm3", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 0.6f, 3.4f, 0f, 0f, 0f));
        PartDefinition p_bell_arm4 = p_bell.addOrReplaceChild("arm4", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(-2.944f, 0.6f, 1.7f, 0f, 0f, 0f));
        PartDefinition p_bell_arm5 = p_bell.addOrReplaceChild("arm5", CubeListBuilder.create()
                .texOffs(32, 14).addBox(-0.5f, -0.2f, -0.5f, 1, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(-2.944f, 0.6f, -1.7f, 0f, 0f, 0f));
        PartDefinition p_bell_arm0_tip0 = p_bell_arm0.addOrReplaceChild("tip0", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm1_tip1 = p_bell_arm1.addOrReplaceChild("tip1", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm2_tip2 = p_bell_arm2.addOrReplaceChild("tip2", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm3_tip3 = p_bell_arm3.addOrReplaceChild("tip3", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm4_tip4 = p_bell_arm4.addOrReplaceChild("tip4", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_arm5_tip5 = p_bell_arm5.addOrReplaceChild("tip5", CubeListBuilder.create()
                .texOffs(52, 14).addBox(-0.5f, -0f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(56, 14).addBox(-0.5f, 3.8f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 4.6f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition shellback() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8f, -5f, -8f, 16, 6, 17, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 42).addBox(-6.5f, -8f, -6.5f, 13, 3, 13, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(94, 42).addBox(-4f, -9.8f, -4f, 8, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(70, 23).addBox(-7f, 0.8f, -7f, 14, 2, 15, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(0, 23).addBox(-8.5f, -0.2f, -8.5f, 17, 1, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(104, 58).addBox(-5f, -10.4f, 0f, 4, 2, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(0, 67).addBox(2f, -8.8f, -5f, 4, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(38, 67).addBox(-7.4f, -6.6f, 1f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(38, 67).addBox(5.4f, -6.6f, 4f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 1f, 0f, 0f, 0f));
        PartDefinition p_body_cap0 = p_body.addOrReplaceChild("cap0", CubeListBuilder.create()
                .texOffs(18, 67).addBox(-0.5f, -3.4f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(64, 58).addBox(-2.5f, -4.8f, -2.5f, 5, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(78, 67).addBox(-1f, -5.3f, -1f, 2, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.1f, 0.1f)),
                PartPose.offsetAndRotation(2.5f, -9.6f, 1f, 0f, 0f, -0.12f));
        PartDefinition p_body_cap1 = p_body.addOrReplaceChild("cap1", CubeListBuilder.create()
                .texOffs(46, 67).addBox(-0.5f, -2.4f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, -0.1f))
                .texOffs(50, 67).addBox(-1.4f, -3.2f, -1.4f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0.2f)),
                PartPose.offsetAndRotation(-3f, -9.6f, -2f, 0f, 0f, 0.15f));
        PartDefinition p_body_cap2 = p_body.addOrReplaceChild("cap2", CubeListBuilder.create()
                .texOffs(46, 67).addBox(-0.5f, -2.2f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(50, 67).addBox(-1.5f, -2.75f, -1.5f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.15f, 0.1f)),
                PartPose.offsetAndRotation(4.6f, -8f, 5f, 0.2f, 0f, -0.2f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-2.5f, -2.2f, -3.5f, 5, 4, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(52, 42).addBox(-3.5f, -2.6f, -8.5f, 7, 5, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(22, 67).addBox(-3f, 0.4f, -9.5f, 6, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(20, 58).addBox(-4f, -3.6f, -7.7f, 8, 2, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(62, 67).addBox(-4f, -1.5f, -7f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.1f, -0.1f))
                .texOffs(62, 67).addBox(3f, -1.5f, -7f, 1, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.1f, -0.1f)),
                PartPose.offsetAndRotation(0f, 15f, -6.5f, 0f, 0f, 0f));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(48, 58).addBox(-1.5f, -0.8f, -0.9f, 3, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.2f, 0f))
                .texOffs(68, 67).addBox(-1f, 0.2f, 3.5f, 2, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 16f, 10.5f, 0f, 0f, 0f));
        PartDefinition p_leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-2f, -0f, -2f, 4, 7, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 58).addBox(-2.5f, 5.2f, -2.6f, 5, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0f)),
                PartPose.offsetAndRotation(6f, 17f, -4f, 0f, 0f, 0f));
        PartDefinition p_leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-2f, -0f, -2f, 4, 7, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 58).addBox(-2.5f, 5.2f, -2.6f, 5, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0f)),
                PartPose.offsetAndRotation(-6f, 17f, -4f, 0f, 0f, 0f));
        PartDefinition p_leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-2f, -0f, -2f, 4, 7, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 58).addBox(-2.5f, 5.2f, -2.6f, 5, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0f)),
                PartPose.offsetAndRotation(6f, 17f, 7f, 0f, 0f, 0f));
        PartDefinition p_leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-2f, -0f, -2f, 4, 7, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(84, 58).addBox(-2.5f, 5.2f, -2.6f, 5, 2, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0f)),
                PartPose.offsetAndRotation(-6f, 17f, 7f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition skitter() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2f, -2f, -3f, 4, 3, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(48, 0).addBox(-1.5f, -1.6f, -6f, 3, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.2f, 0f))
                .texOffs(78, 0).addBox(-1.8f, -1.4f, -6.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(78, 0).addBox(0.8f, -1.4f, -6.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(60, 0).addBox(-1.5f, -2.7f, -2f, 3, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.1f, 0f)),
                PartPose.offsetAndRotation(0f, 21f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_light = p_body.addOrReplaceChild("light", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2f, -1.8f, -1.4f, 4, 3, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, -1f, 4f, 0f, 0f, 0f));
        PartDefinition p_body_ant_l = p_body.addOrReplaceChild("ant_l", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.45f, -0.75f, -4.8f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.25f, -0.2f))
                .texOffs(82, 0).addBox(-0.45f, -0.75f, -5.25f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.05f, -0.05f, -0.05f)),
                PartPose.offsetAndRotation(0.9f, -1.6f, -5.8f, -0.5f, -0.3f, 0f));
        PartDefinition p_body_ant_r = p_body.addOrReplaceChild("ant_r", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.55f, -0.75f, -4.8f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.25f, -0.2f))
                .texOffs(82, 0).addBox(-0.55f, -0.75f, -5.25f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.05f, -0.05f, -0.05f)),
                PartPose.offsetAndRotation(-0.9f, -1.6f, -5.8f, -0.5f, 0.3f, 0f));
        PartDefinition p_body_leg_l0 = p_body.addOrReplaceChild("leg_l0", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.2f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(3.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(1.8f, 0f, -2f, 0f, 0.35f, 0f));
        PartDefinition p_body_leg_r0 = p_body.addOrReplaceChild("leg_r0", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-3.8f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(-4.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(-1.8f, 0f, -2f, 0f, -0.35f, 0f));
        PartDefinition p_body_leg_l1 = p_body.addOrReplaceChild("leg_l1", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.2f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(3.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(1.8f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_leg_r1 = p_body.addOrReplaceChild("leg_r1", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-3.8f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(-4.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(-1.8f, 0f, 0f, 0f, -0f, 0f));
        PartDefinition p_body_leg_l2 = p_body.addOrReplaceChild("leg_l2", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.2f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(3.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(1.8f, 0f, 2f, 0f, -0.35f, 0f));
        PartDefinition p_body_leg_r2 = p_body.addOrReplaceChild("leg_r2", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-3.8f, -0.9f, -0.5f, 4, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(74, 0).addBox(-4.1f, -0.1f, -0.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.1f, -0.1f)),
                PartPose.offsetAndRotation(-1.8f, 0f, 2f, 0f, 0.35f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition caveStalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -5f, -9f, 9, 8, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 0).addBox(-3.5f, -3.8f, 0f, 7, 6, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f))
                .texOffs(14, 17).addBox(-3f, 2f, -8f, 6, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 29).addBox(-5.05f, -2f, -7f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f))
                .texOffs(0, 29).addBox(4.05f, -2f, -7f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f))
                .texOffs(0, 29).addBox(-4.05f, -2f, 2f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f))
                .texOffs(0, 29).addBox(3.05f, -2f, 2f, 1, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 11f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_spine0 = p_body.addOrReplaceChild("spine0", CubeListBuilder.create()
                .texOffs(12, 29).addBox(-1f, -4.8f, -0.4f, 2, 5, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0.2f))
                .texOffs(58, 29).addBox(-0.5f, -5.3f, -0.4f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0f, -4.6f, -6f, -0.6f, 0f, 0f));
        PartDefinition p_body_spine1 = p_body.addOrReplaceChild("spine1", CubeListBuilder.create()
                .texOffs(18, 29).addBox(-1f, -3.95f, -0.4f, 2, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.15f, 0.2f))
                .texOffs(58, 29).addBox(-0.5f, -4.65f, -0.4f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0f, -4.25f, -2f, -0.6f, 0f, 0f));
        PartDefinition p_body_spine2 = p_body.addOrReplaceChild("spine2", CubeListBuilder.create()
                .texOffs(18, 29).addBox(-1f, -3.6f, -0.4f, 2, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0.2f))
                .texOffs(58, 29).addBox(-0.5f, -4f, -0.4f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0f, -3.9f, 2f, -0.6f, 0f, 0f));
        PartDefinition p_body_spine3 = p_body.addOrReplaceChild("spine3", CubeListBuilder.create()
                .texOffs(34, 29).addBox(-1f, -2.75f, -0.4f, 2, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.05f, 0.2f))
                .texOffs(58, 29).addBox(-0.5f, -3.35f, -0.4f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0f, -3.55f, 6f, -0.6f, 0f, 0f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-3.5f, -3.4f, -7f, 7, 6, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f))
                .texOffs(86, 17).addBox(-2.5f, -1.4f, -11f, 5, 4, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f))
                .texOffs(62, 29).addBox(-2.5f, 2.2f, -10.7f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(62, 29).addBox(1.5f, 2.2f, -10.7f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(52, 29).addBox(-3.95f, -1.6f, -6.4f, 1, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.15f, 0f, 0f))
                .texOffs(52, 29).addBox(2.95f, -1.6f, -6.4f, 1, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.15f, 0f, 0f))
                .texOffs(66, 29).addBox(-2.6f, -2.8f, -7.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(66, 29).addBox(1.6f, -2.8f, -7.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(114, 17).addBox(-4.4f, -3.2f, -3f, 1, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0f))
                .texOffs(114, 17).addBox(3.4f, -3.2f, -3f, 1, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 9f, -9f, 0f, 0f, 0f));
        PartDefinition p_head_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(42, 17).addBox(-2f, 0.2f, -8f, 4, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.1f, 0f))
                .texOffs(62, 29).addBox(-2.15f, -0.5f, -7.95f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.15f, 0.1f, -0.15f))
                .texOffs(62, 29).addBox(1.15f, -0.5f, -7.95f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.15f, 0.1f, -0.15f)),
                PartPose.offsetAndRotation(0f, 2f, -2f, 0f, 0f, 0f));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2f, -1.8f, -0.6f, 4, 4, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 9f, 10f, -0.25f, 0f, 0f));
        PartDefinition p_tail_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(66, 17).addBox(-1f, -0.9f, 0f, 2, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.1f, 0f))
                .texOffs(24, 29).addBox(-1.5f, -1.4f, 7.6f, 3, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.2f)),
                PartPose.offsetAndRotation(0f, 0f, 7f, 0.1f, 0f, 0f));
        PartDefinition p_leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.2f, -1f, -2f, 3, 8, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(3.8f, 11f, -6f, 0f, 0f, 0f));
        PartDefinition p_leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.8f, -1f, -2f, 3, 8, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-3.8f, 11f, -6f, 0f, 0f, 0f));
        PartDefinition p_leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.2f, -1f, -2f, 3, 8, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(3.8f, 11f, 7f, 0f, 0f, 0f));
        PartDefinition p_leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.8f, -1f, -2f, 3, 8, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-3.8f, 11f, 7f, 0f, 0f, 0f));
        PartDefinition p_leg_fl_foot_fl = p_leg_fl.addOrReplaceChild("foot_fl", CubeListBuilder.create()
                .texOffs(106, 17).addBox(-0.9f, -0.4f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.2f))
                .texOffs(40, 29).addBox(-1.4f, 5.5f, -3.6f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0.2f, 6.4f, 0.6f, 0f, 0f, 0f));
        PartDefinition p_leg_fr_foot_fr = p_leg_fr.addOrReplaceChild("foot_fr", CubeListBuilder.create()
                .texOffs(106, 17).addBox(-1.1f, -0.4f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.2f))
                .texOffs(40, 29).addBox(-1.6f, 5.5f, -3.6f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(-0.2f, 6.4f, 0.6f, 0f, 0f, 0f));
        PartDefinition p_leg_bl_foot_bl = p_leg_bl.addOrReplaceChild("foot_bl", CubeListBuilder.create()
                .texOffs(106, 17).addBox(-0.9f, -0.4f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.2f))
                .texOffs(40, 29).addBox(-1.4f, 5.5f, -3.6f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(0.2f, 6.4f, 0.6f, 0f, 0f, 0f));
        PartDefinition p_leg_br_foot_br = p_leg_br.addOrReplaceChild("foot_br", CubeListBuilder.create()
                .texOffs(106, 17).addBox(-1.1f, -0.4f, -1f, 2, 7, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.2f))
                .texOffs(40, 29).addBox(-1.6f, 5.5f, -3.6f, 3, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f)),
                PartPose.offsetAndRotation(-0.2f, 6.4f, 0.6f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition glimfish() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5f, -2.4f, -4f, 3, 4, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(36, 0).addBox(-1f, -1.8f, -5.6f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(70, 0).addBox(-1.85f, -1.65f, -3.95f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.05f, 0.05f))
                .texOffs(70, 0).addBox(0.85f, -1.65f, -3.95f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.05f, 0.05f))
                .texOffs(44, 0).addBox(-1.5f, -0.45f, -2.4f, 3, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, -0.15f, 0f))
                .texOffs(26, 0).addBox(-0.5f, -4.4f, -2.6f, 1, 2, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 21f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1f, -1.6f, 0f, 2, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0.2f))
                .texOffs(18, 0).addBox(-0.5f, -2.6f, 1.8f, 1, 5, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, -0.2f, 2f, 0f, 0f, 0f));
        PartDefinition p_body_lure = p_body.addOrReplaceChild("lure", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-0.45f, -2.8f, -0.45f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, -0.25f))
                .texOffs(74, 0).addBox(-0.5f, -3.6f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0.2f)),
                PartPose.offsetAndRotation(0f, -2.4f, -4f, -0.5f, 0f, 0f));
        PartDefinition p_body_fin_l = p_body.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(62, 0).addBox(0.1f, -0.55f, -0.6f, 2, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.25f, 0f)),
                PartPose.offsetAndRotation(1.4f, 0.4f, -1.4f, 0f, 0f, 0.3f));
        PartDefinition p_body_fin_r = p_body.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-2.1f, -0.55f, -0.6f, 2, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, -0.25f, 0f)),
                PartPose.offsetAndRotation(-1.4f, 0.4f, -1.4f, 0f, 0f, -0.3f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition leviathan() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6f, -5f, -12f, 12, 9, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 44).addBox(-5f, -4f, -17f, 10, 7, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(60, 0).addBox(-5f, 3f, -11f, 10, 2, 16, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(70, 27).addBox(-6.5f, -2.6f, -10f, 1, 1, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(70, 27).addBox(5.5f, -2.6f, -10f, 1, 1, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(0, 27).addBox(-0.5f, -5.75f, -12f, 1, 1, 16, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.25f, 0f))
                .texOffs(104, 57).addBox(-5.5f, -0.7f, -14.3f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0.1f))
                .texOffs(104, 57).addBox(4.5f, -0.7f, -14.3f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.1f, 0.1f))
                .texOffs(84, 57).addBox(-1.9f, -7f, -16.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f))
                .texOffs(84, 57).addBox(0.9f, -7f, -16.5f, 1, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, 0.1f)),
                PartPose.offsetAndRotation(0f, 17f, 0f, 0f, 0f, 0f));
        PartDefinition p_body_jaw = p_body.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(60, 44).addBox(-4.5f, 0.4f, -7.4f, 9, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 2.4f, -10f, 0f, 0f, 0f));
        PartDefinition p_body_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(34, 27).addBox(-4.5f, -3.6f, -0.4f, 9, 7, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, 0f))
                .texOffs(94, 44).addBox(-4.9f, -1.5f, 0f, 1, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.1f, 0f))
                .texOffs(94, 44).addBox(3.9f, -1.5f, 0f, 1, 1, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.1f, 0f)),
                PartPose.offsetAndRotation(0f, -0.4f, 6f, 0f, 0f, 0f));
        PartDefinition p_body_tail_tail2 = p_body_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(32, 44).addBox(-2.5f, -2f, 0f, 5, 4, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.2f, 0f))
                .texOffs(112, 44).addBox(-0.5f, -4.8f, 1f, 1, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -0.2f, 8f, 0f, 0f, 0f));
        PartDefinition p_body_tail_tail2_fluke = p_body_tail_tail2.addOrReplaceChild("fluke", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-8f, -0.5f, -0.4f, 16, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f))
                .texOffs(0, 63).addBox(-8f, -0.5f, 4.1f, 16, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.1f, -0.1f)),
                PartPose.offsetAndRotation(0f, 0f, 8.4f, 0f, 0f, 0f));
        PartDefinition p_body_fin_l = p_body.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(42, 57).addBox(-0.2f, -0.5f, -2f, 11, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f))
                .texOffs(74, 57).addBox(10f, -0.5f, -1.5f, 1, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0.1f)),
                PartPose.offsetAndRotation(5.6f, 2.4f, -6f, 0f, -0.35f, -0.2f));
        PartDefinition p_body_fin_r = p_body.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(42, 57).addBox(-10.8f, -0.5f, -2f, 11, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.1f, 0f))
                .texOffs(74, 57).addBox(-11f, -0.5f, -1.5f, 1, 1, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0.1f)),
                PartPose.offsetAndRotation(-5.6f, 2.4f, -6f, 0f, 0.35f, 0.2f));
        PartDefinition p_body_rear_l = p_body.addOrReplaceChild("rear_l", CubeListBuilder.create()
                .texOffs(88, 57).addBox(-0.2f, -0.6f, -1.4f, 5, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(4.6f, 2f, 2.4f, 0f, -0.4f, -0.15f));
        PartDefinition p_body_rear_r = p_body.addOrReplaceChild("rear_r", CubeListBuilder.create()
                .texOffs(88, 57).addBox(-4.8f, -0.6f, -1.4f, 5, 1, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-4.6f, 2f, 2.4f, 0f, 0.4f, 0.15f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition tubeWorm() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_tube = root.addOrReplaceChild("tube", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3f, -8f, -3f, 6, 8, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(24, 0).addBox(-2.5f, -16f, -2.5f, 5, 8, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(88, 0).addBox(-3f, -8.2f, -3f, 6, 1, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0.2f, 0.2f))
                .texOffs(64, 0).addBox(-3f, -16.8f, -3f, 6, 2, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5f, -3f, -1.5f, 3, 7, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(112, 0).addBox(-1f, -3.8f, -1f, 2, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f)),
                PartPose.offsetAndRotation(0f, 8f, 0f, 0f, 0f, 0f));
        PartDefinition p_head_frond0 = p_head.addOrReplaceChild("frond0", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(0f, -2f, -1.3f, 0f, 0f, 0f));
        PartDefinition p_head_frond1 = p_head.addOrReplaceChild("frond1", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(1.126f, -2f, -0.65f, 0f, 1.047f, 0f));
        PartDefinition p_head_frond2 = p_head.addOrReplaceChild("frond2", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(1.126f, -2f, 0.65f, 0f, 2.094f, 0f));
        PartDefinition p_head_frond3 = p_head.addOrReplaceChild("frond3", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(0f, -2f, 1.3f, 0f, 3.142f, 0f));
        PartDefinition p_head_frond4 = p_head.addOrReplaceChild("frond4", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(-1.126f, -2f, 0.65f, 0f, 4.189f, 0f));
        PartDefinition p_head_frond5 = p_head.addOrReplaceChild("frond5", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5f, -8f, -0.5f, 3, 8, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.2f))
                .texOffs(120, 0).addBox(-0.5f, -8.4f, -0.5f, 1, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, -0.2f, 0f)),
                PartPose.offsetAndRotation(-1.126f, -2f, -0.65f, 0f, 5.236f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition combJelly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_bell = root.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4f, -5f, -4f, 8, 11, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 0).addBox(-3f, -7f, -3f, 6, 2, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 0).addBox(-3f, 6f, -3f, 6, 2, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(40, 0).addBox(-1.5f, -3f, -1.5f, 3, 7, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(32, 0).addBox(1.3f, -4.6f, 3.6f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(-2.3f, -4.6f, 3.6f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(1.3f, -4.6f, -4.6f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(-2.3f, -4.6f, -4.6f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(3.6f, -4.6f, 1.3f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(3.6f, -4.6f, -2.3f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(-4.6f, -4.6f, 1.3f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f))
                .texOffs(32, 0).addBox(-4.6f, -4.6f, -2.3f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0.2f, -0.2f)),
                PartPose.offsetAndRotation(0f, 15f, 0f, 0f, 0f, 0f));
        PartDefinition p_bell_lash0 = p_bell.addOrReplaceChild("lash0", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.5f, -0f, -0.5f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, -0.2f))
                .texOffs(76, 0).addBox(-0.5f, 10f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(2f, 7f, 0f, 0f, 0f, 0.12f));
        PartDefinition p_bell_lash1 = p_bell.addOrReplaceChild("lash1", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.5f, -0f, -0.5f, 1, 10, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, -0.2f))
                .texOffs(76, 0).addBox(-0.5f, 10f, -0.5f, 1, 1, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-2f, 7f, 0f, 0f, 0f, -0.12f));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
