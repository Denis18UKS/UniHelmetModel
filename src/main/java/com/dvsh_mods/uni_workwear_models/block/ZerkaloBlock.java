package com.dvsh_mods.uni_workwear_models.block;

import com.dvsh_mods.uni_workwear_models.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class ZerkaloBlock extends Block {
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty BROKEN = BooleanProperty.of("broken");

    private static final VoxelShape INTACT_SHAPE = Block.createCuboidShape(1.0, 0.0, 7.0, 15.0, 16.0, 9.0);
    private static final VoxelShape SHARD_SHAPE = VoxelShapes.union(
            Block.createCuboidShape(2.0, 0.0, 7.0, 5.0, 1.5, 9.0),
            Block.createCuboidShape(6.0, 0.0, 7.0, 9.0, 2.0, 9.0),
            Block.createCuboidShape(10.0, 0.0, 7.0, 14.0, 1.2, 9.0),
            Block.createCuboidShape(4.0, 0.0, 7.0, 12.0, 0.8, 9.0)
    );

    public ZerkaloBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(HALF, DoubleBlockHalf.LOWER)
                .with(BROKEN, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HALF, BROKEN);
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        World world = ctx.getWorld();
        if (!world.getBlockState(pos.up()).canReplace(ctx)) {
            return null;
        }
        return this.getDefaultState().with(HALF, DoubleBlockHalf.LOWER).with(BROKEN, false);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER).with(BROKEN, false), Block.NOTIFY_ALL);
        super.onPlaced(world, pos, state, placer, itemStack);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state,
                                                   Direction direction,
                                                   BlockState neighborState,
                                                   WorldAccess world,
                                                   BlockPos pos,
                                                   BlockPos neighborPos) {
        DoubleBlockHalf half = state.get(HALF);
        if (direction == Direction.UP && half == DoubleBlockHalf.LOWER) {
            return neighborState.isOf(this) && neighborState.get(HALF) == DoubleBlockHalf.UPPER
                    ? state
                    : net.minecraft.block.Blocks.AIR.getDefaultState();
        }
        if (direction == Direction.DOWN && half == DoubleBlockHalf.UPPER) {
            return neighborState.isOf(this) && neighborState.get(HALF) == DoubleBlockHalf.LOWER
                    ? state
                    : net.minecraft.block.Blocks.AIR.getDefaultState();
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void onBlockBreakStart(BlockState state, World world, BlockPos pos, PlayerEntity player) {
        if (world.isClient || player.isCreative()) {
            return;
        }

        BlockPos lowerPos = state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        BlockState lowerState = world.getBlockState(lowerPos);
        if (!lowerState.isOf(this) || lowerState.get(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        if (lowerState.get(BROKEN)) {
            return;
        }

        world.setBlockState(lowerPos, lowerState.with(BROKEN, true), Block.NOTIFY_ALL);
        world.playSound(null, lowerPos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.0F, 0.95F);
        if (world instanceof ServerWorld serverWorld) {
            ItemEntity shard = new ItemEntity(serverWorld,
                    lowerPos.getX() + 0.5,
                    lowerPos.getY() + 0.1,
                    lowerPos.getZ() + 0.5,
                    new ItemStack(ModItems.OSKOLOK));
            shard.setToDefaultPickupDelay();
            serverWorld.spawnEntity(shard);
        }
    }

    @Override
    public float calcBlockBreakingDelta(BlockState state, PlayerEntity player, BlockView world, BlockPos pos) {
        if (!player.isCreative()) {
            return 0.0F;
        }
        return super.calcBlockBreakingDelta(state, player, world, pos);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (state.get(HALF) == DoubleBlockHalf.LOWER && state.get(BROKEN)) {
            return SHARD_SHAPE;
        }
        return INTACT_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (state.get(HALF) == DoubleBlockHalf.LOWER && state.get(BROKEN)) {
            return SHARD_SHAPE;
        }
        return INTACT_SHAPE;
    }
}
