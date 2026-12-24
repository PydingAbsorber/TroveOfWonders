package com.pyding.trove.client.render;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = TroveOfWonders.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ChestModels.registerLayers(event);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.CHEST_BE.get(), TroveChestRenderer::new);
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.CHEST_MENU.get(), TroveChestScreen::new);
    }

    @SubscribeEvent
    static void extensions(RegisterClientExtensionsEvent event) {
        ModRegistry.CHEST_ITEMS.values().forEach(item -> event.registerItem(TroveItemRenderer.EXTENSIONS, item.get()));
    }

    @SubscribeEvent
    static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new ChestAnimations());
        event.registerReloadListener((ResourceManagerReloadListener) manager -> ChestModels.clear());
    }

    @SubscribeEvent
    static void tooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(LootTooltip.Data.class, LootTooltip::new);
        event.register(ItemGridTooltip.Data.class, ItemGridTooltip::new);
    }

    private ClientSetup() {}
}
