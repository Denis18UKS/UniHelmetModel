package com.z_mods.atm.item;

import com.z_mods.atm.block.PhotoWallBlock;
import com.z_mods.atm.block.entity.PhotoWallBlockEntity;
import com.z_mods.atm.init.ModBlocks;
import com.z_mods.atm.client.PhotoCameraScreen;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class PrintedPhotoItem extends Item {
    public PrintedPhotoItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(net.minecraft.item.ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        Direction side = context.getSide();
        ItemStack stack = context.getStack();
        var player = context.getPlayer();

        if (player == null || !player.isCreative()) {
            return ActionResult.PASS;
        }

        if (side.getAxis().isVertical()) {
            return ActionResult.PASS;
        }

        ActionResult existingResult = tryAddToExisting(world, pos, stack);
        if (existingResult.isAccepted()) {
            if (!world.isClient()) {
                decrementStack(context);
            }
            return ActionResult.SUCCESS;
        }

        BlockPos placePos = pos.offset(side);
        if (!world.getBlockState(placePos).isReplaceable()) {
            return ActionResult.PASS;
        }
        if (!PhotoWallBlock.canAttach(world, placePos, side)) {
            return ActionResult.PASS;
        }

        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        world.setBlockState(placePos, ModBlocks.PHOTO_WALL.getDefaultState().with(PhotoWallBlock.FACING, side), Block.NOTIFY_ALL);
        var blockEntity = world.getBlockEntity(placePos);
        if (blockEntity instanceof PhotoWallBlockEntity photoWall && photoWall.addPhoto(stack)) {
            decrementStack(context);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                client.setScreen(new PhotoCameraScreen(stack.copy(), null, false));
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.atm.printed_photo.view"));
    }

    private static ActionResult tryAddToExisting(World world, BlockPos pos, ItemStack stack) {
        var blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof PhotoWallBlockEntity photoWall) {
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            return photoWall.addPhoto(stack) ? ActionResult.SUCCESS : ActionResult.PASS;
        }
        return ActionResult.PASS;
    }

    private static void decrementStack(net.minecraft.item.ItemUsageContext context) {
        if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
            context.getStack().decrement(1);
        }
    }
}
