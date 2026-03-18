package com.dvsh_mods.uni_workwear_models.armor.event;

import com.dvsh_mods.uni_workwear_models.armor.item.*;
import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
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
    
    // Храним предыдущее состояние экипировки для каждого игрока
    private static final Map<UUID, ItemStack> previousHelmet = new HashMap<>();
    
    // Соответствие между прическами и скинами для роли F1xPlay
    private static final Map<Class<? extends Item>, String> FIXPLAY_SKIN_MAP = new HashMap<>();
    
    // Соответствие между прическами и скинами для роли Unikrol
    private static final Map<Class<? extends Item>, String> UNIKROL_SKIN_MAP = new HashMap<>();
    
    static {
        // Инициализация маппинга для роли F1xPlay
        FIXPLAY_SKIN_MAP.put(TanosHairItem.class, "igrok");
        FIXPLAY_SKIN_MAP.put(RickHairItem.class, "science");
        FIXPLAY_SKIN_MAP.put(GertyHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(GorgonaHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(SamantaHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(SonicHairItem.class, "lisik");
        FIXPLAY_SKIN_MAP.put(CatNoirHairItem.class, "super_cat");
        FIXPLAY_SKIN_MAP.put(SuperMarioHairItem.class, "lisik");
        
        // Инициализация маппинга для роли Unikrol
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
        // Используем серверный тик для проверки изменений экипировки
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
        
        // Если это первый раз для игрока, просто сохраняем текущее состояние
        if (previousHelmetStack == null) {
            previousHelmet.put(playerUuid, currentHelmet.copy());
            return;
        }
        
        // Проверяем, изменился ли предмет
        if (!ItemStack.areEqual(previousHelmetStack, currentHelmet)) {
            // Предмет изменился - вызываем обработчик
            onHelmetChange(player, previousHelmetStack, currentHelmet);
            
            // Обновляем сохраненное состояние
            previousHelmet.put(playerUuid, currentHelmet.copy());
        }
    }
    
    private static void onHelmetChange(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        // Получаем роль игрока
        String playerRole = RoleCommand.getPlayerRole(player);
        if (playerRole == null) return;
        
        // Обработка для роли F1xPlay
        if ("F1xPlay".equals(playerRole)) {
            handleF1xPlayEquipment(player, previousStack, currentStack);
        }
        // Обработка для роли Unikrol
        else if ("Unikrol".equals(playerRole)) {
            handleUnikrolEquipment(player, previousStack, currentStack);
        }
    }
    
    private static void handleF1xPlayEquipment(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        String skinToSet = null;
        
        // Проверяем, надел ли игрок какую-либо прическу из маппинга
        for (Map.Entry<Class<? extends Item>, String> entry : FIXPLAY_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                skinToSet = entry.getValue();
                break;
            }
        }
        
        if (skinToSet != null) {
            // Устанавливаем соответствующий скин
            SkinManager.setPlayerSkin(player.getUuid(), skinToSet);
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinToSet));
            player.sendMessage(Text.literal("§a[Скин] §fАвтоматически установлен скин: §e" + skinToSet), true);
        }
        
        // Проверяем, снял ли игрок какую-либо прическу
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
            // Сбрасываем скин
            SkinManager.resetPlayerSkin(player.getUuid());
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            player.sendMessage(Text.literal("§a[Скин] §fСкин сброшен (причёска снята)"), true);
        }
    }
    
    private static void handleUnikrolEquipment(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        String skinToSet = null;
        
        // Проверяем, надел ли игрок какую-либо прическу из маппинга
        for (Map.Entry<Class<? extends Item>, String> entry : UNIKROL_SKIN_MAP.entrySet()) {
            if (entry.getKey().isInstance(currentStack.getItem())) {
                skinToSet = entry.getValue();
                break;
            }
        }
        
        if (skinToSet != null) {
            // Устанавливаем соответствующий скин
            SkinManager.setPlayerSkin(player.getUuid(), skinToSet);
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinToSet));
            player.sendMessage(Text.literal("§a[Скин] §fАвтоматически установлен скин: §e" + skinToSet), true);
        }
        
        // Проверяем, снял ли игрок какую-либо прическу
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
            // Сбрасываем скин
            SkinManager.resetPlayerSkin(player.getUuid());
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            player.sendMessage(Text.literal("§a[Скин] §fСкин сброшен (причёска снята)"), true);
        }
    }
    
    // Метод для получения скина по прическе и роли (может пригодиться)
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