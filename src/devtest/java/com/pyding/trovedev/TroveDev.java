package com.pyding.trovedev;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@Mod("trove_dev")
public class TroveDev {
    public static final Logger LOGGER = LogUtils.getLogger();

    public TroveDev() {
        if (FMLEnvironment.dist == Dist.CLIENT) ClientScript.start();
        else NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> ServerScript.run(e.getServer()));
    }
}
