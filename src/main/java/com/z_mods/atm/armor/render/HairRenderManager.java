package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.*;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HairRenderManager {
    
    // Кэш рендереров для разных комбинаций
    private static final Map<String, GeoArmorRenderer<?>> RENDERER_CACHE = new HashMap<>();
    
    // Получаем правильный рендерер для прически в зависимости от роли игрока
    public static GeoArmorRenderer<?> getRendererForHair(ItemStack stack, AbstractClientPlayerEntity player) {
        if (stack.isEmpty()) return null;
        
        Item item = stack.getItem();
        UUID playerUuid = player.getUuid();
        String role = RoleStorage.getPlayerRole(playerUuid);
        
        if (role == null) return null;
        
        String cacheKey = item.getClass().getName() + "_" + role;
        
        // Проверяем кэш
        if (RENDERER_CACHE.containsKey(cacheKey)) {
            return RENDERER_CACHE.get(cacheKey);
        }
        
        // Создаем нужный рендерер в зависимости от роли
        GeoArmorRenderer<?> renderer = createRendererForRole(item, role);
        
        if (renderer != null) {
            RENDERER_CACHE.put(cacheKey, renderer);
        }
        
        return renderer;
    }
    
    private static GeoArmorRenderer<?> createRendererForRole(Item item, String role) {
        if ("F1xPlay".equals(role)) {
            if (item instanceof RickHairItem) {
                return new RickHairFixArmorRenderer();
            } else if (item instanceof SuperMarioHairItem) {
                return new SuperMarioHairFixArmorRenderer();
            }
            // Добавьте другие прически для роли F1xPlay
        } else if ("Unikrol".equals(role)) {
            if (item instanceof RickHairItem) {
                return new RickHairUniArmorRenderer();
            } else if (item instanceof SuperMarioHairItem) {
                return new SuperMarioHairUniArmorRenderer();
            }
            // Добавьте другие прически для роли Unikrol
        }
        
        // Возвращаем стандартный рендерер, если нет специального
        return getDefaultRenderer(item);
    }
    
    private static GeoArmorRenderer<?> getDefaultRenderer(Item item) {
        if (item instanceof RickHairItem) {
            return new RickHairArmorRenderer();
        } else if (item instanceof SuperMarioHairItem) {
            return new SuperMarioHairArmorRenderer();
        } else if (item instanceof CatNoirHairItem) {
            return new CatNoirHairArmorRenderer();
        } else if (item instanceof LadybagHairItem) {
            return new LadybagHairArmorRenderer();
        } else if (item instanceof GertyHairItem) {
            return new GertyHairArmorRenderer();
        } else if (item instanceof GorgonaHairItem) {
            return new GargonaHairArmorRenderer();
        } else if (item instanceof SamantaHairItem) {
            return new SamantaHairArmorRenderer();
        } else if (item instanceof SonicHairItem) {
            return new SonicHairArmorRenderer();
        } else if (item instanceof TanosHairItem) {
            return new TanosHairArmorRenderer();
        }
        return null;
    }
}