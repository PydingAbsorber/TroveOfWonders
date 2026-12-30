package com.pyding.trove.client.render;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.client.screen.Gladiator;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.mixin.SpecialModelsAccess;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.shim.ScreenEvent;
import com.pyding.trove.shim.TooltipStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class ClientSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ChestModels.registerLayers((layer, model) -> ModelLayerRegistry.registerModelLayer(layer, model::get));
        BlockEntityRenderers.register(ModRegistry.CHEST_BE.get(), TroveChestRenderer::new);
        MenuScreens.register(ModRegistry.CHEST_MENU.get(), TroveChestScreen::new);
        SpecialModelsAccess.trove$ids().put(TroveOfWonders.id("chest"), TroveItemRenderer.Unbaked.CODEC);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> Gladiator.context = context);
        ResourceLoader resources = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        resources.registerReloadListener(TroveOfWonders.id("chest_animations"), new ChestAnimations());
        resources.registerReloadListener(TroveOfWonders.id("chest_models"), (ResourceManagerReloadListener) manager -> ChestModels.clear());
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> TooltipStack.remember(stack, lines));
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof LootTooltip.Data loot ? new LootTooltip(loot) : data instanceof ItemGridTooltip.Data grid ? new ItemGridTooltip(grid) : null);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenMouseEvents.allowMouseScroll(screen).register((s, x, y, horizontal, vertical) -> {
            ScreenEvent.MouseScrolled.Pre event = new ScreenEvent.MouseScrolled.Pre(vertical);
            TooltipEvents.scroll(event);
            return !event.isCanceled();
        }));
        ClientPlayNetworking.registerGlobalReceiver(OpenGamePayload.TYPE, (payload, context) -> MinigameScreens.open(payload));
        ClientPlayNetworking.registerGlobalReceiver(SyncLootPayload.TYPE, (payload, context) -> {
            LootManager.setClient(payload.loot());
            BulkItemHandler.syncedMultiplier = payload.bulkMultiplier();
        });
    }
}
