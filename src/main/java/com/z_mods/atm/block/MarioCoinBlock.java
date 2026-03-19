package com.z_mods.atm.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MarioCoinBlock extends Block {
    
    public MarioCoinBlock(Settings settings) {
        super(settings);
    }
    
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            player.sendMessage(Text.literal("В§eР’С‹ РєРѕСЃРЅСѓР»РёСЃСЊ РјРѕРЅРµС‚РєРё РњР°СЂРёРѕ!"), true);
        }
        return ActionResult.SUCCESS;
    }
}