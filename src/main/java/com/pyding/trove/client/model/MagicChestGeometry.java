package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class MagicChestGeometry {
    private MagicChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(68, 37).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 41).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(48, 16).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(74, 16).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 15).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(50, 59).addBox(5.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(64, 48).addBox(6.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 59).addBox(-7.5F, -8.75F, -7.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(14, 63).addBox(-7.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(106, 60).addBox(5.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(18, 65).addBox(6.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 63).addBox(-7.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(22, 65).addBox(-7.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition shelf_r = base.addOrReplaceChild("shelf_r", CubeListBuilder.create().texOffs(68, 47).addBox(-3.0F, -0.4F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -2.0F, 0.0F));

        shelf_r.addOrReplaceChild("potion_1", CubeListBuilder.create().texOffs(26, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(90, 58).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(14, 73).addBox(-0.5F, -4.85F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(-1.4F, -0.42F, -3.0F));

        shelf_r.addOrReplaceChild("potion_2", CubeListBuilder.create().texOffs(34, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(72, 73).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(76, 73).addBox(-0.5F, -4.85F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(-1.4F, -0.42F, 0.0F));

        shelf_r.addOrReplaceChild("potion_3", CubeListBuilder.create().texOffs(42, 65).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(94, 73).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(98, 73).addBox(-0.5F, -4.85F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(-1.4F, -0.42F, 3.0F));

        PartDefinition shelf_l = base.addOrReplaceChild("shelf_l", CubeListBuilder.create().texOffs(30, 48).addBox(0.0F, -0.4F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(6, 63).addBox(0.4F, -5.42F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(82, 64).addBox(0.4F, -4.42F, -2.1F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(74, 64).addBox(0.4F, -5.42F, 0.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -2.0F, 0.0F));

        shelf_l.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(36, 28).addBox(-1.6F, -3.02F, -1.25F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.06F)), PartPose.offset(1.4F, -0.4F, 3.4F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(94, 48).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 51).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(100, 16).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(100, 32).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        PartDefinition eye_frame = lid.addOrReplaceChild("eye_frame", CubeListBuilder.create().texOffs(114, 53).addBox(-3.0F, -2.5F, -0.05F, 6.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.7F, -15.0F));

        eye_frame.addOrReplaceChild("pupil", CubeListBuilder.create().texOffs(50, 69).addBox(-1.0F, -1.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 0.0F, -0.4F));

        eye_frame.addOrReplaceChild("eyelid", CubeListBuilder.create().texOffs(18, 56).addBox(-2.0F, 0.0F, -0.4F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.5F, -0.4F));

        PartDefinition hat = lid.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 28).addBox(-3.0F, -1.1F, -6.0F, 6.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 56).addBox(-6.0F, -1.1F, -3.0F, 3.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(56, 58).addBox(3.0F, -1.1F, -3.0F, 3.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(118, 73).addBox(-4.0F, -1.1F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 73).addBox(-4.0F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(4, 74).addBox(3.0F, -1.1F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(8, 74).addBox(3.0F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(36, 37).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, -5.0F, -7.0F));

        PartDefinition hat_2 = hat.addOrReplaceChild("hat_2", CubeListBuilder.create().texOffs(104, 0).addBox(-3.0F, -1.8F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.8F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition hat_3 = hat_2.addOrReplaceChild("hat_3", CubeListBuilder.create().texOffs(74, 58).addBox(-2.0F, -1.8F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition hat_4 = hat_3.addOrReplaceChild("hat_4", CubeListBuilder.create().texOffs(56, 65).addBox(-1.0F, -2.7F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, 0.0F, 0.0F, -0.4887F));

        hat_4.addOrReplaceChild("hat_tip", CubeListBuilder.create().texOffs(124, 13).addBox(-0.5F, -1.6F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.1F))
        .texOffs(120, 69).addBox(-1.0F, -3.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F)), PartPose.offsetAndRotation(0.0F, -2.4F, 0.0F, 0.0F, 0.0F, -0.8727F));

        PartDefinition candle_1 = lid.addOrReplaceChild("candle_1", CubeListBuilder.create().texOffs(64, 65).addBox(-1.0F, -3.02F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.6F, -5.0F, -12.6F));

        candle_1.addOrReplaceChild("flame_1", CubeListBuilder.create().texOffs(84, 72).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -3.1F, 0.0F));

        PartDefinition candle_2 = lid.addOrReplaceChild("candle_2", CubeListBuilder.create().texOffs(6, 70).addBox(-1.0F, -2.02F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.6F, -5.0F, -12.6F));

        candle_2.addOrReplaceChild("flame_2", CubeListBuilder.create().texOffs(110, 72).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -2.1F, 0.0F));

        PartDefinition candle_3 = lid.addOrReplaceChild("candle_3", CubeListBuilder.create().texOffs(90, 66).addBox(-1.0F, -3.02F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.6F, -5.0F, -1.4F));

        candle_3.addOrReplaceChild("flame_3", CubeListBuilder.create().texOffs(114, 72).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -3.1F, 0.0F));

        PartDefinition candle_4 = lid.addOrReplaceChild("candle_4", CubeListBuilder.create().texOffs(26, 70).addBox(-1.0F, -2.02F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.6F, -5.0F, -1.4F));

        candle_4.addOrReplaceChild("flame_4", CubeListBuilder.create().texOffs(0, 73).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -2.1F, 0.0F));

        PartDefinition inside = partdefinition.addOrReplaceChild("inside", CubeListBuilder.create().texOffs(56, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        inside.addOrReplaceChild("crystal_l", CubeListBuilder.create().texOffs(56, 48).addBox(-0.8F, -5.0F, -0.8F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(124, 48).addBox(-2.0F, -2.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 8).addBox(0.0F, -3.0F, -2.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.6F, -5.0F, 4.6F));

        inside.addOrReplaceChild("crystal_r", CubeListBuilder.create().texOffs(114, 59).addBox(-1.2F, -5.0F, -0.8F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(34, 70).addBox(1.0F, -2.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(30, 41).addBox(-1.0F, -3.0F, -2.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.6F, -5.0F, 4.6F));

        inside.addOrReplaceChild("brew_potion_1", CubeListBuilder.create().texOffs(98, 66).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(26, 74).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(30, 74).addBox(-0.5F, -4.85F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(4.2F, -5.3F, -4.2F));

        inside.addOrReplaceChild("brew_potion_2", CubeListBuilder.create().texOffs(112, 67).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(34, 74).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(38, 74).addBox(-0.5F, -4.85F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(-4.2F, -5.3F, -4.2F));

        PartDefinition grimoire = inside.addOrReplaceChild("grimoire", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));

        grimoire.addOrReplaceChild("book_l", CubeListBuilder.create().texOffs(104, 8).addBox(0.0F, 0.6F, -3.0F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(18, 59).addBox(0.0F, 0.0F, -2.5F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        grimoire.addOrReplaceChild("book_r", CubeListBuilder.create().texOffs(94, 53).addBox(-4.0F, 0.6F, -3.0F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(34, 59).addBox(-3.0F, 0.0F, -2.5F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        grimoire.addOrReplaceChild("page", CubeListBuilder.create().texOffs(90, 60).addBox(-3.0F, -0.62F, -2.5F, 3.0F, 1.0F, 5.0F, new CubeDeformation(-0.42F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        inside.addOrReplaceChild("wand", CubeListBuilder.create().texOffs(36, 34).addBox(-2.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F))
        .texOffs(30, 46).addBox(2.4F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
        .texOffs(42, 74).addBox(-2.6F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offset(0.0F, -11.5F, -5.0F));

        inside.addOrReplaceChild("star_1", CubeListBuilder.create().texOffs(46, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(56, 56).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(38, 70).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_2", CubeListBuilder.create().texOffs(54, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(42, 70).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(56, 70).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_3", CubeListBuilder.create().texOffs(58, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(60, 70).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(68, 70).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_4", CubeListBuilder.create().texOffs(62, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(82, 70).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(106, 70).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_5", CubeListBuilder.create().texOffs(66, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(72, 71).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(90, 71).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_6", CubeListBuilder.create().texOffs(106, 74).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(94, 71).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(102, 71).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_7", CubeListBuilder.create().texOffs(12, 75).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(42, 72).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(50, 72).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("star_8", CubeListBuilder.create().texOffs(16, 75).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F))
        .texOffs(60, 72).addBox(-1.5F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(80, 72).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
