package com.dvsh_mods.uni_workwear_models.sonic;

import com.dvsh_mods.uni_workwear_models.network.SyncSonicRingsPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportRuntime;
import com.dvsh_mods.uni_workwear_models.story.StoryUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public final class SonicRingProgressManager {
    public static final int PERSONAL_GOAL = 15;
    public static final int TOTAL_GOAL_TWO_PLAYERS = 30;
    public static final int MARIO_GOAL = 30;
    public static final int REACTIVE_GOAL = 15;
    public static final int GORGONA_GOAL = 20;

    private static final double TP_X = 167.41D;
    private static final double TP_Y = -39.00D;
    private static final double TP_Z = 140.62D;
    private static final float TP_YAW = 1062.91F;
    private static final float TP_PITCH = -11.10F;
    private static final int COLOR_RICK = 0xAAEFE2;

    private static final Map<UUID, Integer> PLAYER_RINGS = new HashMap<>();
    private static final Map<UUID, Integer> MARIO_COINS = new HashMap<>();
    private static final Map<UUID, Integer> REACTIVE_BALANCE = new HashMap<>();
    private static final Map<UUID, Integer> GORGONA_DUST = new HashMap<>();
    private static final Set<UUID> MARIO_TP_DONE = new HashSet<>();
    private static final Set<UUID> REACTIVE_TP_DONE = new HashSet<>();
    private static final Set<UUID> GORGONA_TP_DONE = new HashSet<>();
    private static final Queue<PendingMessage> MESSAGE_QUEUE = new ArrayDeque<>();
    private static boolean initialized = false;
    private static boolean reactiveIntroSent = false;

    private SonicRingProgressManager() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(SonicRingProgressManager::onTick);
    }

    public static void addRing(ServerPlayerEntity player) {
        int current = getPlayerRings(player);
        if (current >= PERSONAL_GOAL) {
            player.sendMessage(Text.literal("[Sonic] Лимит колец для игрока: " + PERSONAL_GOAL).formatted(Formatting.YELLOW), true);
            syncPlayer(player);
            return;
        }

        PLAYER_RINGS.put(player.getUuid(), current + 1);
        syncAll(player.getServer());

        int personalNow = getPlayerRings(player);
        int totalNow = getTotalRings();
        int totalGoal = getTotalGoal(player.getServer());
        Text progress = Text.literal("[Sonic] Кольца: " + personalNow + "/" + PERSONAL_GOAL + " | " + totalNow + "/" + totalGoal)
                .formatted(Formatting.AQUA);
        player.sendMessage(progress, true);

        if (totalNow >= totalGoal) {
            teleportAllToSalon(player.getServer());
        }
    }

    public static int getPlayerRings(ServerPlayerEntity player) {
        return PLAYER_RINGS.getOrDefault(player.getUuid(), 0);
    }

    public static int getTotalRings() {
        int sum = 0;
        for (Integer value : PLAYER_RINGS.values()) {
            sum += Math.min(value, PERSONAL_GOAL);
        }
        return Math.min(sum, TOTAL_GOAL_TWO_PLAYERS);
    }

    public static int getTotalGoal(MinecraftServer server) {
        int participants = 0;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!player.isSpectator()) {
                participants++;
            }
        }
        participants = Math.max(1, Math.min(2, participants));
        return participants * PERSONAL_GOAL;
    }

    public static void syncPlayer(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new SyncSonicRingsPayload(
                getPlayerRings(player),
                getTotalRings(),
                PERSONAL_GOAL,
                getTotalGoal(player.getServer()),
                getMarioCoins(player),
                getReactiveBalance(player),
                getGorgonaDust(player)
        ));
    }

    public static void syncAll(MinecraftServer server) {
        for (ServerPlayerEntity target : server.getPlayerManager().getPlayerList()) {
            syncPlayer(target);
        }
    }

    public static void resetPlayer(ServerPlayerEntity player) {
        PLAYER_RINGS.put(player.getUuid(), 0);
        MARIO_COINS.put(player.getUuid(), 0);
        REACTIVE_BALANCE.put(player.getUuid(), 0);
        GORGONA_DUST.put(player.getUuid(), 0);
        MARIO_TP_DONE.remove(player.getUuid());
        REACTIVE_TP_DONE.remove(player.getUuid());
        GORGONA_TP_DONE.remove(player.getUuid());
        syncAll(player.getServer());
    }

    public static void resetAll(MinecraftServer server) {
        PLAYER_RINGS.clear();
        MARIO_COINS.clear();
        REACTIVE_BALANCE.clear();
        GORGONA_DUST.clear();
        MARIO_TP_DONE.clear();
        REACTIVE_TP_DONE.clear();
        GORGONA_TP_DONE.clear();
        reactiveIntroSent = false;
        syncAll(server);
    }

    public static int getMarioCoins(ServerPlayerEntity player) {
        return MARIO_COINS.getOrDefault(player.getUuid(), 0);
    }

    public static int getReactiveBalance(ServerPlayerEntity player) {
        return REACTIVE_BALANCE.getOrDefault(player.getUuid(), 0);
    }

    public static int getGorgonaDust(ServerPlayerEntity player) {
        return GORGONA_DUST.getOrDefault(player.getUuid(), 0);
    }

    public static void addMarioCoin(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        MARIO_COINS.put(player.getUuid(), getMarioCoins(player) + amount);
        syncAll(player.getServer());
        maybeTeleportMario(player);
    }

    public static void addReactive(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        int before = getReactiveBalance(player);
        int after = before + amount;
        REACTIVE_BALANCE.put(player.getUuid(), after);
        syncAll(player.getServer());
        if (!reactiveIntroSent && before == 0 && after > 0) {
            reactiveIntroSent = true;
            ServerWorld world = player.getServerWorld();
            StoryUtils.broadcast(world, "Рик", COLOR_RICK,
                    "Ха! Если вы думаете, что это сложно — вспомните, кто создал портал между измерениями, а?");
            queueMessage(world, 40, "Рик", COLOR_RICK, "Вот и думайте.");
        }
        maybeTeleportReactive(player);
    }

    public static void addGorgonaDust(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        GORGONA_DUST.put(player.getUuid(), getGorgonaDust(player) + amount);
        syncAll(player.getServer());
        maybeTeleportGorgona(player);
    }

    public static boolean setCounter(ServerPlayerEntity player, String type, int value) {
        int safe = Math.max(0, value);
        switch (type) {
            case "sonic" -> PLAYER_RINGS.put(player.getUuid(), safe);
            case "mario" -> MARIO_COINS.put(player.getUuid(), safe);
            case "reactive" -> REACTIVE_BALANCE.put(player.getUuid(), safe);
            case "gorgona" -> GORGONA_DUST.put(player.getUuid(), safe);
            default -> {
                return false;
            }
        }
        syncAll(player.getServer());
        if ("mario".equals(type)) {
            if (safe < MARIO_GOAL) {
                MARIO_TP_DONE.remove(player.getUuid());
            } else {
                maybeTeleportMario(player);
            }
        }
        if ("reactive".equals(type)) {
            if (safe < REACTIVE_GOAL) {
                REACTIVE_TP_DONE.remove(player.getUuid());
            } else {
                maybeTeleportReactive(player);
            }
        }
        if ("gorgona".equals(type)) {
            if (safe < GORGONA_GOAL) {
                GORGONA_TP_DONE.remove(player.getUuid());
            } else {
                maybeTeleportGorgona(player);
            }
        }
        return true;
    }

    public static int getCounter(ServerPlayerEntity player, String type) {
        return switch (type) {
            case "sonic" -> getPlayerRings(player);
            case "mario" -> getMarioCoins(player);
            case "reactive" -> getReactiveBalance(player);
            case "gorgona" -> getGorgonaDust(player);
            default -> -1;
        };
    }

    private static void teleportAllToSalon(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null) {
            return;
        }
        StoryTeleportRuntime.startWithFadeCoords(world, TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);


        int reachedGoal = getTotalGoal(server);
        Text done = Text.literal("[Sonic] Собрано " + reachedGoal + "/" + reachedGoal + " колец. Телепорт в салон.")
                .formatted(Formatting.GREEN);
        server.getPlayerManager().broadcast(done, false);
    }

    private static void maybeTeleportMario(ServerPlayerEntity player) {
        if (getMarioCoins(player) < MARIO_GOAL) {
            return;
        }
        if (MARIO_TP_DONE.contains(player.getUuid())) {
            return;
        }
        MARIO_TP_DONE.add(player.getUuid());
        StoryTeleportRuntime.startWithFadeForPlayer(player, TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);
    }

    private static void maybeTeleportReactive(ServerPlayerEntity player) {
        if (getReactiveBalance(player) < REACTIVE_GOAL) {
            return;
        }
        if (REACTIVE_TP_DONE.contains(player.getUuid())) {
            return;
        }
        REACTIVE_TP_DONE.add(player.getUuid());
        StoryTeleportRuntime.startWithFadeForPlayer(player, TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);
    }

    private static void maybeTeleportGorgona(ServerPlayerEntity player) {
        if (getGorgonaDust(player) < GORGONA_GOAL) {
            return;
        }
        if (GORGONA_TP_DONE.contains(player.getUuid())) {
            return;
        }
        GORGONA_TP_DONE.add(player.getUuid());
        StoryTeleportRuntime.startWithFadeForPlayer(player, TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);
    }

    private static void queueMessage(ServerWorld world, int delayTicks, String speaker, int color, String message) {
        if (world == null) {
            return;
        }
        long executeAt = world.getTime() + Math.max(0, delayTicks);
        MESSAGE_QUEUE.add(new PendingMessage(world.getRegistryKey(), executeAt, speaker, color, message));
    }

    private static void onTick(MinecraftServer server) {
        if (MESSAGE_QUEUE.isEmpty()) {
            return;
        }
        var iterator = MESSAGE_QUEUE.iterator();
        while (iterator.hasNext()) {
            PendingMessage pending = iterator.next();
            ServerWorld world = server.getWorld(pending.worldKey());
            if (world == null) {
                iterator.remove();
                continue;
            }
            if (world.getTime() < pending.executeAtTick()) {
                continue;
            }
            StoryUtils.broadcast(world, pending.speaker(), pending.color(), pending.message());
            iterator.remove();
        }
    }

    private record PendingMessage(RegistryKey<World> worldKey, long executeAtTick, String speaker, int color,
                                  String message) {
    }
}


