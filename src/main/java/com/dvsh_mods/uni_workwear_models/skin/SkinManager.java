package com.dvsh_mods.uni_workwear_models.skin;

import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SkinManager {
    
    // Хранилище выбранных скинов для игроков (UUID -> название скина)
    private static final Map<UUID, String> playerSkins = new HashMap<>();
    
    // Доступные скины для роли F1xPlay
    public static final Map<String, Identifier> FIXPLAY_SKINS = new HashMap<>();
    
    // Доступные скины для роли Unikrol
    public static final Map<String, Identifier> UNIKROL_SKINS = new HashMap<>();
    
    static {
        // Инициализация скинов для F1xPlay - ВСЕ В НИЖНЕМ РЕГИСТРЕ!!!
        FIXPLAY_SKINS.put("igrok", Identifier.of("uni_workwear_models", "textures/skins/f1xplay/fixplay_igrok.png"));
        FIXPLAY_SKINS.put("lisik", Identifier.of("uni_workwear_models", "textures/skins/f1xplay/fixplay_lisik.png"));
        FIXPLAY_SKINS.put("super_cat", Identifier.of("uni_workwear_models", "textures/skins/f1xplay/fixplay_super_cat.png"));
        FIXPLAY_SKINS.put("science", Identifier.of("uni_workwear_models", "textures/skins/f1xplay/science_fixplay.png"));
        
        // Инициализация скинов для Unikrol - ВСЕ В НИЖНЕМ РЕГИСТРЕ!!!
        UNIKROL_SKINS.put("igrok", Identifier.of("uni_workwear_models", "textures/skins/unikrol/uni_igrok.png"));
        UNIKROL_SKINS.put("lisik", Identifier.of("uni_workwear_models", "textures/skins/unikrol/uni_lisik.png"));
        UNIKROL_SKINS.put("ladybag", Identifier.of("uni_workwear_models", "textures/skins/unikrol/uni_ladybag.png"));
        UNIKROL_SKINS.put("science", Identifier.of("uni_workwear_models", "textures/skins/unikrol/science_uni.png"));
    }
    
    /**
     * Устанавливает скин игроку
     */
    public static void setPlayerSkin(UUID playerUuid, String skinName) {
        playerSkins.put(playerUuid, skinName);
        System.out.println("SkinManager: установлен скин " + skinName + " для UUID: " + playerUuid);
    }
    
    /**
     * Получает текущий скин игрока
     */
    public static String getPlayerSkin(UUID playerUuid) {
        return playerSkins.get(playerUuid);
    }
    
    /**
     * Сбрасывает скин игрока (удаляет кастомный скин)
     */
    public static void resetPlayerSkin(UUID playerUuid) {
        playerSkins.remove(playerUuid);
        System.out.println("SkinManager: сброшен скин для UUID: " + playerUuid);
    }
    
    /**
     * Получает текстуру скина для отображения
     */
    public static Identifier getSkinTexture(UUID playerUuid, String playerRole) {
        String skinName = playerSkins.get(playerUuid);
        
        if (skinName == null) {
            return null;
        }
        
        System.out.println("SkinManager: запрос текстуры для роль=" + playerRole + ", скин=" + skinName);
        
        // Возвращаем соответствующий скин в зависимости от роли
        if ("F1xPlay".equals(playerRole)) {
            Identifier tex = FIXPLAY_SKINS.get(skinName);
            System.out.println("SkinManager: текстура F1xPlay: " + tex);
            return tex;
        } else if ("Unikrol".equals(playerRole)) {
            Identifier tex = UNIKROL_SKINS.get(skinName);
            System.out.println("SkinManager: текстура Unikrol: " + tex);
            return tex;
        }
        
        System.out.println("SkinManager: неизвестная роль: " + playerRole);
        return null;
    }

    /**
     * Возвращает модель скина (STEVE/SLIM).
     */
    public static SkinTextures.Model getSkinModel(UUID playerUuid, String playerRole, SkinTextures.Model fallback) {
        String skinName = playerSkins.get(playerUuid);
        if (skinName == null) {
            return fallback;
        }
        if ("Unikrol".equals(playerRole)) {
            return SkinTextures.Model.SLIM;
        }
        if (skinName.contains("alex") || skinName.endsWith("_alex")) {
            return SkinTextures.Model.SLIM;
        }
        return fallback;
    }
    
    /**
     * Проверяет, доступен ли скин для роли
     */
    public static boolean isSkinValidForRole(String skinName, String role) {
        if ("F1xPlay".equals(role)) {
            return FIXPLAY_SKINS.containsKey(skinName);
        } else if ("Unikrol".equals(role)) {
            return UNIKROL_SKINS.containsKey(skinName);
        }
        return false;
    }
}
