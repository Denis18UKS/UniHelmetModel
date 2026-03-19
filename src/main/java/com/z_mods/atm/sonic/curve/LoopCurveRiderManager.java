package com.z_mods.atm.sonic.curve;

import net.minecraft.entity.player.PlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LoopCurveRiderManager {
    private static final Map<UUID, LoopCurveRider> RIDERS = new ConcurrentHashMap<>();

    private LoopCurveRiderManager() {
    }

    public static boolean isRiding(PlayerEntity player) {
        return player != null && RIDERS.containsKey(player.getUuid());
    }

    public static LoopCurveRider getRider(PlayerEntity player) {
        return player == null ? null : RIDERS.get(player.getUuid());
    }

    public static void startRiding(PlayerEntity player, LoopCurve curve) {
        if (player == null || curve == null) {
            return;
        }
        RIDERS.put(player.getUuid(), new LoopCurveRider(curve));
    }

    public static void tick(PlayerEntity player) {
        LoopCurveRider rider = getRider(player);
        if (rider == null) {
            return;
        }
        rider.tick();
        if (!rider.isActive()) {
            RIDERS.remove(player.getUuid());
        }
    }

    public static void stopRiding(PlayerEntity player) {
        if (player != null) {
            RIDERS.remove(player.getUuid());
        }
    }
}
