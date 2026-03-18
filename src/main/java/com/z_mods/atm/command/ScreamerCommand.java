package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.config.ScreamerConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class ScreamerCommand {
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, 
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        
        dispatcher.register(CommandManager.literal("screamer")
            .then(CommandManager.argument("value", BoolArgumentType.bool())
                .executes(context -> {
                    boolean value = BoolArgumentType.getBool(context, "value");
                    ScreamerConfig.ENABLED = value;
                    context.getSource().sendMessage(
                        Text.literal("§6[Саманта] §fСкримеры: " + (value ? "§aвключены" : "§cотключены"))
                    );
                    return 1;
                }))
        );
    }
}