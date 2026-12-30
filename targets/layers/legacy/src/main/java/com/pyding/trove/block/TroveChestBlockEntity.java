package com.pyding.trove.block;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.game.GameSession;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.mc.ChatFormatting;
import com.pyding.trove.mc.CompoundTag;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.ListTag;
import com.pyding.trove.mc.SoundEvent;
import com.pyding.trove.mc.SoundEvents;
import com.pyding.trove.mc.SoundSource;
import com.pyding.trove.mc.Tag;
import com.pyding.trove.mc.TranslatableComponent;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.old.ChestTile;
import com.pyding.trove.old.V;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TroveChestBlockEntity extends ChestTile {
    private static final int EVENT_ANIM = 1;
    private static final int GAME_TIMEOUT = 20 * 75;
    private static final int ROLL_SHOWN = 70;
    private static final double REPLAY_RANGE = 8;

    private enum Phase {NONE, OPENING, PLAYING, REWARDING, CLOSING}

    private BulkItemHandler inventory;
    private final GuardianEncounter guardians = new GuardianEncounter(this);
    private Phase phase = Phase.NONE;
    private int phaseTicks;
    private UUID playerId;
    private OpenGamePayload game;
    private final List<ItemStack> pending = new ArrayList<>();
    private int viewers;
    private boolean stayOpen;
    private boolean heldOpen;
    private ChestAnim anim = ChestAnim.IDLE_CLOSED;
    private long animStart;

    @Override
    public BulkItemHandler inventory() {
        if (inventory == null) inventory = new BulkItemHandler(chestType(), false) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        return inventory;
    }

    public GuardianEncounter guardians() {
        return guardians;
    }

    public boolean isProtected() {
        return TroveConfig.PROTECT_CHEST.get() && !guardians.isCleared();
    }

    public boolean isBusy() {
        return isPlaying() || viewers > 0;
    }

    public boolean isPlaying() {
        return phase != Phase.NONE;
    }

    public void use(EntityPlayerMP player, ItemStack held) {
        if (held.getItem() instanceof TroveKeyItem key) {
            if (key.type != chestType()) deny(player, "wrong_key", keyName());
            else if (isProtected()) deny(player, "guarded");
            else if (isBusy()) deny(player, "busy");
            else {
                startGame(player);
                if (!player.capabilities.isCreativeMode) V.shrinkHeld(player);
            }
        } else if (!isSealed()) {
            if (isPlaying()) deny(player, "busy");
            else openStorage(player, player.isSneaking());
        } else if (isProtected()) deny(player, "guarded");
        else if (!isBusy()) deny(player, "need_key", keyName());
    }

    private TranslatableComponent keyName() {
        return new TranslatableComponent("item.trove_of_wonders." + chestType().getSerializedName() + "_key.name");
    }

    private void deny(EntityPlayerMP player, String message, Object... args) {
        V.actionBar(player, new TranslatableComponent("message.trove_of_wonders." + message, args).withStyle(ChatFormatting.YELLOW));
        sound(SoundEvents.CHEST_LOCKED, 1);
    }

    @Override
    protected void serverTick() {
        guardians.tick(level());
        if (phase == Phase.NONE) {
            if (!pending.isEmpty()) spillPending();
            return;
        }
        phaseTicks--;
        switch (phase) {
            case OPENING -> {
                if (phaseTicks <= 0) beginGame();
            }
            case PLAYING -> {
                if (phaseTicks <= 0 || player() == null) finishGame();
                else if (chestType() == ChestType.TYCOON && phaseTicks == GAME_TIMEOUT - ROLL_SHOWN) play(ChestAnim.IDLE_OPEN);
            }
            case REWARDING -> {
                if (phaseTicks <= 0) close();
            }
            case CLOSING -> {
                if (phaseTicks <= 0) phase = Phase.NONE;
            }
            default -> {}
        }
    }

    public void startGame(EntityPlayerMP player) {
        heldOpen = false;
        ChestType type = chestType();
        playerId = player.getUniqueID();
        prepareGame(player);
        setPhase(Phase.OPENING, type.openTicks);
        play(ChestAnim.OPEN);
        sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1F);
        sound(openSound(type), 1F);
        setChanged();
    }

    private void prepareGame(EntityPlayerMP player) {
        game = GameSession.create(at(), chestType(), player, guardians.takeBonus());
        pending.clear();
        for (Reward reward : GameSession.prizes(game)) pending.addAll(reward.split());
        setChanged();
    }

    private void beginGame() {
        EntityPlayerMP player = player();
        if (player == null || game == null) {
            finishGame();
            return;
        }
        if (player.openContainer != player.inventoryContainer) player.closeScreen();
        sendGame(player);
    }

    private void sendGame(EntityPlayerMP player) {
        play(game.chest() == ChestType.TYCOON ? ChestAnim.roll(game.roll()) : ChestAnim.IDLE_OPEN);
        Platform.send(player, game);
        setPhase(Phase.PLAYING, GAME_TIMEOUT);
    }

    public void onScreenClosed(EntityPlayerMP player, boolean again) {
        if (phase != Phase.PLAYING || !player.getUniqueID().equals(playerId)) return;
        if (!again || !takeKey(player)) {
            finishGame();
            return;
        }
        givePending(player);
        prepareGame(player);
        sendGame(player);
    }

    private boolean takeKey(EntityPlayerMP player) {
        if (!V.alive(player) || V.world(player) != level() || player.getDistanceSq(at().getX() + 0.5, at().getY() + 0.5, at().getZ() + 0.5) > REPLAY_RANGE * REPLAY_RANGE) return false;
        for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
            ItemStack stack = ItemStack.of(player.inventory.getStackInSlot(slot));
            if (stack.getItem() != ModRegistry.KEYS.get(chestType()).get()) continue;
            if (!player.capabilities.isCreativeMode) player.inventory.decrStackSize(slot, 1);
            return true;
        }
        return false;
    }

    private void givePending(EntityPlayerMP player) {
        for (ItemStack stack : pending) Platform.give(player, stack.copy());
        pending.clear();
    }

    private void finishGame() {
        EntityPlayerMP player = player();
        if (player == null || !V.alive(player)) spillPending();
        else givePending(player);
        game = null;
        if (chestType() == ChestType.TYCOON) {
            play(ChestAnim.REWARD);
            setPhase(Phase.REWARDING, 36);
        } else {
            close();
        }
        setChanged();
    }

    private void close() {
        play(ChestAnim.CLOSE);
        sound(SoundEvents.ENDER_CHEST_CLOSE, 0.9F);
        setPhase(Phase.CLOSING, chestType().closeTicks);
        playerId = null;
    }

    private void setPhase(Phase phase, int ticks) {
        this.phase = phase;
        this.phaseTicks = ticks;
    }

    private EntityPlayerMP player() {
        for (EntityPlayerMP player : V.players()) if (player.getUniqueID().equals(playerId)) return player;
        return null;
    }

    private void spillPending() {
        for (ItemStack stack : pending) drop(stack.copy());
        pending.clear();
        setChanged();
    }

    private static SoundEvent openSound(ChestType type) {
        return switch (type) {
            case DESERT -> SoundEvents.GRINDSTONE_USE;
            case WATER -> SoundEvents.CONDUIT_ACTIVATE;
            case CASINO -> SoundEvents.NOTE_BLOCK_BELL;
            case MAGIC -> SoundEvents.EVOKER_PREPARE_SUMMON;
            case TYCOON -> SoundEvents.ITEM_FRAME_ADD_ITEM;
            case WEAPON -> SoundEvents.RAVAGER_ROAR;
        };
    }

    public void openStorage(EntityPlayer player, boolean stayOpen) {
        this.stayOpen = stayOpen;
        Platform.openMenu(player, this);
    }

    public void addViewer() {
        if (viewers++ == 0 && !heldOpen) {
            play(ChestAnim.OPEN_FAST);
            sound(SoundEvents.CHEST_OPEN, 1F);
        }
    }

    public void removeViewer() {
        if (viewers == 0 || --viewers > 0 || isInvalid()) return;
        heldOpen = stayOpen;
        setChanged();
        if (!heldOpen) {
            play(ChestAnim.CLOSE);
            sound(SoundEvents.CHEST_CLOSE, 1F);
        }
    }

    public void dropEverything() {
        spillPending();
        for (int i = 0; i < inventory().getSlots(); i++) {
            for (ItemStack part : Reward.split(inventory().getStackInSlot(i))) drop(part);
            inventory().setStackInSlot(i, ItemStack.EMPTY);
        }
        guardians.stop();
    }

    private void drop(ItemStack stack) {
        V.spawn(level(), V.itemEntity(level(), at().getX() + 0.5, at().getY() + 1.0, at().getZ() + 0.5, stack));
    }

    private void sound(SoundEvent sound, float pitch) {
        V.sound(level(), at().getX() + 0.5, at().getY() + 0.5, at().getZ() + 0.5, sound, SoundSource.BLOCKS, 0.8F, pitch);
    }

    @Override
    public void invalidate() {
        guardians.stop();
        super.invalidate();
    }

    private void play(ChestAnim next) {
        anim = next;
        blockEvent(EVENT_ANIM, next.ordinal());
    }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id != EVENT_ANIM) return super.receiveClientEvent(id, param);
        if (level().isRemote && param >= 0 && param < ChestAnim.values().length) setClientAnim(ChestAnim.values()[param]);
        return true;
    }

    private void setClientAnim(ChestAnim next) {
        anim = next;
        animStart = level() == null ? 0 : level().getTotalWorldTime();
    }

    public ChestAnim anim() {
        return anim;
    }

    public long animStart() {
        return animStart;
    }

    public void advanceAnim() {
        if (anim.next() != anim) setClientAnim(anim.next());
    }

    @Override
    protected void saveData(CompoundTag tag) {
        tag.put("Inventory", inventory().serializeNBT(null));
        tag.put("Guardians", guardians.save());
        tag.putBoolean("HeldOpen", heldOpen);
        if (pending.isEmpty()) return;
        ListTag list = new ListTag();
        for (ItemStack stack : pending) list.add(stack.save(new CompoundTag()));
        tag.put("Pending", list);
    }

    @Override
    protected void loadData(CompoundTag tag) {
        if (tag.contains("Inventory")) inventory().deserializeNBT(null, tag.getCompound("Inventory"));
        if (tag.contains("Guardians")) guardians.load(tag.getCompound("Guardians"));
        heldOpen = tag.getBoolean("HeldOpen");
        pending.clear();
        for (Tag stack : tag.getList("Pending", 10)) pending.add(ItemStack.of((CompoundTag) stack));
        if (tag.contains("Open")) setClientAnim(tag.getBoolean("Open") ? ChestAnim.IDLE_OPEN : ChestAnim.IDLE_CLOSED);
    }

    @Override
    protected void clientData(CompoundTag tag) {
        tag.putBoolean("Open", heldOpen || viewers > 0 || phase == Phase.PLAYING || phase == Phase.REWARDING);
        tag.put("Guardians", guardians.save());
    }
}
