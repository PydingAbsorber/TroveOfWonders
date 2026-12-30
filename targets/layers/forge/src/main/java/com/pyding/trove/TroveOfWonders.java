package com.pyding.trove;

import com.mojang.logging.LogUtils;
import com.pyding.trove.client.render.ClientSetup;
import com.pyding.trove.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(TroveOfWonders.MODID)
public class TroveOfWonders {
    public static final String MODID = "trove_of_wonders";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TroveOfWonders() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        TroveConfig.SPEC.load();
        ModRegistry.register(bus);
        ModNetwork.register();
        CommonEvents.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.register(bus));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
