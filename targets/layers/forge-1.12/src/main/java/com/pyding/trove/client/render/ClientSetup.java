package com.pyding.trove.client.render;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.mc.FormattedText;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.TextComponent;
import com.pyding.trove.old.Proxy;
import com.pyding.trove.shim.ScreenEvent;
import com.pyding.trove.shim.TooltipPainter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.input.Mouse;

import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.List;

public class ClientSetup extends Proxy {
    private static final String[] SPRITES = {"cash", "cash_side", "coin", "coin_edge", "dark_slab", "dark_tiles", "fork", "start", "tile", "tile_rare", "water", "white", "window"};

    private record ChestModel(IBakedModel solid, IBakedModel flat) implements IBakedModel {
        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long random) {
            return solid.getQuads(state, side, random);
        }

        @Override
        public boolean isAmbientOcclusion() {
            return false;
        }

        @Override
        public boolean isGui3d() {
            return true;
        }

        @Override
        public boolean isBuiltInRenderer() {
            return true;
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return flat.getParticleTexture();
        }

        @Override
        public ItemOverrideList getOverrides() {
            return ItemOverrideList.NONE;
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
            return (type == ItemCameraTransforms.TransformType.GUI ? flat : solid).handlePerspective(type);
        }
    }

    private static ModelResourceLocation model(ChestType type, String suffix) {
        return new ModelResourceLocation(TroveOfWonders.id(type.getSerializedName() + suffix), "inventory");
    }

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        ModRegistry.CHEST_ITEMS.values().forEach(item -> item.get().setTileEntityItemStackRenderer(new TroveItemRenderer()));
        ClientRegistry.bindTileEntitySpecialRenderer(TroveChestBlockEntity.class, new TroveChestRenderer());
        ChestAnimations.load();
    }

    @SubscribeEvent
    public void models(ModelRegistryEvent event) {
        for (ChestType type : ChestType.values()) {
            Item chest = ModRegistry.CHEST_ITEMS.get(type).get();
            ModelLoader.registerItemVariants(chest, model(type, "_chest_gui"));
            ModelLoader.setCustomModelResourceLocation(chest, 0, model(type, "_chest"));
            ModelLoader.setCustomModelResourceLocation(ModRegistry.KEYS.get(type).get(), 0, model(type, "_key"));
        }
    }

    @SubscribeEvent
    public void bake(ModelBakeEvent event) {
        for (ChestType type : ChestType.values()) {
            event.getModelRegistry().putObject(model(type, "_chest"), new ChestModel(event.getModelRegistry().getObject(model(type, "_chest")), event.getModelRegistry().getObject(model(type, "_chest_gui"))));
        }
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        for (String name : SPRITES) event.getMap().registerSprite(new ResourceLocation(TroveOfWonders.MODID, "block/tycoon/" + name));
    }

    @SubscribeEvent
    public void tooltip(RenderTooltipEvent.Pre event) {
        List<FormattedText> text = new ArrayList<>();
        for (String line : event.getLines()) text.add(new TextComponent(line));
        if (TooltipPainter.draw(ItemStack.of(event.getStack()), text, event.getX(), event.getY(), event.getScreenWidth(), event.getScreenHeight())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void scroll(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (Mouse.getEventDWheel() == 0) return;
        ScreenEvent.MouseScrolled.Pre scroll = new ScreenEvent.MouseScrolled.Pre(Mouse.getEventDWheel() / 120D);
        TooltipEvents.scroll(scroll);
        if (scroll.isCanceled()) event.setCanceled(true);
    }
}
