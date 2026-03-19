package com.z_mods.atm.command;

import com.z_mods.atm.network.SyncRolePayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoleCommand {
    
    private static final Map<UUID, String> playerRoles = new HashMap<>();
    
    // UUID РґР»СЏ Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРѕР№ РїСЂРёРІСЏР·РєРё СЂРѕР»РµР№
    private static final UUID FIXPLAY_UUID = UUID.fromString("6ba61c24-4205-4e04-a211-df3710bc26de");
    private static final UUID UNIKROL_UUID = UUID.fromString("6c507332-efe6-4d74-a099-21f3f1143550");
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, 
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        
        dispatcher.register(CommandManager.literal("role")
            .then(CommandManager.literal("F1xPlay")
                .executes(context -> setRole(context, "F1xPlay")))
            .then(CommandManager.literal("Unikrol")
                .executes(context -> setRole(context, "Unikrol")))
            .then(CommandManager.literal("status")
                .executes(RoleCommand::getStatus))
            .then(CommandManager.literal("reset")
                .executes(RoleCommand::resetRole)));
        
        // Р РµРіРёСЃС‚СЂРёСЂСѓРµРј РѕР±СЂР°Р±РѕС‚С‡РёРє РІС…РѕРґР° РёРіСЂРѕРєР° РґР»СЏ Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРѕР№ СѓСЃС‚Р°РЅРѕРІРєРё СЂРѕР»Рё
        registerJoinHandler();
    }
    
    private static void registerJoinHandler() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            UUID playerUuid = player.getUuid();
            
            // РџСЂРѕРІРµСЂСЏРµРј, РµСЃС‚СЊ Р»Рё Сѓ РёРіСЂРѕРєР° Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєР°СЏ СЂРѕР»СЊ РїРѕ UUID
            String autoRole = getAutoRoleForUUID(playerUuid);
            
            if (autoRole != null) {
                // РЈСЃС‚Р°РЅР°РІР»РёРІР°РµРј СЂРѕР»СЊ Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРё
                setPlayerRole(player, autoRole);
                player.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fРђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СѓСЃС‚Р°РЅРѕРІР»РµРЅР° СЂРѕР»СЊ: В§e" + autoRole), false);
            }
        });
        
        // РўР°РєР¶Рµ СЂРµРіРёСЃС‚СЂРёСЂСѓРµРј РѕР±СЂР°Р±РѕС‚С‡РёРє Р·Р°РіСЂСѓР·РєРё СЃРµСЂРІРµСЂР° РґР»СЏ РїСЂРµРґРІР°СЂРёС‚РµР»СЊРЅРѕР№ РёРЅРёС†РёР°Р»РёР·Р°С†РёРё
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            System.out.println("RoleCommand: РЎРµСЂРІРµСЂ Р·Р°РїСѓС‰РµРЅ, Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРёРµ СЂРѕР»Рё РіРѕС‚РѕРІС‹:");
            System.out.println("  F1xPlay UUID: " + FIXPLAY_UUID);
            System.out.println("  Unikrol UUID: " + UNIKROL_UUID);
        });
    }
    
    private static String getAutoRoleForUUID(UUID playerUuid) {
        if (FIXPLAY_UUID.equals(playerUuid)) {
            return "F1xPlay";
        } else if (UNIKROL_UUID.equals(playerUuid)) {
            return "Unikrol";
        }
        return null;
    }
    
    private static void setPlayerRole(ServerPlayerEntity player, String role) {
        playerRoles.put(player.getUuid(), role);
        ServerPlayNetworking.send(player, new SyncRolePayload(player.getUuid(), role));
    }
    
    private static int setRole(CommandContext<ServerCommandSource> context, String role) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        setPlayerRole(player, role);
        
        source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fР’Р°С€Р° СЂРѕР»СЊ СѓСЃС‚Р°РЅРѕРІР»РµРЅР°: В§e" + role));
        
        return 1;
    }
    
    private static int getStatus(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        String currentRole = playerRoles.get(player.getUuid());
        
        if (currentRole != null) {
            source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fР’Р°С€Р° С‚РµРєСѓС‰Р°СЏ СЂРѕР»СЊ: В§e" + currentRole));
        } else {
            // РџСЂРѕРІРµСЂСЏРµРј, РµСЃС‚СЊ Р»Рё Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєР°СЏ СЂРѕР»СЊ
            String autoRole = getAutoRoleForUUID(player.getUuid());
            if (autoRole != null) {
                source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fРЈ РІР°СЃ РµСЃС‚СЊ Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєР°СЏ СЂРѕР»СЊ: В§e" + autoRole + " В§7(РІРѕР№РґРёС‚Рµ Р·Р°РЅРѕРІРѕ РґР»СЏ Р°РєС‚РёРІР°С†РёРё)"));
            } else {
                source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fРЈ РІР°СЃ РЅРµС‚ СѓСЃС‚Р°РЅРѕРІР»РµРЅРЅРѕР№ СЂРѕР»Рё"));
            }
        }
        
        return 1;
    }
    
    private static int resetRole(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        String removedRole = playerRoles.remove(player.getUuid());
        
        // РћС‚РїСЂР°РІР»СЏРµРј РїР°РєРµС‚ РЅР° РєР»РёРµРЅС‚ (РїСѓСЃС‚Р°СЏ СЃС‚СЂРѕРєР° РґР»СЏ СЃР±СЂРѕСЃР°)
        ServerPlayNetworking.send(player, new SyncRolePayload(player.getUuid(), ""));
        
        if (removedRole != null) {
            source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fР’Р°С€Р° СЂРѕР»СЊ В§e" + removedRole + " В§fР±С‹Р»Р° СЃР±СЂРѕС€РµРЅР°"));
        } else {
            source.sendMessage(Text.literal("В§a[Р РѕР»СЊ] В§fРЈ РІР°СЃ РЅРµ Р±С‹Р»Рѕ СѓСЃС‚Р°РЅРѕРІР»РµРЅРЅРѕР№ СЂРѕР»Рё"));
        }
        
        return 1;
    }
    
    public static String getPlayerRole(ServerPlayerEntity player) {
        String role = playerRoles.get(player.getUuid());
        
        // Р•СЃР»Рё СЂРѕР»СЊ РЅРµ СѓСЃС‚Р°РЅРѕРІР»РµРЅР°, РїСЂРѕРІРµСЂСЏРµРј Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєСѓСЋ
        if (role == null) {
            role = getAutoRoleForUUID(player.getUuid());
            if (role != null) {
                // РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СѓСЃС‚Р°РЅР°РІР»РёРІР°РµРј СЂРѕР»СЊ РІ С…СЂР°РЅРёР»РёС‰Рµ
                playerRoles.put(player.getUuid(), role);
            }
        }
        
        return role;
    }
    
    public static String getPlayerRole(UUID playerUuid) {
        String role = playerRoles.get(playerUuid);
        
        // Р•СЃР»Рё СЂРѕР»СЊ РЅРµ СѓСЃС‚Р°РЅРѕРІР»РµРЅР°, РїСЂРѕРІРµСЂСЏРµРј Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєСѓСЋ
        if (role == null) {
            role = getAutoRoleForUUID(playerUuid);
            if (role != null) {
                // РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СѓСЃС‚Р°РЅР°РІР»РёРІР°РµРј СЂРѕР»СЊ РІ С…СЂР°РЅРёР»РёС‰Рµ
                playerRoles.put(playerUuid, role);
            }
        }
        
        return role;
    }
    
    // РњРµС‚РѕРґ РґР»СЏ РїСЂРёРЅСѓРґРёС‚РµР»СЊРЅРѕР№ СѓСЃС‚Р°РЅРѕРІРєРё СЂРѕР»Рё РїРѕ UUID (РјРѕР¶РЅРѕ РІС‹Р·С‹РІР°С‚СЊ РёР· РґСЂСѓРіРёС… РєР»Р°СЃСЃРѕРІ)
    public static void forceSetRoleForUUID(UUID playerUuid, String role) {
        playerRoles.put(playerUuid, role);
    }
}