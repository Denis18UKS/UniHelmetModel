package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class SgScanAreaCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {

        dispatcher.register(CommandManager.literal("sgscanarea")
                .then(CommandManager.literal("on").executes(ctx -> {
                    SgDollEntity.setScanAreaVisualEnabled(true);
                    ctx.getSource().sendMessage(Text.literal("[SG] Scan area visualization enabled"));
                    return 1;
                }))
                .then(CommandManager.literal("off").executes(ctx -> {
                    SgDollEntity.setScanAreaVisualEnabled(false);
                    ctx.getSource().sendMessage(Text.literal("[SG] Scan area visualization disabled"));
                    return 1;
                }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    boolean enabled = SgDollEntity.isScanAreaVisualEnabled();
                    ctx.getSource().sendMessage(Text.literal("[SG] Scan area visualization: " + (enabled ? "ON" : "OFF")));
                    return 1;
                })));
    }
}
