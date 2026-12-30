package com.pyding.trove.client.render;

import com.google.gson.JsonElement;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.shim.ScreenEvent;
import com.pyding.trove.shim.TooltipStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public final class ClientSetup implements ClientModInitializer {
    private static final class Animations extends ChestAnimations implements IdentifiableResourceReloadListener {
        @Override
        public ResourceLocation getFabricId() {
            return TroveOfWonders.id("chest_animations");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            super.apply(files, manager, profiler);
            ChestModels.clear();
        }
    }

    @Override
    public void onInitializeClient() {
        ChestModels.registerLayers((layer, model) -> EntityModelLayerRegistry.registerModelLayer(layer, model::get));
        BlockEntityRenderers.register(ModRegistry.CHEST_BE.get(), TroveChestRenderer::new);
        MenuScreens.register(ModRegistry.CHEST_MENU.get(), TroveChestScreen::new);
        ModelLoadingPlugin.register(context -> ModRegistry.CHEST_ITEMS.keySet().forEach(type -> context.addModels(TroveItemRenderer.icon(type))));
        ModRegistry.CHEST_ITEMS.values().forEach(item -> BuiltinItemRendererRegistry.INSTANCE.register(item.get(), TroveItemRenderer::render));
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new Animations());
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> TooltipStack.remember(stack, lines));
        TooltipComponentCallback.EVENT.register(data -> data instanceof LootTooltip.Data loot ? new LootTooltip(loot) : data instanceof ItemGridTooltip.Data grid ? new ItemGridTooltip(grid) : null);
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
