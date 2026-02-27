package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.sg.SgDollStoryController;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;

public class SgStoryCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {

        dispatcher.register(CommandManager.literal("sgstory")
                .then(CommandManager.literal("start").executes(ctx -> {
                    ServerWorld world = ctx.getSource().getWorld();
                    SgDollStoryController.start(world);
                    return 1;
                }))
                .then(CommandManager.literal("next").executes(ctx -> {
                    ServerWorld world = ctx.getSource().getWorld();
                    SgDollStoryController.next(world);
                    return 1;
                }))
                .then(CommandManager.literal("button").executes(ctx -> {
                    ServerWorld world = ctx.getSource().getWorld();
                    SgDollStoryController.next(world);
                    return 1;
                }))
                .then(CommandManager.literal("stage2").executes(ctx -> {
                    ServerWorld world = ctx.getSource().getWorld();
                    SgDollStoryController.startStage2(world);
                    return 1;
                }))
                .then(CommandManager.literal("finish").executes(ctx -> {
                    ServerWorld world = ctx.getSource().getWorld();
                    SgDollStoryController.finish(world);
                    return 1;
                }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    ctx.getSource().sendMessage(net.minecraft.text.Text.literal("[SG] " + SgDollStoryController.getStatus()));
                    return 1;
                })));
    }
}
