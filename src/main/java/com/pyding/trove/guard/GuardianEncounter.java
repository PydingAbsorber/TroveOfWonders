package com.pyding.trove.guard;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.ChestType;
import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GuardianEncounter {
    public static final String GUARD_TAG = "trove_of_wonders:guards_chest";
    private static final int MISSING_LIMIT = 15;
    private static final int RECALL_SECONDS = 60;

    private static final double KEY_RANGE = 24;
    private static final Item[] HELMETS = {Items.IRON_HELMET, Items.CHAINMAIL_HELMET, Items.GOLDEN_HELMET};
    private static final Item[] WEAPONS = {Items.IRON_SWORD, Items.IRON_AXE, Items.GOLDEN_SWORD, Items.STONE_AXE};

    private enum State {NONE, DORMANT, FIGHTING, CLEARED}

    private final TroveChestBlockEntity chest;
    private State state = State.NONE;
    private int radius = 8;
    private int total;
    private boolean bonus;
    private int seconds;
    private final Map<UUID, Integer> alive = new HashMap<>();
    @Nullable
    private ServerBossEvent bossBar;

    public GuardianEncounter(TroveChestBlockEntity chest) {
        this.chest = chest;
    }

    public void arm(int radius) {
        this.radius = radius;
        this.state = State.DORMANT;
        this.bonus = true;
        chest.setChanged();
    }

    public boolean takeBonus() {
        boolean first = bonus;
        bonus = false;
        return first;
    }

    public boolean isCleared() {
        return state == State.NONE || state == State.CLEARED;
    }

    public void tick(ServerLevel level) {
        if (isCleared()) return;
        if (state == State.DORMANT) {
            if (level.getGameTime() % 10 == 0) {
                for (ServerPlayer player : level.players()) {
                    if (player.gameMode.isSurvival() && player.isAlive() && inRoom(player)) {
                        begin(level, player);
                        break;
                    }
                }
            }
        } else if (level.getGameTime() % 20 == 0) {
            boolean recall = ++seconds % RECALL_SECONDS == 0;
            for (UUID id : alive.keySet()) {
                if (!(level.getEntity(id) instanceof Mob mob) || !mob.isAlive()) continue;
                if (!mob.hasGlowingTag()) mob.setGlowingTag(true);
                if (recall && isLost(level, mob)) recall(level, mob);
            }
            if (level.players().stream().noneMatch(p -> p.isAlive() && !p.isSpectator() && inRoom(p))) {
                updateBar(level);
                return;
            }
            alive.entrySet().removeIf(e -> {
                Entity entity = level.getEntity(e.getKey());
                e.setValue(entity != null && entity.isAlive() ? 0 : e.getValue() + 1);
                return e.getValue() > MISSING_LIMIT;
            });
            if (alive.isEmpty()) clear(level, chest.getBlockPos().getCenter().add(0, 0.8, 0));
            else updateBar(level);
        }
    }

    private boolean inRoom(Entity entity) {
        Vec3 d = entity.position().subtract(chest.getBlockPos().getCenter());
        return d.horizontalDistanceSqr() <= radius * radius && d.y > -4 && d.y < 8;
    }

    private boolean isLost(ServerLevel level, Mob mob) {
        if (!inRoom(mob)) return true;
        Vec3 eye = chest.getBlockPos().getCenter().add(0, 1.2, 0);
        boolean hidden = level.clip(new ClipContext(eye, mob.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() != HitResult.Type.MISS;
        return hidden && level.players().stream().noneMatch(p -> p.isAlive() && !p.isSpectator() && inRoom(p) && mob.hasLineOfSight(p));
    }

    private void recall(ServerLevel level, Mob mob) {
        Vec3 pos = findSpot(level, mob, level.random);
        level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(0.5), mob.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
        mob.stopRiding();
        mob.getNavigation().stop();
        mob.setDeltaMovement(Vec3.ZERO);
        mob.resetFallDistance();
        mob.teleportTo(pos.x, pos.y, pos.z);
        level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + mob.getBbHeight() / 2, pos.z, 30, 0.3, 0.5, 0.3, 0.3);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 1);
        Player target = level.getNearestPlayer(mob, radius * 2);
        if (target != null && mob.canAttack(target)) mob.setTarget(target);
    }

    private void begin(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        int min = TroveConfig.MOBS_MIN.get();
        int count = min + random.nextInt(Math.max(0, TroveConfig.MOBS_MAX.get() - min) + 1);
        state = State.FIGHTING;
        seconds = 0;
        alive.clear();
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            for (EntityType<?> type : GuardianList.roll(chest.chestType(), count, random)) spawn(level, type, player, random);
        }
        total = alive.size();
        chest.setChanged();
        if (alive.isEmpty()) {
            clear(level, chest.getBlockPos().getCenter().add(0, 0.8, 0));
            return;
        }
        level.playSound(null, chest.getBlockPos(), SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.8F);
        player.displayClientMessage(Component.translatable("message.trove_of_wonders.guardians").withStyle(ChatFormatting.RED), true);
        updateBar(level);
    }

    private void spawn(ServerLevel level, EntityType<?> type, ServerPlayer target, RandomSource random) {
        try {
            if (!(type.create(level) instanceof Mob mob)) return;
            Vec3 pos = findSpot(level, mob, random);
            mob.moveTo(pos.x, pos.y, pos.z, random.nextFloat() * 360, 0);
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null);
            mob.setPersistenceRequired();
            mob.getPersistentData().put(GUARD_TAG, NbtUtils.writeBlockPos(chest.getBlockPos()));
            mob.setTarget(target);
            mob.setGlowingTag(true);
            if (chest.chestType() == ChestType.CASINO) mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
            if (chest.chestType() == ChestType.WEAPON) equipGladiator(mob, random);
            if (!level.addFreshEntity(mob)) return;
            alive.put(mob.getUUID(), 0);
            level.sendParticles(ParticleTypes.POOF, pos.x, pos.y + mob.getBbHeight() / 2, pos.z, 15, 0.3, 0.5, 0.3, 0.05);
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.error("Could not spawn guardian {}", EntityType.getKey(type), e);
        }
    }

    private static void equipGladiator(Mob mob, RandomSource random) {
        if (!(mob instanceof Zombie) && !(mob instanceof AbstractSkeleton)) return;
        if (mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) equip(mob, EquipmentSlot.HEAD, HELMETS[random.nextInt(HELMETS.length)]);
        if (mob instanceof Zombie && mob.getMainHandItem().isEmpty()) equip(mob, EquipmentSlot.MAINHAND, WEAPONS[random.nextInt(WEAPONS.length)]);
    }

    private static void equip(Mob mob, EquipmentSlot slot, Item item) {
        mob.setItemSlot(slot, new ItemStack(item));
        mob.setDropChance(slot, 0);
    }

    private Vec3 findSpot(ServerLevel level, Mob mob, RandomSource random) {
        BlockPos center = chest.getBlockPos();
        Vec3 eye = center.getCenter().add(0, 1.2, 0);
        for (int attempt = 0; attempt < 60; attempt++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double distance = 2.5 + random.nextDouble() * Math.max(1, radius - 3.5);
            BlockPos.MutableBlockPos pos = BlockPos.containing(center.getX() + 0.5 + Math.cos(angle) * distance, center.getY() + 2,
                    center.getZ() + 0.5 + Math.sin(angle) * distance).mutable();
            for (int i = 0; i < 5 && level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty(); i++) pos.move(0, -1, 0);
            Vec3 spot = Vec3.atBottomCenterOf(pos);
            AABB box = mob.getType().getDimensions().makeBoundingBox(spot);
            boolean fluidOk = !level.getFluidState(pos).is(FluidTags.LAVA) || mob.fireImmune();
            if (!fluidOk || !level.noCollision(box)) continue;
            HitResult wall = level.clip(new ClipContext(eye, spot.add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (wall.getType() == HitResult.Type.MISS) return spot;
        }
        return center.getCenter().add(0, 0.6, 0);
    }

    public void onGuardianDeath(LivingEntity guardian) {
        if (state != State.FIGHTING || alive.remove(guardian.getUUID()) == null) return;
        chest.setChanged();
        ServerLevel level = (ServerLevel) guardian.level();
        if (alive.isEmpty()) clear(level, guardian.position().add(0, 0.5, 0));
        else updateBar(level);
    }

    public void onGuardianConverted(LivingEntity from, LivingEntity to) {
        if (alive.remove(from.getUUID()) == null) return;
        alive.put(to.getUUID(), 0);
        to.getPersistentData().put(GUARD_TAG, NbtUtils.writeBlockPos(chest.getBlockPos()));
        chest.setChanged();
    }

    private void clear(ServerLevel level, Vec3 keyPos) {
        state = State.CLEARED;
        alive.clear();
        stop();
        chest.setChanged();
        level.sendBlockUpdated(chest.getBlockPos(), chest.getBlockState(), chest.getBlockState(), 2);
        Vec3 center = chest.getBlockPos().getCenter().add(0, 0.8, 0);
        level.playSound(null, chest.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.7F, 1.2F);
        if (!TroveConfig.KEYS_OBTAINABLE.get()) return;
        if (keyPos.distanceToSqr(center) > KEY_RANGE * KEY_RANGE || keyPos.y < level.getMinBuildHeight()) keyPos = center;
        ItemEntity key = new ItemEntity(level, keyPos.x, keyPos.y, keyPos.z, ModRegistry.key(chest.chestType()));
        key.setDeltaMovement(0, 0.25, 0);
        key.setGlowingTag(true);
        key.setUnlimitedLifetime();
        level.addFreshEntity(key);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, keyPos.x, keyPos.y, keyPos.z, 40, 0.3, 0.5, 0.3, 0.2);
    }

    private void updateBar(ServerLevel level) {
        if (bossBar == null) {
            bossBar = new ServerBossEvent(Component.empty(), switch (chest.chestType()) {
                case DESERT -> BossEvent.BossBarColor.YELLOW;
                case WATER -> BossEvent.BossBarColor.BLUE;
                case CASINO -> BossEvent.BossBarColor.RED;
                case MAGIC -> BossEvent.BossBarColor.PURPLE;
                case TYCOON -> BossEvent.BossBarColor.GREEN;
                case WEAPON -> BossEvent.BossBarColor.WHITE;
            }, BossEvent.BossBarOverlay.PROGRESS);
        }
        bossBar.setName(Component.translatable("message.trove_of_wonders.guardians_left", alive.size(), total));
        bossBar.setProgress(Mth.clamp(alive.size() / (float) Math.max(1, total), 0, 1));
        double range = (radius + 8) * (radius + 8);
        List<ServerPlayer> near = level.players().stream().filter(p -> p.distanceToSqr(chest.getBlockPos().getCenter()) < range).toList();
        for (ServerPlayer player : List.copyOf(bossBar.getPlayers())) if (!near.contains(player)) bossBar.removePlayer(player);
        near.forEach(bossBar::addPlayer);
    }

    public void stop() {
        if (bossBar != null) bossBar.removeAllPlayers();
        bossBar = null;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("State", state.name());
        tag.putInt("Radius", radius);
        tag.putInt("Total", total);
        tag.putInt("Seconds", seconds);
        tag.putBoolean("Bonus", bonus);
        ListTag ids = new ListTag();
        alive.keySet().forEach(id -> ids.add(NbtUtils.createUUID(id)));
        tag.put("Alive", ids);
        return tag;
    }

    public void load(CompoundTag tag) {
        try {
            state = State.valueOf(tag.getString("State"));
        } catch (IllegalArgumentException e) {
            state = State.NONE;
        }
        radius = Math.max(3, tag.getInt("Radius"));
        total = tag.getInt("Total");
        seconds = tag.getInt("Seconds");
        bonus = tag.contains("Bonus") ? tag.getBoolean("Bonus") : !isCleared();
        alive.clear();
        for (Tag id : tag.getList("Alive", Tag.TAG_INT_ARRAY)) {
            if (id instanceof IntArrayTag array && array.size() == 4) alive.put(NbtUtils.loadUUID(array), 0);
        }
    }
}
