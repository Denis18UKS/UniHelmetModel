package com.dvsh_mods.uni_workwear_models.armor.event;

import com.dvsh_mods.uni_workwear_models.armor.item.CatNoirHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.LadybagHairItem;
import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArmorEquipEventHandler {
    
    // Храним предыдущее состояние экипировки для каждого игрока
    private static final Map<UUID, ItemStack> previousHelmet = new HashMap<>();
    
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
        // Проверяем, надел ли игрок CatNoirHairItem
        if (currentStack.getItem() instanceof CatNoirHairItem) {
            // Устанавливаем скин super_cat
            SkinManager.setPlayerSkin(player.getUuid(), "super_cat");
            
            // Отправляем пакет на клиент
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), "super_cat"));
            
            player.sendMessage(Text.literal("§a[Скин] §fАвтоматически установлен скин: §esuper_cat"), true);
        }
        // Проверяем, снял ли игрок CatNoirHairItem
        else if (previousStack.getItem() instanceof CatNoirHairItem && !(currentStack.getItem() instanceof CatNoirHairItem)) {
            // Сбрасываем скин
            SkinManager.resetPlayerSkin(player.getUuid());
            
            // Отправляем пакет на клиент для сброса
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            
            player.sendMessage(Text.literal("§a[Скин] §fСкин сброшен (причёска Кота Нуара снята)"), true);
        }
    }
    
    private static void handleUnikrolEquipment(ServerPlayerEntity player, ItemStack previousStack, ItemStack currentStack) {
        // Проверяем, надел ли игрок LadybagHairItem
        if (currentStack.getItem() instanceof LadybagHairItem) {
            // Устанавливаем скин ladybag
            SkinManager.setPlayerSkin(player.getUuid(), "ladybag");
            
            // Отправляем пакет на клиент
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), "ladybag"));
            
            player.sendMessage(Text.literal("§a[Скин] §fАвтоматически установлен скин: §eladybag"), true);
        }
        // Проверяем, снял ли игрок LadybagHairItem
        else if (previousStack.getItem() instanceof LadybagHairItem && !(currentStack.getItem() instanceof LadybagHairItem)) {
            // Сбрасываем скин
            SkinManager.resetPlayerSkin(player.getUuid());
            
            // Отправляем пакет на клиент для сброса
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            
            player.sendMessage(Text.literal("§a[Скин] §fСкин сброшен (причёска Ледибаг снята)"), true);
        }
    }
}