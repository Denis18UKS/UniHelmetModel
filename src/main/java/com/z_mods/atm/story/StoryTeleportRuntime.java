package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.StartTransitionPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import java.util.UUID;

public final class StoryTeleportRuntime {
    private static final int FADE_TOTAL_TICKS = 40;
    private static final int TELEPORT_DELAY_TICKS = 20;

    private static final Queue<PendingTeleport> QUEUE = new ArrayDeque<>();
    private static boolean initialized = false;

    private StoryTeleportRuntime() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(StoryTeleportRuntime::onTick);
    }

    public static void startWithFade(ServerWorld world, String teleportKey) {
        StoryTeleportCatalog.TeleportPoint point = StoryTeleportCatalog.byKey(teleportKey);
        if (!point.enabled()) {
            return;
        }
        world.getPlayers().forEach(player ->
                ServerPlayNetworking.send(player, new StartTransitionPayload(FADE_TOTAL_TICKS, false, true)));
        QUEUE.add(new PendingTeleport(world.getRegistryKey(), world.getTime() + TELEPORT_DELAY_TICKS, point, null));
    }

    public static void startWithFadeCoords(ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        if (world == null) {
            return;
        }
        world.getPlayers().forEach(player ->
                ServerPlayNetworking.send(player, new StartTransitionPayload(FADE_TOTAL_TICKS, false, true)));
        QUEUE.add(new PendingTeleport(world.getRegistryKey(), world.getTime() + TELEPORT_DELAY_TICKS,
                new StoryTeleportCatalog.TeleportPoint("__direct__", "Direct", x, y, z, yaw, pitch), null));
    }

    public static void startWithFadeForPlayer(ServerPlayerEntity player, double x, double y, double z, float yaw, float pitch) {
        if (player == null || player.getServerWorld() == null) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        ServerPlayNetworking.send(player, new StartTransitionPayload(FADE_TOTAL_TICKS, false, true));
        QUEUE.add(new PendingTeleport(world.getRegistryKey(), world.getTime() + TELEPORT_DELAY_TICKS,
                new StoryTeleportCatalog.TeleportPoint("__direct_player__", "Direct", x, y, z, yaw, pitch),
                player.getUuid()));
    }

    private static void onTick(MinecraftServer server) {
        if (QUEUE.isEmpty()) {
            return;
        }
        Iterator<PendingTeleport> iterator = QUEUE.iterator();
        while (iterator.hasNext()) {
            PendingTeleport pending = iterator.next();
            ServerWorld world = server.getWorld(pending.worldKey());
            if (world == null) {
                iterator.remove();
                continue;
            }
            if (world.getTime() < pending.executeAtTick()) {
                continue;
            }
            StoryTeleportCatalog.TeleportPoint point = pending.point();
            if (pending.targetId() == null) {
                StoryUtils.teleportAllImmediate(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch());
            } else {
                ServerPlayerEntity target = server.getPlayerManager().getPlayer(pending.targetId());
                if (target != null) {
                    target.teleport(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch());
                }
            }
            iterator.remove();
        }
    }

    private record PendingTeleport(RegistryKey<World> worldKey, long executeAtTick, StoryTeleportCatalog.TeleportPoint point,
                                   UUID targetId) {
    }
}
