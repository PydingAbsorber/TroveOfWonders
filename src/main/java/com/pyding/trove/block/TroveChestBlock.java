package com.pyding.trove.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.item.TroveKeyItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TroveChestBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<TroveChestBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ChestType.CODEC.fieldOf("chest").forGetter(b -> b.type), propertiesCodec()).apply(i, TroveChestBlock::new));
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty SEALED = BooleanProperty.create("sealed");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public final ChestType type;

    public TroveChestBlock(ChestType type, Properties properties) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false).setValue(SEALED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED, SEALED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, dir, other, level, pos, otherPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TroveChestBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> beType) {
        if (level.isClientSide) return null;
        return createTickerHelper(beType, ModRegistry.CHEST_BE.get(), (l, p, s, be) -> be.serverTick());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof TroveKeyItem key)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(player instanceof ServerPlayer serverPlayer)) return ItemInteractionResult.SUCCESS;
        if (key.type != type) {
            deny(level, pos, player, Component.translatable("message.trove_of_wonders.wrong_key", ModRegistry.key(type).getHoverName()));
        } else if (level.getBlockEntity(pos) instanceof TroveChestBlockEntity be) {
            if (be.isProtected()) deny(level, pos, player, Component.translatable("message.trove_of_wonders.guarded"));
            else if (be.isBusy()) deny(level, pos, player, Component.translatable("message.trove_of_wonders.busy"));
            else {
                be.startGame(serverPlayer);
                stack.consume(1, player);
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof TroveChestBlockEntity be) {
            if (!state.getValue(SEALED)) {
                if (be.isPlaying()) deny(level, pos, player, Component.translatable("message.trove_of_wonders.busy"));
                else be.openStorage(player, player.isSecondaryUseActive());
            } else if (be.isProtected()) deny(level, pos, player, Component.translatable("message.trove_of_wonders.guarded"));
            else if (!be.isBusy()) deny(level, pos, player, Component.translatable("message.trove_of_wonders.need_key", ModRegistry.key(type).getHoverName()));
        }
        return InteractionResult.CONSUME;
    }

    private static void deny(Level level, BlockPos pos, Player player, Component message) {
        player.displayClientMessage(message.copy().withStyle(ChatFormatting.YELLOW), true);
        level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1, 1);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(SEALED) && level.getBlockEntity(pos) instanceof TroveChestBlockEntity be && be.isProtected()) return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TroveChestBlockEntity be) {
            be.dropEverything();
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return !state.getValue(SEALED);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TroveChestBlockEntity be ? be.inventory().comparatorSignal() : 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(SEALED) || random.nextInt(3) != 0) return;
        var particle = switch (type) {
            case DESERT, CASINO, TYCOON -> net.minecraft.core.particles.ParticleTypes.WAX_ON;
            case WATER -> state.getValue(WATERLOGGED) ? net.minecraft.core.particles.ParticleTypes.BUBBLE : net.minecraft.core.particles.ParticleTypes.SPLASH;
            case MAGIC -> net.minecraft.core.particles.ParticleTypes.WITCH;
            case WEAPON -> net.minecraft.core.particles.ParticleTypes.SMALL_FLAME;
        };
        level.addParticle(particle, pos.getX() + random.nextDouble(), pos.getY() + 0.9 + random.nextDouble() * 0.4, pos.getZ() + random.nextDouble(), 0, 0.05, 0);
    }
}
