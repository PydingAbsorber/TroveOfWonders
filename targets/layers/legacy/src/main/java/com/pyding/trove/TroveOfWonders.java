package com.pyding.trove;

import com.pyding.trove.network.ModNetwork;
import com.pyding.trove.old.GuiHandler;
import com.pyding.trove.old.Proxy;
import com.pyding.trove.old.TroveCommand;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = TroveOfWonders.MODID, name = "Trove of Wonders", useMetadata = true)
public class TroveOfWonders {
    public static final String MODID = "trove_of_wonders";
    public static final Logger LOGGER = LogManager.getLogger("Trove of Wonders");
    @Mod.Instance(MODID)
    public static TroveOfWonders instance;
    @SidedProxy(clientSide = "com.pyding.trove.client.render.ClientProxy", serverSide = "com.pyding.trove.old.Proxy")
    public static Proxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TroveConfig.SPEC.load();
        ModRegistry.register();
        ModNetwork.register();
        CommonEvents.register();
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        ModRegistry.init();
        proxy.init();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        com.pyding.trove.worldgen.Dungeons.forget();
        event.registerServerCommand(new TroveCommand());
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        CommonEvents.reload();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
