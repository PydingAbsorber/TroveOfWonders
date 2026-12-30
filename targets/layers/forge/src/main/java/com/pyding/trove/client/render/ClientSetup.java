package com.pyding.trove.client.render;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.StackCountsPayload;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.shim.CustomPacketPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientSetup {
    public static void register(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> ChestModels.registerLayers(event::registerLayerDefinition));
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerBlockEntityRenderer(ModRegistry.CHEST_BE.get(), TroveChestRenderer::new));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> MenuScreens.register(ModRegistry.CHEST_MENU.get(), TroveChestScreen::new)));
        bus.addListener((RegisterClientReloadListenersEvent event) -> {
            event.registerReloadListener(new ChestAnimations());
            event.registerReloadListener((ResourceManagerReloadListener) manager -> ChestModels.clear());
        });
        bus.addListener((RegisterClientTooltipComponentFactoriesEvent event) -> {
            event.register(LootTooltip.Data.class, LootTooltip::new);
            event.register(ItemGridTooltip.Data.class, ItemGridTooltip::new);
        });
        MinecraftForge.EVENT_BUS.addListener((RenderTooltipEvent.GatherComponents event) ->
                TooltipEvents.gather(new com.pyding.trove.shim.RenderTooltipEvent.GatherComponents(event.getItemStack(), event.getTooltipElements())));
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.MouseScrolled.Pre event) -> {
            com.pyding.trove.shim.ScreenEvent.MouseScrolled.Pre scroll = new com.pyding.trove.shim.ScreenEvent.MouseScrolled.Pre(event.getScrollDelta());
            TooltipEvents.scroll(scroll);
            if (scroll.isCanceled()) event.setCanceled(true);
        });
    }

    public static void receive(CustomPacketPayload message) {
        if (message instanceof OpenGamePayload payload) {
            MinigameScreens.open(payload);
        } else if (message instanceof SyncLootPayload payload) {
            LootManager.setClient(payload.loot());
            BulkItemHandler.syncedMultiplier = payload.bulkMultiplier();
        } else if (message instanceof StackCountsPayload payload) {
            payload.apply(Minecraft.getInstance().player.containerMenu);
        }
    }

    private ClientSetup() {}
}
