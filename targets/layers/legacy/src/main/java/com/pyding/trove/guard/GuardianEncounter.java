package com.pyding.trove.guard;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.ChatFormatting;
import com.pyding.trove.mc.CompoundTag;
import com.pyding.trove.mc.EntityType;
import com.pyding.trove.mc.ListTag;
import com.pyding.trove.mc.Mth;
import com.pyding.trove.mc.SoundEvent;
import com.pyding.trove.mc.SoundEvents;
import com.pyding.trove.mc.SoundSource;
import com.pyding.trove.mc.Tag;
import com.pyding.trove.mc.TranslatableComponent;
import com.pyding.trove.mc.Vec3;
import com.pyding.trove.old.Bar;
import com.pyding.trove.old.V;
import com.pyding.trove.shim.Maths;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class GuardianEncounter {
    public static final String GUARD_TAG = "trove_of_wonders:guards_chest";
    private static final int MISSING_LIMIT = 15;
    private static final int RECALL_SECONDS = 60;
    private static final double KEY_RANGE = 24;

    private enum State {NONE, DORMANT, FIGHTING, CLEARED}

    private final TroveChestBlockEntity chest;
    private State state = State.NONE;
    private int radius = 8;
    private int total;
    private boolean bonus;
    private int seconds;
    private final Map<UUID, Integer> alive = new HashMap<>();
    private Bar bar;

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

    private Vec3 center() {
        return Vec3.atCenterOf(chest.at());
    }

    private List<EntityPlayerMP> players(World level) {
        return V.players().stream().filter(p -> V.world(p) == level && V.alive(p)).toList();
    }

    public void tick(World level) {
        if (isCleared()) return;
        long time = level.getTotalWorldTime();
        if (state == State.DORMANT) {
            if (time % 10 != 0) return;
            for (EntityPlayerMP player : players(level)) {
                if (player.capabilities.disableDamage || !inRoom(player)) continue;
                begin(level, player);
                return;
            }
        } else if (time % 20 == 0) {
            boolean recall = ++seconds % RECALL_SECONDS == 0;
            Map<UUID, Entity> present = new HashMap<>();
            for (Object loaded : level.loadedEntityList) if (loaded instanceof EntityLiving mob && V.alive(mob) && alive.containsKey(mob.getUniqueID())) present.put(mob.getUniqueID(), mob);
            for (Entity mob : present.values()) {
                V.glow(mob);
                if (recall && isLost(level, (EntityLiving) mob)) recall(level, (EntityLiving) mob);
            }
            if (players(level).stream().noneMatch(this::inRoom)) {
                updateBar(level);
                return;
            }
            alive.entrySet().removeIf(e -> {
                e.setValue(present.containsKey(e.getKey()) ? 0 : e.getValue() + 1);
                return e.getValue() > MISSING_LIMIT;
            });
            if (alive.isEmpty()) clear(level, center().add(0, 0.8, 0));
            else updateBar(level);
        }
    }

    private boolean inRoom(Entity entity) {
        Vec3 c = center();
        double dx = entity.posX - c.x, dy = entity.posY - c.y, dz = entity.posZ - c.z;
        return dx * dx + dz * dz <= radius * radius && dy > -4 && dy < 8;
    }

    private boolean isLost(World level, EntityLiving mob) {
        if (!inRoom(mob)) return true;
        boolean hidden = !V.clear(level, center().add(0, 1.2, 0), new Vec3(mob.posX, mob.posY + mob.getEyeHeight(), mob.posZ));
        return hidden && players(level).stream().noneMatch(p -> inRoom(p) && mob.canEntityBeSeen(p));
    }

    private void recall(World level, EntityLiving mob) {
        Vec3 pos = findSpot(level, mob, level.rand);
        V.particles(level, "poof", mob.posX, mob.posY + mob.height / 2, mob.posZ, 15, 0.3, 0.5, 0.3, 0.05);
        V.dismount(mob);
        mob.getNavigator().clearPath();
        mob.motionX = mob.motionY = mob.motionZ = 0;
        mob.fallDistance = 0;
        mob.setPositionAndUpdate(pos.x, pos.y, pos.z);
        V.particles(level, "portal", pos.x, pos.y + mob.height / 2, pos.z, 30, 0.3, 0.5, 0.3, 0.3);
        sound(level, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 1);
        players(level).stream().filter(p -> !p.capabilities.disableDamage && p.getDistanceSq(mob.posX, mob.posY, mob.posZ) < radius * radius * 4)
                .min(java.util.Comparator.comparingDouble(p -> p.getDistanceSq(mob.posX, mob.posY, mob.posZ))).ifPresent(p -> V.target(mob, p));
    }

    private void sound(World level, SoundEvent sound, SoundSource source, float volume, float pitch) {
        Vec3 c = center();
        V.sound(level, c.x, c.y, c.z, sound, source, volume, pitch);
    }

    private void begin(World level, EntityPlayerMP player) {
        Random random = level.rand;
        int min = TroveConfig.MOBS_MIN.get();
        int count = min + random.nextInt(Math.max(0, TroveConfig.MOBS_MAX.get() - min) + 1);
        state = State.FIGHTING;
        seconds = 0;
        alive.clear();
        if (!V.peaceful(level)) for (EntityType type : GuardianList.roll(chest.chestType(), count, random)) spawn(level, type, player, random);
        total = alive.size();
        chest.setChanged();
        if (alive.isEmpty()) {
            clear(level, center().add(0, 0.8, 0));
            return;
        }
        sound(level, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5F, 0.8F);
        V.actionBar(player, new TranslatableComponent("message.trove_of_wonders.guardians").withStyle(ChatFormatting.RED));
        updateBar(level);
    }

    private void spawn(World level, EntityType type, EntityPlayerMP target, Random random) {
        try {
            EntityLiving mob = V.create(type.id(), level);
            if (mob == null) return;
            Vec3 pos = findSpot(level, mob, random);
            mob.setLocationAndAngles(pos.x, pos.y, pos.z, random.nextFloat() * 360, 0);
            V.finalizeSpawn(mob, type.id());
            mob.enablePersistence();
            Platform.data(mob).putLong(GUARD_TAG, chest.at().asLong());
            V.target(mob, target);
            if (chest.chestType() == ChestType.CASINO) V.fireproof(mob);
            if (chest.chestType() == ChestType.WATER) V.waterproof(mob);
            if (chest.chestType() == ChestType.WEAPON) V.equipGladiator(mob, random);
            if (!V.spawn(level, mob)) return;
            V.glow(mob);
            alive.put(mob.getUniqueID(), 0);
            V.particles(level, "poof", pos.x, pos.y + mob.height / 2, pos.z, 15, 0.3, 0.5, 0.3, 0.05);
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.error("Could not spawn guardian {}", type.id(), e);
        }
    }

    private Vec3 findSpot(World level, EntityLiving mob, Random random) {
        BlockPos center = chest.at();
        Vec3 eye = center().add(0, 1.2, 0);
        for (int attempt = 0; attempt < 60; attempt++) {
            double angle = random.nextDouble() * Maths.TWO_PI, distance = 2.5 + random.nextDouble() * Math.max(1, radius - 3.5);
            BlockPos pos = new BlockPos(Mth.floor(center.getX() + 0.5 + Math.cos(angle) * distance), center.getY() + 2, Mth.floor(center.getZ() + 0.5 + Math.sin(angle) * distance));
            for (int i = 0; i < 5 && !V.solid(level, pos.offset(0, -1, 0)); i++) pos = pos.offset(0, -1, 0);
            Vec3 spot = Vec3.atBottomCenterOf(pos);
            if (V.fits(level, mob, pos, spot) && V.clear(level, eye, spot.add(0, 1, 0))) return spot;
        }
        return center().add(0, 0.6, 0);
    }

    public void onGuardianDeath(EntityLivingBase guardian) {
        if (state != State.FIGHTING || alive.remove(guardian.getUniqueID()) == null) return;
        chest.setChanged();
        World level = V.world(guardian);
        if (alive.isEmpty()) clear(level, new Vec3(guardian.posX, guardian.posY + 0.5, guardian.posZ));
        else updateBar(level);
    }

    private void clear(World level, Vec3 keyPos) {
        state = State.CLEARED;
        alive.clear();
        stop();
        chest.setChanged();
        chest.sync();
        Vec3 center = center().add(0, 0.8, 0);
        sound(level, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.7F, 1.2F);
        if (!TroveConfig.KEYS_OBTAINABLE.get()) return;
        if (keyPos.distanceToSqr(center) > KEY_RANGE * KEY_RANGE || keyPos.y < 0) keyPos = center;
        EntityItem key = V.itemEntity(level, keyPos.x, keyPos.y, keyPos.z, ModRegistry.key(chest.chestType()));
        key.motionX = key.motionZ = 0;
        key.motionY = 0.25;
        key.lifespan = Integer.MAX_VALUE;
        V.spawn(level, key);
        V.glow(key);
        V.particles(level, "totem", keyPos.x, keyPos.y, keyPos.z, 40, 0.3, 0.5, 0.3, 0.2);
    }

    private void updateBar(World level) {
        if (bar == null) bar = new Bar(chest.chestType());
        double range = (radius + 8) * (radius + 8);
        Vec3 c = center();
        bar.update(new TranslatableComponent("message.trove_of_wonders.guardians_left", alive.size(), total), Mth.clamp(alive.size() / (float) Math.max(1, total), 0, 1),
                players(level).stream().filter(p -> p.getDistanceSq(c.x, c.y, c.z) < range).toList());
    }

    public void stop() {
        if (bar != null) bar.stop();
        bar = null;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("State", state.name());
        tag.putInt("Radius", radius);
        tag.putInt("Total", total);
        tag.putInt("Seconds", seconds);
        tag.putBoolean("Bonus", bonus);
        ListTag ids = new ListTag();
        alive.keySet().forEach(id -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("Id", id.toString());
            ids.add(entry);
        });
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
        for (Tag id : tag.getList("Alive", 10)) alive.put(UUID.fromString(((CompoundTag) id).getString("Id")), 0);
    }
}
