package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.sg.SgDollStoryController;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class SgStartCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("sg_start")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on").executes(ctx -> {
                    var world = ctx.getSource().getWorld();
                    SgDollStoryController.setGameEnabled(world, true);
                    ctx.getSource().sendMessage(Text.literal("[SG] Game mode ON"));
                    return 1;
                }))
                .then(CommandManager.literal("off").executes(ctx -> {
                    var world = ctx.getSource().getWorld();
                    SgDollStoryController.setGameEnabled(world, false);
                    ctx.getSource().sendMessage(Text.literal("[SG] Game mode OFF"));
                    return 1;
                }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    ctx.getSource().sendMessage(Text.literal("[SG] Game mode: " + (SgDollStoryController.isGameEnabled() ? "ON" : "OFF")));
                    return 1;
                }))
                .executes(ctx -> {
                    boolean next = !SgDollStoryController.isGameEnabled();
                    SgDollStoryController.setGameEnabled(ctx.getSource().getWorld(), next);
                    ctx.getSource().sendMessage(Text.literal("[SG] Game mode: " + (next ? "ON" : "OFF")));
                    return 1;
                }));
    }
}
