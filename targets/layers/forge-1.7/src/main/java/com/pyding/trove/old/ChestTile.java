package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.CompoundTag;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.menu.MenuLogic;
import com.pyding.trove.shim.Lists;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.stream.IntStream;

public abstract class ChestTile extends TileEntity implements ISidedInventory {
    private static final int INPUT = BulkItemHandler.SIZE;
    private static final int[] SLOTS = IntStream.rangeClosed(0, INPUT).toArray(), NONE = {};
    private static final Direction[] FACINGS = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
    private ChestType type = ChestType.DESERT;

    public void setType(ChestType type) {
        this.type = type;
    }

    public ChestType chestType() {
        return type;
    }

    public World level() {
        return worldObj;
    }

    public BlockPos at() {
        return new BlockPos(xCoord, yCoord, zCoord);
    }

    public void setChanged() {
        markDirty();
    }

    public void sync() {
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    private int meta() {
        return worldObj != null && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof TroveChestBlock ? worldObj.getBlockMetadata(xCoord, yCoord, zCoord) : 2;
    }

    public boolean isSealed() {
        return (meta() & TroveChestBlock.SEALED) != 0;
    }

    public Direction facing() {
        return FACINGS[meta() & 3];
    }

    protected void blockEvent(int id, int param) {
        worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), id, param);
    }

    public abstract BulkItemHandler inventory();

    protected abstract void serverTick();

    protected abstract void saveData(CompoundTag tag);

    protected abstract void loadData(CompoundTag tag);

    protected abstract void clientData(CompoundTag tag);

    @Override
    public void updateEntity() {
        if (!worldObj.isRemote) serverTick();
    }

    @Override
    public boolean shouldRefresh(Block before, Block after, int oldMeta, int newMeta, World world, int x, int y, int z) {
        return before != after;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("ChestType", type.getSerializedName());
        saveData(new CompoundTag(tag));
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (ChestType known : ChestType.values()) if (known.getSerializedName().equals(tag.getString("ChestType"))) type = known;
        loadData(new CompoundTag(tag));
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        super.writeToNBT(tag);
        tag.setString("ChestType", type.getSerializedName());
        clientData(new CompoundTag(tag));
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 1.5, yCoord - 1.5, zCoord - 1.5, xCoord + 2.5, yCoord + 2.5, zCoord + 2.5);
    }

    @Override
    public int getSizeInventory() {
        return isSealed() ? 0 : INPUT + 1;
    }

    @Override
    public net.minecraft.item.ItemStack getStackInSlot(int slot) {
        return slot >= INPUT || isSealed() ? null : inventory().getStackInSlot(slot).raw();
    }

    @Override
    public net.minecraft.item.ItemStack decrStackSize(int slot, int amount) {
        return slot >= INPUT || isSealed() ? null : inventory().extractItem(slot, amount, false).raw();
    }

    @Override
    public net.minecraft.item.ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, net.minecraft.item.ItemStack stack) {
        if (isSealed()) return;
        if (slot < INPUT) {
            inventory().setStackInSlot(slot, ItemStack.of(stack));
            return;
        }
        ItemStack rest = MenuLogic.store(inventory(), ItemStack.of(stack));
        if (!rest.isEmpty()) V.spawn(worldObj, V.itemEntity(worldObj, xCoord + 0.5, yCoord + 1, zCoord + 0.5, rest));
    }

    @Override
    public String getInventoryName() {
        return "tile.trove_of_wonders." + type.getSerializedName() + "_chest.name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !isInvalid();
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, net.minecraft.item.ItemStack stack) {
        if (slot != INPUT || isSealed() || V.isEmpty(stack)) return false;
        ItemStack rest = Lists.copy(ItemStack.of(stack), stack.stackSize);
        for (int i = 0; i < INPUT && !rest.isEmpty(); i++) rest = inventory().insertItem(i, rest, true);
        return rest.isEmpty();
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return isSealed() ? NONE : SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, net.minecraft.item.ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, net.minecraft.item.ItemStack stack, int side) {
        return slot < INPUT && !isSealed();
    }
}
