package com.z_mods.atm.item;

import com.z_mods.atm.ghost.GhostPhaseState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.List;

public class GhostPhaseConfiguratorItem extends Item {
    private static final String APPLY_MODE_KEY = "ApplyMode";
    private static final String TARGET_SCOPE_KEY = "TargetScope";

    public GhostPhaseConfiguratorItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            TargetScope next = getTargetScope(stack) == TargetScope.ALL_DOORS ? TargetScope.SINGLE_BLOCK : TargetScope.ALL_DOORS;
            setTargetScope(stack, next);
            if (!world.isClient()) {
                user.sendMessage(Text.translatable("message.atm.ghost_phase.scope", Text.translatable(next.translationKey)), true);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        ApplyMode next = getApplyMode(stack) == ApplyMode.PASSABLE ? ApplyMode.BLOCKED : ApplyMode.PASSABLE;
        setApplyMode(stack, next);
        if (!world.isClient()) {
            user.sendMessage(Text.translatable("message.atm.ghost_phase.mode", Text.translatable(next.translationKey)), true);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!(context.getWorld() instanceof ServerWorld serverWorld)) {
            return ActionResult.SUCCESS;
        }

        ItemStack stack = context.getStack();
        ApplyMode mode = getApplyMode(stack);
        TargetScope scope = getTargetScope(stack);
        GhostPhaseState phaseState = GhostPhaseState.get(serverWorld);
        List<String> changedIds = resolveTargets(serverWorld.getBlockState(context.getBlockPos()), scope);

        for (String blockId : changedIds) {
            phaseState.setPassable(blockId, mode == ApplyMode.PASSABLE);
        }
        phaseState.syncAll(serverWorld);

        if (context.getPlayer() != null) {
            context.getPlayer().sendMessage(
                    Text.translatable(
                            mode == ApplyMode.PASSABLE ? "message.atm.ghost_phase.passable" : "message.atm.ghost_phase.blocked",
                            scope == TargetScope.ALL_DOORS
                                    ? Text.translatable("message.atm.ghost_phase.all_doors")
                                    : changedIds.getFirst()),
                    true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.atm.ghost_phase_tool.mode", Text.translatable(getApplyMode(stack).translationKey)));
        tooltip.add(Text.translatable("tooltip.atm.ghost_phase_tool.scope", Text.translatable(getTargetScope(stack).translationKey)));
        tooltip.add(Text.translatable("tooltip.atm.ghost_phase_tool.use"));
        tooltip.add(Text.translatable("tooltip.atm.ghost_phase_tool.crouch"));
    }

    private static List<String> resolveTargets(BlockState clickedState, TargetScope scope) {
        if (scope == TargetScope.ALL_DOORS) {
            List<String> ids = new ArrayList<>();
            for (Block block : Registries.BLOCK) {
                if (block instanceof DoorBlock) {
                    ids.add(Registries.BLOCK.getId(block).toString());
                }
            }
            return ids;
        }
        return List.of(Registries.BLOCK.getId(clickedState.getBlock()).toString());
    }

    private static ApplyMode getApplyMode(ItemStack stack) {
        String value = getData(stack).getString(APPLY_MODE_KEY);
        return "blocked".equals(value) ? ApplyMode.BLOCKED : ApplyMode.PASSABLE;
    }

    private static void setApplyMode(ItemStack stack, ApplyMode mode) {
        NbtCompound nbt = getData(stack);
        nbt.putString(APPLY_MODE_KEY, mode.id);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    private static TargetScope getTargetScope(ItemStack stack) {
        String value = getData(stack).getString(TARGET_SCOPE_KEY);
        return "all_doors".equals(value) ? TargetScope.ALL_DOORS : TargetScope.SINGLE_BLOCK;
    }

    private static void setTargetScope(ItemStack stack, TargetScope scope) {
        NbtCompound nbt = getData(stack);
        nbt.putString(TARGET_SCOPE_KEY, scope.id);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    private static NbtCompound getData(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }

    private enum ApplyMode {
        PASSABLE("passable", "mode.atm.ghost_phase.passable"),
        BLOCKED("blocked", "mode.atm.ghost_phase.blocked");

        private final String id;
        private final String translationKey;

        ApplyMode(String id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }
    }

    private enum TargetScope {
        SINGLE_BLOCK("single_block", "scope.atm.ghost_phase.single"),
        ALL_DOORS("all_doors", "scope.atm.ghost_phase.all_doors");

        private final String id;
        private final String translationKey;

        TargetScope(String id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }
    }
}
