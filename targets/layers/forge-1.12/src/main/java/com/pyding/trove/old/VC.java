package com.pyding.trove.old;

import com.mojang.authlib.GameProfile;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.SoundEvent;
import com.pyding.trove.mc.TextureAtlasSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;

import java.util.UUID;

public final class VC {
    public static final ResourceLocation ATLAS = TextureMap.LOCATION_BLOCKS_TEXTURE;
    public static final float ITEM_DEPTH = 150;
    public static final ResourceLocation[] CROWD = {new ResourceLocation("textures/entity/illager/vindicator.png"), new ResourceLocation("textures/entity/illager/evoker.png"),
            new ResourceLocation("textures/entity/illager/illusionist.png")};
    public static final boolean CROWD_ARMS = true;
    private static Dummy dummy;

    private static final class Dummy extends EntityOtherPlayerMP {
        private ItemStack active = ItemStack.EMPTY;
        private int used;

        Dummy(World world) {
            super(world, new GameProfile(new UUID(0, 1), "gladiator"));
        }

        @Override
        public boolean isHandActive() {
            return !active.isEmpty();
        }

        @Override
        public ItemStack getActiveItemStack() {
            return active;
        }

        @Override
        public int getItemInUseCount() {
            return active.isEmpty() ? 0 : active.getMaxItemUseDuration() - used;
        }
    }

    private static Dummy dummy() {
        if (dummy == null || dummy.world != mc().world) dummy = new Dummy(mc().world);
        return dummy;
    }

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public static EntityPlayer player() {
        return mc().player;
    }

    public static boolean connected() {
        return mc().getConnection() != null;
    }

    public static void onClient(Runnable task) {
        mc().addScheduledTask(task);
    }

    public static int countItem(Item item) {
        int count = 0;
        if (player() != null) for (int i = 0; i < player().inventory.getSizeInventory(); i++) {
            ItemStack stack = player().inventory.getStackInSlot(i);
            if (stack.getItem() == item) count += stack.getCount();
        }
        return count;
    }

    public static int guiScale() {
        return new ScaledResolution(mc()).getScaleFactor();
    }

    public static float partialTick() {
        return mc().getRenderPartialTicks();
    }

    public static FontRenderer font() {
        return mc().fontRenderer;
    }

    public static void text(String text, float x, float y, int argb, boolean shadow) {
        font().drawString(text, x, y, argb, shadow);
    }

    public static void playUi(SoundEvent sound, float pitch, float volume) {
        mc().getSoundHandler().playSound(new PositionedSoundRecord(V.soundName(sound), SoundCategory.MASTER, volume, pitch, false, 0, ISound.AttenuationType.NONE, 0, 0, 0));
    }

    public static TextureAtlasSprite sprite(String namespace, String name) {
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = mc().getTextureMapBlocks().getAtlasSprite(namespace + (namespace.equals("minecraft") ? ":blocks/" : ":block/") + name);
        if (sprite.getIconName().contains("missing")) com.pyding.trove.TroveOfWonders.LOGGER.warn("Missing scene texture {}:{}", namespace, name);
        return new TextureAtlasSprite(sprite.getMinU(), sprite.getMinV(), sprite.getMaxU(), sprite.getMaxV());
    }

    public static void item(ItemStack stack) {
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        mc().getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
    }

    public static void held(ItemStack stack, boolean left, int drawn, boolean blocking) {
        Dummy holder = dummy();
        holder.active = drawn >= 0 || blocking ? stack : ItemStack.EMPTY;
        holder.used = Math.max(0, drawn);
        GlStateManager.enableRescaleNormal();
        GlStateManager.rotate(-90, 1, 0, 0);
        GlStateManager.rotate(180, 0, 1, 0);
        GlStateManager.translate((left ? -1 : 1) / 16F, 0.125F, -0.625F);
        mc().getRenderItem().renderItem(stack, holder, left ? ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND : ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, left);
        GlStateManager.disableRescaleNormal();
        holder.active = ItemStack.EMPTY;
    }

    private static EntityEquipmentSlot slot(EquipmentSlot slot) {
        return EntityEquipmentSlot.valueOf(slot.name());
    }

    public static ModelBiped armorModel(ItemStack stack, EquipmentSlot slot) {
        if (!(stack.getItem() instanceof ItemArmor)) return null;
        ModelBiped usual = new ModelBiped(slot == EquipmentSlot.LEGS ? 0.5F : 1);
        ModelBiped model = ForgeHooksClient.getArmorModel(dummy(), stack, slot(slot), usual);
        return model == null ? usual : model;
    }

    public static ResourceLocation armorTexture(ItemStack stack, EquipmentSlot slot, boolean overlay) {
        if (!(stack.getItem() instanceof ItemArmor armor) || overlay && !armor.hasOverlay(stack)) return null;
        String name = armor.getArmorMaterial().getName(), type = overlay ? "overlay" : null;
        int at = name.indexOf(':');
        String usual = String.format("%s:textures/models/armor/%s_layer_%d%s.png", at < 0 ? "minecraft" : name.substring(0, at), name.substring(at + 1), slot == EquipmentSlot.LEGS ? 2 : 1, overlay ? "_overlay" : "");
        return new ResourceLocation(ForgeHooksClient.getArmorTexture(dummy(), stack, usual, slot(slot), type));
    }

    public static int armorColor(ItemStack stack) {
        int color = stack.getItem() instanceof ItemArmor armor ? armor.getColor(stack) : -1;
        return color == -1 ? 0xFFFFFF : color;
    }

    private VC() {}
}
