package com.z_mods.atm.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoleStorage {
    private static final Map<UUID, String> clientPlayerRoles = new HashMap<>();
    
    public static void setPlayerRole(UUID playerUuid, String role) {
        clientPlayerRoles.put(playerUuid, role);
    }
    
    public static String getPlayerRole(UUID playerUuid) {
        return clientPlayerRoles.get(playerUuid);
    }
    
    public static void removePlayer(UUID playerUuid) {
        clientPlayerRoles.remove(playerUuid);
    }
}