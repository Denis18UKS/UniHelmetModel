package com.dvsh_mods.uni_workwear_models.block;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.sonic.SonicRingProgressManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

public class SonicRingBlock extends Block {

    public SonicRingBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        tryCollect(world, pos, player);
        return ActionResult.SUCCESS;
    }

    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (entity instanceof PlayerEntity player) {
            tryCollect(world, pos, player);
        }
        super.onEntityCollision(state, world, pos, entity);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
        return VoxelShapes.empty();
    }

    private void tryCollect(World world, BlockPos pos, PlayerEntity player) {
        if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return;
        }

        if (!(player.getInventory().getArmorStack(3).getItem() instanceof SonicHairItem)) {
            player.sendMessage(Text.literal("§eНаденьте причёску Соника, чтобы собирать кольца."), true);
            return;
        }

        world.removeBlock(pos, false);
        world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8F, 1.8F);
        SonicRingProgressManager.addRing(serverPlayer);
    }
}
