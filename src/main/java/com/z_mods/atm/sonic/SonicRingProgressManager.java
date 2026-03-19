package com.z_mods.atm.sonic;

import com.z_mods.atm.network.SyncSonicRingsPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SonicRingProgressManager {
    public static final int PERSONAL_GOAL = 100;
    private static final int DEFAULT_TOTAL_GOAL = 1000;

    private static final Map<UUID, Counters> COUNTERS = new ConcurrentHashMap<>();

    private SonicRingProgressManager() {
    }

    public static void init() {
    }

    public static void addRing(ServerPlayerEntity player) {
        change(player, c -> c.rings++);
    }

    public static void addMarioCoin(ServerPlayerEntity player, int amount) {
        change(player, c -> c.marioCoins += Math.max(0, amount));
    }

    public static void addReactive(ServerPlayerEntity player, int amount) {
        change(player, c -> c.reactive += Math.max(0, amount));
    }

    public static void addGorgonaDust(ServerPlayerEntity player, int amount) {
        change(player, c -> c.gorgona += Math.max(0, amount));
    }

    public static void resetPlayer(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        COUNTERS.remove(player.getUuid());
        syncPlayer(player);
    }

    public static void resetAll(MinecraftServer server) {
        COUNTERS.clear();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            syncPlayer(player);
        }
    }

    public static boolean setCounter(ServerPlayerEntity player, String type, int value) {
        if (player == null || type == null) {
            return false;
        }
        Counters counters = state(player);
        int safe = Math.max(0, value);
        boolean known = switch (type) {
            case "sonic" -> {
                counters.rings = safe;
                yield true;
            }
            case "mario" -> {
                counters.marioCoins = safe;
                yield true;
            }
            case "reactive" -> {
                counters.reactive = safe;
                yield true;
            }
            case "gorgona" -> {
                counters.gorgona = safe;
                yield true;
            }
            default -> false;
        };
        if (known) {
            syncPlayer(player);
        }
        return known;
    }

    public static int getTotalRings() {
        return COUNTERS.values().stream().mapToInt(c -> c.rings).sum();
    }

    public static int getPlayerRings(ServerPlayerEntity player) {
        return player == null ? 0 : state(player).rings;
    }

    public static int getTotalGoal(MinecraftServer server) {
        int players = server == null ? 0 : Math.max(1, server.getPlayerManager().getCurrentPlayerCount());
        return Math.max(DEFAULT_TOTAL_GOAL, players * PERSONAL_GOAL);
    }

    public static int getMarioCoins(ServerPlayerEntity player) {
        return player == null ? 0 : state(player).marioCoins;
    }

    public static int getReactiveBalance(ServerPlayerEntity player) {
        return player == null ? 0 : state(player).reactive;
    }

    public static int getGorgonaDust(ServerPlayerEntity player) {
        return player == null ? 0 : state(player).gorgona;
    }

    public static void syncPlayer(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        Counters counters = state(player);
        ServerPlayNetworking.send(player, new SyncSonicRingsPayload(
                counters.rings,
                getTotalRings(),
                PERSONAL_GOAL,
                getTotalGoal(player.getServer()),
                counters.marioCoins,
                counters.reactive,
                counters.gorgona));
    }

    private static void change(ServerPlayerEntity player, java.util.function.Consumer<Counters> action) {
        if (player == null) {
            return;
        }
        action.accept(state(player));
        syncPlayer(player);
    }

    private static Counters state(ServerPlayerEntity player) {
        return COUNTERS.computeIfAbsent(player.getUuid(), ignored -> new Counters());
    }

    private static final class Counters {
        int rings;
        int marioCoins;
        int reactive;
        int gorgona;
    }
}
