package com.pyding.trove.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class CasinoChestGeometry {
    private CasinoChestGeometry() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(68, 34).addBox(-7.0F, -9.0F, 6.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 13).addBox(-7.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(82, 13).addBox(6.0F, -9.0F, -6.0F, 1.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(76, 53).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 54).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(56, 0).addBox(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(52, 15).addBox(6.5F, -8.75F, -7.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 30).addBox(6.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(60, 63).addBox(-7.5F, -8.75F, -7.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(64, 63).addBox(-7.5F, -8.75F, -6.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(122, 0).addBox(5.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(68, 63).addBox(6.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(42, 55).addBox(-7.5F, -8.75F, 6.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(48, 64).addBox(-7.5F, -8.75F, 5.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition machine = base.addOrReplaceChild("machine", CubeListBuilder.create().texOffs(72, 62).addBox(-7.0F, -3.5F, -1.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 63).addBox(-7.0F, 2.5F, -1.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 25).addBox(1.5F, -2.5F, -0.8F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.3F))
        .texOffs(32, 48).addBox(-2.5F, -2.5F, -0.8F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.3F))
        .texOffs(98, 34).addBox(-6.0F, -2.9F, 6.0F, 12.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(76, 49).addBox(-4.0F, 3.5F, -3.0F, 8.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(36, 31).addBox(-4.0F, 2.5F, -3.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(52, 64).addBox(1.6F, 2.5F, -2.45F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(72, 64).addBox(-1.0F, 2.5F, -2.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(80, 64).addBox(-3.7F, 2.5F, -2.45F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
        .texOffs(106, 53).addBox(-2.2F, 1.6F, -2.3F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
        .texOffs(120, 55).addBox(-8.0F, -1.5F, 3.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.5F, -7.0F));

        machine.addOrReplaceChild("reel_1", CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, -2.5F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(-0.1F)), PartPose.offset(-4.0F, 0.0F, 2.8F));

        machine.addOrReplaceChild("reel_2", CubeListBuilder.create().texOffs(108, 10).addBox(-2.0F, -2.5F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, 0.0F, 2.8F));

        machine.addOrReplaceChild("reel_3", CubeListBuilder.create().texOffs(108, 20).addBox(-2.0F, -2.5F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(-0.1F)), PartPose.offset(4.0F, 0.0F, 2.8F));

        PartDefinition lights_a = machine.addOrReplaceChild("lights_a", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, -0.5F));

        lights_a.addOrReplaceChild("lights_a_1", CubeListBuilder.create().texOffs(104, 10).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(5.0F, 0.0F, 0.0F));

        lights_a.addOrReplaceChild("lights_a_2", CubeListBuilder.create().texOffs(64, 45).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(1.0F, 0.0F, 0.0F));

        lights_a.addOrReplaceChild("lights_a_3", CubeListBuilder.create().texOffs(64, 47).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(-3.0F, 0.0F, 0.0F));

        PartDefinition lights_b = machine.addOrReplaceChild("lights_b", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, -0.5F));

        lights_b.addOrReplaceChild("lights_b_1", CubeListBuilder.create().texOffs(60, 52).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(3.0F, 0.0F, 0.0F));

        lights_b.addOrReplaceChild("lights_b_2", CubeListBuilder.create().texOffs(60, 54).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(-1.0F, 0.0F, 0.0F));

        lights_b.addOrReplaceChild("lights_b_3", CubeListBuilder.create().texOffs(72, 57).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(-5.0F, 0.0F, 0.0F));

        machine.addOrReplaceChild("lever", CubeListBuilder.create().texOffs(24, 57).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(108, 30).addBox(-1.0F, -6.5F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.6F, 0.0F, 4.5F));

        PartDefinition table = partdefinition.addOrReplaceChild("table", CubeListBuilder.create().texOffs(0, 41).addBox(-6.0F, 0.0F, -3.0F, 12.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.05F, -3.0F));

        table.addOrReplaceChild("card_1", CubeListBuilder.create().texOffs(0, 48).addBox(-1.5F, -0.1F, -2.0F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.7F, -0.05F, -0.6F, 0.0F, -0.1745F, 0.0F));

        table.addOrReplaceChild("card_2", CubeListBuilder.create().texOffs(16, 48).addBox(-1.5F, -0.1F, -2.0F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, -0.05F, -0.4F, 0.0F, 0.1396F, 0.0F));

        table.addOrReplaceChild("table_die", CubeListBuilder.create().texOffs(76, 56).addBox(-1.6F, -1.57F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -1.45F, 0.0F, 0.0F, -0.4363F, 0.0F));

        PartDefinition treasure = partdefinition.addOrReplaceChild("treasure", CubeListBuilder.create().texOffs(0, 31).addBox(-6.0F, -5.0F, 0.0F, 12.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(114, 46).addBox(3.0F, -11.0F, 3.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(48, 52).addBox(0.0F, -9.0F, 3.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(36, 45).addBox(-3.0F, -12.0F, 3.0F, 3.0F, 7.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(64, 49).addBox(-6.0F, -10.0F, 3.0F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(88, 56).addBox(3.0F, -8.0F, 0.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(48, 59).addBox(0.0F, -7.0F, 0.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(30, 55).addBox(-3.0F, -9.0F, 0.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(102, 61).addBox(-6.0F, -7.0F, 0.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(-0.12F))
        .texOffs(88, 64).addBox(0.8F, -9.88F, 3.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(0, 65).addBox(-5.5F, -7.88F, 0.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        treasure.addOrReplaceChild("coin_1", CubeListBuilder.create().texOffs(100, 56).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -3.0F, 2.0F));

        treasure.addOrReplaceChild("coin_2", CubeListBuilder.create().texOffs(96, 64).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -3.0F, 2.5F));

        treasure.addOrReplaceChild("coin_3", CubeListBuilder.create().texOffs(18, 65).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, 4.0F));

        treasure.addOrReplaceChild("coin_4", CubeListBuilder.create().texOffs(24, 65).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -3.0F, 1.5F));

        treasure.addOrReplaceChild("coin_5", CubeListBuilder.create().texOffs(40, 65).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.5F, -3.0F, 4.0F));

        treasure.addOrReplaceChild("coin_6", CubeListBuilder.create().texOffs(102, 66).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, -3.0F, 1.5F));

        treasure.addOrReplaceChild("coin_7", CubeListBuilder.create().texOffs(108, 66).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -3.0F, 4.0F));

        treasure.addOrReplaceChild("coin_8", CubeListBuilder.create().texOffs(114, 66).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -3.0F, 3.0F));

        PartDefinition lid = partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.0F))
        .texOffs(98, 41).addBox(-7.0F, -4.0F, -14.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(68, 44).addBox(-7.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 15).addBox(-7.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(26, 15).addBox(6.0F, -4.0F, -13.0F, 1.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(106, 55).addBox(-3.0F, -5.2F, -15.05F, 6.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(60, 57).addBox(-7.1F, -8.02F, -14.1F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(114, 61).addBox(4.1F, -7.02F, -2.9F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 7.0F));

        lid.addOrReplaceChild("wheel", CubeListBuilder.create().texOffs(36, 34).addBox(-3.0F, -1.1F, -5.0F, 6.0F, 1.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(48, 45).addBox(-5.0F, -1.1F, -3.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(98, 46).addBox(3.0F, -1.1F, -3.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(72, 59).addBox(-4.0F, -1.1F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(100, 59).addBox(-4.0F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(120, 66).addBox(3.0F, -1.1F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(124, 66).addBox(3.0F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(8, 65).addBox(-2.0F, -2.0F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
        .texOffs(30, 62).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(-0.15F))
        .texOffs(116, 30).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, -5.0F, -7.0F));

        lid.addOrReplaceChild("ball", CubeListBuilder.create().texOffs(8, 67).addBox(-4.1F, -1.1F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, -6.0F, -7.0F));

        lid.addOrReplaceChild("dice_red", CubeListBuilder.create().texOffs(0, 57).addBox(-1.5F, -1.52F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(5.6F, -6.5F, -12.6F));

        lid.addOrReplaceChild("dice_white", CubeListBuilder.create().texOffs(12, 57).addBox(-1.5F, -1.52F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.6F, -6.5F, -1.4F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }
}
