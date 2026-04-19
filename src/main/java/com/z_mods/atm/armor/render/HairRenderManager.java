package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.CatNoirHairItem;
import com.z_mods.atm.armor.item.GertyHairItem;
import com.z_mods.atm.armor.item.GorgonaHairItem;
import com.z_mods.atm.armor.item.LadybagHairItem;
import com.z_mods.atm.armor.item.RickHairItem;
import com.z_mods.atm.armor.item.SamantaHairItem;
import com.z_mods.atm.armor.item.SonicHairItem;
import com.z_mods.atm.armor.item.SuperMarioHairItem;
import com.z_mods.atm.armor.item.TanosHairItem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.HashMap;
import java.util.Map;

public class HairRenderManager {
    private static final Map<String, GeoArmorRenderer<?>> RENDERER_CACHE = new HashMap<>();

    public static GeoArmorRenderer<?> getRendererForHair(ItemStack stack, AbstractClientPlayerEntity player) {
        if (stack.isEmpty()) {
            return null;
        }

        Item item = stack.getItem();
        String cacheKey = item.getClass().getName() + "_default";
        if (RENDERER_CACHE.containsKey(cacheKey)) {
            return RENDERER_CACHE.get(cacheKey);
        }

        GeoArmorRenderer<?> renderer = getDefaultRenderer(item);
        if (renderer != null) {
            RENDERER_CACHE.put(cacheKey, renderer);
        }
        return renderer;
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
