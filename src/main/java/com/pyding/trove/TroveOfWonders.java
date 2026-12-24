package com.pyding.trove;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(TroveOfWonders.MODID)
public class TroveOfWonders {
    public static final String MODID = "trove_of_wonders";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TroveOfWonders(IEventBus bus, ModContainer container) {
        ModRegistry.register(bus);
        container.registerConfig(ModConfig.Type.COMMON, TroveConfig.SPEC, "trove_of_wonders/common.toml");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
