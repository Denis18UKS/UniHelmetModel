package com.z_mods.atm.command;

import com.z_mods.atm.skin.SkinManager;
import com.z_mods.atm.network.SyncSkinPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SkinSetCommand {
    
    private static final SuggestionProvider<ServerCommandSource> SKIN_SUGGESTIONS = 
        (context, builder) -> {
            try {
                ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                String playerRole = RoleCommand.getPlayerRole(player);
                
                List<String> suggestions = new ArrayList<>();
                
                if ("F1xPlay".equals(playerRole)) {
                    suggestions.addAll(SkinManager.FIXPLAY_SKINS.keySet());
                } else if ("Unikrol".equals(playerRole)) {
                    suggestions.addAll(SkinManager.UNIKROL_SKINS.keySet());
                }
                
                return CommandSource.suggestMatching(suggestions, builder);
            } catch (CommandSyntaxException e) {
                return CommandSource.suggestMatching(new ArrayList<>(), builder);
            }
        };
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, 
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        
        dispatcher.register(CommandManager.literal("skin")
            .then(CommandManager.literal("set")
                .then(CommandManager.argument("skinType", StringArgumentType.word())
                    .suggests(SKIN_SUGGESTIONS)
                    .executes(SkinSetCommand::setSkin)))
            .then(CommandManager.literal("reset")
                .executes(SkinSetCommand::resetSkin)));
    }
    
    private static int setSkin(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String skinType = StringArgumentType.getString(context, "skinType");
        
        String playerRole = RoleCommand.getPlayerRole(player);
        
        if (playerRole == null) {
            source.sendMessage(Text.literal("В§c[РћС€РёР±РєР°] В§fРЎРЅР°С‡Р°Р»Р° СѓСЃС‚Р°РЅРѕРІРёС‚Рµ СЂРѕР»СЊ СЃ РїРѕРјРѕС‰СЊСЋ /role"));
            return 0;
        }
        
        boolean skinValid = SkinManager.isSkinValidForRole(skinType, playerRole);
        
        if (!skinValid) {
            source.sendMessage(Text.literal("В§c[РћС€РёР±РєР°] В§fРЎРєРёРЅ В§e" + skinType + " В§fРЅРµРґРѕСЃС‚СѓРїРµРЅ РґР»СЏ РІР°С€РµР№ СЂРѕР»Рё"));
            return 0;
        }
        
        SkinManager.setPlayerSkin(player.getUuid(), skinType);
        
        // РћС‚РїСЂР°РІР»СЏРµРј РїР°РєРµС‚ РЅР° РєР»РёРµРЅС‚
        ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinType));
        
        source.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fР’Р°С€ СЃРєРёРЅ СѓСЃС‚Р°РЅРѕРІР»РµРЅ: В§e" + skinType));
        
        return 1;
    }
    
    private static int resetSkin(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        String currentSkin = SkinManager.getPlayerSkin(player.getUuid());
        
        if (currentSkin != null) {
            SkinManager.resetPlayerSkin(player.getUuid());
            // РћС‚РїСЂР°РІР»СЏРµРј РїР°РєРµС‚ РЅР° РєР»РёРµРЅС‚ РґР»СЏ СЃР±СЂРѕСЃР°
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            source.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fР’Р°С€ СЃРєРёРЅ СЃР±СЂРѕС€РµРЅ РЅР° СЃС‚Р°РЅРґР°СЂС‚РЅС‹Р№"));
        } else {
            source.sendMessage(Text.literal("В§a[РЎРєРёРЅ] В§fРЈ РІР°СЃ РЅРµ Р±С‹Р» СѓСЃС‚Р°РЅРѕРІР»РµРЅ РєР°СЃС‚РѕРјРЅС‹Р№ СЃРєРёРЅ"));
        }
        
        return 1;
    }
    
    // РџСѓР±Р»РёС‡РЅС‹Р№ РјРµС‚РѕРґ РґР»СЏ РїРѕР»СѓС‡РµРЅРёСЏ СЃРєРёРЅР° РёРіСЂРѕРєР°
    public static String getPlayerSkin(ServerPlayerEntity player) {
        return SkinManager.getPlayerSkin(player.getUuid());
    }
}