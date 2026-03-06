package com.dvsh_mods.uni_workwear_models.item;

import com.dvsh_mods.uni_workwear_models.story.StoryMarkerState;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerMode;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerPlacer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StoryMarkerToolItem extends Item {
    public StoryMarkerToolItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) {
            return TypedActionResult.pass(stack);
        }
        if (!(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.pass(stack);
        }
        if (!player.hasPermissionLevel(2)) {
            return TypedActionResult.fail(stack);
        }

        if (!(stack.getItem() instanceof ChairTriggerToolItem)) {
            return TypedActionResult.pass(stack);
        }

        if (player.isSneaking()) {
            StoryTriggerMode previous = StoryTriggerPlacer.getMode(player);
            if (previous == StoryTriggerMode.ROUTE) {
                StoryTriggerPlacer.finishActiveRoute(player);
            }
            StoryTriggerPlacer.cycleMode(player);
            return TypedActionResult.success(stack);
        }

        player.sendMessage(Text.literal("§e[StoryTrigger] Текущий режим: §f" + StoryTriggerPlacer.getMode(player).displayName()), true);
        return TypedActionResult.success(stack);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient()) return ActionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!player.hasPermissionLevel(2)) return ActionResult.FAIL;

        if (context.getStack().getItem() instanceof ChairTriggerToolItem) {
            StoryTriggerPlacer.handleBlockUse(player, context.getBlockPos());
            return ActionResult.SUCCESS;
        }

        ItemStack stack = context.getStack();
        String markerName = resolveMarkerName(stack);
        if (markerName == null) {
            player.sendMessage(Text.literal("§eПереименуйте предмет в наковальне: это имя маркера."), true);
            return ActionResult.CONSUME;
        }

        ServerWorld world = player.getServerWorld();
        BlockPos pos = context.getBlockPos();

        if (player.isSneaking()) {
            StoryMarkerState.get(world).setMarker(markerName, pos);
            player.sendMessage(Text.literal("§a[Marker] Сохранён: §f" + markerName + " §7=> §b" + pos.toShortString()), true);
        } else {
            BlockPos markerPos = StoryMarkerState.get(world).getMarker(markerName);
            if (markerPos == null) {
                player.sendMessage(Text.literal("§c[Marker] Не найден: " + markerName), true);
                return ActionResult.CONSUME;
            }
            for (ServerPlayerEntity target : world.getPlayers()) {
                target.teleport(world, markerPos.getX() + 0.5, markerPos.getY(), markerPos.getZ() + 0.5,
                        target.getYaw(), target.getPitch());
            }
            player.sendMessage(Text.literal("§a[Marker] Телепорт всех на маркер: §f" + markerName), true);
        }

        return ActionResult.SUCCESS;
    }

    private String resolveMarkerName(ItemStack stack) {
        if (!stack.contains(DataComponentTypes.CUSTOM_NAME)) return null;
        String value = stack.getName().getString();
        if (value == null) return null;
        value = value.trim().toLowerCase();
        return value.isEmpty() ? null : value;
    }
}
