package com.z_mods.atm.skin;

import net.minecraft.client.util.SkinTextures;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SkinManager {
    public static final Map<String, Identifier> FIXPLAY_SKINS = Collections.unmodifiableMap(Map.of(
            "igrok", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "science", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "lisik", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "super_cat", Identifier.of("minecraft", "textures/entity/player/slim/alex.png")));

    public static final Map<String, Identifier> UNIKROL_SKINS = Collections.unmodifiableMap(Map.of(
            "igrok", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "science", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "lisik", Identifier.of("minecraft", "textures/entity/player/wide/steve.png"),
            "ladybag", Identifier.of("minecraft", "textures/entity/player/slim/alex.png")));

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
        if (skinName == null || role == null) {
            return false;
        }
        return switch (role) {
            case "F1xPlay" -> FIXPLAY_SKINS.containsKey(skinName);
            case "Unikrol" -> UNIKROL_SKINS.containsKey(skinName);
            case "ghost" -> "ghost_women".equals(skinName);
            default -> false;
        };
    }

    public static Identifier getSkinTexture(UUID playerId, String role) {
        String selected = getPlayerSkin(playerId);
        if (selected == null) {
            return null;
        }
        return switch (role) {
            case "F1xPlay" -> FIXPLAY_SKINS.get(selected);
            case "Unikrol" -> UNIKROL_SKINS.get(selected);
            case "ghost" -> "ghost_women".equals(selected)
                    ? Identifier.of("atm", "textures/entity/ghost_women.png")
                    : null;
            default -> null;
        };
    }

    public static SkinTextures.Model getSkinModel(UUID playerId, String role, SkinTextures.Model fallback) {
        Identifier texture = getSkinTexture(playerId, role);
        if (texture == null) {
            return fallback;
        }
        return switch (role) {
            case "Unikrol" -> SkinTextures.Model.SLIM;
            case "ghost" -> SkinTextures.Model.SLIM;
            default -> SkinTextures.Model.WIDE;
        };
    }

    public static void syncPlayer(ServerPlayerEntity player) {
        // Left intentionally blank: current project keeps skin state in memory and syncs elsewhere.
    }
}
