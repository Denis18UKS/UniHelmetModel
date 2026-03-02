package com.dvsh_mods.uni_workwear_models.item;

import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SonicGravityPaintItem extends Item {
    public SonicGravityPaintItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        Direction side = context.getSide();
        BlockPos targetPos = pos.offset(side);

        BlockState existingState = world.getBlockState(targetPos);
        if (existingState.isOf(ModBlocks.SONIC_GRAVITY_PLATE)) {
            world.removeBlock(targetPos, false);
            world.playSound(null, targetPos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);
            return ActionResult.SUCCESS;
        }

        if (world.isAir(targetPos) || !world.getBlockState(targetPos).isSolid()) {

            BlockState newState = ModBlocks.SONIC_GRAVITY_PLATE.getDefaultState().with(com.dvsh_mods.uni_workwear_models.block.SonicGravityPlateBlock.FACING, side);

            world.setBlockState(targetPos, newState);
            world.playSound(null, targetPos, SoundEvents.BLOCK_AMETHYST_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0f, 1.0f);

            PlayerEntity player = context.getPlayer();
            if (player != null && !player.isCreative()) {
            }

            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }
}