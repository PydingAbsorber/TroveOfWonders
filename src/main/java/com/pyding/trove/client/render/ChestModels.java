package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.client.model.CasinoChestGeometry;
import com.pyding.trove.client.model.DesertChestGeometry;
import com.pyding.trove.client.model.MagicChestGeometry;
import com.pyding.trove.client.model.TycoonChestGeometry;
import com.pyding.trove.client.model.WaterChestGeometry;
import com.pyding.trove.client.model.WeaponChestGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ChestModels {
    private record Baked(ModelPart root, List<ModelPart> all, RenderType renderType, Map<String, ModelPart> parts) {
        ModelPart part(String name) {
            return parts.computeIfAbsent(name, n -> all.stream().filter(p -> p.hasChild(n)).findFirst().map(p -> p.getChild(n)).orElse(null));
        }
    }

    private static final Map<ChestType, Baked> BAKED = new EnumMap<>(ChestType.class);

    private static ModelLayerLocation layer(ChestType type) {
        return new ModelLayerLocation(TroveOfWonders.id(type.getSerializedName() + "_chest"), "main");
    }

    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(layer(ChestType.DESERT), DesertChestGeometry::createBodyLayer);
        event.registerLayerDefinition(layer(ChestType.WATER), WaterChestGeometry::createBodyLayer);
        event.registerLayerDefinition(layer(ChestType.CASINO), CasinoChestGeometry::createBodyLayer);
        event.registerLayerDefinition(layer(ChestType.MAGIC), MagicChestGeometry::createBodyLayer);
        event.registerLayerDefinition(layer(ChestType.TYCOON), TycoonChestGeometry::createBodyLayer);
        event.registerLayerDefinition(layer(ChestType.WEAPON), WeaponChestGeometry::createBodyLayer);
    }

    static void clear() {
        BAKED.clear();
    }

    private static Baked bake(ChestType type) {
        EntityModelSet models = Minecraft.getInstance().getEntityModels();
        ResourceLocation texture = TroveOfWonders.id("textures/block/" + type.getSerializedName() + "_chest.png");
        ModelPart root = models.bakeLayer(layer(type));
        boolean translucent = type == ChestType.MAGIC || type == ChestType.WATER;
        return new Baked(root, root.getAllParts().toList(), translucent ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture), new HashMap<>());
    }

    public static void render(ChestType type, String animation, float seconds, Direction facing, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Baked model = BAKED.computeIfAbsent(type, ChestModels::bake);
        model.all.forEach(ModelPart::resetPose);
        ChestAnimations.get(type, animation).apply(model::part, seconds);
        pose.pushPose();
        pose.translate(0.5F, 1.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        pose.scale(-1, -1, 1);
        model.root.render(pose, buffers.getBuffer(model.renderType), light, overlay);
        pose.popPose();
    }

    private ChestModels() {}
}
