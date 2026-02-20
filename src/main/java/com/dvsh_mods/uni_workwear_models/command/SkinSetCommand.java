package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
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
            source.sendMessage(Text.literal("§c[Ошибка] §fСначала установите роль с помощью /role"));
            return 0;
        }
        
        boolean skinValid = SkinManager.isSkinValidForRole(skinType, playerRole);
        
        if (!skinValid) {
            source.sendMessage(Text.literal("§c[Ошибка] §fСкин §e" + skinType + " §fнедоступен для вашей роли"));
            return 0;
        }
        
        SkinManager.setPlayerSkin(player.getUuid(), skinType);
        
        // Отправляем пакет на клиент
        ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinType));
        
        source.sendMessage(Text.literal("§a[Скин] §fВаш скин установлен: §e" + skinType));
        
        return 1;
    }
    
    private static int resetSkin(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        String currentSkin = SkinManager.getPlayerSkin(player.getUuid());
        
        if (currentSkin != null) {
            SkinManager.resetPlayerSkin(player.getUuid());
            // Отправляем пакет на клиент для сброса
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            source.sendMessage(Text.literal("§a[Скин] §fВаш скин сброшен на стандартный"));
        } else {
            source.sendMessage(Text.literal("§a[Скин] §fУ вас не был установлен кастомный скин"));
        }
        
        return 1;
    }
    
    // Публичный метод для получения скина игрока
    public static String getPlayerSkin(ServerPlayerEntity player) {
        return SkinManager.getPlayerSkin(player.getUuid());
    }
}