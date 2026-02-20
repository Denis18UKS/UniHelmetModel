package com.dvsh_mods.uni_workwear_models.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoleCommand {
    
    // Хранилище ролей игроков (UUID -> роль)
    private static final Map<UUID, String> playerRoles = new HashMap<>();
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, 
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        
        // Команда /role F1xPlay
        dispatcher.register(CommandManager.literal("role")
            .then(CommandManager.literal("F1xPlay")
                .executes(context -> setRole(context, "F1xPlay"))));
        
        // Команда /role Unikrol
        dispatcher.register(CommandManager.literal("role")
            .then(CommandManager.literal("Unikrol")
                .executes(context -> setRole(context, "Unikrol"))));
        
        // Команда /role status
        dispatcher.register(CommandManager.literal("role")
            .then(CommandManager.literal("status")
                .executes(RoleCommand::getStatus)));
        
        // Команда /role reset
        dispatcher.register(CommandManager.literal("role")
            .then(CommandManager.literal("reset")
                .executes(RoleCommand::resetRole)));
    }
    
    private static int setRole(CommandContext<ServerCommandSource> context, String role) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        // Сохраняем роль игрока
        playerRoles.put(player.getUuid(), role);
        
        // Отправляем сообщение игроку
        source.sendMessage(Text.literal("§a[Роль] §fВаша роль установлена: §e" + role));
        
        return 1;
    }
    
    private static int getStatus(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        String currentRole = playerRoles.get(player.getUuid());
        
        if (currentRole != null) {
            source.sendMessage(Text.literal("§a[Роль] §fВаша текущая роль: §e" + currentRole));
        } else {
            source.sendMessage(Text.literal("§a[Роль] §fУ вас нет установленной роли"));
        }
        
        return 1;
    }
    
    private static int resetRole(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        
        // Удаляем роль игрока
        String removedRole = playerRoles.remove(player.getUuid());
        
        if (removedRole != null) {
            source.sendMessage(Text.literal("§a[Роль] §fВаша роль §e" + removedRole + " §fбыла сброшена"));
        } else {
            source.sendMessage(Text.literal("§a[Роль] §fУ вас не было установленной роли"));
        }
        
        return 1;
    }
    
    // Метод для получения роли игрока (может пригодиться в других частях мода)
    public static String getPlayerRole(ServerPlayerEntity player) {
        return playerRoles.get(player.getUuid());
    }
}