package com.z_mods.atm.command;

import com.z_mods.atm.config.ScreamerConfig;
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
                        Text.literal("В§6[РЎР°РјР°РЅС‚Р°] В§fРЎРєСЂРёРјРµСЂС‹: " + (value ? "В§aРІРєР»СЋС‡РµРЅС‹" : "В§cРѕС‚РєР»СЋС‡РµРЅС‹"))
                    );
                    return 1;
                }))
        );
    }
}