package com.pyding.trove.old;

import com.mojang.authlib.GameProfile;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.SoundEvent;
import com.pyding.trove.mc.TextureAtlasSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.UUID;

public final class VC {
    public static final ResourceLocation ATLAS = TextureMap.locationBlocksTexture;
    public static final float ITEM_DEPTH = 150;
    public static final ResourceLocation[] CROWD = {villager("farmer"), villager("librarian"), villager("priest"), villager("smith"), villager("butcher")};
    public static final boolean CROWD_ARMS = false;
    private static final int BOW_TICKS = 72000;
    private static EntityOtherPlayerMP dummy;

    private record Ui(ResourceLocation sound, float pitch, float volume) implements ISound {
        @Override
        public ResourceLocation getPositionedSoundLocation() {
            return sound;
        }

        @Override
        public boolean canRepeat() {
            return false;
        }

        @Override
        public int getRepeatDelay() {
            return 0;
        }

        @Override
        public float getVolume() {
            return volume;
        }

        @Override
        public float getPitch() {
            return pitch;
        }

        @Override
        public float getXPosF() {
            return 0;
        }

        @Override
        public float getYPosF() {
            return 0;
        }

        @Override
        public float getZPosF() {
            return 0;
        }

        @Override
        public AttenuationType getAttenuationType() {
            return AttenuationType.NONE;
        }
    }

    private static ResourceLocation villager(String name) {
        return new ResourceLocation("textures/entity/villager/" + name + ".png");
    }

    private static EntityOtherPlayerMP dummy() {
        if (dummy == null || dummy.worldObj != mc().theWorld) dummy = new EntityOtherPlayerMP(mc().theWorld, new GameProfile(new UUID(0, 1), "gladiator"));
        return dummy;
    }

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public static EntityPlayer player() {
        return mc().thePlayer;
    }

    public static boolean connected() {
        return mc().getNetHandler() != null;
    }

    public static void onClient(Runnable task) {
        mc().func_152344_a(task);
    }

    public static int countItem(Item item) {
        int count = 0;
        if (player() != null) for (int i = 0; i < player().inventory.getSizeInventory(); i++) {
            ItemStack stack = player().inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) count += stack.stackSize;
        }
        return count;
    }

    public static int guiScale() {
        return new ScaledResolution(mc(), mc().displayWidth, mc().displayHeight).getScaleFactor();
    }

    public static float partialTick() {
        return 1;
    }

    public static FontRenderer font() {
        return mc().fontRenderer;
    }

    public static void text(String text, float x, float y, int argb, boolean shadow) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0);
        font().drawString(text, 0, 0, argb, shadow);
        GL11.glPopMatrix();
    }

    public static void playUi(SoundEvent sound, float pitch, float volume) {
        mc().getSoundHandler().playSound(new Ui(new ResourceLocation(V.soundName(sound)), pitch, volume));
    }

    public static TextureAtlasSprite sprite(String namespace, String name) {
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = mc().getTextureMapBlocks().getAtlasSprite(namespace.equals("minecraft") ? name : namespace + ":" + name);
        if (sprite.getIconName().contains("missing")) com.pyding.trove.TroveOfWonders.LOGGER.warn("Missing scene texture {}:{}", namespace, name);
        return new TextureAtlasSprite(sprite.getMinU(), sprite.getMinV(), sprite.getMaxU(), sprite.getMaxV());
    }

    public static void item(ItemStack stack) {
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        Gl.depth(true);
        RenderItem.getInstance().zLevel = 100;
        RenderItem.getInstance().renderItemAndEffectIntoGUI(font(), mc().getTextureManager(), stack, 0, 0);
        RenderItem.getInstance().zLevel = 0;
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
    }

    public static void held(ItemStack stack, boolean left, int drawn, boolean blocking) {
        EntityOtherPlayerMP holder = dummy();
        if (drawn >= 0) holder.setItemInUse(stack, BOW_TICKS - drawn);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        if (left) GL11.glScalef(-1, 1, 1);
        GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
        if (drawn >= 0) {
            GL11.glTranslatef(0, 0.125F, 0.3125F);
            GL11.glRotatef(-20, 0, 1, 0);
            GL11.glScalef(0.625F, -0.625F, 0.625F);
            GL11.glRotatef(-100, 1, 0, 0);
            GL11.glRotatef(45, 0, 1, 0);
        } else if (stack.getItem().isFull3D()) {
            GL11.glTranslatef(0, 0.1875F, 0);
            GL11.glScalef(0.625F, -0.625F, 0.625F);
            GL11.glRotatef(-100, 1, 0, 0);
            GL11.glRotatef(45, 0, 1, 0);
        } else {
            GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
            GL11.glScalef(0.375F, 0.375F, 0.375F);
            GL11.glRotatef(60, 0, 0, 1);
            GL11.glRotatef(-90, 1, 0, 0);
            GL11.glRotatef(20, 0, 0, 1);
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        RenderManager.instance.itemRenderer.renderItem(holder, stack, 0);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        holder.clearItemInUse();
    }

    private static int slot(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            default -> 3;
        };
    }

    public static ModelBiped armorModel(ItemStack stack, EquipmentSlot slot) {
        if (!(stack.getItem() instanceof ItemArmor)) return null;
        ModelBiped usual = new ModelBiped(slot == EquipmentSlot.LEGS ? 0.5F : 1);
        ModelBiped model = ForgeHooksClient.getArmorModel(dummy(), stack, slot(slot), usual);
        return model == null ? usual : model;
    }

    public static ResourceLocation armorTexture(ItemStack stack, EquipmentSlot slot, boolean overlay) {
        if (!(stack.getItem() instanceof ItemArmor armor) || overlay && armor.getColor(stack) == -1) return null;
        return RenderBiped.getArmorResource(dummy(), stack, slot(slot), overlay ? "overlay" : null);
    }

    public static int armorColor(ItemStack stack) {
        int color = stack.getItem() instanceof ItemArmor armor ? armor.getColor(stack) : -1;
        return color == -1 ? 0xFFFFFF : color;
    }

    private VC() {}
}
