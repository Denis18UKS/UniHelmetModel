package com.dvsh_mods.uni_workwear_models.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerVisibilityClientState {
    private static final Map<UUID, Boolean> VISIBILITY = new ConcurrentHashMap<>();

    private PlayerVisibilityClientState() {
    }

    public static void setVisible(UUID uuid, boolean visible) {
        if (uuid == null) return;
        VISIBILITY.put(uuid, visible);
    }

    public static boolean isVisible(UUID uuid) {
        if (uuid == null) return true;
        return VISIBILITY.getOrDefault(uuid, true);
    }
}
