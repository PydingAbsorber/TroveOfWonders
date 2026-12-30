package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.CompoundTag;
import com.pyding.trove.mc.Direction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

public abstract class ChestTile extends TileEntity implements ITickable {
    private ChestType type = ChestType.DESERT;

    public void setType(ChestType type) {
        this.type = type;
    }

    public ChestType chestType() {
        return type;
    }

    public World level() {
        return world;
    }

    public BlockPos at() {
        return V.pos(pos);
    }

    public void setChanged() {
        markDirty();
    }

    public void sync() {
        IBlockState state = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, state, state, 2);
    }

    private IBlockState state() {
        IBlockState state = world == null ? null : world.getBlockState(pos);
        return state != null && state.getBlock() instanceof TroveChestBlock ? state : null;
    }

    public boolean isSealed() {
        IBlockState state = state();
        return state != null && state.getValue(TroveChestBlock.SEALED);
    }

    public Direction facing() {
        IBlockState state = state();
        return state == null ? Direction.NORTH : Direction.valueOf(state.getValue(TroveChestBlock.FACING).name());
    }

    protected void blockEvent(int id, int param) {
        world.addBlockEvent(pos, getBlockType(), id, param);
    }

    public abstract BulkItemHandler inventory();

    protected abstract void serverTick();

    protected abstract void saveData(CompoundTag tag);

    protected abstract void loadData(CompoundTag tag);

    protected abstract void clientData(CompoundTag tag);

    @Override
    public void update() {
        if (!world.isRemote) serverTick();
    }

    @Override
    public boolean shouldRefresh(World world, net.minecraft.util.math.BlockPos pos, IBlockState before, IBlockState after) {
        return before.getBlock() != after.getBlock();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("ChestType", type.getSerializedName());
        saveData(new CompoundTag(tag));
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (ChestType known : ChestType.values()) if (known.getSerializedName().equals(tag.getString("ChestType"))) type = known;
        loadData(new CompoundTag(tag));
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = super.writeToNBT(new NBTTagCompound());
        tag.setString("ChestType", type.getSerializedName());
        clientData(new CompoundTag(tag));
        return tag;
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        readFromNBT(packet.getNbtCompound());
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing side) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? !isSealed() : super.hasCapability(capability, side);
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing side) {
        if (capability != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return super.getCapability(capability, side);
        return isSealed() ? null : CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(new ItemView(inventory()));
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(1.5);
    }
}
