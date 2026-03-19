package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.*;
import com.z_mods.atm.util.RoleStorage;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HairRenderManager {
    
    // РљСЌС€ СЂРµРЅРґРµСЂРµСЂРѕРІ РґР»СЏ СЂР°Р·РЅС‹С… РєРѕРјР±РёРЅР°С†РёР№
    private static final Map<String, GeoArmorRenderer<?>> RENDERER_CACHE = new HashMap<>();
    
    // РџРѕР»СѓС‡Р°РµРј РїСЂР°РІРёР»СЊРЅС‹Р№ СЂРµРЅРґРµСЂРµСЂ РґР»СЏ РїСЂРёС‡РµСЃРєРё РІ Р·Р°РІРёСЃРёРјРѕСЃС‚Рё РѕС‚ СЂРѕР»Рё РёРіСЂРѕРєР°
    public static GeoArmorRenderer<?> getRendererForHair(ItemStack stack, AbstractClientPlayerEntity player) {
        if (stack.isEmpty()) return null;
        
        Item item = stack.getItem();
        UUID playerUuid = player.getUuid();
        String role = RoleStorage.getPlayerRole(playerUuid);
        
        if (role == null) return null;
        
        String cacheKey = item.getClass().getName() + "_" + role;
        
        // РџСЂРѕРІРµСЂСЏРµРј РєСЌС€
        if (RENDERER_CACHE.containsKey(cacheKey)) {
            return RENDERER_CACHE.get(cacheKey);
        }
        
        // РЎРѕР·РґР°РµРј РЅСѓР¶РЅС‹Р№ СЂРµРЅРґРµСЂРµСЂ РІ Р·Р°РІРёСЃРёРјРѕСЃС‚Рё РѕС‚ СЂРѕР»Рё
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
            // Р”РѕР±Р°РІСЊС‚Рµ РґСЂСѓРіРёРµ РїСЂРёС‡РµСЃРєРё РґР»СЏ СЂРѕР»Рё F1xPlay
        } else if ("Unikrol".equals(role)) {
            if (item instanceof RickHairItem) {
                return new RickHairUniArmorRenderer();
            } else if (item instanceof SuperMarioHairItem) {
                return new SuperMarioHairUniArmorRenderer();
            }
            // Р”РѕР±Р°РІСЊС‚Рµ РґСЂСѓРіРёРµ РїСЂРёС‡РµСЃРєРё РґР»СЏ СЂРѕР»Рё Unikrol
        }
        
        // Р’РѕР·РІСЂР°С‰Р°РµРј СЃС‚Р°РЅРґР°СЂС‚РЅС‹Р№ СЂРµРЅРґРµСЂРµСЂ, РµСЃР»Рё РЅРµС‚ СЃРїРµС†РёР°Р»СЊРЅРѕРіРѕ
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