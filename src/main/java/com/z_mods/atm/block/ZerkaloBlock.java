package com.dvsh_mods.uni_workwear_models.block;

import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ZerkaloBlock extends Block {
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<MirrorMode> MODE = EnumProperty.of("mode", MirrorMode.class);

    private static final VoxelShape MIRROR_SHAPE = Block.createCuboidShape(0.5, 0.0, 7.0, 15.5, 16.0, 9.0);

    public ZerkaloBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState()
                .with(HALF, DoubleBlockHalf.LOWER)
                .with(MODE, MirrorMode.WHOLE));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HALF, MODE);
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        World world = ctx.getWorld();
        if (!world.getBlockState(pos.up()).canReplace(ctx)) {
            return null;
        }
        return this.getDefaultState().with(HALF, DoubleBlockHalf.LOWER).with(MODE, MirrorMode.WHOLE);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable net.minecraft.entity.LivingEntity placer, net.minecraft.item.ItemStack itemStack) {
        world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER).with(MODE, state.get(MODE)), Block.NOTIFY_ALL);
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
    public ActionResult onUse(BlockState state, World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player,
                              BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        BlockPos lowerPos = state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        BlockState lowerState = world.getBlockState(lowerPos);
        if (!lowerState.isOf(this)) {
            return ActionResult.PASS;
        }
        MirrorMode next = lowerState.get(MODE).next();
        setMode(world, lowerPos, next);
        return ActionResult.SUCCESS;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (state.isOf(newState.getBlock())) {
            super.onStateReplaced(state, world, pos, newState, moved);
            return;
        }
        BlockPos lowerPos = state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        BlockPos upperPos = lowerPos.up();
        if (world.getBlockState(upperPos).isOf(this)) {
            world.setBlockState(upperPos, net.minecraft.block.Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
        if (world.getBlockState(lowerPos).isOf(this)) {
            world.setBlockState(lowerPos, net.minecraft.block.Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
        removeShards(world, lowerPos);
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return MIRROR_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return MIRROR_SHAPE;
    }

    private void setMode(World world, BlockPos lowerPos, MirrorMode mode) {
        BlockState lower = world.getBlockState(lowerPos);
        if (!lower.isOf(this)) {
            return;
        }
        BlockState upper = world.getBlockState(lowerPos.up());
        world.setBlockState(lowerPos, lower.with(MODE, mode).with(HALF, DoubleBlockHalf.LOWER), Block.NOTIFY_ALL);
        if (upper.isOf(this)) {
            world.setBlockState(lowerPos.up(), upper.with(MODE, mode).with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        }
        if (mode == MirrorMode.BROKEN_SHARDS) {
            placeShards(world, lowerPos);
        } else {
            removeShards(world, lowerPos);
        }
    }

    private void placeShards(World world, BlockPos lowerPos) {
        BlockPos shardsPos = lowerPos.down();
        if (world.getBlockState(shardsPos).isReplaceable()) {
            world.setBlockState(shardsPos, ModBlocks.ZERKALO_SHARDS.getDefaultState(), Block.NOTIFY_ALL);
        }
    }

    private void removeShards(World world, BlockPos lowerPos) {
        BlockPos shardsPos = lowerPos.down();
        if (world.getBlockState(shardsPos).isOf(ModBlocks.ZERKALO_SHARDS)) {
            world.setBlockState(shardsPos, net.minecraft.block.Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
    }

    public enum MirrorMode implements StringIdentifiable {
        WHOLE("whole"),
        BROKEN("broken"),
        BROKEN_SHARDS("broken_shards");

        private final String id;

        MirrorMode(String id) {
            this.id = id;
        }

        @Override
        public String asString() {
            return id;
        }

        public MirrorMode next() {
            return switch (this) {
                case WHOLE -> BROKEN;
                case BROKEN -> BROKEN_SHARDS;
                case BROKEN_SHARDS -> WHOLE;
            };
        }
    }
}
