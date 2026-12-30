package com.pyding.trove.block;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.mc.ItemStack;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

@SuppressWarnings("deprecation")
public class TroveChestBlock extends BlockContainer {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool SEALED = PropertyBool.create("sealed");
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(1 / 16D, 0, 1 / 16D, 15 / 16D, 14 / 16D, 15 / 16D);
    public final ChestType type;

    public TroveChestBlock(ChestType type) {
        super(Material.WOOD);
        this.type = type;
        String name = type.getSerializedName() + "_chest";
        setRegistryName(TroveOfWonders.id(name));
        setTranslationKey(TroveOfWonders.MODID + "." + name);
        setHardness(3.5F);
        setResistance(2000);
        setSoundType(SoundType.WOOD);
        setLightLevel(type == ChestType.DESERT ? 0 : 7 / 15F);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(SEALED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, SEALED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(SEALED, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(SEALED) ? 4 : 0);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float x, float y, float z, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite()).withProperty(SEALED, TroveChestItem.isSealed(ItemStack.of(placer.getHeldItem(hand))));
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing side) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        TroveChestBlockEntity chest = new TroveChestBlockEntity();
        chest.setType(type);
        return chest;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (hand == EnumHand.MAIN_HAND && player instanceof EntityPlayerMP server && world.getTileEntity(pos) instanceof TroveChestBlockEntity chest) chest.use(server, ItemStack.of(player.getHeldItemMainhand()));
        return true;
    }

    @Override
    public float getPlayerRelativeBlockHardness(IBlockState state, EntityPlayer player, World world, BlockPos pos) {
        if (state.getValue(SEALED) && world.getTileEntity(pos) instanceof TroveChestBlockEntity chest && chest.isProtected()) return 0;
        return super.getPlayerRelativeBlockHardness(state, player, world, pos);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote && world.getTileEntity(pos) instanceof TroveChestBlockEntity chest) {
            chest.dropEverything();
            world.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return !state.getValue(SEALED);
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        return world.getTileEntity(pos) instanceof TroveChestBlockEntity chest ? chest.inventory().comparatorSignal() : 0;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        if (!state.getValue(SEALED) || random.nextInt(3) != 0) return;
        EnumParticleTypes particle = switch (type) {
            case DESERT, CASINO, TYCOON -> EnumParticleTypes.CRIT;
            case WATER -> world.getBlockState(pos.up()).getMaterial() == Material.WATER ? EnumParticleTypes.WATER_BUBBLE : EnumParticleTypes.WATER_SPLASH;
            case MAGIC -> EnumParticleTypes.SPELL_WITCH;
            case WEAPON -> EnumParticleTypes.FLAME;
        };
        world.spawnParticle(particle, pos.getX() + random.nextDouble(), pos.getY() + 0.9 + random.nextDouble() * 0.4, pos.getZ() + random.nextDouble(), 0, 0.05, 0);
    }
}
