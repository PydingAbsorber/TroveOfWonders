package com.pyding.trove.client.render;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.old.Proxy;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.ScreenEvent;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Mouse;

import java.util.List;

public class ClientSetup extends Proxy {
    private static final String[] SPRITES = {"cash", "cash_side", "coin", "coin_edge", "dark_slab", "dark_tiles", "fork", "start", "tile", "tile_rare", "water", "white", "window"};

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);
        ModRegistry.CHEST_ITEMS.values().forEach(item -> MinecraftForgeClient.registerItemRenderer(item.get(), new TroveItemRenderer()));
        ClientRegistry.bindTileEntitySpecialRenderer(TroveChestBlockEntity.class, new TroveChestRenderer());
        ChestAnimations.load();
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 0) for (String name : SPRITES) event.map.registerIcon(TroveOfWonders.MODID + ":tycoon/" + name);
    }

    @SubscribeEvent
    public void frame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            Hud.frame();
            return;
        }
        if (VC.mc().currentScreen == null || !TooltipFont.visible()) return;
        int wheel = Mouse.getDWheel();
        if (wheel != 0) TooltipEvents.scroll(new ScreenEvent.MouseScrolled.Pre(wheel / 120D));
    }

    @Override
    public void tooltip(List<String> lines, ItemStack stack) {
        TooltipFont.fill(lines, stack);
    }

    @Override
    public Object tooltipFont(ItemStack stack) {
        return TooltipFont.get();
    }
}
