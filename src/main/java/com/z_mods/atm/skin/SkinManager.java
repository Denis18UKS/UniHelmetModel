package com.z_mods.atm.skin;

import net.minecraft.client.util.SkinTextures;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SkinManager {
    public static final Identifier GHOST_SKIN = Identifier.of("atm", "textures/entity/ghost_women.png");

    private static final Map<UUID, String> PLAYER_SKINS = new ConcurrentHashMap<>();

    private SkinManager() {
    }

    public static void setPlayerSkin(UUID playerId, String skinName) {
        if (playerId == null || skinName == null || skinName.isBlank()) {
            return;
        }
        PLAYER_SKINS.put(playerId, skinName);
    }

    public static void resetPlayerSkin(UUID playerId) {
        if (playerId != null) {
            PLAYER_SKINS.remove(playerId);
        }
    }

    public static String getPlayerSkin(UUID playerId) {
        return playerId == null ? null : PLAYER_SKINS.get(playerId);
    }

    public static boolean isSkinValidForRole(String skinName, String role) {
        return "ghost".equals(role) && "ghost_women".equals(skinName);
    }

    public static Identifier getSkinTexture(UUID playerId, String role) {
        String selected = getPlayerSkin(playerId);
        if (!"ghost".equals(role) || !"ghost_women".equals(selected)) {
            return null;
        }
        return GHOST_SKIN;
    }

    public static SkinTextures.Model getSkinModel(UUID playerId, String role, SkinTextures.Model fallback) {
        return getSkinTexture(playerId, role) == null ? fallback : SkinTextures.Model.SLIM;
    }

    public static void syncPlayer(ServerPlayerEntity player) {
        // Skin state is kept in memory and synced by the role/skin commands.
    }
}
