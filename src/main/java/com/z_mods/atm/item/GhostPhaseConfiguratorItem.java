package com.z_mods.atm.item;

import com.z_mods.atm.ghost.GhostPhaseState;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class GhostPhaseConfiguratorItem extends Item {
    public GhostPhaseConfiguratorItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!(context.getWorld() instanceof ServerWorld serverWorld)) {
            return ActionResult.SUCCESS;
        }

        BlockState state = serverWorld.getBlockState(context.getBlockPos());
        String blockId = Registries.BLOCK.getId(state.getBlock()).toString();
        GhostPhaseState phaseState = GhostPhaseState.get(serverWorld);
        boolean passable = !context.getPlayer().isSneaking();
        phaseState.setPassable(blockId, passable);
        phaseState.syncAll(serverWorld);

        if (context.getPlayer() != null) {
            context.getPlayer().sendMessage(
                    Text.translatable(
                            passable ? "message.atm.ghost_phase.passable" : "message.atm.ghost_phase.blocked",
                            blockId),
                    true);
        }
        return ActionResult.SUCCESS;
    }
}
