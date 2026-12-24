package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DesertChestGeometry {
    private DesertChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 34).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(50, 33).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(76, 34).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 47).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(30, 54).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 0).addBox(5.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(6, 0).addBox(6.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(10, 0).addBox(-7.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(16, 0).addBox(-7.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(20, 0).addBox(5.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(26, 0).addBox(6.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(30, 0).addBox(-7.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(36, 0).addBox(-7.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(30, 64).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(72, 63).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 62).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 57).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
        .texOffs(56, 19).addBox(-5.0F, -6.0F, -12.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(96, 19).addBox(-4.0F, -7.0F, -11.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(0, 23).addBox(-3.0F, -8.0F, -10.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(96, 28).addBox(-2.0F, -9.0F, -9.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(50, 30).addBox(-1.0F, -10.0F, -8.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        lid.addOrReplaceChild("anubis", CubeListBuilder.create().texOffs(40, 29).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(12, 30).addBox(-1.0F, -0.25F, -3.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(122, 28).addBox(1.0F, -5.0F, -2.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(20, 30).addBox(-2.0F, -5.0F, -2.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(40, 23).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(80, 30).addBox(2.0F, 2.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(84, 30).addBox(-3.0F, 2.0F, -1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(70, 30).addBox(-2.0F, 2.0F, -1.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -14.0F));

        partdefinition.addOrReplaceChild("sand", CubeListBuilder.create().texOffs(0, 30).addBox(4.0F, -0.9F, -8.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(112, 0).addBox(-8.0F, -0.9F, 0.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(112, 28).addBox(7.0F, -1.9F, 2.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(58, 30).addBox(-6.0F, -0.9F, 7.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        partdefinition.addOrReplaceChild("treasure", CubeListBuilder.create().texOffs(40, 0).addBox(3.0F, -5.0F, -6.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(40, 7).addBox(0.0F, -5.0F, -6.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(112, 7).addBox(-3.0F, -6.0F, -6.0F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(0, 10).addBox(-6.0F, -5.0F, -6.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(12, 10).addBox(3.0F, -6.0F, -3.0F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(24, 10).addBox(0.0F, -7.0F, -3.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(36, 14).addBox(-3.0F, -7.0F, -3.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(24, 19).addBox(-6.0F, -6.0F, -3.0F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(102, 34).addBox(3.0F, -7.0F, 0.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(114, 34).addBox(0.0F, -8.0F, 0.0F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(102, 43).addBox(-3.0F, -9.0F, 0.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(114, 44).addBox(-6.0F, -7.0F, 0.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(114, 53).addBox(3.0F, -7.0F, 3.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(60, 54).addBox(0.0F, -9.0F, 3.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(102, 54).addBox(-3.0F, -8.0F, 3.0F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(72, 55).addBox(-6.0F, -6.0F, 3.0F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(48, 14).addBox(1.0F, -6.0F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(112, 15).addBox(3.0F, -7.0F, -3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(120, 15).addBox(-2.0F, -8.0F, -3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(0, 17).addBox(0.0F, -9.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(48, 17).addBox(-2.0F, -9.0F, 3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(8, 18).addBox(4.0F, -7.0F, -6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(16, 18).addBox(-5.0F, -8.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(24, 27).addBox(-2.0F, -8.0F, -6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(52, 0).addBox(-5.0F, -8.0F, 4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 20).addBox(-6.0F, -9.0F, 4.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 3).addBox(-4.0F, -10.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 5).addBox(-6.0F, -10.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 7).addBox(-5.0F, -11.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
