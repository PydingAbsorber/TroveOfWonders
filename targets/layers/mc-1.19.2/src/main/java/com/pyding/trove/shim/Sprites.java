package com.pyding.trove.shim;

import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public final class Sprites {
    public static void collect(Consumer<ResourceLocation> out) {
        for (ResourceLocation id : Minecraft.getInstance().getResourceManager().listResources("textures/block/tycoon", path -> path.getPath().endsWith(".png")).keySet()) {
            if (id.getNamespace().equals(TroveOfWonders.MODID)) out.accept(TroveOfWonders.id(id.getPath().substring("textures/".length(), id.getPath().length() - ".png".length())));
        }
    }

    private Sprites() {}
}
