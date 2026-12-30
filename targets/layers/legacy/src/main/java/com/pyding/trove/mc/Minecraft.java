package com.pyding.trove.mc;

import com.pyding.trove.old.SpriteNames;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.GuiGraphics;
import com.pyding.trove.shim.Poses;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.function.Function;

public final class Minecraft {
    public static final boolean ON_OSX = false;
    private static final Minecraft INSTANCE = new Minecraft();
    public final Font font = new Font();
    private final Window window = new Window();
    private final Textures textures = new Textures();
    private final Sounds sounds = new Sounds();
    private final ItemRenderer items = new ItemRenderer();

    public static final class Textures {
        public Textures getTexture(ResourceLocation texture) {
            return this;
        }

        public void setFilter(boolean blur, boolean mipmap) {}
    }

    public static final class Sounds {
        public void play(SimpleSoundInstance sound) {
            VC.playUi(sound.sound(), sound.pitch(), sound.volume());
        }
    }

    public static final class ItemRenderer {
        public void renderStatic(ItemStack stack, TransformType type, int light, int overlay, PoseStack pose, MultiBufferSource buffers) {
            if (stack.isEmpty()) return;
            ((MultiBufferSource.BufferSource) buffers).endBatch();
            Poses.gl(pose, () -> {
                GL11.glScalef(1 / 16F, -1 / 16F, 1 / 16F);
                GL11.glTranslatef(-8, -8, -VC.ITEM_DEPTH);
                VC.item(stack.raw());
            });
            GuiGraphics.afterItem();
        }
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    public Window getWindow() {
        return window;
    }

    public Textures getTextureManager() {
        return textures;
    }

    public Sounds getSoundManager() {
        return sounds;
    }

    public ItemRenderer getItemRenderer() {
        return items;
    }

    public float getFrameTime() {
        return VC.partialTick();
    }

    public void setScreen(Screen screen) {
        VC.mc().displayGuiScreen(screen);
    }

    public Function<ResourceLocation, TextureAtlasSprite> getTextureAtlas(ResourceLocation atlas) {
        return SpriteNames::sprite;
    }
}
