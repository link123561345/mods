package dev.holyalt.pocketsun.client.mars;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Создано tools/gen_more.py: модели и текстуры марсоходов описаны там. */
final class RoverShapes {

    static LayerDefinition spark() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wheel0", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, -6f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel1", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, -6f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel2", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel3", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel4", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, 6f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel5", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(-7f, 21.5f, 6f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel6", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, -6f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel7", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, -6f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel8", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel9", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel10", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, 6f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel11", CubeListBuilder.create()
                .texOffs(136, 0).addBox(-1f, -2.5f, -2.5f, 2, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, -0.2f, -0.2f)),
                PartPose.offsetAndRotation(7f, 21.5f, 6f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5f, -8f, -6f, 10, 4, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(44, 0).addBox(-6f, -9f, -7f, 12, 1, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(96, 0).addBox(-6f, -4f, -6f, 1, 1, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(96, 0).addBox(5f, -4f, -6f, 1, 1, 12, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(166, 0).addBox(-3f, -7f, -7f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(166, 0).addBox(1f, -7f, -7f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(150, 0).addBox(-0.5f, -9f, -0.5f, 1, 9, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(154, 0).addBox(-1.5f, -10f, -1.5f, 3, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(4f, 15f, 5f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition twin() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wheel0", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, -9f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel1", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, -9f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel2", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel3", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel4", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, 9f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel5", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(-10.5f, 20.5f, 9f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel6", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, -9f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel7", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, -9f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel8", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel9", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel10", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-1.5f, -3f, -3f, 3, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, 9f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel11", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-1f, -3f, -3f, 2, 6, 6, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.22f, 0.22f)),
                PartPose.offsetAndRotation(10.5f, 20.5f, 9f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6f, -12f, -7f, 12, 6, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(90, 0).addBox(-7f, -13f, -8f, 14, 1, 17, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 0).addBox(-8f, -8f, -9f, 1, 2, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(52, 0).addBox(7f, -8f, -9f, 1, 2, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(82, 20).addBox(-4f, -11f, -8f, 8, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(152, 0).addBox(-11f, -0.5f, -7f, 11, 1, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-7f, 11.5f, 0f, 0f, 0f, 0.16f));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(152, 0).addBox(0f, -0.5f, -7f, 11, 1, 14, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(7f, 11.5f, 0f, 0f, 0f, -0.16f));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-5f, -0.5f, 0f, 10, 1, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 11.5f, 9f, -0.16f, 0f, 0f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(202, 0).addBox(-1f, -11f, -1f, 2, 11, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(38, 20).addBox(-4f, -14f, -2f, 8, 3, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(104, 20).addBox(-3.5f, -13.5f, -3f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(104, 20).addBox(1.5f, -13.5f, -3f, 2, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 11f, -6f, 0f, 0f, 0f));
        root.addOrReplaceChild("dish", CubeListBuilder.create()
                .texOffs(100, 20).addBox(-0.5f, -4f, -0.5f, 1, 4, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(62, 20).addBox(-2.5f, -5f, -2.5f, 5, 1, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(5f, 11f, 4f, -0.5f, 0.6f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition atlas() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wheel0", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, -12f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel1", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, -12f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel2", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel3", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel4", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, 12f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel5", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(-12f, 19.5f, 12f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel6", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, -12f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel7", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, -12f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel8", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel9", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel10", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, 12f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel11", CubeListBuilder.create()
                .texOffs(224, 0).addBox(-2f, -4f, -4f, 4, 8, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0.14f, 0.14f)),
                PartPose.offsetAndRotation(12f, 19.5f, 12f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8f, -16f, -11f, 16, 8, 22, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(76, 0).addBox(-9f, -10f, -13f, 2, 3, 26, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(76, 0).addBox(7f, -10f, -13f, 2, 3, 26, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(132, 0).addBox(-8f, -13f, -9f, 16, 2, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f))
                .texOffs(34, 30).addBox(-7f, -19f, -4f, 9, 3, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("rtg", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4f, -6f, 0f, 8, 7, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 10f, 11f, 0.45f, 0f, 0f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(74, 30).addBox(-1f, -9f, -1f, 2, 9, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(104, 30).addBox(-4f, -14f, -3f, 8, 5, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(174, 30).addBox(-2f, -13f, -4f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-5f, 8f, -8f, 0f, 0f, 0f));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(82, 30).addBox(-1f, -1f, -9f, 2, 2, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(130, 30).addBox(-2.5f, -2f, -13f, 5, 5, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(4f, 11f, -11f, 0.35f, 0f, 0f));
        root.addOrReplaceChild("drill", CubeListBuilder.create()
                .texOffs(148, 30).addBox(-1.5f, -1.5f, -5f, 3, 3, 5, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(164, 30).addBox(-1f, -1f, -8f, 2, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, -0.2f, 0f)),
                PartPose.offsetAndRotation(4f, 11.5f, -24f, 0.35f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition nomad() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wheel0", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, -17f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel1", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, -17f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel2", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel3", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel4", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 17f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel5", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 17f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel6", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, -17f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel7", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, -17f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel8", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel9", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel10", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 17f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel11", CubeListBuilder.create()
                .texOffs(120, 45).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 17f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12f, -13f, -20f, 24, 5, 40, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(128, 0).addBox(-13f, -10f, -21f, 3, 3, 42, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(128, 0).addBox(10f, -10f, -21f, 3, 3, 42, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(62, 67).addBox(-12f, -12f, -20.2f, 24, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f))
                .texOffs(24, 67).addBox(-5f, -15f, -3f, 10, 2, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 67).addBox(-5f, -26f, 5f, 10, 11, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(126, 67).addBox(-10f, -18f, -14f, 20, 5, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(174, 67).addBox(-9f, -12f, -21f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(174, 67).addBox(5f, -12f, -21f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(148, 45).addBox(-11f, -22f, 8f, 22, 9, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(222, 45).addBox(-10f, -28f, 9f, 6, 6, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(222, 45).addBox(4f, -28f, 9f, 6, 6, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("cage", CubeListBuilder.create()
                .texOffs(86, 45).addBox(-11f, -38f, -13f, 1, 20, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(86, 45).addBox(10f, -38f, -13f, 1, 20, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(214, 45).addBox(-11f, -38f, 7f, 1, 16, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(214, 45).addBox(10f, -38f, 7f, 1, 16, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 45).addBox(-11f, -39f, -13f, 22, 1, 21, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(218, 45).addBox(-0.5f, -15f, -0.5f, 1, 15, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(184, 67).addBox(-1f, -17f, -1f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(9f, 2f, 17f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition salamander() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wheel0", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, -16f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel1", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, -16f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel2", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel3", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel4", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 16f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel5", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(-16.5f, 18.5f, 16f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel6", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, -16f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel7", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, -16f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel8", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel9", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 0f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("wheel10", CubeListBuilder.create()
                .texOffs(40, 122).addBox(-2.5f, -5f, -5f, 5, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 16f, 0f, 0f, 0f));
        root.addOrReplaceChild("wheel11", CubeListBuilder.create()
                .texOffs(70, 122).addBox(-2f, -5f, -5f, 4, 10, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.25f, 0.06f, 0.06f)),
                PartPose.offsetAndRotation(16.5f, 18.5f, 16f, 0.785f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12f, -9f, -20f, 24, 4, 40, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 44).addBox(-14f, -14f, -19f, 28, 5, 39, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 88).addBox(-14f, -12f, -16f, 28, 1, 33, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f))
                .texOffs(208, 122).addBox(-10f, -13f, -23f, 20, 6, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(80, 145).addBox(-9f, -12f, -24f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(80, 145).addBox(5f, -12f, -24f, 4, 3, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(122, 122).addBox(-11f, -23f, 11f, 22, 9, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 145).addBox(-5f, -16f, -11f, 10, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(184, 122).addBox(-5f, -25f, -3f, 10, 9, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 145).addBox(-5f, -16f, 1f, 10, 2, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(36, 145).addBox(-9f, -19f, -16f, 18, 5, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("cabin", CubeListBuilder.create()
                .texOffs(122, 88).addBox(-11f, -38f, -14f, 22, 2, 25, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(216, 88).addBox(-11.25f, -36f, -14.25f, 2, 22, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, -0.25f))
                .texOffs(216, 88).addBox(9.25f, -36f, -14.25f, 2, 22, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, -0.25f))
                .texOffs(216, 88).addBox(-11.25f, -36f, 9.25f, 2, 22, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, -0.25f))
                .texOffs(216, 88).addBox(9.25f, -36f, 9.25f, 2, 22, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.25f, 0f, -0.25f))
                .texOffs(0, 122).addBox(-9.5f, -36f, -13.7f, 19, 22, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, -0.1f))
                .texOffs(134, 44).addBox(-10.7f, -36f, -12.5f, 1, 22, 22, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, 0f))
                .texOffs(134, 44).addBox(9.7f, -36f, -12.5f, 1, 22, 22, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.1f, 0f, 0f))
                .texOffs(98, 145).addBox(-8f, -39f, -10f, 16, 1, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 24f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(98, 122).addBox(-1f, -11f, -4f, 2, 11, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(-8f, 1f, 15f, 0f, 0f, 0.28f));
        root.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(98, 122).addBox(-1f, -11f, -4f, 2, 11, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(8f, 1f, 15f, 0f, 0f, -0.28f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(118, 122).addBox(-0.5f, -18f, -0.5f, 1, 18, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(90, 145).addBox(-1f, -20f, -1f, 2, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 1f, 18f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition nautilus() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10f, -12f, -8f, 20, 20, 24, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 72).addBox(-8f, 8f, -6f, 16, 2, 20, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(118, 72).addBox(-8f, -14f, -4f, 16, 2, 18, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(56, 44).addBox(-10.5f, -3f, -8f, 21, 3, 24, new net.minecraft.client.model.geom.builders.CubeDeformation(-0.2f, 0f, 0f))
                .texOffs(146, 44).addBox(-7f, -9f, 16f, 14, 15, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(56, 94).addBox(-4f, -6f, 24f, 8, 9, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(72, 72).addBox(-10.5f, -12f, -9.2f, 21, 20, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0f, -0.2f))
                .texOffs(88, 0).addBox(-14f, 4f, -8f, 5, 6, 26, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(88, 0).addBox(9f, 4f, -8f, 5, 6, 26, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(150, 0).addBox(-9f, 10f, -12f, 2, 2, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(150, 0).addBox(7f, 10f, -12f, 2, 2, 28, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(228, 94).addBox(-13f, 1f, -10f, 4, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(228, 94).addBox(9f, 1f, -10f, 4, 3, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 109).addBox(-2f, -14f, -6f, 4, 2, 2, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(116, 94).addBox(-8f, 5.75f, -16f, 16, 2, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, -0.25f, 0f))
                .texOffs(210, 72).addBox(-4f, -20f, 2f, 8, 6, 9, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(78, 94).addBox(-4.5f, -21.1f, 1.5f, 9, 1, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0.1f, 0.1f, 0.1f)),
                PartPose.offsetAndRotation(0f, 10f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("cabin", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-9f, -11f, -10f, 18, 18, 10, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(0, 94).addBox(-6f, -8f, -13f, 12, 12, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 10f, -8f, 0f, 0f, 0f));
        root.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(162, 94).addBox(-10f, -0.2f, -3f, 10, 1, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f)),
                PartPose.offsetAndRotation(-10f, 9f, 14f, 0f, 0f, 0f));
        root.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(162, 94).addBox(0f, -0.2f, -3f, 10, 1, 7, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0.2f, 0f)),
                PartPose.offsetAndRotation(10f, 9f, 14f, 0f, 0f, 0f));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(186, 72).addBox(-0.5f, -11f, -3f, 1, 11, 8, new net.minecraft.client.model.geom.builders.CubeDeformation(0.2f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 2f, 20f, 0f, 0f, 0f));
        root.addOrReplaceChild("prop", CubeListBuilder.create()
                .texOffs(216, 94).addBox(-1.5f, -1.5f, -1f, 3, 3, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(12, 109).addBox(-8f, -1f, 0f, 16, 2, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(204, 72).addBox(-1f, -8f, 0f, 2, 16, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, 8.5f, 28f, 0f, 0f, 0f));
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(30, 94).addBox(-1f, -1f, -10f, 2, 2, 11, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(196, 94).addBox(-2f, -2f, -14f, 4, 4, 4, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(6f, 19f, -12f, 0.25f, 0f, 0f));
        root.addOrReplaceChild("mast", CubeListBuilder.create()
                .texOffs(212, 94).addBox(-0.5f, -7f, -0.5f, 1, 7, 1, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f))
                .texOffs(240, 94).addBox(-1.5f, -8f, -2f, 3, 2, 3, new net.minecraft.client.model.geom.builders.CubeDeformation(0f, 0f, 0f)),
                PartPose.offsetAndRotation(0f, -11f, 6f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
