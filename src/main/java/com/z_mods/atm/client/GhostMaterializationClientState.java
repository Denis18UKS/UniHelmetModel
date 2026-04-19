package com.z_mods.atm.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GhostMaterializationClientState {
    private static final Map<UUID, Long> MATERIALIZED_UNTIL = new ConcurrentHashMap<>();

    private GhostMaterializationClientState() {
    }

    public static void set(UUID playerUuid, int ticksLeft) {
        if (playerUuid == null) {
            return;
        }
        if (ticksLeft <= 0) {
            MATERIALIZED_UNTIL.remove(playerUuid);
        } else {
            MATERIALIZED_UNTIL.put(playerUuid, System.currentTimeMillis() + ticksLeft * 50L);
        }
    }

    public static boolean isMaterialized(UUID playerUuid) {
        if (playerUuid == null) {
            return false;
        }
        Long endMillis = MATERIALIZED_UNTIL.get(playerUuid);
        if (endMillis == null) {
            return false;
        }
        if (endMillis <= System.currentTimeMillis()) {
            MATERIALIZED_UNTIL.remove(playerUuid);
            return false;
        }
        return true;
    }
}
