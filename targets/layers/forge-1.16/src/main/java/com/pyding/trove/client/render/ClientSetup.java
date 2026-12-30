package com.pyding.trove.client.render;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.StackCountsPayload;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.Sprites;
import com.pyding.trove.shim.TooltipPainter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientSetup {
    public static void register(IEventBus bus) {
        bus.addListener((TextureStitchEvent.Pre event) -> {
            if (event.getMap().location().equals(TextureAtlas.LOCATION_BLOCKS)) Sprites.collect(event::addSprite);
        });
        bus.addListener((FMLClientSetupEvent event) -> {
            ClientRegistry.bindTileEntityRenderer(ModRegistry.CHEST_BE.get(), TroveChestRenderer::new);
            event.enqueueWork(() -> MenuScreens.register(ModRegistry.CHEST_MENU.get(), TroveChestScreen::new));
        });
        if (Minecraft.getInstance() != null && Minecraft.getInstance().getResourceManager() instanceof ReloadableResourceManager resources) {
            resources.registerReloadListener(new ChestAnimations());
            resources.registerReloadListener((ResourceManagerReloadListener) manager -> ChestModels.clear());
        }
        MinecraftForge.EVENT_BUS.addListener((RenderTooltipEvent.Pre event) -> {
            if (TooltipPainter.draw(event.getMatrixStack(), event.getStack(), event.getLines(), event.getX(), event.getY(), event.getScreenWidth(), event.getScreenHeight())) event.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((GuiScreenEvent.MouseScrollEvent.Pre event) -> {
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
