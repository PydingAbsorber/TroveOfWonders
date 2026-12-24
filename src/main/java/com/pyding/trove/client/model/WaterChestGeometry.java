package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class WaterChestGeometry {
    private WaterChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(32, 42).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(62, 42).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 15).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(26, 15).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(56, 0).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(120, 21).addBox(5.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 15).addBox(6.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 42).addBox(-7.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 52).addBox(-7.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 53).addBox(5.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(54, 57).addBox(6.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(6, 53).addBox(-7.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(84, 59).addBox(-7.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition tent_inner_l_1 = base.addOrReplaceChild("tent_inner_l_1", CubeListBuilder.create().texOffs(104, 35).addBox(-1.3F, -4.0F, -1.2F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.2F)), PartPose.offset(4.5F, -1.0F, 4.0F));

        PartDefinition tent_inner_l_2 = tent_inner_l_1.addOrReplaceChild("tent_inner_l_2", CubeListBuilder.create().texOffs(46, 57).addBox(-0.8F, -3.8F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offset(0.0F, -3.8F, 0.3F));

        PartDefinition tent_inner_l_3 = tent_inner_l_2.addOrReplaceChild("tent_inner_l_3", CubeListBuilder.create().texOffs(96, 59).addBox(-0.8F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.6F, 0.0F));

        tent_inner_l_3.addOrReplaceChild("tent_inner_l_4", CubeListBuilder.create().texOffs(44, 67).addBox(-0.3F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -2.6F, 0.0F));

        PartDefinition tent_inner_r_1 = base.addOrReplaceChild("tent_inner_r_1", CubeListBuilder.create().texOffs(116, 35).addBox(-1.7F, -4.0F, -1.2F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.2F)), PartPose.offset(-4.5F, -1.0F, 4.0F));

        PartDefinition tent_inner_r_2 = tent_inner_r_1.addOrReplaceChild("tent_inner_r_2", CubeListBuilder.create().texOffs(76, 57).addBox(-1.2F, -3.8F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offset(0.0F, -3.8F, 0.3F));

        PartDefinition tent_inner_r_3 = tent_inner_r_2.addOrReplaceChild("tent_inner_r_3", CubeListBuilder.create().texOffs(112, 59).addBox(-1.2F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.6F, 0.0F));

        tent_inner_r_3.addOrReplaceChild("tent_inner_r_4", CubeListBuilder.create().texOffs(48, 67).addBox(-0.7F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -2.6F, 0.0F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
        .texOffs(92, 42).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(92, 47).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 26).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(78, 26).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(28, 57).addBox(-2.0F, -2.0F, -15.05F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(26, 48).addBox(-1.0F, -1.0F, -16.05F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        PartDefinition octopus = lid.addOrReplaceChild("octopus", CubeListBuilder.create().texOffs(0, 36).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(104, 8).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(58, 64).addBox(1.0F, -4.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(88, 64).addBox(-3.0F, -4.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, -7.0F));

        PartDefinition tent_front_l_1 = octopus.addOrReplaceChild("tent_front_l_1", CubeListBuilder.create().texOffs(104, 21).addBox(-1.5F, -1.2F, -5.05F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -1.0F, -4.0F));

        PartDefinition tent_front_l_2 = tent_front_l_1.addOrReplaceChild("tent_front_l_2", CubeListBuilder.create().texOffs(84, 52).addBox(-1.5F, 0.2F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.5F, -4.0F));

        PartDefinition tent_front_l_3 = tent_front_l_2.addOrReplaceChild("tent_front_l_3", CubeListBuilder.create().texOffs(38, 57).addBox(-1.0F, -0.5F, -1.05F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 5.3F, 0.0F));

        tent_front_l_3.addOrReplaceChild("tent_front_l_4", CubeListBuilder.create().texOffs(120, 31).addBox(-1.0F, -0.8F, -1.05F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(94, 64).addBox(-0.5F, -0.2F, -2.8F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.8F, 0.0F));

        PartDefinition tent_side_l_1 = octopus.addOrReplaceChild("tent_side_l_1", CubeListBuilder.create().texOffs(0, 48).addBox(0.06F, -1.2F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -1.0F, -2.5F));

        PartDefinition tent_side_l_2 = tent_side_l_1.addOrReplaceChild("tent_side_l_2", CubeListBuilder.create().texOffs(16, 48).addBox(-0.96F, 0.2F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offset(4.0F, 0.5F, 0.0F));

        PartDefinition tent_side_l_3 = tent_side_l_2.addOrReplaceChild("tent_side_l_3", CubeListBuilder.create().texOffs(12, 56).addBox(-0.6F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 5.3F, 0.0F));

        tent_side_l_3.addOrReplaceChild("tent_side_l_4", CubeListBuilder.create().texOffs(58, 60).addBox(-0.6F, -0.8F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(122, 66).addBox(1.1F, -0.2F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.8F, 0.0F));

        PartDefinition tent_rear_l_1 = octopus.addOrReplaceChild("tent_rear_l_1", CubeListBuilder.create().texOffs(26, 52).addBox(0.06F, -1.2F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -1.0F, 2.5F));

        PartDefinition tent_rear_l_2 = tent_rear_l_1.addOrReplaceChild("tent_rear_l_2", CubeListBuilder.create().texOffs(94, 52).addBox(-0.96F, 0.2F, -1.5F, 2.0F, 4.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offset(4.0F, 0.5F, 0.0F));

        PartDefinition tent_rear_l_3 = tent_rear_l_2.addOrReplaceChild("tent_rear_l_3", CubeListBuilder.create().texOffs(88, 59).addBox(-0.6F, -0.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 4.3F, 0.0F));

        tent_rear_l_3.addOrReplaceChild("tent_rear_l_4", CubeListBuilder.create().texOffs(28, 62).addBox(0.2F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(12, 53).addBox(0.8F, -3.2F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.6F, 2.2F, 0.0F));

        PartDefinition tent_front_r_1 = octopus.addOrReplaceChild("tent_front_r_1", CubeListBuilder.create().texOffs(104, 28).addBox(-1.5F, -1.2F, -5.05F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, -1.0F, -4.0F));

        PartDefinition tent_front_r_2 = tent_front_r_1.addOrReplaceChild("tent_front_r_2", CubeListBuilder.create().texOffs(104, 52).addBox(-1.5F, 0.2F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.5F, -4.0F));

        PartDefinition tent_front_r_3 = tent_front_r_2.addOrReplaceChild("tent_front_r_3", CubeListBuilder.create().texOffs(68, 57).addBox(-1.0F, -0.5F, -1.05F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 5.3F, 0.0F));

        tent_front_r_3.addOrReplaceChild("tent_front_r_4", CubeListBuilder.create().texOffs(120, 62).addBox(-1.0F, -0.8F, -1.05F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(100, 64).addBox(-0.5F, -0.2F, -2.8F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.8F, 0.0F));

        PartDefinition tent_side_r_1 = octopus.addOrReplaceChild("tent_side_r_1", CubeListBuilder.create().texOffs(42, 52).addBox(-5.06F, -1.2F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, -1.0F, -2.5F));

        PartDefinition tent_side_r_2 = tent_side_r_1.addOrReplaceChild("tent_side_r_2", CubeListBuilder.create().texOffs(58, 52).addBox(-1.04F, 0.2F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offset(-4.0F, 0.5F, 0.0F));

        PartDefinition tent_side_r_3 = tent_side_r_2.addOrReplaceChild("tent_side_r_3", CubeListBuilder.create().texOffs(20, 57).addBox(-1.4F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 5.3F, 0.0F));

        tent_side_r_3.addOrReplaceChild("tent_side_r_4", CubeListBuilder.create().texOffs(0, 63).addBox(-1.4F, -0.8F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(0, 67).addBox(-3.1F, -0.2F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.8F, 0.0F));

        PartDefinition tent_rear_r_1 = octopus.addOrReplaceChild("tent_rear_r_1", CubeListBuilder.create().texOffs(68, 52).addBox(-5.06F, -1.2F, -1.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, -1.0F, 2.5F));

        PartDefinition tent_rear_r_2 = tent_rear_r_1.addOrReplaceChild("tent_rear_r_2", CubeListBuilder.create().texOffs(114, 52).addBox(-1.04F, 0.2F, -1.5F, 2.0F, 4.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offset(-4.0F, 0.5F, 0.0F));

        PartDefinition tent_rear_r_3 = tent_rear_r_2.addOrReplaceChild("tent_rear_r_3", CubeListBuilder.create().texOffs(104, 59).addBox(-1.4F, -0.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, 4.3F, 0.0F));

        tent_rear_r_3.addOrReplaceChild("tent_rear_r_4", CubeListBuilder.create().texOffs(8, 63).addBox(-2.2F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F))
        .texOffs(120, 59).addBox(-1.8F, -3.2F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.6F, 2.2F, 0.0F));

        PartDefinition inside = partdefinition.addOrReplaceChild("inside", CubeListBuilder.create().texOffs(32, 36).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(104, 15).addBox(-3.0F, -5.0F, -1.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(36, 63).addBox(-1.0F, -7.05F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(16, 63).addBox(4.0F, -8.0F, -5.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 67).addBox(3.0F, -5.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(106, 64).addBox(2.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(46, 36).addBox(4.0F, -6.0F, -3.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(74, 63).addBox(-5.0F, -7.0F, -5.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 67).addBox(-4.0F, -5.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(110, 64).addBox(-3.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(20, 64).addBox(-5.0F, -5.0F, -3.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 13).addBox(-6.0F, -4.5F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        inside.addOrReplaceChild("clam_top", CubeListBuilder.create().texOffs(104, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, 4.0F));

        inside.addOrReplaceChild("bubble_1", CubeListBuilder.create().texOffs(44, 63).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -3.0F, -3.0F));

        inside.addOrReplaceChild("bubble_2", CubeListBuilder.create().texOffs(60, 67).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, -2.5F, -2.5F));

        inside.addOrReplaceChild("bubble_3", CubeListBuilder.create().texOffs(64, 67).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, -2.5F, -4.5F));

        inside.addOrReplaceChild("bubble_4", CubeListBuilder.create().texOffs(68, 67).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, -2.5F, 0.5F));

        inside.addOrReplaceChild("bubble_5", CubeListBuilder.create().texOffs(66, 63).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -3.0F, 1.0F));

        inside.addOrReplaceChild("bubble_6", CubeListBuilder.create().texOffs(88, 67).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, -2.5F, -4.5F));

        partdefinition.addOrReplaceChild("reef", CubeListBuilder.create().texOffs(78, 63).addBox(7.6F, -5.0F, -8.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(114, 64).addBox(6.4F, -3.0F, -8.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(6, 67).addBox(7.7F, -2.0F, -7.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(24, 64).addBox(-8.6F, -4.0F, 6.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(10, 67).addBox(-8.7F, -2.0F, 4.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(28, 66).addBox(-7.4F, -3.0F, 7.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(32, 66).addBox(7.6F, -3.0F, 5.8F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(36, 67).addBox(6.2F, -2.0F, 7.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(118, 66).addBox(-7.1F, -4.0F, -8.55F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(92, 67).addBox(-6.1F, -3.0F, -8.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(96, 67).addBox(-8.1F, -3.0F, -8.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(100, 67).addBox(6.9F, -7.0F, -7.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(40, 67).addBox(-8.0F, -3.2F, -5.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(104, 68).addBox(-7.9F, -6.5F, 6.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(108, 68).addBox(6.9F, -5.2F, 6.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
