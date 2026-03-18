package com.dvsh_mods.uni_workwear_models.item;

import com.dvsh_mods.uni_workwear_models.command.SonicCurveCommand;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SonicCurveStickItem extends Item {
    public SonicCurveStickItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) {
            return ActionResult.PASS;
        }

        Direction side = context.getSide();
        BlockPos blockPos = context.getBlockPos();

        boolean ok;
        if (player.isSneaking()) {
            // Sneak + right click sets trigger position for the currently edited curve.
            ok = SonicCurveCommand.setTriggerFromTool(player, blockPos);
        } else {
            // Point is placed slightly above the clicked surface to avoid z-fighting/same-point spam.
            Vec3d pos = context.getHitPos().add(
                    side.getOffsetX() * 0.01D,
                    side.getOffsetY() * 0.01D,
                    side.getOffsetZ() * 0.01D
            );
            ok = SonicCurveCommand.addPointFromTool(player, pos, side);
        }

        if (ok) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.6F, 1.35F);
            return ActionResult.SUCCESS;
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_NOTE_BLOCK_BASS, SoundCategory.PLAYERS, 0.45F, 0.8F);
        return ActionResult.CONSUME;
    }
}
