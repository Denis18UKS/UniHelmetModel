package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CameraViewState {
    private static final Map<UUID, Snapshot> SNAPSHOTS = new ConcurrentHashMap<>();

    private CameraViewState() {}

    public static void enter(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        SNAPSHOTS.put(player.getUuid(), new Snapshot(
                player.getServerWorld().getRegistryKey(),
                player.getPos(),
                player.getYaw(),
                player.getPitch()
        ));
    }

    public static boolean hasSnapshot(UUID playerId) {
        return SNAPSHOTS.containsKey(playerId);
    }

    public static void ensureEnter(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        if (!hasSnapshot(player.getUuid())) {
            enter(player);
        }
    }

    public static void exit(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        Snapshot snapshot = SNAPSHOTS.remove(player.getUuid());
        if (snapshot == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerWorld targetWorld = server.getWorld(snapshot.worldKey());
        if (targetWorld == null) {
            targetWorld = player.getServerWorld();
        }
        Vec3d pos = snapshot.pos();
        player.teleport(targetWorld, pos.x, pos.y, pos.z, snapshot.yaw(), snapshot.pitch());
    }

    private record Snapshot(net.minecraft.registry.RegistryKey<World> worldKey,
                            Vec3d pos,
                            float yaw,
                            float pitch) {
    }
}
