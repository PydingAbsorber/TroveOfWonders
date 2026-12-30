package com.pyding.trove.shim;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

import java.util.function.Supplier;

public interface LayerSink {
    void registerLayerDefinition(ModelLayerLocation layer, Supplier<LayerDefinition> model);
}
