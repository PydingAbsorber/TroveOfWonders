package com.pyding.trove.block;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.mc.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

public class TroveChestBlock extends BlockContainer {
    public static final int SEALED = 4;
    public final ChestType type;

    public TroveChestBlock(ChestType type) {
        super(Material.wood);
        this.type = type;
        setBlockName(TroveOfWonders.MODID + "." + type.getSerializedName() + "_chest");
        setHardness(3.5F);
        setResistance(2000);
        setStepSound(soundTypeWood);
        setLightLevel(type == ChestType.DESERT ? 0 : 7 / 15F);
        setBlockBounds(1 / 16F, 0, 1 / 16F, 15 / 16F, 14 / 16F, 15 / 16F);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, net.minecraft.item.ItemStack stack) {
        int facing = MathHelper.floor_double(placer.rotationYaw * 4 / 360 + 0.5) + 2 & 3;
        world.setBlockMetadataWithNotify(x, y, z, facing | (TroveChestItem.isSealed(ItemStack.of(stack)) ? SEALED : 0), 3);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        blockIcon = icons.registerIcon("planks_oak");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        TroveChestBlockEntity chest = new TroveChestBlockEntity();
        chest.setType(type);
        return chest;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (player instanceof EntityPlayerMP server && world.getTileEntity(x, y, z) instanceof TroveChestBlockEntity chest) chest.use(server, ItemStack.of(player.getHeldItem()));
        return true;
    }

    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        if ((world.getBlockMetadata(x, y, z) & SEALED) != 0 && world.getTileEntity(x, y, z) instanceof TroveChestBlockEntity chest && chest.isProtected()) return 0;
        return super.getPlayerRelativeBlockHardness(player, world, x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TroveChestBlockEntity chest) {
            chest.dropEverything();
            world.func_147453_f(x, y, z, this);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return (world.getBlockMetadata(x, y, z) & SEALED) == 0 && world.getTileEntity(x, y, z) instanceof TroveChestBlockEntity chest ? chest.inventory().comparatorSignal() : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if ((world.getBlockMetadata(x, y, z) & SEALED) == 0 || random.nextInt(3) != 0) return;
        String particle = switch (type) {
            case DESERT, CASINO, TYCOON -> "crit";
            case WATER -> world.getBlock(x, y + 1, z).getMaterial() == Material.water ? "bubble" : "splash";
            case MAGIC -> "witchMagic";
            case WEAPON -> "flame";
        };
        world.spawnParticle(particle, x + random.nextDouble(), y + 0.9 + random.nextDouble() * 0.4, z + random.nextDouble(), 0, 0.05, 0);
    }
}
