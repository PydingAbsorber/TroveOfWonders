package com.pyding.trove.client.screen;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.loot.GearKind;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.Items;
import com.pyding.trove.mc.Minecraft;
import com.pyding.trove.mc.Mth;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.OverlayTexture;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.RenderType;
import com.pyding.trove.mc.TransformType;
import com.pyding.trove.mc.VertexConsumer;
import com.pyding.trove.old.Gl;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.GuiGraphics;
import com.pyding.trove.shim.Lists;
import com.pyding.trove.shim.Maths;
import com.pyding.trove.shim.Poses;
import com.pyding.trove.shim.RenderSystem;
import com.pyding.trove.shim.math.Matrix3f;
import com.pyding.trove.shim.math.Vector3f;
import com.pyding.trove.shim.model.CubeListBuilder;
import com.pyding.trove.shim.model.LayerDefinition;
import com.pyding.trove.shim.model.MeshDefinition;
import com.pyding.trove.shim.model.ModelPart;
import com.pyding.trove.shim.model.PartDefinition;
import com.pyding.trove.shim.model.PartPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

import static com.pyding.trove.client.screen.ArenaPose.*;

final class Gladiator {
    static final int SKINS = 8;
    private static final int DRAW_TICKS = 20;
    final ArenaFight.Style style;
    final ArenaPose pose = new ArenaPose();
    final ResourceLocation skin;
    final Vector3f bladeBase = new Vector3f(), bladeTip = new Vector3f();
    final boolean armed;
    private final int number;
    private final EquipmentSlot armor;
    private final String accessory;
    private final ItemStack gear, main, off;
    private int drawn = -1;
    private boolean blocking, hurt;

    Gladiator(ItemStack reward, int id) {
        number = id;
        gear = Lists.copy(reward, 1);
        skin = TroveOfWonders.id("textures/entity/gladiator_" + id % SKINS + ".png");
        GearKind kind = GearKind.of(gear);
        style = kind == GearKind.RANGED ? ArenaFight.Style.RANGED : kind == GearKind.SHIELD ? ArenaFight.Style.SHIELD : ArenaFight.Style.MELEE;
        armor = kind == GearKind.ARMOR ? GearKind.armorSlot(gear) : null;
        String slot = GearKind.accessorySlot(gear);
        accessory = kind == GearKind.ACCESSORY || kind == null ? slot == null ? "charm" : slot : null;
        armed = kind == GearKind.MELEE || kind == GearKind.RANGED;
        main = armed ? gear : new ItemStack(Items.IRON_SWORD);
        off = kind == GearKind.SHIELD ? gear : ItemStack.EMPTY;
    }

    static List<Gladiator> team(List<ItemStack> items) {
        List<Gladiator> team = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) team.add(new Gladiator(items.get(i), i));
        return team;
    }

    boolean wearsHelmet() {
        return armor == EquipmentSlot.HEAD || accessory != null && isHead(accessory);
    }

    private static boolean isHead(String slot) {
        return slot.contains("head") || slot.contains("hat") || slot.contains("face") || slot.contains("ear");
    }

    void update(ArenaFight.Frame frame, float time, float phase, float intro) {
        pose.update(frame, style, time, phase, intro, number);
        if (wearsHelmet()) pose.headless = false;
        hurt = frame.hurt() > 0;
        boolean drawing = style == ArenaFight.Style.RANGED && frame.state() == ArenaFight.State.WINDUP && frame.move() == ArenaFight.Move.SHOOT;
        drawn = drawing ? (int) (Mth.clamp((time - frame.start()) / frame.length() * 1.2F, 0, 1) * DRAW_TICKS) : -1;
        blocking = style == ArenaFight.Style.SHIELD && frame.state() == ArenaFight.State.BLOCK;
    }

    static final class Renderer {
        private final Matrix3f torso = new Matrix3f();
        private final Vector3f offset = new Vector3f();
        private final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg;
        private final ModelPart[] parts;

        private Renderer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
            root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.ZERO);
            root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4), PartPose.ZERO);
            root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1, -2, -2, 4, 12, 4), PartPose.ZERO);
            root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.ZERO);
            root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2, 0, -2, 4, 12, 4), PartPose.ZERO);
            ModelPart model = LayerDefinition.create(mesh, 64, 64).bakeRoot();
            head = model.getChild("head");
            body = model.getChild("body");
            rightArm = model.getChild("right_arm");
            leftArm = model.getChild("left_arm");
            rightLeg = model.getChild("right_leg");
            leftLeg = model.getChild("left_leg");
            parts = new ModelPart[]{head, body, rightArm, leftArm, rightLeg, leftLeg};
        }

        static Renderer create() {
            return new Renderer();
        }

        void render(Gladiator gladiator, float degrees, float partialTick, PoseStack pose, MultiBufferSource.BufferSource buffers, int light) {
            pose.pushPose();
            plain(gladiator, degrees * Maths.DEG_TO_RAD, pose, buffers);
            buffers.endBatch();
            armor(gladiator, pose);
            hand(gladiator, pose, false);
            hand(gladiator, pose, true);
            accessory(gladiator, pose, buffers);
            pose.popPose();
        }

        void plain(Gladiator gladiator, float yaw, PoseStack pose, MultiBufferSource buffers) {
            turn(gladiator, yaw, pose);
            pose.scale(-0.9375F, -0.9375F, 0.9375F);
            pose.translate(0, -1.501F, 0);
            pose(gladiator);
            int overlay = OverlayTexture.pack(0, OverlayTexture.v(gladiator.hurt));
            VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(gladiator.skin));
            for (ModelPart part : parts) part.render(pose, out, GuiGraphics.FULL_BRIGHT, overlay);
        }

        private static void turn(Gladiator gladiator, float yaw, PoseStack pose) {
            ArenaPose p = gladiator.pose;
            pose.translate(0, -p.get(DROP), 0);
            pose.mulPose(com.pyding.trove.mc.Vector3f.YP.rotation(yaw + Maths.PI + p.get(SPIN)));
            pose.mulPose(com.pyding.trove.mc.Vector3f.XP.rotation(p.get(TILT)));
            pose.mulPose(com.pyding.trove.mc.Vector3f.ZP.rotation(p.get(SIDE)));
            if (p.get(TUMBLE) == 0) return;
            pose.translate(0, 0.8F, 0);
            pose.mulPose(com.pyding.trove.mc.Vector3f.XP.rotation(-p.get(TUMBLE)));
            pose.translate(0, -0.8F, 0);
        }

        private void pose(Gladiator gladiator) {
            ArenaPose p = gladiator.pose;
            float lean = p.get(LEAN), twist = p.get(TWIST);
            torso.rotationZYX(0, twist, lean);
            torso.transform(offset.set(0, 12, 0));
            float x = -offset.x, y = 12 - offset.y, z = -offset.z;
            place(body, x, y, z, lean, twist, 0);
            place(head, x, y, z, p.get(HEAD_X), p.get(HEAD_Y), 0);
            torso.transform(offset.set(-5, 2, 0));
            place(rightArm, x + offset.x, y + offset.y, z + offset.z, p.get(RIGHT_X), p.get(RIGHT_Y) + twist * 0.4F, p.get(RIGHT_Z));
            torso.transform(offset.set(5, 2, 0));
            place(leftArm, x + offset.x, y + offset.y, z + offset.z, p.get(LEFT_X), p.get(LEFT_Y) + twist * 0.4F, p.get(LEFT_Z));
            place(rightLeg, -1.9F, 12, 0, p.get(RIGHT_LEG), 0, p.get(SPREAD));
            place(leftLeg, 1.9F, 12, 0, p.get(LEFT_LEG), 0, -p.get(SPREAD));
            head.visible = !p.headless;
        }

        private static void place(ModelPart part, float x, float y, float z, float xRot, float yRot, float zRot) {
            part.x = x;
            part.y = y;
            part.z = z;
            part.xRot = xRot;
            part.yRot = yRot;
            part.zRot = zRot;
        }

        private void armor(Gladiator gladiator, PoseStack pose) {
            if (gladiator.armor == null) return;
            net.minecraft.item.ItemStack stack = gladiator.gear.raw();
            ModelBiped model = VC.armorModel(stack, gladiator.armor);
            if (model == null) return;
            copy(model.bipedHead, head);
            copy(model.bipedHeadwear, head);
            copy(model.bipedBody, body);
            copy(model.bipedRightArm, rightArm);
            copy(model.bipedLeftArm, leftArm);
            copy(model.bipedRightLeg, rightLeg);
            copy(model.bipedLeftLeg, leftLeg);
            ModelRenderer[] shown = switch (gladiator.armor) {
                case HEAD -> new ModelRenderer[]{model.bipedHead, model.bipedHeadwear};
                case CHEST -> new ModelRenderer[]{model.bipedBody, model.bipedRightArm, model.bipedLeftArm};
                case LEGS -> new ModelRenderer[]{model.bipedBody, model.bipedRightLeg, model.bipedLeftLeg};
                default -> new ModelRenderer[]{model.bipedRightLeg, model.bipedLeftLeg};
            };
            for (boolean overlay : new boolean[]{false, true}) {
                ResourceLocation texture = VC.armorTexture(stack, gladiator.armor, overlay);
                if (texture == null) continue;
                Poses.gl(pose, () -> {
                    Gl.bind(texture);
                    RenderSystem.glLighting();
                    Gl.texture(true);
                    Gl.alpha(true, 0.1F);
                    Gl.blend(false);
                    Gl.cull(false);
                    int rgb = overlay ? 0xFFFFFF : VC.armorColor(stack);
                    Gl.color((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
                    for (ModelRenderer part : shown) {
                        part.showModel = true;
                        part.isHidden = false;
                        part.render(1 / 16F);
                    }
                });
                GuiGraphics.afterItem();
            }
        }

        private static void copy(ModelRenderer to, ModelPart from) {
            to.rotationPointX = from.x;
            to.rotationPointY = from.y;
            to.rotationPointZ = from.z;
            to.rotateAngleX = from.xRot;
            to.rotateAngleY = from.yRot;
            to.rotateAngleZ = from.zRot;
        }

        private void hand(Gladiator gladiator, PoseStack pose, boolean left) {
            ItemStack stack = left ? gladiator.off : gladiator.main;
            pose.pushPose();
            (left ? leftArm : rightArm).translateAndRotate(pose);
            if (!left) {
                pose.translate(0, 0.625F, 0);
                pose.mulPose(com.pyding.trove.mc.Vector3f.XP.rotation(gladiator.pose.get(WRIST)));
                Poses.of(pose).transformPosition(0, 0, -0.35F, gladiator.bladeBase);
                Poses.of(pose).transformPosition(0, -0.1F, -1.15F, gladiator.bladeTip);
                pose.translate(0, -0.625F, 0);
            }
            if (!stack.isEmpty()) {
                Poses.gl(pose, () -> {
                    RenderSystem.glLighting();
                    VC.held(stack.raw(), left, left ? -1 : gladiator.drawn, left && gladiator.blocking);
                });
                GuiGraphics.afterItem();
            }
            pose.popPose();
        }

        private void accessory(Gladiator gladiator, PoseStack pose, MultiBufferSource buffers) {
            String slot = gladiator.accessory;
            if (slot == null || isHead(slot) && gladiator.pose.headless) return;
            if (slot.contains("ear")) {
                attach(pose, buffers, gladiator, head, 0.27F, -0.05F, 0, 90, 0.34F);
                attach(pose, buffers, gladiator, head, -0.27F, -0.05F, 0, -90, 0.34F);
            } else if (isHead(slot)) {
                attach(pose, buffers, gladiator, head, 0, -0.62F, 0, 0, 0.65F);
            } else if (slot.contains("ring") || slot.contains("hand") || slot.contains("bracelet") || slot.contains("glove") || slot.contains("arm")) {
                attach(pose, buffers, gladiator, leftArm, 0.08F, 0.58F, -0.16F, 0, 0.42F);
                attach(pose, buffers, gladiator, leftArm, 0.24F, 0.58F, 0, 90, 0.42F);
            } else if (slot.contains("belt")) {
                attach(pose, buffers, gladiator, body, 0, 0.64F, -0.16F, 0, 0.5F);
            } else if (slot.contains("back") || slot.contains("wing")) {
                attach(pose, buffers, gladiator, body, 0, 0.32F, 0.18F, 180, 0.65F);
            } else {
                attach(pose, buffers, gladiator, body, 0, slot.contains("amulet") ? 0.2F : 0.28F, -0.16F, 0, 0.5F);
            }
        }

        private static void attach(PoseStack pose, MultiBufferSource buffers, Gladiator gladiator, ModelPart part, float x, float y, float z, float turn, float size) {
            pose.pushPose();
            part.translateAndRotate(pose);
            pose.translate(x, y, z);
            pose.mulPose(com.pyding.trove.mc.Vector3f.YP.rotationDegrees(turn == 0 || turn == 180 ? turn : -turn));
            pose.scale(size, -size, -size);
            Minecraft.getInstance().getItemRenderer().renderStatic(gladiator.gear, TransformType.GUI, GuiGraphics.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers);
            pose.popPose();
        }
    }
}
