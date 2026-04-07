package com.z_mods.atm.ghost;

import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.util.RoleStorage;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GhostPhaseRules {
    private static final Set<String> PASSABLE_BLOCKS = ConcurrentHashMap.newKeySet();

    private GhostPhaseRules() {
    }

    public static void replaceAll(Set<String> blockIds) {
        PASSABLE_BLOCKS.clear();
        if (blockIds != null) {
            PASSABLE_BLOCKS.addAll(blockIds);
        }
    }

    public static boolean canGhostPass(Entity entity, BlockState state) {
        if (entity == null || state == null || !isGhostEntity(entity)) {
            return false;
        }
        String blockId = Registries.BLOCK.getId(state.getBlock()).toString();
        return PASSABLE_BLOCKS.contains(blockId);
    }

    private static boolean isGhostEntity(Entity entity) {
        if (entity instanceof PlayerEntity player) {
            String clientRole = RoleStorage.getPlayerRole(player.getUuid());
            if ("ghost".equalsIgnoreCase(clientRole)) {
                return true;
            }
            if (entity.getWorld().isClient()) {
                return false;
            }
            return "ghost".equalsIgnoreCase(RoleCommand.getPlayerRole(player.getUuid()));
        }

        String entityPath = Registries.ENTITY_TYPE.getId(entity.getType()).getPath();
        return entityPath.contains("ghost") || (entity instanceof MobEntity mob && mob.getName().getString().toLowerCase().contains("ghost"));
    }
}
