package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class WeaponChestGeometry {
    private WeaponChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(26, 37).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 37).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(48, 16).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(74, 16).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 15).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(58, 47).addBox(5.5F, -8.88F, -8.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(16, 71).addBox(5.5F, -0.7F, -8.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.3F))
        .texOffs(70, 47).addBox(-8.5F, -8.88F, -8.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(46, 71).addBox(-8.5F, -0.7F, -8.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.3F))
        .texOffs(0, 54).addBox(-8.5F, -8.88F, 5.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(110, 72).addBox(-8.5F, -0.7F, 5.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.3F))
        .texOffs(12, 54).addBox(5.5F, -8.88F, 5.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(74, 73).addBox(5.5F, -0.7F, 5.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition gate = base.addOrReplaceChild("gate", CubeListBuilder.create().texOffs(82, 47).addBox(-3.95F, -2.92F, -0.9F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(34, 78).addBox(2.95F, -2.92F, -0.9F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(74, 77).addBox(-4.0F, -3.9F, -1.0F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, -3.0F, -7.0F));

        gate.addOrReplaceChild("portcullis", CubeListBuilder.create().texOffs(26, 28).addBox(-3.5F, -0.55F, -0.5F, 7.0F, 7.0F, 1.0F, new CubeDeformation(-0.45F)), PartPose.offset(0.0F, -3.0F, -0.3F));

        gate.addOrReplaceChild("drawbridge", CubeListBuilder.create().texOffs(98, 54).addBox(-3.0F, -5.5F, -0.5F, 6.0F, 6.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(76, 88).addBox(-3.2F, -5.1F, -0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.26F))
        .texOffs(80, 88).addBox(2.2F, -5.1F, -0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.26F)), PartPose.offset(0.0F, 2.6F, -1.4F));

        PartDefinition armor_rack = base.addOrReplaceChild("armor_rack", CubeListBuilder.create().texOffs(100, 32).addBox(-3.0F, 0.0F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -2.0F, 0.0F));

        armor_rack.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(86, 37).addBox(-1.5F, -3.02F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F))
        .texOffs(50, 64).addBox(-1.8F, -3.9F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
        .texOffs(92, 89).addBox(0.85F, -3.45F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(-1.6F, 0.0F, -3.3F));

        armor_rack.addOrReplaceChild("chestplate", CubeListBuilder.create().texOffs(112, 55).addBox(-0.9F, -4.02F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(-0.04F))
        .texOffs(40, 75).addBox(-1.7F, -4.5F, -3.35F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.02F))
        .texOffs(24, 82).addBox(-1.2F, -2.75F, -3.55F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(108, 76).addBox(-1.7F, -4.5F, 1.35F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.02F))
        .texOffs(56, 82).addBox(-1.2F, -2.75F, 1.55F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(82, 85).addBox(-0.35F, -4.75F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offset(-1.4F, 0.0F, 2.0F));

        PartDefinition weapon_rack = base.addOrReplaceChild("weapon_rack", CubeListBuilder.create().texOffs(86, 43).addBox(0.0F, 0.0F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(104, 0).addBox(-0.05F, -4.2F, -5.0F, 1.0F, 1.0F, 10.0F, new CubeDeformation(-0.15F)), PartPose.offset(7.0F, -2.0F, 0.0F));

        weapon_rack.addOrReplaceChild("quiver", CubeListBuilder.create().texOffs(58, 71).addBox(-1.0F, -4.02F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.05F))
        .texOffs(44, 87).addBox(-0.3F, -5.6F, -0.8F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.28F))
        .texOffs(64, 87).addBox(-0.8F, -5.6F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.28F)), PartPose.offset(1.6F, 0.0F, -4.0F));

        weapon_rack.addOrReplaceChild("axe", CubeListBuilder.create().texOffs(124, 55).addBox(-0.5F, -9.02F, -0.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(112, 43).addBox(-0.5F, -10.9F, -3.5F, 1.0F, 5.0F, 7.0F, new CubeDeformation(-0.45F))
        .texOffs(96, 89).addBox(-0.5F, -8.8F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F)), PartPose.offset(1.6F, 0.0F, -1.6F));

        PartDefinition hammer = weapon_rack.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(122, 80).addBox(-0.5F, -5.02F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.16F))
        .texOffs(34, 86).addBox(-1.0F, -5.9F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.3F)), PartPose.offset(1.6F, 0.0F, 1.6F));

        hammer.addOrReplaceChild("hammer_head_a", CubeListBuilder.create().texOffs(88, 86).addBox(-1.0F, -0.4F, -1.45F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(94, 86).addBox(-1.0F, -0.4F, -2.25F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.2269F, 0.0F, 0.0F));

        hammer.addOrReplaceChild("hammer_head_b", CubeListBuilder.create().texOffs(108, 86).addBox(-1.0F, -0.4F, 0.45F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(122, 86).addBox(-1.0F, -0.4F, 1.25F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, -0.2269F, 0.0F, 0.0F));

        weapon_rack.addOrReplaceChild("spear", CubeListBuilder.create().texOffs(42, 28).addBox(-0.5F, -8.02F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.25F))
        .texOffs(0, 71).addBox(-0.5F, -12.2F, -1.5F, 1.0F, 5.0F, 3.0F, new CubeDeformation(-0.45F))
        .texOffs(100, 89).addBox(-0.5F, -7.55F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.offset(1.6F, 0.0F, 4.0F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(28, 47).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(28, 52).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(100, 16).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 28).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(64, 84).addBox(2.2F, -7.0F, -14.02F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(22, 85).addBox(2.2F, -7.0F, -0.98F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(42, 79).addBox(6.02F, -7.0F, -11.2F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(74, 79).addBox(-7.02F, -7.0F, -11.2F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(28, 85).addBox(-1.0F, -7.0F, -14.02F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(52, 85).addBox(-1.0F, -7.0F, -0.98F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(80, 79).addBox(6.02F, -7.0F, -8.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(86, 79).addBox(-7.02F, -7.0F, -8.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(58, 85).addBox(-4.2F, -7.0F, -14.02F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(70, 85).addBox(-4.2F, -7.0F, -0.98F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.04F))
        .texOffs(66, 80).addBox(6.02F, -7.0F, -4.8F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(108, 80).addBox(-7.02F, -7.0F, -4.8F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F))
        .texOffs(0, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
        .texOffs(0, 47).addBox(-4.0F, -6.0F, -10.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(104, 11).addBox(-3.0F, -7.0F, -9.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        PartDefinition towers = lid.addOrReplaceChild("towers", CubeListBuilder.create().texOffs(34, 57).addBox(5.5F, -4.03F, -15.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.1F))
        .texOffs(82, 62).addBox(5.0F, -5.2F, -16.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F))
        .texOffs(108, 61).addBox(8.2F, -6.25F, -16.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(46, 69).addBox(4.8F, -6.25F, -16.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(30, 88).addBox(4.8F, -6.25F, -12.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(52, 88).addBox(8.2F, -6.25F, -12.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(46, 57).addBox(-8.5F, -4.03F, -15.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.1F))
        .texOffs(98, 63).addBox(-9.0F, -5.2F, -16.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F))
        .texOffs(56, 88).addBox(-5.8F, -6.25F, -16.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(60, 88).addBox(-9.2F, -6.25F, -16.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(68, 88).addBox(-9.2F, -6.25F, -12.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(72, 88).addBox(-5.8F, -6.25F, -12.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.03F))
        .texOffs(58, 59).addBox(-8.5F, -4.03F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.1F))
        .texOffs(34, 64).addBox(-9.0F, -5.2F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F))
        .texOffs(70, 59).addBox(5.5F, -4.03F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.1F))
        .texOffs(0, 66).addBox(5.0F, -5.2F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F))
        .texOffs(16, 66).addBox(5.0F, -6.1F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.2F))
        .texOffs(86, 73).addBox(5.5F, -7.2F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.12F))
        .texOffs(48, 81).addBox(6.0F, -8.2F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
        .texOffs(18, 87).addBox(6.5F, -10.1F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.05F))
        .texOffs(124, 11).addBox(6.5F, -13.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.36F))
        .texOffs(50, 66).addBox(-9.0F, -6.1F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.2F))
        .texOffs(28, 74).addBox(-8.5F, -7.2F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.12F))
        .texOffs(8, 82).addBox(-8.0F, -8.2F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
        .texOffs(40, 87).addBox(-7.5F, -10.1F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.05F))
        .texOffs(104, 82).addBox(-7.5F, -13.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.36F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition brazier_1 = towers.addOrReplaceChild("brazier_1", CubeListBuilder.create().texOffs(16, 44).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)), PartPose.offset(7.0F, -5.0F, -14.0F));

        brazier_1.addOrReplaceChild("flame_1", CubeListBuilder.create().texOffs(26, 78).addBox(-1.0F, -1.95F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.14F))
        .texOffs(100, 86).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, -0.9F, 0.0F));

        PartDefinition brazier_2 = towers.addOrReplaceChild("brazier_2", CubeListBuilder.create().texOffs(114, 80).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)), PartPose.offset(-7.0F, -5.0F, -14.0F));

        brazier_2.addOrReplaceChild("flame_2", CubeListBuilder.create().texOffs(92, 78).addBox(-1.0F, -1.95F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.14F))
        .texOffs(114, 86).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, -0.9F, 0.0F));

        towers.addOrReplaceChild("flag_1", CubeListBuilder.create().texOffs(98, 74).addBox(-3.6F, -1.4F, -0.5F, 4.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F)), PartPose.offset(7.0F, -12.2F, 0.0F));

        towers.addOrReplaceChild("flag_2", CubeListBuilder.create().texOffs(16, 75).addBox(-3.6F, -1.4F, -0.5F, 4.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F)), PartPose.offset(-7.0F, -12.2F, 0.0F));

        lid.addOrReplaceChild("sword_l", CubeListBuilder.create().texOffs(114, 63).addBox(-1.5F, -6.0F, -0.6F, 3.0F, 8.0F, 1.0F, new CubeDeformation(-0.45F))
        .texOffs(98, 61).addBox(-2.0F, 1.7F, -0.6F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F))
        .texOffs(24, 54).addBox(-0.5F, 2.5F, -0.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.33F))
        .texOffs(84, 88).addBox(-0.5F, 4.2F, -0.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(0.0F, -1.6F, -14.6F, 0.0F, 0.0F, 0.7854F));

        lid.addOrReplaceChild("sword_r", CubeListBuilder.create().texOffs(66, 66).addBox(-1.5F, -6.0F, -0.35F, 3.0F, 8.0F, 1.0F, new CubeDeformation(-0.45F))
        .texOffs(72, 83).addBox(-2.0F, 1.7F, -0.35F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F))
        .texOffs(28, 71).addBox(-0.5F, 2.5F, -0.35F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.33F))
        .texOffs(118, 88).addBox(-0.5F, 4.2F, -0.35F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(0.0F, -1.6F, -14.6F, 0.0F, 0.0F, -0.7854F));

        lid.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(32, 69).addBox(-3.0F, -2.8F, -0.85F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(82, 83).addBox(-2.0F, 1.2F, -0.85F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 74).addBox(-1.0F, 2.2F, -0.85F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(76, 85).addBox(-1.0F, -0.8F, -1.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.28F)), PartPose.offset(0.0F, -1.4F, -15.2F));

        lid.addOrReplaceChild("great_sword", CubeListBuilder.create().texOffs(24, 57).addBox(-2.0F, -4.95F, -0.5F, 4.0F, 8.0F, 1.0F, new CubeDeformation(-0.45F))
        .texOffs(0, 44).addBox(-3.0F, -5.1F, -1.0F, 6.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(12, 89).addBox(2.6F, -5.6F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
        .texOffs(34, 89).addBox(-3.6F, -5.6F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
        .texOffs(48, 89).addBox(-0.5F, -5.1F, -1.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
        .texOffs(88, 89).addBox(-0.5F, -5.1F, 0.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
        .texOffs(12, 87).addBox(-1.0F, -4.6F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(110, 68).addBox(-0.5F, -8.1F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.06F))
        .texOffs(8, 78).addBox(-1.0F, -9.9F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F)), PartPose.offset(0.0F, -7.0F, -7.0F));

        PartDefinition inside = partdefinition.addOrReplaceChild("inside", CubeListBuilder.create().texOffs(56, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(118, 76).addBox(4.0F, -5.4F, -1.4F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F))
        .texOffs(50, 77).addBox(-6.0F, -5.4F, -1.4F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition knight = inside.addOrReplaceChild("knight", CubeListBuilder.create().texOffs(74, 67).addBox(-2.0F, -0.6F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(100, 78).addBox(1.7F, -1.1F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.25F))
        .texOffs(0, 87).addBox(2.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(0, 79).addBox(-3.7F, -1.1F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.25F))
        .texOffs(6, 87).addBox(-4.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F))
        .texOffs(86, 67).addBox(-2.5F, -0.6F, 0.95F, 5.0F, 5.0F, 1.0F, new CubeDeformation(-0.45F)), PartPose.offset(0.0F, -8.0F, 0.5F));

        knight.addOrReplaceChild("knight_head", CubeListBuilder.create().texOffs(82, 54).addBox(-2.0F, -4.05F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(104, 87).addBox(2.0F, -3.9F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(22, 88).addBox(-3.0F, -3.9F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(60, 77).addBox(-0.5F, -3.7F, 2.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.7F, 0.0F));

        inside.addOrReplaceChild("fly_sword", CubeListBuilder.create().texOffs(8, 71).addBox(-1.5F, -4.3F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(-0.45F))
        .texOffs(50, 75).addBox(-1.5F, 0.9F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.18F))
        .texOffs(26, 88).addBox(-0.5F, 1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.22F))
        .texOffs(108, 89).addBox(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(4.4F, -8.5F, -4.2F));

        inside.addOrReplaceChild("fly_axe", CubeListBuilder.create().texOffs(122, 65).addBox(-0.5F, -3.9F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.24F))
        .texOffs(98, 68).addBox(-2.5F, -4.9F, -0.5F, 5.0F, 5.0F, 1.0F, new CubeDeformation(-0.45F))
        .texOffs(112, 89).addBox(-0.5F, -2.9F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.02F)), PartPose.offset(-4.4F, -8.5F, -4.2F));

        inside.addOrReplaceChild("fly_shield", CubeListBuilder.create().texOffs(66, 75).addBox(-1.5F, -2.1F, -0.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F))
        .texOffs(122, 89).addBox(-0.5F, 1.65F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.13F))
        .texOffs(0, 90).addBox(-0.5F, -0.6F, -1.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(-4.3F, -8.5F, 4.3F));

        PartDefinition fly_hammer = inside.addOrReplaceChild("fly_hammer", CubeListBuilder.create().texOffs(38, 79).addBox(-0.5F, -2.1F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.22F))
        .texOffs(92, 82).addBox(-0.5F, -2.9F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offset(4.4F, -8.5F, 4.3F));

        fly_hammer.addOrReplaceChild("fh_a", CubeListBuilder.create().texOffs(98, 82).addBox(0.45F, -0.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F))
        .texOffs(0, 83).addBox(1.25F, -0.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, 0.0F, 0.0F, 0.2269F));

        fly_hammer.addOrReplaceChild("fh_b", CubeListBuilder.create().texOffs(16, 83).addBox(-1.45F, -0.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F))
        .texOffs(42, 83).addBox(-2.25F, -0.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, 0.0F, 0.0F, -0.2269F));

        inside.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(108, 84).addBox(-2.0F, -2.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(6, 85).addBox(-2.0F, 1.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(118, 83).addBox(1.0F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(48, 84).addBox(-2.0F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(16, 79).addBox(-1.0F, -3.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F)), PartPose.offset(0.0F, -8.0F, -4.6F));

        inside.addOrReplaceChild("ember_1", CubeListBuilder.create().texOffs(4, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_2", CubeListBuilder.create().texOffs(8, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_3", CubeListBuilder.create().texOffs(16, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_4", CubeListBuilder.create().texOffs(30, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_5", CubeListBuilder.create().texOffs(38, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_6", CubeListBuilder.create().texOffs(42, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_7", CubeListBuilder.create().texOffs(52, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_8", CubeListBuilder.create().texOffs(56, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_9", CubeListBuilder.create().texOffs(60, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        inside.addOrReplaceChild("ember_10", CubeListBuilder.create().texOffs(64, 90).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -3.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
