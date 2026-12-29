package dev.holyalt.pocketsun.client.mars;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Создано tools/gen_suits.py: форма и текстуры скафандров описаны там. */
final class SuitShapes {

    static LayerDefinition head2() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -8.9f, -4.5f, 9, 9, 9, new CubeDeformation(0.1f, -0.2f, 0.1f))
                .texOffs(82, 30).addBox(-4f, -7.4f, -5.1f, 8, 6, 1, new CubeDeformation(0f, -0.2f, -0.1f))
                .texOffs(8, 38).addBox(-3.5f, -6.9f, -5.6f, 7, 5, 1, new CubeDeformation(0f, -0.1f, 0.1f))
                .texOffs(114, 18).addBox(-5.4f, -6.4f, -1.7f, 1, 4, 4, new CubeDeformation(0.2f, 0f, 0.1f))
                .texOffs(114, 18).addBox(4.4f, -6.4f, -1.7f, 1, 4, 4, new CubeDeformation(0.2f, 0f, 0.1f))
                .texOffs(42, 38).addBox(-6.1f, -5.4f, -0.7f, 1, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(42, 38).addBox(5.1f, -5.4f, -0.7f, 1, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(92, 18).addBox(-1.5f, -9.6f, -3.8f, 3, 1, 8, new CubeDeformation(-0.1f, 0.2f, -0.2f))
                .texOffs(48, 38).addBox(-0.5f, -10.5f, -1.4f, 1, 1, 3, new CubeDeformation(0.1f, 0.1f, 0.2f))
                .texOffs(0, 18).addBox(-5f, -1.15f, -5f, 10, 2, 10, new CubeDeformation(-0.1f, -0.15f, -0.1f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition chest2() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.5f, -0.05f, -2.5f, 9, 12, 5, new CubeDeformation(0.1f, 0.25f, 0.1f))
                .texOffs(24, 38).addBox(-4f, 0.7f, -3.45f, 8, 5, 1, new CubeDeformation(0.2f, 0.2f, 0.15f))
                .texOffs(120, 38).addBox(-1f, 2.1f, -4.2f, 2, 2, 1, new CubeDeformation(0f, 0.2f, -0.1f))
                .texOffs(56, 38).addBox(-2.5f, 6.4f, -3.4f, 5, 3, 1, new CubeDeformation(-0.1f, -0.2f, 0f))
                .texOffs(6, 45).addBox(0.95f, 7.15f, -3.95f, 1, 1, 1, new CubeDeformation(-0.05f, -0.05f, -0.25f))
                .texOffs(104, 0).addBox(-4f, 0.2f, 2.2f, 8, 10, 3, new CubeDeformation(-0.1f, 0f, -0.2f))
                .texOffs(40, 18).addBox(-3.4f, 1.1f, 4.9f, 3, 8, 2, new CubeDeformation(0.1f, 0.1f, 0.2f))
                .texOffs(40, 18).addBox(0.4f, 1.1f, 4.9f, 3, 8, 2, new CubeDeformation(0.1f, 0.1f, 0.2f))
                .texOffs(68, 38).addBox(-3.5f, 3.15f, 4.5f, 7, 1, 3, new CubeDeformation(0.2f, -0.05f, -0.1f))
                .texOffs(100, 30).addBox(3.2f, -4.6f, 3f, 1, 6, 1, new CubeDeformation(-0.2f, 0f, -0.2f))
                .texOffs(6, 45).addBox(3.2f, -5.4f, 3f, 1, 1, 1, new CubeDeformation(0f, 0f, 0f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.5f, -2.2f, -2.5f, 5, 12, 5, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(50, 18).addBox(-4.2f, -3.1f, -3f, 5, 4, 6, new CubeDeformation(0.2f, 0.2f, 0.1f))
                .texOffs(0, 45).addBox(-4.9f, -1.2f, -1f, 1, 1, 2, new CubeDeformation(-0.2f, 0.2f, 0f))
                .texOffs(0, 30).addBox(-4f, 5.4f, -3f, 6, 2, 6, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(104, 30).addBox(-3.5f, 8.3f, -2.5f, 5, 2, 5, new CubeDeformation(0.2f, 0.1f, 0.2f)), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5f, -2.2f, -2.5f, 5, 12, 5, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(50, 18).addBox(-0.8f, -3.1f, -3f, 5, 4, 6, new CubeDeformation(0.2f, 0.2f, 0.1f))
                .texOffs(0, 45).addBox(3.9f, -1.2f, -1f, 1, 1, 2, new CubeDeformation(-0.2f, 0.2f, 0f))
                .texOffs(0, 30).addBox(-2f, 5.4f, -3f, 6, 2, 6, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(104, 30).addBox(-1.5f, 8.3f, -2.5f, 5, 2, 5, new CubeDeformation(0.2f, 0.1f, 0.2f)), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition legs2() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(24, 30).addBox(-5f, 10.15f, -3f, 10, 2, 6, new CubeDeformation(-0.2f, 0.15f, -0.2f))
                .texOffs(88, 38).addBox(-1.5f, 9.65f, -3.4f, 3, 3, 1, new CubeDeformation(-0.1f, -0.15f, -0.1f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(96, 38).addBox(-2f, 4.2f, -3.2f, 4, 3, 1, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(6, 45).addBox(-0.5f, 5.15f, -3.95f, 1, 1, 1, new CubeDeformation(0.1f, -0.05f, -0.25f))
                .texOffs(0, 38).addBox(-3.15f, 0.6f, -1.5f, 1, 4, 3, new CubeDeformation(0.05f, -0.2f, 0.1f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(96, 38).addBox(-2f, 4.2f, -3.2f, 4, 3, 1, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(6, 45).addBox(-0.5f, 5.15f, -3.95f, 1, 1, 1, new CubeDeformation(0.1f, -0.05f, -0.25f))
                .texOffs(0, 38).addBox(2.15f, 0.6f, -1.5f, 1, 4, 3, new CubeDeformation(0.05f, -0.2f, 0.1f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition feet2() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(72, 18).addBox(-2.5f, 6.8f, -2.5f, 5, 5, 5, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(56, 30).addBox(-3f, 11.25f, -3.7f, 6, 1, 7, new CubeDeformation(-0.1f, 0.05f, -0.1f))
                .texOffs(106, 38).addBox(-2.5f, 9.5f, -4f, 5, 2, 2, new CubeDeformation(-0.1f, 0.1f, -0.2f))
                .texOffs(0, 45).addBox(-3.15f, 8.2f, -1f, 1, 1, 2, new CubeDeformation(-0.25f, 0f, -0.2f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(72, 18).addBox(-2.5f, 6.8f, -2.5f, 5, 5, 5, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(56, 30).addBox(-3f, 11.25f, -3.7f, 6, 1, 7, new CubeDeformation(-0.1f, 0.05f, -0.1f))
                .texOffs(106, 38).addBox(-2.5f, 9.5f, -4f, 5, 2, 2, new CubeDeformation(-0.1f, 0.1f, -0.2f))
                .texOffs(0, 45).addBox(2.15f, 8.2f, -1f, 1, 1, 2, new CubeDeformation(-0.25f, 0f, -0.2f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition head3() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5f, -8.9f, -4.4f, 10, 9, 9, new CubeDeformation(-0.2f, -0.1f, 0.2f))
                .texOffs(86, 50).addBox(-4f, -6.8f, -5.3f, 8, 4, 1, new CubeDeformation(0.2f, 0.2f, 0f))
                .texOffs(100, 32).addBox(-5.3f, -6.8f, -4.6f, 1, 4, 4, new CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(100, 32).addBox(4.3f, -6.8f, -4.6f, 1, 4, 4, new CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(34, 50).addBox(-5f, -9.2f, -5.9f, 10, 2, 4, new CubeDeformation(0.1f, 0.1f, 0f))
                .texOffs(64, 57).addBox(-3.5f, -9.85f, -5.5f, 7, 1, 1, new CubeDeformation(0.1f, -0.25f, -0.1f))
                .texOffs(104, 50).addBox(-2.5f, -2.65f, -6.2f, 5, 3, 2, new CubeDeformation(-0.1f, -0.15f, 0f))
                .texOffs(80, 57).addBox(-1.5f, -1.85f, -6.75f, 3, 1, 1, new CubeDeformation(-0.1f, -0.15f, -0.25f))
                .texOffs(118, 50).addBox(-4.6f, -2.3f, -5.9f, 2, 2, 3, new CubeDeformation(0f, 0f, -0.2f))
                .texOffs(118, 50).addBox(2.6f, -2.3f, -5.9f, 2, 2, 3, new CubeDeformation(0f, 0f, -0.2f))
                .texOffs(92, 18).addBox(-1f, -10.6f, -2.5f, 2, 2, 8, new CubeDeformation(0f, 0.2f, 0.1f))
                .texOffs(0, 50).addBox(-0.5f, -11.35f, -1.4f, 1, 1, 6, new CubeDeformation(-0.1f, -0.15f, 0f))
                .texOffs(112, 18).addBox(-5.65f, -6f, -0.7f, 1, 5, 5, new CubeDeformation(0.15f, -0.2f, -0.1f))
                .texOffs(112, 18).addBox(4.65f, -6f, -0.7f, 1, 5, 5, new CubeDeformation(0.15f, -0.2f, -0.1f))
                .texOffs(20, 18).addBox(-5f, -1.15f, -5f, 10, 2, 10, new CubeDeformation(0.1f, -0.05f, 0f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition chest3() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-5f, -0.05f, -2.5f, 10, 12, 5, new CubeDeformation(-0.2f, 0.25f, 0.2f))
                .texOffs(0, 42).addBox(-4.5f, 0.1f, -4.1f, 9, 6, 2, new CubeDeformation(0f, -0.1f, -0.1f))
                .texOffs(88, 57).addBox(-3.2f, 1.25f, -4.5f, 2, 1, 1, new CubeDeformation(0.2f, -0.15f, -0.2f))
                .texOffs(88, 57).addBox(1.2f, 1.25f, -4.5f, 2, 1, 1, new CubeDeformation(0.2f, -0.15f, -0.2f))
                .texOffs(54, 57).addBox(-1f, 2.8f, -4.55f, 2, 2, 1, new CubeDeformation(0.2f, 0.2f, -0.05f))
                .texOffs(94, 57).addBox(-3.5f, 6.5f, -3.4f, 7, 1, 1, new CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(110, 57).addBox(-3f, 8.35f, -3.4f, 6, 1, 1, new CubeDeformation(0f, 0.15f, 0f))
                .texOffs(62, 50).addBox(-5f, -2.6f, 1.5f, 10, 4, 2, new CubeDeformation(0f, -0.2f, 0.1f))
                .texOffs(88, 0).addBox(-4f, 0.2f, 2.6f, 8, 11, 3, new CubeDeformation(0.2f, -0.2f, 0.1f))
                .texOffs(60, 18).addBox(-3.8f, 1f, 5.3f, 1, 9, 3, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(68, 32).addBox(-3.8f, 1.5f, 7.75f, 1, 8, 1, new CubeDeformation(-0.2f, 0.1f, -0.25f))
                .texOffs(60, 18).addBox(-1.6f, 1f, 5.3f, 1, 9, 3, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(68, 32).addBox(-1.6f, 1.5f, 7.75f, 1, 8, 1, new CubeDeformation(-0.2f, 0.1f, -0.25f))
                .texOffs(60, 18).addBox(0.6f, 1f, 5.3f, 1, 9, 3, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(68, 32).addBox(0.6f, 1.5f, 7.75f, 1, 8, 1, new CubeDeformation(-0.2f, 0.1f, -0.25f))
                .texOffs(60, 18).addBox(2.8f, 1f, 5.3f, 1, 9, 3, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(68, 32).addBox(2.8f, 1.5f, 7.75f, 1, 8, 1, new CubeDeformation(-0.2f, 0.1f, -0.25f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-3.5f, -2.15f, -2.5f, 5, 12, 5, new CubeDeformation(0.1f, 0.25f, 0.1f))
                .texOffs(0, 32).addBox(-5f, -3.8f, -3.5f, 6, 3, 7, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(22, 42).addBox(-5.3f, -0.8f, -3f, 3, 2, 6, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(40, 42).addBox(-5.4f, -1.15f, -3.5f, 6, 1, 7, new CubeDeformation(-0.2f, -0.25f, 0.1f))
                .texOffs(26, 32).addBox(-4.2f, 4.7f, -3f, 5, 4, 6, new CubeDeformation(0f, 0.1f, 0.1f))
                .texOffs(0, 57).addBox(-4.65f, 5.6f, -1.5f, 1, 2, 3, new CubeDeformation(-0.25f, 0f, 0.1f))
                .texOffs(66, 42).addBox(-4f, 8.6f, -3f, 6, 2, 6, new CubeDeformation(-0.2f, 0f, -0.2f)), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.5f, -2.15f, -2.5f, 5, 12, 5, new CubeDeformation(0.1f, 0.25f, 0.1f))
                .texOffs(0, 32).addBox(-1f, -3.8f, -3.5f, 6, 3, 7, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(22, 42).addBox(2.3f, -0.8f, -3f, 3, 2, 6, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(40, 42).addBox(-0.6f, -1.15f, -3.5f, 6, 1, 7, new CubeDeformation(-0.2f, -0.25f, 0.1f))
                .texOffs(26, 32).addBox(-0.8f, 4.7f, -3f, 5, 4, 6, new CubeDeformation(0f, 0.1f, 0.1f))
                .texOffs(0, 57).addBox(3.65f, 5.6f, -1.5f, 1, 2, 3, new CubeDeformation(-0.25f, 0f, 0.1f))
                .texOffs(66, 42).addBox(-2f, 8.6f, -3f, 6, 2, 6, new CubeDeformation(-0.2f, 0f, -0.2f)), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition legs3() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(90, 42).addBox(-5f, 10.05f, -3f, 10, 2, 6, new CubeDeformation(0f, 0.25f, 0f))
                .texOffs(8, 57).addBox(-2f, 9.3f, -3.7f, 4, 4, 1, new CubeDeformation(-0.2f, -0.1f, 0f))
                .texOffs(124, 57).addBox(-0.5f, 10.5f, -4.2f, 1, 1, 1, new CubeDeformation(0.2f, 0.1f, -0.3f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(48, 32).addBox(-3f, -0.3f, -3f, 4, 4, 6, new CubeDeformation(0.2f, 0.1f, 0.1f))
                .texOffs(14, 50).addBox(-3.05f, 3.35f, -3f, 4, 1, 6, new CubeDeformation(0.25f, -0.25f, 0.2f))
                .texOffs(18, 57).addBox(-2f, 4.8f, -3.9f, 4, 3, 2, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(60, 57).addBox(-0.5f, 5.2f, -4.35f, 1, 2, 1, new CubeDeformation(0f, 0f, -0.25f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(0f, 0.2f, 0f))
                .texOffs(48, 32).addBox(-1f, -0.3f, -3f, 4, 4, 6, new CubeDeformation(0.2f, 0.1f, 0.1f))
                .texOffs(14, 50).addBox(-0.95f, 3.35f, -3f, 4, 1, 6, new CubeDeformation(0.25f, -0.25f, 0.2f))
                .texOffs(18, 57).addBox(-2f, 4.8f, -3.9f, 4, 3, 2, new CubeDeformation(0.2f, 0.2f, -0.1f))
                .texOffs(60, 57).addBox(-0.5f, 5.2f, -4.35f, 1, 2, 1, new CubeDeformation(0f, 0f, -0.25f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition feet3() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(68, 18).addBox(-3f, 6.7f, -3f, 6, 5, 6, new CubeDeformation(-0.1f, -0.1f, -0.1f))
                .texOffs(72, 32).addBox(-3f, 11.2f, -4.3f, 6, 1, 8, new CubeDeformation(0.1f, 0.2f, -0.1f))
                .texOffs(30, 57).addBox(-2.5f, 8.6f, -4.4f, 5, 3, 2, new CubeDeformation(0.1f, -0.2f, 0f))
                .texOffs(0, 62).addBox(-2.5f, 10.65f, -4.75f, 5, 1, 1, new CubeDeformation(0.1f, -0.25f, -0.25f))
                .texOffs(44, 57).addBox(-1.5f, 8f, 2.4f, 3, 3, 2, new CubeDeformation(0f, 0.2f, -0.2f))
                .texOffs(88, 57).addBox(-1f, 10.9f, 3f, 2, 1, 1, new CubeDeformation(0f, -0.1f, 0.1f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(68, 18).addBox(-3f, 6.7f, -3f, 6, 5, 6, new CubeDeformation(-0.1f, -0.1f, -0.1f))
                .texOffs(72, 32).addBox(-3f, 11.2f, -4.3f, 6, 1, 8, new CubeDeformation(0.1f, 0.2f, -0.1f))
                .texOffs(30, 57).addBox(-2.5f, 8.6f, -4.4f, 5, 3, 2, new CubeDeformation(0.1f, -0.2f, 0f))
                .texOffs(0, 62).addBox(-2.5f, 10.65f, -4.75f, 5, 1, 1, new CubeDeformation(0.1f, -0.25f, -0.25f))
                .texOffs(44, 57).addBox(-1.5f, 8f, 2.4f, 3, 3, 2, new CubeDeformation(0f, 0.2f, -0.2f))
                .texOffs(88, 57).addBox(-1f, 10.9f, 3f, 2, 1, 1, new CubeDeformation(0f, -0.1f, 0.1f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition pack4() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(4.3f, 0.4f, 2.8f, 4, 10, 4, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(58, 0).addBox(4.8f, -1f, 3.3f, 3, 2, 3, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(118, 0).addBox(5.8f, -1.6f, 4.3f, 1, 1, 1, new CubeDeformation(0.1f, -0.1f, 0.1f))
                .texOffs(70, 0).addBox(4.3f, 2.85f, 2.8f, 4, 1, 4, new CubeDeformation(0.1f, -0.15f, 0.1f))
                .texOffs(70, 0).addBox(4.3f, 8.25f, 2.8f, 4, 1, 4, new CubeDeformation(0.1f, -0.15f, 0.1f))
                .texOffs(86, 0).addBox(4.8f, 10.2f, 3.3f, 3, 1, 3, new CubeDeformation(-0.2f, 0.1f, -0.2f))
                .texOffs(36, 0).addBox(4.3f, 11.35f, 2.8f, 4, 2, 4, new CubeDeformation(-0.2f, 0.25f, -0.2f))
                .texOffs(30, 0).addBox(5.3f, 1.5f, 6.3f, 2, 8, 1, new CubeDeformation(-0.25f, 0f, -0.3f))
                .texOffs(52, 0).addBox(7.95f, 3.7f, 4.3f, 2, 5, 1, new CubeDeformation(-0.15f, -0.1f, 0.1f))
                .texOffs(0, 0).addBox(-8.3f, 0.4f, 2.8f, 4, 10, 4, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(58, 0).addBox(-7.8f, -1f, 3.3f, 3, 2, 3, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(118, 0).addBox(-6.8f, -1.6f, 4.3f, 1, 1, 1, new CubeDeformation(0.1f, -0.1f, 0.1f))
                .texOffs(70, 0).addBox(-8.3f, 2.85f, 2.8f, 4, 1, 4, new CubeDeformation(0.1f, -0.15f, 0.1f))
                .texOffs(70, 0).addBox(-8.3f, 8.25f, 2.8f, 4, 1, 4, new CubeDeformation(0.1f, -0.15f, 0.1f))
                .texOffs(86, 0).addBox(-7.8f, 10.2f, 3.3f, 3, 1, 3, new CubeDeformation(-0.2f, 0.1f, -0.2f))
                .texOffs(36, 0).addBox(-8.3f, 11.35f, 2.8f, 4, 2, 4, new CubeDeformation(-0.2f, 0.25f, -0.2f))
                .texOffs(30, 0).addBox(-7.3f, 1.5f, 6.3f, 2, 8, 1, new CubeDeformation(-0.25f, 0f, -0.3f))
                .texOffs(52, 0).addBox(-9.95f, 3.7f, 4.3f, 2, 5, 1, new CubeDeformation(-0.15f, -0.1f, 0.1f))
                .texOffs(98, 0).addBox(-4.5f, 2f, 2.7f, 9, 2, 1, new CubeDeformation(0.1f, -0.2f, 0.1f))
                .texOffs(0, 14).addBox(-4.5f, 7.6f, 2.7f, 9, 1, 1, new CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(16, 0).addBox(-2.5f, 1.4f, 2.2f, 5, 8, 2, new CubeDeformation(-0.1f, -0.2f, 0f))
                .texOffs(20, 14).addBox(-1f, 3f, 3.75f, 2, 1, 1, new CubeDeformation(0f, 0f, -0.35f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition head6() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -9f, -4.5f, 9, 9, 9, new CubeDeformation(0.2f, -0.1f, 0.2f))
                .texOffs(64, 49).addBox(-4f, -7.2f, -5.4f, 8, 5, 1, new CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(100, 30).addBox(-5.2f, -6.7f, -4.4f, 1, 4, 4, new CubeDeformation(-0.2f, 0.1f, 0.2f))
                .texOffs(100, 30).addBox(4.2f, -6.7f, -4.4f, 1, 4, 4, new CubeDeformation(-0.2f, 0.1f, 0.2f))
                .texOffs(46, 18).addBox(-4.5f, -9.8f, -5.2f, 9, 2, 9, new CubeDeformation(-0.1f, -0.2f, -0.2f))
                .texOffs(82, 18).addBox(-0.5f, -10.2f, -5f, 1, 1, 10, new CubeDeformation(0.2f, 0.1f, -0.2f))
                .texOffs(110, 41).addBox(-0.5f, -10.85f, -3.2f, 1, 1, 6, new CubeDeformation(-0.1f, -0.25f, 0.2f))
                .texOffs(48, 56).addBox(-3f, -2.2f, -5.7f, 6, 2, 1, new CubeDeformation(0f, -0.2f, 0.2f))
                .texOffs(106, 56).addBox(-1.5f, -1.75f, -6.4f, 3, 1, 1, new CubeDeformation(-0.1f, -0.25f, -0.3f))
                .texOffs(82, 49).addBox(-5.55f, -5.4f, 0.4f, 1, 3, 3, new CubeDeformation(0.05f, 0f, 0f))
                .texOffs(82, 49).addBox(4.55f, -5.4f, 0.4f, 1, 3, 3, new CubeDeformation(0.05f, 0f, 0f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition chest6() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(62, 56).addBox(-7.5f, -1.1f, -7.5f, 15, 1, 2, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(62, 56).addBox(-7.5f, -1.1f, 5.5f, 15, 1, 2, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(0, 18).addBox(-7.5f, -1.1f, -5.5f, 2, 1, 11, new CubeDeformation(-0.1f, -0.2f, 0.1f))
                .texOffs(0, 18).addBox(5.5f, -1.1f, -5.5f, 2, 1, 11, new CubeDeformation(-0.1f, -0.2f, 0.1f))
                .texOffs(104, 18).addBox(-8.55f, -1.1f, -5f, 1, 1, 10, new CubeDeformation(-0.25f, -0.3f, 0f))
                .texOffs(104, 18).addBox(7.55f, -1.1f, -5f, 1, 1, 10, new CubeDeformation(-0.25f, -0.3f, 0f))
                .texOffs(0, 60).addBox(-5f, -1.1f, -8.55f, 10, 1, 1, new CubeDeformation(0f, -0.3f, -0.25f))
                .texOffs(36, 0).addBox(-4.5f, 0f, -2.5f, 9, 12, 5, new CubeDeformation(0.2f, 0.2f, 0.1f))
                .texOffs(0, 41).addBox(-4.5f, 0.4f, -4f, 9, 6, 2, new CubeDeformation(-0.1f, -0.2f, -0.2f))
                .texOffs(90, 49).addBox(-2f, 1.2f, -4.35f, 4, 4, 1, new CubeDeformation(-0.2f, -0.2f, -0.15f))
                .texOffs(96, 56).addBox(-1f, 2.2f, -4.8f, 2, 2, 1, new CubeDeformation(0.1f, 0.1f, -0.2f))
                .texOffs(112, 49).addBox(-3.5f, 7f, -3.35f, 7, 3, 1, new CubeDeformation(-0.1f, 0.2f, -0.05f))
                .texOffs(102, 56).addBox(-2.6f, 7.4f, -3.9f, 1, 2, 1, new CubeDeformation(0f, -0.2f, -0.3f))
                .texOffs(102, 56).addBox(1.6f, 7.4f, -3.9f, 1, 2, 1, new CubeDeformation(0f, -0.2f, -0.3f))
                .texOffs(26, 18).addBox(-4f, 0.2f, 2.8f, 8, 10, 2, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(50, 30).addBox(-3.5f, 1.4f, 5f, 2, 8, 2, new CubeDeformation(0.2f, 0.2f, 0.2f))
                .texOffs(50, 30).addBox(1.5f, 1.4f, 5f, 2, 8, 2, new CubeDeformation(0.2f, 0.2f, 0.2f))
                .texOffs(0, 56).addBox(-4f, 3.75f, 4.55f, 8, 1, 3, new CubeDeformation(0f, -0.05f, -0.05f))
                .texOffs(22, 41).addBox(-0.5f, 1.8f, 4.8f, 1, 7, 1, new CubeDeformation(0f, 0.2f, -0.2f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.5f, -2.15f, -2.5f, 5, 12, 5, new CubeDeformation(0f, 0.15f, 0f))
                .texOffs(0, 30).addBox(-4.9f, -3.8f, -3.5f, 6, 4, 7, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(26, 41).addBox(-5f, -0.55f, -3.5f, 6, 1, 7, new CubeDeformation(0f, -0.15f, 0f))
                .texOffs(58, 30).addBox(-4.1f, 4.4f, -3f, 5, 4, 6, new CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(22, 56).addBox(-4.5f, 5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3f, -0.2f, 0f))
                .texOffs(0, 49).addBox(-3.5f, 8.9f, -2.5f, 5, 2, 5, new CubeDeformation(0.2f, -0.1f, 0.2f)), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5f, -2.15f, -2.5f, 5, 12, 5, new CubeDeformation(0f, 0.15f, 0f))
                .texOffs(0, 30).addBox(-1.1f, -3.8f, -3.5f, 6, 4, 7, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(26, 41).addBox(-1f, -0.55f, -3.5f, 6, 1, 7, new CubeDeformation(0f, -0.15f, 0f))
                .texOffs(58, 30).addBox(-0.9f, 4.4f, -3f, 5, 4, 6, new CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(22, 56).addBox(3.5f, 5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3f, -0.2f, 0f))
                .texOffs(0, 49).addBox(-1.5f, 8.9f, -2.5f, 5, 2, 5, new CubeDeformation(0.2f, -0.1f, 0.2f)), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition legs6() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(52, 41).addBox(-5f, 10.1f, -3f, 10, 2, 6, new CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(26, 56).addBox(-1.5f, 9.7f, -3.55f, 3, 3, 1, new CubeDeformation(0f, 0f, -0.05f))
                .texOffs(22, 60).addBox(-0.5f, 10.65f, -4f, 1, 1, 1, new CubeDeformation(0.1f, 0.05f, -0.3f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(80, 30).addBox(-2.9f, -0.1f, -3f, 4, 4, 6, new CubeDeformation(0.1f, 0.2f, -0.1f))
                .texOffs(20, 49).addBox(-2.9f, 3.6f, -3f, 4, 1, 6, new CubeDeformation(0.2f, -0.2f, 0f))
                .texOffs(100, 49).addBox(-2f, 4.9f, -3.7f, 4, 3, 2, new CubeDeformation(0.1f, 0.1f, -0.2f))
                .texOffs(102, 56).addBox(-0.5f, 5.3f, -4f, 1, 2, 1, new CubeDeformation(0f, -0.2f, -0.3f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(-0.1f, 0.2f, -0.1f))
                .texOffs(80, 30).addBox(-1.1f, -0.1f, -3f, 4, 4, 6, new CubeDeformation(0.1f, 0.2f, -0.1f))
                .texOffs(20, 49).addBox(-1.1f, 3.6f, -3f, 4, 1, 6, new CubeDeformation(0.2f, -0.2f, 0f))
                .texOffs(100, 49).addBox(-2f, 4.9f, -3.7f, 4, 3, 2, new CubeDeformation(0.1f, 0.1f, -0.2f))
                .texOffs(102, 56).addBox(-0.5f, 5.3f, -4f, 1, 2, 1, new CubeDeformation(0f, -0.2f, -0.3f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition feet6() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(26, 30).addBox(-3f, 6.75f, -3f, 6, 5, 6, new CubeDeformation(-0.2f, -0.15f, -0.2f))
                .texOffs(40, 49).addBox(-3f, 8.6f, -3f, 6, 1, 6, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(84, 41).addBox(-3f, 11.25f, -3.8f, 6, 1, 7, new CubeDeformation(0f, 0.15f, 0.2f))
                .texOffs(34, 56).addBox(-2.5f, 9.3f, -4.3f, 5, 2, 2, new CubeDeformation(0f, 0.1f, -0.1f))
                .texOffs(26, 60).addBox(-2.5f, 10.7f, -4.6f, 5, 1, 1, new CubeDeformation(0f, -0.3f, -0.3f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(26, 30).addBox(-3f, 6.75f, -3f, 6, 5, 6, new CubeDeformation(-0.2f, -0.15f, -0.2f))
                .texOffs(40, 49).addBox(-3f, 8.6f, -3f, 6, 1, 6, new CubeDeformation(-0.1f, -0.2f, -0.1f))
                .texOffs(84, 41).addBox(-3f, 11.25f, -3.8f, 6, 1, 7, new CubeDeformation(0f, 0.15f, 0.2f))
                .texOffs(34, 56).addBox(-2.5f, 9.3f, -4.3f, 5, 2, 2, new CubeDeformation(0f, 0.1f, -0.1f))
                .texOffs(26, 60).addBox(-2.5f, 10.7f, -4.6f, 5, 1, 1, new CubeDeformation(0f, -0.3f, -0.3f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition head7() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5f, -9f, -5f, 10, 9, 10, new CubeDeformation(-0.1f, 0f, -0.1f))
                .texOffs(0, 44).addBox(-4f, -9.6f, -4f, 8, 1, 8, new CubeDeformation(0f, 0.1f, 0f))
                .texOffs(32, 53).addBox(-4.5f, -8f, -5.7f, 9, 7, 1, new CubeDeformation(0.1f, -0.1f, 0f))
                .texOffs(88, 62).addBox(-4f, -7f, -6.2f, 8, 5, 1, new CubeDeformation(-0.2f, 0.2f, 0f))
                .texOffs(24, 62).addBox(-0.5f, -7.5f, -6.75f, 1, 6, 1, new CubeDeformation(-0.05f, -0.1f, -0.25f))
                .texOffs(32, 44).addBox(-5.65f, -6.5f, -2.8f, 1, 4, 5, new CubeDeformation(-0.05f, 0.1f, -0.2f))
                .texOffs(32, 44).addBox(4.65f, -6.5f, -2.8f, 1, 4, 5, new CubeDeformation(-0.05f, 0.1f, -0.2f))
                .texOffs(72, 19).addBox(-5f, -1.8f, -5f, 10, 1, 10, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(20, 19).addBox(-5f, -1.25f, -5f, 10, 2, 10, new CubeDeformation(0f, -0.15f, 0f))
                .texOffs(50, 33).addBox(-1f, -11f, -3.2f, 2, 2, 8, new CubeDeformation(0.2f, -0.2f, -0.2f))
                .texOffs(28, 62).addBox(-0.5f, -11.45f, -2.2f, 1, 1, 6, new CubeDeformation(0.1f, -0.15f, -0.2f))
                .texOffs(80, 70).addBox(-6.1f, -8.4f, 1f, 1, 3, 1, new CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(80, 70).addBox(5.1f, -8.4f, 1f, 1, 3, 1, new CubeDeformation(-0.1f, 0.2f, 0f))
                .texOffs(84, 70).addBox(-6f, -5.2f, 0.6f, 1, 2, 2, new CubeDeformation(0.2f, 0.2f, 0.2f))
                .texOffs(84, 70).addBox(5f, -5.2f, 0.6f, 1, 2, 2, new CubeDeformation(0.2f, 0.2f, 0.2f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition chest7() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-5f, -0.05f, -3f, 10, 12, 6, new CubeDeformation(-0.1f, 0.25f, -0.2f))
                .texOffs(24, 70).addBox(-4.5f, 0.1f, -4.2f, 9, 3, 2, new CubeDeformation(0.1f, -0.2f, -0.1f))
                .texOffs(14, 76).addBox(-4f, 2.95f, -3.7f, 8, 2, 1, new CubeDeformation(0.2f, -0.25f, 0.2f))
                .texOffs(14, 76).addBox(-4f, 4.75f, -3.6f, 8, 2, 1, new CubeDeformation(-0.2f, -0.25f, 0.1f))
                .texOffs(32, 76).addBox(-3.5f, 6.55f, -3.5f, 7, 2, 1, new CubeDeformation(-0.1f, -0.25f, 0f))
                .texOffs(90, 70).addBox(-1.5f, 1.2f, -4.85f, 3, 3, 1, new CubeDeformation(0.2f, 0.2f, -0.05f))
                .texOffs(48, 76).addBox(-1f, 1.7f, -5.35f, 2, 2, 1, new CubeDeformation(0.1f, 0.1f, -0.15f))
                .texOffs(106, 62).addBox(-0.5f, 4.4f, -4.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.2f, -0.2f))
                .texOffs(54, 76).addBox(-4f, 9f, -3.35f, 8, 2, 1, new CubeDeformation(0f, -0.2f, -0.05f))
                .texOffs(46, 70).addBox(-5f, -2.4f, 1.4f, 10, 3, 2, new CubeDeformation(0.2f, 0.2f, 0.2f))
                .texOffs(92, 0).addBox(-4.5f, 0.3f, 2.4f, 9, 11, 3, new CubeDeformation(-0.1f, -0.1f, -0.2f))
                .texOffs(60, 19).addBox(-4.3f, 1.1f, 4.9f, 3, 9, 3, new CubeDeformation(-0.1f, 0.1f, -0.1f))
                .texOffs(60, 19).addBox(1.3f, 1.1f, 4.9f, 3, 9, 3, new CubeDeformation(-0.1f, 0.1f, -0.1f))
                .texOffs(98, 70).addBox(-4.5f, 2.5f, 4.95f, 9, 1, 3, new CubeDeformation(0f, -0.1f, 0.15f))
                .texOffs(98, 70).addBox(-4.5f, 7.5f, 4.95f, 9, 1, 3, new CubeDeformation(0f, -0.1f, 0.15f))
                .texOffs(72, 76).addBox(-0.5f, 1.15f, 5f, 1, 1, 2, new CubeDeformation(0.1f, 0.15f, -0.2f))
                .texOffs(72, 76).addBox(-0.5f, 3.35f, 5f, 1, 1, 2, new CubeDeformation(0.1f, 0.15f, -0.2f))
                .texOffs(72, 76).addBox(-0.5f, 5.55f, 5f, 1, 1, 2, new CubeDeformation(0.1f, 0.15f, -0.2f))
                .texOffs(72, 76).addBox(-0.5f, 7.75f, 5f, 1, 1, 2, new CubeDeformation(0.1f, 0.15f, -0.2f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-3.5f, -2.7f, -2.5f, 5, 13, 5, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(0, 33).addBox(-5.2f, -4.4f, -3.5f, 6, 4, 7, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(44, 44).addBox(-5.2f, -1f, -3.5f, 6, 2, 7, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(70, 44).addBox(-5.5f, -1.3f, -4f, 6, 1, 8, new CubeDeformation(0f, -0.3f, -0.2f))
                .texOffs(42, 62).addBox(-4.7f, 1.6f, -3f, 5, 1, 6, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(70, 33).addBox(-4.2f, 4.4f, -3f, 5, 4, 6, new CubeDeformation(0.2f, 0f, 0.2f))
                .texOffs(110, 62).addBox(-4.95f, 5.4f, -2f, 1, 2, 4, new CubeDeformation(-0.25f, 0.2f, -0.2f))
                .texOffs(52, 53).addBox(-4f, 8.8f, -3f, 6, 2, 6, new CubeDeformation(-0.1f, 0f, -0.1f)), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1.5f, -2.7f, -2.5f, 5, 13, 5, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(0, 33).addBox(-0.8f, -4.4f, -3.5f, 6, 4, 7, new CubeDeformation(0.2f, -0.2f, 0.2f))
                .texOffs(44, 44).addBox(-0.8f, -1f, -3.5f, 6, 2, 7, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(70, 44).addBox(-0.5f, -1.3f, -4f, 6, 1, 8, new CubeDeformation(0f, -0.3f, -0.2f))
                .texOffs(42, 62).addBox(-0.3f, 1.6f, -3f, 5, 1, 6, new CubeDeformation(0f, 0.2f, 0.2f))
                .texOffs(70, 33).addBox(-0.8f, 4.4f, -3f, 5, 4, 6, new CubeDeformation(0.2f, 0f, 0.2f))
                .texOffs(110, 62).addBox(3.95f, 5.4f, -2f, 1, 2, 4, new CubeDeformation(-0.25f, 0.2f, -0.2f))
                .texOffs(52, 53).addBox(-2f, 8.8f, -3f, 6, 2, 6, new CubeDeformation(-0.1f, 0f, -0.1f)), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition legs7() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-5f, 9.6f, -3f, 10, 3, 6, new CubeDeformation(0.1f, -0.2f, 0.1f))
                .texOffs(70, 70).addBox(-2f, 9.2f, -3.8f, 4, 4, 1, new CubeDeformation(-0.2f, -0.2f, 0f))
                .texOffs(48, 76).addBox(-1f, 10.1f, -4.35f, 2, 2, 1, new CubeDeformation(-0.2f, -0.2f, -0.25f)), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(76, 53).addBox(-3.6f, -0.4f, -3f, 5, 2, 6, new CubeDeformation(-0.2f, 0.1f, 0.2f))
                .texOffs(98, 53).addBox(-2.95f, 1.9f, -3f, 4, 2, 6, new CubeDeformation(0.15f, -0.1f, 0.1f))
                .texOffs(0, 62).addBox(-3.6f, 1.4f, -3.5f, 5, 1, 7, new CubeDeformation(-0.2f, -0.3f, -0.2f))
                .texOffs(0, 70).addBox(-2.5f, 4.4f, -4f, 5, 4, 2, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(78, 76).addBox(-0.5f, 5.4f, -4.45f, 1, 2, 1, new CubeDeformation(0.1f, 0f, -0.25f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-2.5f, 0f, -2.5f, 5, 9, 5, new CubeDeformation(0.1f, 0.2f, 0.1f))
                .texOffs(76, 53).addBox(-1.4f, -0.4f, -3f, 5, 2, 6, new CubeDeformation(-0.2f, 0.1f, 0.2f))
                .texOffs(98, 53).addBox(-1.05f, 1.9f, -3f, 4, 2, 6, new CubeDeformation(0.15f, -0.1f, 0.1f))
                .texOffs(0, 62).addBox(-1.4f, 1.4f, -3.5f, 5, 1, 7, new CubeDeformation(-0.2f, -0.3f, -0.2f))
                .texOffs(0, 70).addBox(-2.5f, 4.4f, -4f, 5, 4, 2, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(78, 76).addBox(-0.5f, 5.4f, -4.45f, 1, 2, 1, new CubeDeformation(0.1f, 0f, -0.25f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition feet7() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(26, 33).addBox(-3f, 6.75f, -3f, 6, 5, 6, new CubeDeformation(0f, -0.05f, 0f))
                .texOffs(64, 62).addBox(-3f, 8.3f, -3f, 6, 1, 6, new CubeDeformation(0.1f, -0.3f, 0.1f))
                .texOffs(92, 33).addBox(-3f, 10.75f, -4.4f, 6, 2, 8, new CubeDeformation(0.2f, -0.25f, 0f))
                .texOffs(0, 76).addBox(-2.5f, 9.25f, -4.6f, 5, 2, 2, new CubeDeformation(0.2f, 0.25f, 0f))
                .texOffs(14, 70).addBox(-1.5f, 7.4f, 2.5f, 3, 4, 2, new CubeDeformation(0.1f, -0.2f, -0.2f)), PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(26, 33).addBox(-3f, 6.75f, -3f, 6, 5, 6, new CubeDeformation(0f, -0.05f, 0f))
                .texOffs(64, 62).addBox(-3f, 8.3f, -3f, 6, 1, 6, new CubeDeformation(0.1f, -0.3f, 0.1f))
                .texOffs(92, 33).addBox(-3f, 10.75f, -4.4f, 6, 2, 8, new CubeDeformation(0.2f, -0.25f, 0f))
                .texOffs(0, 76).addBox(-2.5f, 9.25f, -4.6f, 5, 2, 2, new CubeDeformation(0.2f, 0.25f, 0f))
                .texOffs(14, 70).addBox(-1.5f, 7.4f, 2.5f, 3, 4, 2, new CubeDeformation(0.1f, -0.2f, -0.2f)), PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
