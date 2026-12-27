package com.pyding.trove.block;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.game.GameSession;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TroveChestBlockEntity extends BlockEntity {
    private static final int EVENT_ANIM = 1;
    private static final int GAME_TIMEOUT = 20 * 75;
    private static final int ROLL_SHOWN = 70;
    private static final double REPLAY_RANGE = 8;

    private enum Phase {NONE, OPENING, PLAYING, REWARDING, CLOSING}

    private final BulkItemHandler inventory;
    private final GuardianEncounter guardians = new GuardianEncounter(this);

    private Phase phase = Phase.NONE;
    private int phaseTicks;
    @Nullable
    private UUID playerId;
    @Nullable
    private OpenGamePayload game;
    private final List<ItemStack> pending = new ArrayList<>();

    private int viewers;
    private boolean stayOpen;
    private boolean heldOpen;

    private ChestAnim anim = ChestAnim.IDLE_CLOSED;
    private long animStart;

    public TroveChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.CHEST_BE.get(), pos, state);
        this.inventory = new BulkItemHandler(chestType(), false) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public ChestType chestType() {
        return ((TroveChestBlock) getBlockState().getBlock()).type;
    }

    public boolean isSealed() {
        return getBlockState().getValue(TroveChestBlock.SEALED);
    }

    public BulkItemHandler inventory() {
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

    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        guardians.tick(level);
        if (phase == Phase.NONE) {
            if (!pending.isEmpty()) spillPending();
            return;
        }
        phaseTicks--;
        switch (phase) {
            case OPENING -> {
                if (phaseTicks <= 0) beginGame(level);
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

    public void startGame(ServerPlayer player) {
        heldOpen = false;
        ChestType type = chestType();
        playerId = player.getUUID();
        prepareGame(player);
        setPhase(Phase.OPENING, type.openTicks);
        play(ChestAnim.OPEN);
        sound(SoundEvents.VAULT_OPEN_SHUTTER, 1F);
        sound(openSound(type), 1F);
        setChanged();
    }

    private void prepareGame(ServerPlayer player) {
        game = GameSession.create(worldPosition, chestType(), player, guardians.takeBonus());
        pending.clear();
        for (Reward reward : GameSession.prizes(game)) pending.addAll(reward.split());
        setChanged();
    }

    private void beginGame(ServerLevel level) {
        ServerPlayer player = player();
        if (player == null || game == null) {
            finishGame();
            return;
        }
        if (player.containerMenu != player.inventoryMenu) player.closeContainer();
        sendGame(player);
    }

    private void sendGame(ServerPlayer player) {
        play(game.chest() == ChestType.TYCOON ? ChestAnim.roll(game.roll()) : ChestAnim.IDLE_OPEN);
        PacketDistributor.sendToPlayer(player, game);
        setPhase(Phase.PLAYING, GAME_TIMEOUT);
    }

    public void onScreenClosed(ServerPlayer player, boolean again) {
        if (phase != Phase.PLAYING || !player.getUUID().equals(playerId)) return;
        if (!again || !takeKey(player)) {
            finishGame();
            return;
        }
        givePending(player);
        prepareGame(player);
        sendGame(player);
    }

    private boolean takeKey(ServerPlayer player) {
        if (player.isDeadOrDying() || player.level() != level || player.distanceToSqr(worldPosition.getCenter()) > REPLAY_RANGE * REPLAY_RANGE) return false;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(ModRegistry.KEYS.get(chestType()).get())) continue;
            stack.consume(1, player);
            return true;
        }
        return false;
    }

    private void givePending(ServerPlayer player) {
        for (ItemStack stack : pending) ItemHandlerHelper.giveItemToPlayer(player, stack.copy());
        pending.clear();
    }

    private void finishGame() {
        ServerPlayer player = player();
        if (player == null || player.isDeadOrDying()) {
            spillPending();
        } else {
            givePending(player);
        }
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

    @Nullable
    private ServerPlayer player() {
        return playerId == null ? null : ((ServerLevel) level).getServer().getPlayerList().getPlayer(playerId);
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
            case CASINO -> SoundEvents.NOTE_BLOCK_BELL.value();
            case MAGIC -> SoundEvents.EVOKER_PREPARE_SUMMON;
            case TYCOON -> SoundEvents.VAULT_INSERT_ITEM;
            case WEAPON -> SoundEvents.RAVAGER_ROAR;
        };
    }

    public void openStorage(Player player, boolean stayOpen) {
        this.stayOpen = stayOpen;
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new TroveChestMenu(id, inv, this), chestType().displayName()),
                buf -> ChestType.STREAM_CODEC.encode(buf, chestType()));
    }

    public void addViewer() {
        if (viewers++ == 0 && !heldOpen) {
            play(ChestAnim.OPEN_FAST);
            sound(SoundEvents.CHEST_OPEN, 1F);
        }
    }

    public void removeViewer() {
        if (viewers == 0 || --viewers > 0 || isRemoved()) return;
        heldOpen = stayOpen;
        setChanged();
        if (!heldOpen) {
            play(ChestAnim.CLOSE);
            sound(SoundEvents.CHEST_CLOSE, 1F);
        }
    }

    public void dropEverything() {
        spillPending();
        for (int i = 0; i < inventory.getSlots(); i++) {
            for (ItemStack part : Reward.split(inventory.getStackInSlot(i))) drop(part);
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
        guardians.stop();
    }

    private void drop(ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private void sound(SoundEvent sound, float pitch) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.8F, pitch);
    }

    @Override
    public void setRemoved() {
        guardians.stop();
        super.setRemoved();
    }

    private void play(ChestAnim next) {
        anim = next;
        level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_ANIM, next.ordinal());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != EVENT_ANIM) return super.triggerEvent(id, param);
        if (level.isClientSide && param >= 0 && param < ChestAnim.values().length) setClientAnim(ChestAnim.values()[param]);
        return true;
    }

    private void setClientAnim(ChestAnim next) {
        anim = next;
        animStart = level == null ? 0 : level.getGameTime();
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
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Guardians", guardians.save());
        tag.putBoolean("HeldOpen", heldOpen);
        if (!pending.isEmpty()) {
            ListTag list = new ListTag();
            for (ItemStack stack : pending) list.add(stack.save(registries));
            tag.put("Pending", list);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        if (tag.contains("Guardians")) guardians.load(tag.getCompound("Guardians"));
        heldOpen = tag.getBoolean("HeldOpen");
        pending.clear();
        for (Tag stack : tag.getList("Pending", Tag.TAG_COMPOUND)) ItemStack.parse(registries, stack).ifPresent(pending::add);
        if (tag.contains("Open")) setClientAnim(tag.getBoolean("Open") ? ChestAnim.IDLE_OPEN : ChestAnim.IDLE_CLOSED);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Open", heldOpen || viewers > 0 || phase == Phase.PLAYING || phase == Phase.REWARDING);
        tag.put("Guardians", guardians.save());
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
