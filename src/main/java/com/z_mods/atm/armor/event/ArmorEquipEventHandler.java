package com.z_mods.atm.armor.event;

import com.z_mods.atm.armor.item.*;
import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.skin.SkinManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArmorEquipEventHandler {
    
    // РҐСЂР°РЅРёРј РїСЂРµРґС‹РґСѓС‰РµРµ СЃРѕСЃС‚РѕСЏРЅРёРµ СЌРєРёРїРёСЂРѕРІРєРё РґР»СЏ РєР°Р¶РґРѕРіРѕ РёРіСЂРѕРєР°
    private static final Map<UUID, ItemStack> previousHelmet = new HashMap<>();
    
    // РЎРѕРѕС‚РІРµС‚СЃС‚РІРёРµ РјРµР¶РґСѓ РїСЂРёС‡РµСЃРєР°РјРё Рё СЃРєРёРЅР°РјРё РґР»СЏ СЂРѕР»Рё F1xPlay
    private static final Map<Class<? extends Item>, String> FIXPLAY_SKIN_MAP = new HashMap<>();
    
    // РЎРѕРѕС‚РІРµС‚СЃС‚РІРёРµ РјРµР¶РґСѓ РїСЂРёС‡РµСЃРєР°РјРё Рё СЃРєРёРЅР°РјРё РґР»СЏ СЂРѕР»Рё Unikrol
    private static final Map<Class<? extends Item>, String> UNIKROL_SKIN_MAP = new HashMap<>();
    
    static {
        // РРЅРёС†РёР°Р»РёР·Р°С†РёСЏ РјР°РїРїРёРЅРіР° РґР»СЏ СЂРѕР»Рё F1xPlay
        FIXPLAY_SKIN_MAP.put(TanosHairItem.class, "igrok");
        FIXPLAY_SKIN_MAP.put(RickHairItem.class, "science");
        FIXPLAY_SKIN_MAP.put(GertyHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(GorgonaHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(SamantaHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(SonicHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(CatNoirHairItem.class, "super_cat");
        FIXPLAY_SKIN_MAP.put(SuperMarioHairItem.class, "lisik");
        
        // РРЅРёС†РёР°Р»РёР·Р°С†РёСЏ РјР°РїРїРёРЅРіР° РґР»СЏ СЂРѕР»Рё Unikrol
        UNIKROL_SKIN_MAP.put(TanosHairItem.class, "igrok");
        UNIKROL_SKIN_MAP.put(RickHairItem.class, "science");
        UNIKROL_SKIN_MAP.put(GertyHairItem.class, "lisik");
        UNIKROL_SKIN_MAP.put(GorgonaHairItem.class, "lisik");
        UNIKROL_SKIN_MAP.put(SamantaHairItem.class, "lisik");
        UNIKROL_SKIN_MAP.put(SonicHairItem.class, "lisik");
        UNIKROL_SKIN_MAP.put(LadybagHairItem.class, "ladybag");
        UNIKROL_SKIN_MAP.put(SuperMarioHairItem.class, "lisik");
    }
    
    public static void register() {
        // РСЃРїРѕР»СЊР·СѓРµРј СЃРµСЂРІРµСЂРЅС‹Р№ С‚РёРє РґР»СЏ РїСЂРѕРІРµСЂРєРё РёР·РјРµРЅРµРЅРёР№ СЌРєРёРїРёСЂРѕРІРєРё
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                checkHelmetChange(player);
            }
        });
    }
    
    private static void checkHelmetChange(ServerPlayerEntity player) {
        UUID playerUuid = player.getUuid();
        ItemStack currentHelmet = player.getEquippedStack(EquipmentSlot.HEAD);
        ItemStack previousHelmetStack = previousHelmet.get(playerUuid);
        
        // Р•СЃР»Рё СЌС‚Рѕ РїРµСЂРІС‹Р№ СЂР°Р· РґР»СЏ РёРіСЂРѕРєР°, РїСЂРѕСЃС‚Рѕ СЃРѕС…СЂР°РЅСЏРµРј С‚РµРєСѓС‰РµРµ СЃРѕСЃС‚РѕСЏРЅРёРµ
        if (previousHelmetStack == null) {
            previousHelmet.put(playerUuid, currentHelmet.copy());
            return;
        }
        
        // РџСЂРѕРІРµСЂСЏРµРј, РёР·РјРµРЅРёР»СЃСЏ Р»Рё РїСЂРµРґРјРµС‚
        if (!ItemStack.areEqual(previousHelmetStack, currentHelmet)) {
            // РџСЂРµРґРјРµС‚ РёР·РјРµРЅРёР»СЃСЏ - РІС‹Р·С‹РІР°РµРј РѕР±СЂР°Р±РѕС‚С‡РёРє
            onHelmetChange(player, previousHelmetStack, currentHelmet);
            
            // РћР±РЅРѕРІР»СЏРµРј СЃРѕС…СЂР°РЅРµРЅРЅРѕРµ СЃРѕСЃС‚РѕСЏРЅРёРµ
            previousHelmet.put(playerUuid, currentHelmet.copy());
        }
    }
    
    private static void onHelmetChange(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        // РџРѕР»СѓС‡Р°РµРј СЂРѕР»СЊ РёРіСЂРѕРєР°
        String playerRole = RoleCommand.getPlayerRole(player);
        if (playerRole == null) return;
        
        // РћР±СЂР°Р±РѕС‚РєР° РґР»СЏ СЂРѕР»Рё F1xPlay
        if ("F1xPlay".equals(playerRole)) {
            handleF1xPlayEquipment(player, previousStack, currentStack);
        }
        // РћР±СЂР°Р±РѕС‚РєР° РґР»СЏ СЂРѕР»Рё Unikrol
        else if ("Unikrol".equals(playerRole)) {
            handleUnikrolEquipment(player, previousStack, currentStack);
        }
    }
    
    private static void handleF1xPlayEquipment(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        String skinToSet = null;
        
        // РџСЂРѕРІРµСЂСЏРµРј, РЅР°РґРµР» Р»Рё РёРіСЂРѕРє РєР°РєСѓСЋ-Р»РёР±Рѕ РїСЂРёС‡РµСЃРєСѓ РёР· РјР°РїРїРёРЅРіР°
        for (Map.Entry<Class<? extends Item>, String> entry : FIXPLAY_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                skinToSet = entry.getValue();
                break;
            }
        }
        
        if (skinToSet != null) {
            // РЈСЃС‚Р°РЅР°РІР»РёРІР°РµРј СЃРѕРѕС‚РІРµС‚СЃС‚РІСѓСЋС‰РёР№ СЃРєРёРЅ
            SkinManager.setPlayerSkin(player.getUuid(), skinToSet);
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinToSet));
            player.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fРђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СѓСЃС‚Р°РЅРѕРІР»РµРЅ СЃРєРёРЅ: В§e" + skinToSet), true);
        }
        
        // РџСЂРѕРІРµСЂСЏРµРј, СЃРЅСЏР» Р»Рё РёРіСЂРѕРє РєР°РєСѓСЋ-Р»РёР±Рѕ РїСЂРёС‡РµСЃРєСѓ
        boolean hadSpecialHelmet = false;
        for (Map.Entry<Class<? extends Item>, String> entry : FIXPLAY_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(previousStack.getItem())) {
                hadSpecialHelmet = true;
                break;
            }
        }
        
        boolean stillHasSpecialHelmet = false;
        for (Map.Entry<Class<? extends Item>, String> entry : FIXPLAY_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                stillHasSpecialHelmet = true;
                break;
            }
        }
        
        if (hadSpecialHelmet && !stillHasSpecialHelmet) {
            // РЎР±СЂР°СЃС‹РІР°РµРј СЃРєРёРЅ
            SkinManager.resetPlayerSkin(player.getUuid());
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            player.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fРЎРєРёРЅ СЃР±СЂРѕС€РµРЅ (РїСЂРёС‡С‘СЃРєР° СЃРЅСЏС‚Р°)"), true);
        }
    }
    
    private static void handleUnikrolEquipment(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        String skinToSet = null;
        
        // РџСЂРѕРІРµСЂСЏРµРј, РЅР°РґРµР» Р»Рё РёРіСЂРѕРє РєР°РєСѓСЋ-Р»РёР±Рѕ РїСЂРёС‡РµСЃРєСѓ РёР· РјР°РїРїРёРЅРіР°
        for (Map.Entry<Class<? extends Item>, String> entry : UNIKROL_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                skinToSet = entry.getValue();
                break;
            }
        }
        
        if (skinToSet != null) {
            // РЈСЃС‚Р°РЅР°РІР»РёРІР°РµРј СЃРѕРѕС‚РІРµС‚СЃС‚РІСѓСЋС‰РёР№ СЃРєРёРЅ
            SkinManager.setPlayerSkin(player.getUuid(), skinToSet);
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinToSet));
            player.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fРђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СѓСЃС‚Р°РЅРѕРІР»РµРЅ СЃРєРёРЅ: В§e" + skinToSet), true);
        }
        
        // РџСЂРѕРІРµСЂСЏРµРј, СЃРЅСЏР» Р»Рё РёРіСЂРѕРє РєР°РєСѓСЋ-Р»РёР±Рѕ РїСЂРёС‡РµСЃРєСѓ
        boolean hadSpecialHelmet = false;
        for (Map.Entry<Class<? extends Item>, String> entry : UNIKROL_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(previousStack.getItem())) {
                hadSpecialHelmet = true;
                break;
            }
        }
        
        boolean stillHasSpecialHelmet = false;
        for (Map.Entry<Class<? extends Item>, String> entry : UNIKROL_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                stillHasSpecialHelmet = true;
                break;
            }
        }
        
        if (hadSpecialHelmet && !stillHasSpecialHelmet) {
            // РЎР±СЂР°СЃС‹РІР°РµРј СЃРєРёРЅ
            SkinManager.resetPlayerSkin(player.getUuid());
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            player.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fРЎРєРёРЅ СЃР±СЂРѕС€РµРЅ (РїСЂРёС‡С‘СЃРєР° СЃРЅСЏС‚Р°)"), true);
        }
    }
    
    // РњРµС‚РѕРґ РґР»СЏ РїРѕР»СѓС‡РµРЅРёСЏ СЃРєРёРЅР° РїРѕ РїСЂРёС‡РµСЃРєРµ Рё СЂРѕР»Рё (РјРѕР¶РµС‚ РїСЂРёРіРѕРґРёС‚СЊСЃСЏ)
    public static String getSkinForHair(Item item, String role) {
        if ("F1xPlay".equals(role)) {
            for (Map.Entry<Class<? extends Item>, String> entry : FIXPLAY_SKIN_MAP.entrySet()) {
                if (entry.getKey().isInstance(item)) {
                    return entry.getValue();
                }
            }
        } else if ("Unikrol".equals(role)) {
            for (Map.Entry<Class<? extends Item>, String> entry : UNIKROL_SKIN_MAP.entrySet()) {
                if (entry.getKey().isInstance(item)) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }
}