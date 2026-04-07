package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import com.z_mods.atm.ghost.GhostStateManager;
import com.z_mods.atm.ghost.GhostType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class GhostTypeCommand {
    private GhostTypeCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("ghost_type")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("randomize")
                        .executes(context -> randomize(context.getSource())))
                .then(CommandManager.literal("status")
                        .executes(context -> status(context.getSource()))));
    }

    private static int randomize(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        GhostType type = GhostType.random();
        GhostStateManager.setGhostType(player, type);
        return 1;
    }

    private static int status(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        GhostType type = GhostStateManager.getGhostType(player);
        if (type == null) {
            source.sendMessage(Text.translatable("message.atm.ghost_type.missing"));
        } else {
            source.sendMessage(Text.translatable("message.atm.ghost_type.current", Text.translatable(type.translationKey())));
        }
        return 1;
    }
}
