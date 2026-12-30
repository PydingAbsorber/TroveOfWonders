package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.pyding.trove.ChestType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public record TroveItemRenderer(ChestType type) implements NoDataSpecialModelRenderer {
    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        ChestModels.submit(type, "idle_closed", 0, Direction.SOUTH, pose, collector, light, overlay);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int i = 0; i < 8; i++) output.accept(new Vector3f(i & 1, i >> 1 & 1, i >> 2));
    }

    public record Unbaked(ChestType chest) implements NoDataSpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> CODEC = ChestType.CODEC.fieldOf("chest").xmap(Unbaked::new, Unbaked::chest);

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public TroveItemRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new TroveItemRenderer(chest);
        }
    }
}
