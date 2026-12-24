package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class TycoonChestGeometry {
    private TycoonChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 38).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(30, 44).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 17).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(26, 17).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(64, 15).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(20, 56).addBox(5.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 28).addBox(6.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(50, 60).addBox(-7.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 41).addBox(-7.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 60).addBox(5.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(96, 66).addBox(6.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(62, 60).addBox(-7.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 67).addBox(-7.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(104, 38).addBox(-5.0F, -0.9F, -9.2F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition vault = base.addOrReplaceChild("vault", CubeListBuilder.create().texOffs(112, 10).addBox(-2.0F, -4.05F, -0.7F, 4.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 10).addBox(-3.0F, -3.05F, -0.7F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(106, 10).addBox(-4.0F, -2.05F, -0.7F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(26, 56).addBox(2.0F, -3.05F, -0.7F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(92, 70).addBox(3.0F, -2.05F, -0.7F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(14, 63).addBox(-4.2F, 0.3F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F))
        .texOffs(60, 76).addBox(-4.2F, -2.4F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -4.9F, -7.0F));

        PartDefinition vault_door = vault.addOrReplaceChild("vault_door", CubeListBuilder.create().texOffs(0, 56).addBox(1.0F, -3.0F, -0.95F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 72).addBox(0.0F, -2.0F, -0.95F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(92, 75).addBox(5.0F, -2.0F, -0.95F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -0.05F, -0.8F));

        vault_door.addOrReplaceChild("bolts", CubeListBuilder.create().texOffs(122, 17).addBox(-0.7F, 0.85F, -0.3F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.17F))
        .texOffs(64, 76).addBox(-0.7F, -0.5F, -0.3F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.17F))
        .texOffs(70, 76).addBox(-0.7F, -1.85F, -0.3F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.17F)), PartPose.offset(6.0F, 0.0F, -0.4F));

        vault_door.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(112, 53).addBox(-2.5F, -0.5F, -0.55F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F))
        .texOffs(48, 38).addBox(-0.5F, -2.5F, -0.55F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.24F))
        .texOffs(122, 62).addBox(-1.0F, -1.0F, -0.9F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F))
        .texOffs(88, 76).addBox(2.0F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F))
        .texOffs(96, 76).addBox(-3.0F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F))
        .texOffs(56, 77).addBox(-0.5F, 2.0F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F))
        .texOffs(100, 77).addBox(-0.5F, -3.0F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(3.0F, 0.0F, -1.2F, 0.0F, 0.0F, 0.7854F));

        PartDefinition street_l = base.addOrReplaceChild("street_l", CubeListBuilder.create().texOffs(60, 44).addBox(0.0F, 0.0F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -2.0F, 0.0F));

        PartDefinition house_1 = street_l.addOrReplaceChild("house_1", CubeListBuilder.create().texOffs(68, 60).addBox(-1.55F, -1.82F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(-0.2F))
        .texOffs(116, 77).addBox(-0.2F, -3.47F, 0.35F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offset(1.5F, 0.0F, -3.4F));

        house_1.addOrReplaceChild("house_1_gable", CubeListBuilder.create().texOffs(52, 24).addBox(-1.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, -1.62F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_1.addOrReplaceChild("house_1_roof_a", CubeListBuilder.create().texOffs(112, 24).addBox(-2.1F, -0.7F, -0.68F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(0.0F, -2.82F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_1.addOrReplaceChild("house_1_roof_b", CubeListBuilder.create().texOffs(108, 62).addBox(-2.1F, -0.7F, -2.34F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.33F)), PartPose.offsetAndRotation(0.0F, -2.82F, 0.0F, 0.7854F, 0.0F, 0.0F));

        PartDefinition house_2 = street_l.addOrReplaceChild("house_2", CubeListBuilder.create().texOffs(112, 47).addBox(-1.55F, -2.82F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F))
        .texOffs(120, 77).addBox(-0.2F, -4.47F, 0.35F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offset(1.5F, 0.0F, 0.0F));

        house_2.addOrReplaceChild("house_2_gable", CubeListBuilder.create().texOffs(4, 67).addBox(-1.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, -2.62F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_2.addOrReplaceChild("house_2_roof_a", CubeListBuilder.create().texOffs(0, 63).addBox(-2.1F, -0.7F, -0.68F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(0.0F, -3.82F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_2.addOrReplaceChild("house_2_roof_b", CubeListBuilder.create().texOffs(26, 64).addBox(-2.1F, -0.7F, -2.34F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.33F)), PartPose.offsetAndRotation(0.0F, -3.82F, 0.0F, 0.7854F, 0.0F, 0.0F));

        PartDefinition house_3 = street_l.addOrReplaceChild("house_3", CubeListBuilder.create().texOffs(52, 17).addBox(-1.55F, -3.82F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.2F))
        .texOffs(124, 77).addBox(-0.2F, -5.47F, 0.35F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offset(1.5F, 0.0F, 3.4F));

        house_3.addOrReplaceChild("house_3_gable", CubeListBuilder.create().texOffs(24, 68).addBox(-1.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, -3.62F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_3.addOrReplaceChild("house_3_roof_a", CubeListBuilder.create().texOffs(68, 66).addBox(-2.1F, -0.7F, -0.68F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(0.0F, -4.82F, 0.0F, -0.7854F, 0.0F, 0.0F));

        house_3.addOrReplaceChild("house_3_roof_b", CubeListBuilder.create().texOffs(82, 66).addBox(-2.1F, -0.7F, -2.34F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.33F)), PartPose.offsetAndRotation(0.0F, -4.82F, 0.0F, 0.7854F, 0.0F, 0.0F));

        base.addOrReplaceChild("street_r", CubeListBuilder.create().texOffs(86, 44).addBox(-3.0F, 0.0F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(80, 60).addBox(-2.3F, -3.02F, -4.6F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(40, 64).addBox(-2.3F, -2.02F, -1.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(116, 75).addBox(-3.2F, -1.02F, 2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F))
        .texOffs(28, 76).addBox(-3.2F, -1.02F, 3.2F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F))
        .texOffs(36, 76).addBox(-3.2F, -2.0F, 2.6F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.06F)), PartPose.offset(-7.0F, -2.0F, 0.0F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(50, 55).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(80, 55).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 28).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(78, 28).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(30, 38).addBox(-4.0F, -3.95F, -15.12F, 8.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 0).addBox(-8.0F, -5.0F, -15.0F, 16.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        lid.addOrReplaceChild("tile_1", CubeListBuilder.create().texOffs(104, 41).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -5.0F, -13.0F));

        lid.addOrReplaceChild("tile_2", CubeListBuilder.create().texOffs(4, 71).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -5.0F, -13.0F));

        lid.addOrReplaceChild("tile_3", CubeListBuilder.create().texOffs(12, 71).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, -13.0F));

        lid.addOrReplaceChild("tile_4", CubeListBuilder.create().texOffs(100, 71).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -5.0F, -13.0F));

        lid.addOrReplaceChild("tile_5", CubeListBuilder.create().texOffs(108, 71).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -5.0F, -13.0F));

        lid.addOrReplaceChild("tile_6", CubeListBuilder.create().texOffs(20, 72).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -5.0F, -10.0F));

        lid.addOrReplaceChild("tile_7", CubeListBuilder.create().texOffs(116, 72).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -5.0F, -7.0F));

        lid.addOrReplaceChild("tile_8", CubeListBuilder.create().texOffs(28, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -5.0F, -4.0F));

        lid.addOrReplaceChild("tile_9", CubeListBuilder.create().texOffs(36, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -5.0F, -1.0F));

        lid.addOrReplaceChild("tile_10", CubeListBuilder.create().texOffs(60, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -5.0F, -1.0F));

        lid.addOrReplaceChild("tile_11", CubeListBuilder.create().texOffs(68, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, -1.0F));

        lid.addOrReplaceChild("tile_12", CubeListBuilder.create().texOffs(76, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -5.0F, -1.0F));

        lid.addOrReplaceChild("tile_13", CubeListBuilder.create().texOffs(84, 73).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -5.0F, -1.0F));

        lid.addOrReplaceChild("tile_14", CubeListBuilder.create().texOffs(4, 74).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -5.0F, -4.0F));

        lid.addOrReplaceChild("tile_15", CubeListBuilder.create().texOffs(12, 74).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -5.0F, -7.0F));

        lid.addOrReplaceChild("tile_16", CubeListBuilder.create().texOffs(44, 74).addBox(-1.0F, -0.4F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -5.0F, -10.0F));

        lid.addOrReplaceChild("city", CubeListBuilder.create().texOffs(110, 55).addBox(-2.5F, -3.02F, -1.6F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(112, 41).addBox(-1.5F, -6.0F, -1.1F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(52, 74).addBox(-1.0F, -7.0F, -0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(104, 77).addBox(-0.5F, -8.0F, -0.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F))
        .texOffs(100, 60).addBox(-4.8F, -5.02F, -0.4F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(118, 66).addBox(2.8F, -4.02F, -0.4F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, -5.0F));

        lid.addOrReplaceChild("dice_1", CubeListBuilder.create().texOffs(106, 0).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(-0.8F)), PartPose.offsetAndRotation(-2.45F, -6.93F, -9.6F, 0.0F, -0.2094F, 0.0F));

        lid.addOrReplaceChild("dice_2", CubeListBuilder.create().texOffs(104, 28).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(-0.8F)), PartPose.offsetAndRotation(2.45F, -6.93F, -9.6F, 0.0F, 0.2443F, 0.0F));

        lid.addOrReplaceChild("token", CubeListBuilder.create().texOffs(100, 74).addBox(-1.0F, -1.02F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(76, 76).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F))
        .texOffs(100, 67).addBox(-1.0F, -4.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F))
        .texOffs(108, 77).addBox(-0.5F, -5.3F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(-6.0F, -5.4F, -13.0F));

        lid.addOrReplaceChild("token_2", CubeListBuilder.create().texOffs(108, 74).addBox(-1.0F, -1.02F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(80, 76).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F))
        .texOffs(44, 70).addBox(-1.0F, -4.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F))
        .texOffs(112, 77).addBox(-0.5F, -5.3F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(6.0F, -5.4F, -13.0F));

        PartDefinition inside = partdefinition.addOrReplaceChild("inside", CubeListBuilder.create().texOffs(64, 0).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(0, 48).addBox(-6.0F, -6.0F, 3.0F, 12.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(112, 19).addBox(-2.0F, -7.95F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        inside.addOrReplaceChild("tower_1", CubeListBuilder.create().texOffs(10, 56).addBox(-1.5F, -4.9F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(-4.5F, -7.0F, 2.0F));

        inside.addOrReplaceChild("tower_2", CubeListBuilder.create().texOffs(90, 60).addBox(-1.5F, -3.9F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(4.5F, -7.0F, 2.0F));

        inside.addOrReplaceChild("tower_3", CubeListBuilder.create().texOffs(14, 66).addBox(-1.5F, -2.9F, -1.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(-4.5F, -7.0F, 0.0F));

        inside.addOrReplaceChild("tower_4", CubeListBuilder.create().texOffs(108, 66).addBox(-1.5F, -2.9F, -1.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(4.5F, -7.0F, 0.0F));

        inside.addOrReplaceChild("gift", CubeListBuilder.create().texOffs(52, 70).addBox(-1.0F, -2.02F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(18, 78).addBox(-0.5F, -2.7F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(-4.5F, -7.0F, -2.0F));

        inside.addOrReplaceChild("cash", CubeListBuilder.create().texOffs(60, 70).addBox(-1.5F, -1.02F, -1.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F))
        .texOffs(70, 70).addBox(-1.7F, -1.85F, -0.9F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(4.5F, -7.0F, -2.0F));

        inside.addOrReplaceChild("car", CubeListBuilder.create().texOffs(80, 70).addBox(-1.5F, -1.25F, -1.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(20, 75).addBox(-1.2F, -2.15F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.12F))
        .texOffs(22, 78).addBox(0.4F, -0.85F, -1.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(26, 78).addBox(-1.4F, -0.85F, -1.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(30, 78).addBox(0.4F, -0.85F, 0.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(34, 78).addBox(-1.4F, -0.85F, 0.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(-4.0F, -7.0F, -4.5F));

        PartDefinition boat = inside.addOrReplaceChild("boat", CubeListBuilder.create().texOffs(0, 81).addBox(-1.25F, -1.35F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(12, 81).addBox(-1.45F, -1.92F, -1.23F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.36F))
        .texOffs(22, 81).addBox(-1.45F, -1.92F, 0.23F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.36F))
        .texOffs(36, 81).addBox(1.8F, -1.98F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F))
        .texOffs(42, 81).addBox(1.9F, -2.62F, -1.02F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.26F))
        .texOffs(46, 81).addBox(0.85F, -2.0F, -0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.22F))
        .texOffs(50, 81).addBox(-1.22F, -1.25F, -1.43F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.33F))
        .texOffs(54, 81).addBox(-1.22F, -1.25F, 0.43F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.33F))
        .texOffs(58, 81).addBox(-0.5F, -5.85F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.37F))
        .texOffs(62, 81).addBox(-0.5F, -6.05F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.14F))
        .texOffs(66, 81).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.4F))
        .texOffs(70, 81).addBox(-0.38F, -6.85F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F))
        .texOffs(110, 81).addBox(-1.95F, -0.52F, -1.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.27F))
        .texOffs(114, 81).addBox(-1.95F, -0.52F, 0.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.27F)), PartPose.offset(3.0F, -6.0F, 4.5F));

        boat.addOrReplaceChild("boat_bow", CubeListBuilder.create().texOffs(32, 81).addBox(-0.5F, -0.92F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(-1.1F, -0.5F, 0.0F, 0.0F, -0.7854F, 0.0F));

        boat.addOrReplaceChild("boat_sprit", CubeListBuilder.create().texOffs(76, 81).addBox(-1.4F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.37F)), PartPose.offsetAndRotation(-1.7F, -1.3F, 0.0F, 0.0F, 0.0F, 0.3142F));

        boat.addOrReplaceChild("boat_mainsail", CubeListBuilder.create().texOffs(82, 81).addBox(-0.55F, -2.6F, -0.5F, 4.0F, 4.0F, 1.0F, new CubeDeformation(-0.4F))
        .texOffs(92, 81).addBox(-0.68F, 0.54F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)), PartPose.offsetAndRotation(0.1F, -3.4F, 0.0F, 0.0F, -0.192F, 0.0F));

        boat.addOrReplaceChild("boat_jib", CubeListBuilder.create().texOffs(102, 81).addBox(-2.67F, -2.1F, -0.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(-0.4F)), PartPose.offsetAndRotation(-0.15F, -3.2F, 0.0F, 0.0F, 0.1571F, 0.0F));

        inside.addOrReplaceChild("gold_die", CubeListBuilder.create().texOffs(30, 54).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, -10.45F, 0.0F));

        inside.addOrReplaceChild("confetti_1", CubeListBuilder.create().texOffs(72, 78).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_2", CubeListBuilder.create().texOffs(0, 77).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_3", CubeListBuilder.create().texOffs(88, 78).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_4", CubeListBuilder.create().texOffs(6, 77).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_5", CubeListBuilder.create().texOffs(96, 78).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_6", CubeListBuilder.create().texOffs(12, 77).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_7", CubeListBuilder.create().texOffs(0, 79).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_8", CubeListBuilder.create().texOffs(44, 77).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_9", CubeListBuilder.create().texOffs(4, 79).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("confetti_10", CubeListBuilder.create().texOffs(50, 77).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
