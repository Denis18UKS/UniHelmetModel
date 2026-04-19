package com.z_mods.atm.ghost;

import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.network.SyncGhostMaterializationPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GhostMaterializationManager {
    public static final int MATERIALIZATION_TICKS = 100;

    private static final Map<UUID, Long> MATERIALIZED_UNTIL = new ConcurrentHashMap<>();

    private GhostMaterializationManager() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(GhostMaterializationManager::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> syncAllTo(handler.getPlayer()));
    }

    public static void activate(ServerPlayerEntity player) {
        if (player == null || !"ghost".equalsIgnoreCase(RoleCommand.getPlayerRole(player))) {
            return;
        }

        long endMillis = System.currentTimeMillis() + MATERIALIZATION_TICKS * 50L;
        MATERIALIZED_UNTIL.put(player.getUuid(), endMillis);
        sync(player.getServer(), player.getUuid(), MATERIALIZATION_TICKS);
    }

    private static void tick(MinecraftServer server) {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Long>> iterator = MATERIALIZED_UNTIL.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            if (entry.getValue() <= now) {
                iterator.remove();
                sync(server, entry.getKey(), 0);
            }
        }
    }

    private static void syncAllTo(ServerPlayerEntity receiver) {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Long> entry : MATERIALIZED_UNTIL.entrySet()) {
            int ticksLeft = (int) Math.max(0L, (entry.getValue() - now + 49L) / 50L);
            if (ticksLeft > 0) {
                ServerPlayNetworking.send(receiver, new SyncGhostMaterializationPayload(entry.getKey(), ticksLeft));
            }
        }
    }

    private static void sync(MinecraftServer server, UUID playerUuid, int ticksLeft) {
        for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(online, new SyncGhostMaterializationPayload(playerUuid, ticksLeft));
        }
    }
}
