package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import com.z_mods.atm.util.GhostBotState;

public final class GhostBotCommand {
    private GhostBotCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("ghost_bot")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on")
                        .executes(context -> setMode(context.getSource(), true)))
                .then(CommandManager.literal("off")
                        .executes(context -> setMode(context.getSource(), false)))
                .then(CommandManager.literal("status")
                        .executes(context -> sendStatus(context.getSource()))));
    }

    private static int setMode(ServerCommandSource source, boolean enabled) {
        GhostBotState.setBotEnabled(enabled);
        source.sendMessage(Text.literal(enabled
                ? "§a[GhostBot] §fРежим призрака переключен на §ebot"
                : "§a[GhostBot] §fРежим призрака переключен на §eplayer"));
        return 1;
    }

    private static int sendStatus(ServerCommandSource source) {
        source.sendMessage(Text.literal(GhostBotState.isBotEnabled()
                ? "§a[GhostBot] §fСейчас призрак работает как §ebot"
                : "§a[GhostBot] §fСейчас призрак работает как §eplayer"));
        return 1;
    }
}
