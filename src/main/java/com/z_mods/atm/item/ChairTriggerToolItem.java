package com.dvsh_mods.uni_workwear_models.item;

import com.dvsh_mods.uni_workwear_models.story.StoryTriggerMode;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerPlacer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ChairTriggerToolItem extends Item {
    public ChairTriggerToolItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) return TypedActionResult.pass(stack);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);
        if (!player.hasPermissionLevel(2)) return TypedActionResult.fail(stack);

        if (player.isSneaking()) {
            StoryTriggerMode previous = StoryTriggerPlacer.getMode(player);
            if (previous == StoryTriggerMode.ROUTE) {
                StoryTriggerPlacer.clearPendingSelections(player);
            }
            StoryTriggerPlacer.cycleMode(player);
            return TypedActionResult.success(stack);
        }

        player.sendMessage(Text.literal("§e[TriggerTool] ПКМ по блоку = поставить/редактировать trigger, Shift+ПКМ = сменить режим"), true);
        StoryTriggerPlacer.openNearestEditor(player);
        return TypedActionResult.success(stack);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient()) return ActionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!player.hasPermissionLevel(2)) return ActionResult.FAIL;
        StoryTriggerPlacer.handleBlockUse(player, context.getBlockPos());
        return ActionResult.SUCCESS;
    }
}
