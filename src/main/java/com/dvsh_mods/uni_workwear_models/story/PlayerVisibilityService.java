package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.SyncPlayerVisibilityPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.UUID;

public final class PlayerVisibilityService {
    private PlayerVisibilityService() {
    }

    public static void setVisible(ServerWorld world, UUID uuid, boolean visible) {
        if (world == null || uuid == null) return;
        PlayerVisibilityState.get(world).setVisible(uuid, visible);
        broadcast(world.getServer(), uuid, visible);
    }

    public static boolean isVisible(ServerWorld world, UUID uuid) {
        if (world == null || uuid == null) return true;
        return PlayerVisibilityState.get(world).isVisible(uuid);
    }

    public static void syncAllToPlayer(ServerWorld world, ServerPlayerEntity player) {
        if (world == null || player == null) return;
        for (UUID hidden : PlayerVisibilityState.get(world).getHiddenPlayers()) {
            ServerPlayNetworking.send(player, new SyncPlayerVisibilityPayload(hidden, false));
        }
    }

    private static void broadcast(MinecraftServer server, UUID uuid, boolean visible) {
        if (server == null) return;
        for (ServerPlayerEntity viewer : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(viewer, new SyncPlayerVisibilityPayload(uuid, visible));
        }
    }
}
