package com.pyding.trove;

import com.mojang.logging.LogUtils;
import com.pyding.trove.network.ModNetwork;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class TroveOfWonders implements ModInitializer {
    public static final String MODID = "trove_of_wonders";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        TroveConfig.SPEC.load();
        ModRegistry.register();
        ModNetwork.register();
        CommonEvents.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
