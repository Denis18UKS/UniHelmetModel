package com.z_mods.atm.block;

import com.mojang.serialization.MapCodec;
import com.z_mods.atm.block.entity.PhotoWallBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

public class PhotoWallBlock extends BlockWithEntity implements BlockEntityProvider {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    private static final MapCodec<PhotoWallBlock> CODEC = null;
    private static final float[] PHOTO_X_OFFSETS = {-0.23F, 0.23F, -0.23F};
    private static final float[] PHOTO_Y_OFFSETS = {0.23F, 0.0F, -0.23F};
    private static final float PHOTO_HALF_WIDTH = 0.15F;
    private static final float PHOTO_HALF_HEIGHT = 0.09F;

    private static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    private static final VoxelShape WEST_SHAPE = Block.createCuboidShape(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape EAST_SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);

    public PhotoWallBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable net.minecraft.block.entity.BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PhotoWallBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getShapeForFacing(state.get(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return canAttach(world, pos, state.get(FACING));
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state,
                                                   Direction direction,
                                                   BlockState neighborState,
                                                   WorldAccess world,
                                                   BlockPos pos,
                                                   BlockPos neighborPos) {
        Direction supportSide = state.get(FACING).getOpposite();
        if (direction == supportSide && !canAttach(world, pos, state.get(FACING))) {
            return net.minecraft.block.Blocks.AIR.getDefaultState();
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            var blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof PhotoWallBlockEntity photoWall) {
                ItemScatterer.spawn(world, pos, photoWall.getPhotos());
                world.updateComparators(pos, this);
            }
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Override
    public void afterBreak(World world,
                           PlayerEntity player,
                           BlockPos pos,
                           BlockState state,
                           @Nullable net.minecraft.block.entity.BlockEntity blockEntity,
                           ItemStack tool) {
        super.afterBreak(world, player, pos, state, blockEntity, tool);
        if (world instanceof ServerWorld serverWorld && blockEntity instanceof PhotoWallBlockEntity photoWall && photoWall.isEmpty()) {
            Block.dropStacks(state, serverWorld, pos, blockEntity, player, tool);
        }
    }

    @Override
    public ActionResult onUse(BlockState state,
                              World world,
                              BlockPos pos,
                              PlayerEntity player,
                              net.minecraft.util.hit.BlockHitResult hit) {
        if (!player.isCreative() || !player.isSneaking()) {
            return ActionResult.PASS;
        }

        var blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof PhotoWallBlockEntity photoWall)) {
            return ActionResult.PASS;
        }

        int clickedIndex = getClickedPhotoIndex(pos, hit, state.get(FACING), photoWall);
        if (clickedIndex < 0) {
            return ActionResult.PASS;
        }

        if (world.isClient) {
            photoWall.removePhoto(clickedIndex);
            if (photoWall.isEmpty()) {
                world.removeBlock(pos, false);
            } else {
                world.updateListeners(pos, state, state, Block.NOTIFY_ALL);
            }
            return ActionResult.SUCCESS;
        }

        ItemStack removed = photoWall.removePhoto(clickedIndex);
        if (removed.isEmpty()) {
            return ActionResult.PASS;
        }

        if (!player.getInventory().insertStack(removed.copy())) {
            player.dropItem(removed.copy(), false);
        }

        if (photoWall.isEmpty()) {
            world.removeBlock(pos, false);
        }
        return ActionResult.SUCCESS;
    }

    public static boolean canAttach(BlockView world, BlockPos pos, Direction facing) {
        BlockPos supportPos = pos.offset(facing.getOpposite());
        return world.getBlockState(supportPos).isSideSolidFullSquare(world, supportPos, facing);
    }

    private static VoxelShape getShapeForFacing(Direction facing) {
        return switch (facing) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    private static int getClickedPhotoIndex(BlockPos pos,
                                            net.minecraft.util.hit.BlockHitResult hit,
                                            Direction facing,
                                            PhotoWallBlockEntity photoWall) {
        double dx = hit.getPos().x - (pos.getX() + 0.5D);
        double dy = hit.getPos().y - (pos.getY() + 0.5D);
        double dz = hit.getPos().z - (pos.getZ() + 0.5D);

        double localX = switch (facing) {
            case NORTH -> dx;
            case SOUTH -> -dx;
            case WEST -> -dz;
            case EAST -> dz;
            default -> dx;
        };
        double localY = dy;

        int closestIndex = -1;
        double closestDistance = Double.MAX_VALUE;

        for (int i = 0; i < photoWall.getPhotos().size(); i++) {
            if (photoWall.getPhotos().get(i).isEmpty()) {
                continue;
            }

            double offsetX = localX - PHOTO_X_OFFSETS[i];
            double offsetY = localY - PHOTO_Y_OFFSETS[i];
            if (Math.abs(offsetX) > PHOTO_HALF_WIDTH || Math.abs(offsetY) > PHOTO_HALF_HEIGHT) {
                continue;
            }

            double distance = offsetX * offsetX + offsetY * offsetY;
            if (distance < closestDistance) {
                closestDistance = distance;
                closestIndex = i;
            }
        }

        return closestIndex;
    }
}
