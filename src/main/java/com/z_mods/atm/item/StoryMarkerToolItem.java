package com.z_mods.atm.item;

import com.z_mods.atm.story.StoryMarkerState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public class StoryMarkerToolItem extends Item {
    public StoryMarkerToolItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient()) return ActionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!player.hasPermissionLevel(2)) return ActionResult.FAIL;

        ItemStack stack = context.getStack();
        String markerName = resolveMarkerName(stack);
        if (markerName == null) {
            player.sendMessage(Text.literal("В§eРџРµСЂРµРёРјРµРЅСѓР№С‚Рµ РїСЂРµРґРјРµС‚ РІ РЅР°РєРѕРІР°Р»СЊРЅРµ: СЌС‚Рѕ РёРјСЏ РјР°СЂРєРµСЂР°."), true);
            return ActionResult.CONSUME;
        }

        ServerWorld world = player.getServerWorld();
        BlockPos pos = context.getBlockPos();

        if (player.isSneaking()) {
            StoryMarkerState.get(world).setMarker(markerName, pos);
            player.sendMessage(Text.literal("В§a[Marker] РЎРѕС…СЂР°РЅС‘РЅ: В§f" + markerName + " В§7=> В§b" + pos.toShortString()), true);
        } else {
            BlockPos markerPos = StoryMarkerState.get(world).getMarker(markerName);
            if (markerPos == null) {
                player.sendMessage(Text.literal("В§c[Marker] РќРµ РЅР°Р№РґРµРЅ: " + markerName), true);
                return ActionResult.CONSUME;
            }
            for (ServerPlayerEntity target : world.getPlayers()) {
                target.teleport(world, markerPos.getX() + 0.5, markerPos.getY(), markerPos.getZ() + 0.5,
                        target.getYaw(), target.getPitch());
            }
            player.sendMessage(Text.literal("В§a[Marker] РўРµР»РµРїРѕСЂС‚ РІСЃРµС… РЅР° РјР°СЂРєРµСЂ: В§f" + markerName), true);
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
