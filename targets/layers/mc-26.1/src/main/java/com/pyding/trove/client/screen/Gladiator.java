package com.pyding.trove.client.screen;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.loot.GearKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.pyding.trove.client.screen.ArenaPose.*;

public final class Gladiator extends RemotePlayer {
    static final int SKINS = 8;

    private static final int DRAW_TICKS = 20;
    @Nullable
    public static EntityRendererProvider.Context context;

    final ArenaFight.Style style;
    final ArenaPose pose = new ArenaPose();
    final Identifier skin;
    final Vector3f bladeBase = new Vector3f(), bladeTip = new Vector3f();
    final boolean armed;
    private final int number;
    @Nullable
    private final EquipmentSlot armor;
    @Nullable
    private final String accessory;
    private final ItemStack gear;
    private final PlayerSkin playerSkin;
    private ItemStack using = ItemStack.EMPTY;
    private float drawn;

    Gladiator(ClientLevel level, ItemStack reward, int id) {
        super(level, new GameProfile(new UUID(0x7470726F7665L, id), "Gladiator"));
        number = id;
        gear = reward.copyWithCount(1);
        skin = TroveOfWonders.id("textures/entity/gladiator_" + id % SKINS + ".png");
        playerSkin = new PlayerSkin(new ClientAsset.ResourceTexture(skin, skin), null, null, PlayerModelType.WIDE, true);
        GearKind kind = GearKind.of(gear);
        style = kind == GearKind.RANGED ? ArenaFight.Style.RANGED : kind == GearKind.SHIELD ? ArenaFight.Style.SHIELD : ArenaFight.Style.MELEE;
        armor = kind == GearKind.ARMOR ? GearKind.armorSlot(gear) : null;
        String slot = GearKind.accessorySlot(gear);
        accessory = kind == GearKind.ACCESSORY || kind == null ? slot == null ? "charm" : slot : null;
        armed = kind == GearKind.MELEE || kind == GearKind.RANGED;
        if (gear.getItem() instanceof CrossbowItem) gear.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(new ItemStackTemplate(Items.ARROW)));
        setItemSlot(EquipmentSlot.MAINHAND, armed ? gear : new ItemStack(Items.IRON_SWORD));
        if (kind == GearKind.SHIELD) setItemSlot(EquipmentSlot.OFFHAND, gear);
        if (armor != null) setItemSlot(armor, gear);
    }

    static List<Gladiator> team(ClientLevel level, List<ItemStack> items) {
        List<Gladiator> team = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) team.add(new Gladiator(level, items.get(i), i));
        return team;
    }

    boolean wearsHelmet() {
        return armor == EquipmentSlot.HEAD || accessory != null && isHead(accessory);
    }

    private static boolean isHead(String slot) {
        return slot.contains("head") || slot.contains("hat") || slot.contains("face") || slot.contains("earring") || slot.contains("ear");
    }

    void update(ArenaFight.Frame frame, float time, float phase, float intro) {
        pose.update(frame, style, time, phase, intro, number);
        if (wearsHelmet()) pose.headless = false;
        hurtTime = frame.hurt() > 0 ? 5 : 0;
        tickCount = (int) (time * 20) + 100;
        using = ItemStack.EMPTY;
        drawn = 0;
        if (style == ArenaFight.Style.RANGED && frame.state() == ArenaFight.State.WINDUP && frame.move() == ArenaFight.Move.SHOOT) {
            using = getMainHandItem();
            drawn = Mth.clamp((time - frame.start()) / frame.length() * 1.2F, 0, 1);
        } else if (style == ArenaFight.Style.SHIELD && frame.state() == ArenaFight.State.BLOCK) {
            using = getOffhandItem();
        }
    }

    @Override
    public ItemStack getUseItem() {
        return using == null ? ItemStack.EMPTY : using;
    }

    @Override
    public boolean isUsingItem() {
        return !getUseItem().isEmpty();
    }

    @Override
    public int getUseItemRemainingTicks() {
        return isUsingItem() ? using.getUseDuration(this) - (int) (drawn * DRAW_TICKS) : 0;
    }

    @Override
    public int getTicksUsingItem() {
        return (int) (drawn * DRAW_TICKS);
    }

    @Override
    public PlayerSkin getSkin() {
        return playerSkin;
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return false;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return false;
    }

    static void draw(Mob mob, float partialTick, PoseStack pose) {
        show(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob), mob, partialTick, pose);
    }

    private static <T extends net.minecraft.world.entity.LivingEntity, S extends net.minecraft.client.renderer.entity.state.EntityRenderState> void show(EntityRenderer<? super T, S> renderer, T entity, float partialTick, PoseStack pose) {
        S state = renderer.createRenderState(entity, partialTick);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.nameTag = null;
        renderer.submit(state, pose, nodes(), new CameraRenderState());
    }

    private static SubmitNodeCollector nodes() {
        return Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher().getSubmitNodeStorage();
    }

    static void flush() {
        Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
    }

    private static final class State extends AvatarRenderState {
        Gladiator gladiator;
    }

    static final class Renderer extends AvatarRenderer<AbstractClientPlayer> {
        private final Body body;

        private Renderer(EntityRendererProvider.Context context) {
            super(context, false);
            body = new Body(context.bakeLayer(ModelLayers.PLAYER));
            model = body;
            layers.removeIf(layer -> layer instanceof HumanoidArmorLayer);
            addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> (PlayerModel) new Body(part)), context.getEquipmentRenderer()));
            addLayer(new AccessoryLayer(this));
        }

        static Renderer create() {
            return new Renderer(context);
        }

        void render(Gladiator gladiator, PoseStack pose) {
            show(this, gladiator, 0, pose);
        }

        void plain(Gladiator gladiator, float yaw, PoseStack pose, MultiBufferSource buffers) {
            turn(gladiator, yaw, pose);
            pose.scale(-0.9375F, -0.9375F, 0.9375F);
            pose.translate(0, -1.501F, 0);
            body.pose(gladiator);
            int overlay = OverlayTexture.pack(0, OverlayTexture.v(gladiator.hurtTime > 0));
            body.renderToBuffer(pose, buffers.getBuffer(RenderTypes.entityCutout(gladiator.skin)), LightCoordsUtil.FULL_BRIGHT, overlay, -1);
        }

        @Override
        public AvatarRenderState createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(AbstractClientPlayer entity, AvatarRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            ((State) state).gladiator = (Gladiator) entity;
        }

        private static void turn(Gladiator gladiator, float yaw, PoseStack pose) {
            ArenaPose p = gladiator.pose;
            pose.translate(0, -p.get(DROP), 0);
            pose.mulPose(Axis.YP.rotation(yaw + Mth.PI + p.get(SPIN)));
            pose.mulPose(Axis.XP.rotation(p.get(TILT)));
            pose.mulPose(Axis.ZP.rotation(p.get(SIDE)));
            if (p.get(TUMBLE) == 0) return;
            pose.translate(0, 0.8F, 0);
            pose.mulPose(Axis.XP.rotation(-p.get(TUMBLE)));
            pose.translate(0, -0.8F, 0);
        }

        @Override
        protected void setupRotations(AvatarRenderState state, PoseStack pose, float yaw, float scale) {
            turn(((State) state).gladiator, yaw * Mth.DEG_TO_RAD, pose);
        }

        @Override
        protected boolean shouldShowName(AbstractClientPlayer entity, double distance) {
            return false;
        }
    }

    private static final class Body extends PlayerModel {
        private final Matrix3f torso = new Matrix3f();
        private final Vector3f offset = new Vector3f();
        private Gladiator current;

        Body(ModelPart root) {
            super(root, false);
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            pose(((State) state).gladiator);
        }

        private void pose(Gladiator gladiator) {
            current = gladiator;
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
            part.setPos(x, y, z);
            part.setRotation(xRot, yRot, zRot);
        }

        @Override
        public void translateToHand(AvatarRenderState state, HumanoidArm side, PoseStack pose) {
            super.translateToHand(state, side, pose);
            if (side != HumanoidArm.RIGHT || current == null) return;
            pose.translate(0, 0.625F, 0);
            pose.mulPose(Axis.XP.rotation(current.pose.get(WRIST)));
            pose.last().pose().transformPosition(0, 0, -0.35F, current.bladeBase);
            pose.last().pose().transformPosition(0, -0.1F, -1.15F, current.bladeTip);
            pose.translate(0, -0.625F, 0);
        }
    }

    private static final class AccessoryLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
        AccessoryLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector buffers, int light, AvatarRenderState state, float headYaw, float headPitch) {
            Gladiator gladiator = ((State) state).gladiator;
            String slot = gladiator.accessory;
            if (slot == null || isHead(slot) && gladiator.pose.headless) return;
            PlayerModel model = getParentModel();
            if (slot.contains("ear")) {
                attach(pose, buffers, gladiator, model.head, 0.27F, -0.05F, 0, 90, 0.34F);
                attach(pose, buffers, gladiator, model.head, -0.27F, -0.05F, 0, -90, 0.34F);
            } else if (slot.contains("face")) {
                attach(pose, buffers, gladiator, model.head, 0, -0.22F, -0.28F, 0, 0.5F);
            } else if (isHead(slot)) {
                attach(pose, buffers, gladiator, model.head, 0, -0.62F, 0, 0, 0.65F);
            } else if (slot.contains("ring") || slot.contains("hand") || slot.contains("bracelet") || slot.contains("glove") || slot.contains("arm")) {
                attach(pose, buffers, gladiator, model.leftArm, 0.08F, 0.58F, -0.16F, 0, 0.42F);
                attach(pose, buffers, gladiator, model.leftArm, 0.24F, 0.58F, 0, 90, 0.42F);
            } else if (slot.contains("belt") || slot.contains("waist")) {
                attach(pose, buffers, gladiator, model.body, 0, 0.64F, -0.16F, 0, 0.5F);
            } else if (slot.contains("back") || slot.contains("cape") || slot.contains("wing") || slot.contains("spellbook")) {
                attach(pose, buffers, gladiator, model.body, 0, 0.32F, 0.18F, 180, 0.65F);
            } else if (slot.contains("feet") || slot.contains("shoe") || slot.contains("anklet")) {
                attach(pose, buffers, gladiator, model.rightLeg, 0, 0.58F, -0.16F, 0, 0.4F);
                attach(pose, buffers, gladiator, model.leftLeg, 0, 0.58F, -0.16F, 0, 0.4F);
            } else {
                attach(pose, buffers, gladiator, model.body, 0, slot.contains("necklace") ? 0.2F : 0.28F, -0.16F, 0, 0.5F);
            }
        }

        private static void attach(PoseStack pose, SubmitNodeCollector buffers, Gladiator gladiator, ModelPart part, float x, float y, float z, float turn, float size) {
            pose.pushPose();
            part.translateAndRotate(pose);
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(turn == 0 || turn == 180 ? turn : -turn));
            pose.scale(size, -size, -size);
            ItemStackRenderState item = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, gladiator.gear, ItemDisplayContext.GUI, gladiator.level(), null, 0);
            item.submit(pose, buffers, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
