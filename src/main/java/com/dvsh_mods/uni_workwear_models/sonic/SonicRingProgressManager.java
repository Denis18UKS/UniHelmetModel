package com.dvsh_mods.uni_workwear_models.sonic;

import com.dvsh_mods.uni_workwear_models.network.SyncSonicRingsPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SonicRingProgressManager {
    public static final int PERSONAL_GOAL = 15;
    public static final int TOTAL_GOAL_TWO_PLAYERS = 30;

    private static final double TP_X = 167.41D;
    private static final double TP_Y = -40.00D;
    private static final double TP_Z = 140.62D;
    private static final float TP_YAW = 1062.91F;
    private static final float TP_PITCH = -11.10F;

    private static final Map<UUID, Integer> PLAYER_RINGS = new HashMap<>();
    private static final Map<UUID, Integer> MARIO_COINS = new HashMap<>();
    private static final Map<UUID, Integer> REACTIVE_BALANCE = new HashMap<>();
    private static final Map<UUID, Integer> GORGONA_DUST = new HashMap<>();

    private SonicRingProgressManager() {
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
        syncAll(player.getServer());
    }

    public static void resetAll(MinecraftServer server) {
        PLAYER_RINGS.clear();
        MARIO_COINS.clear();
        REACTIVE_BALANCE.clear();
        GORGONA_DUST.clear();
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
    }

    public static void addReactive(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        REACTIVE_BALANCE.put(player.getUuid(), getReactiveBalance(player) + amount);
        syncAll(player.getServer());
    }

    public static void addGorgonaDust(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        GORGONA_DUST.put(player.getUuid(), getGorgonaDust(player) + amount);
        syncAll(player.getServer());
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
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            player.teleport(server.getOverworld(), TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);
        }

        int reachedGoal = getTotalGoal(server);
        Text done = Text.literal("[Sonic] Собрано " + reachedGoal + "/" + reachedGoal + " колец. Телепорт в салон.")
                .formatted(Formatting.GREEN);
        server.getPlayerManager().broadcast(done, false);
    }
}
