package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.BossFightRuntime;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class BossFightCommand {
    private BossFightCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("bossfight")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("start")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            BossFightRuntime.start(player.getServerWorld(), player);
                            return 1;
                        }))
                .then(CommandManager.literal("stop")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            BossFightRuntime.stop(player.getServerWorld(), false);
                            ctx.getSource().sendMessage(Text.literal("§e[Boss] Остановлено."));
                            return 1;
                        }))
                .then(CommandManager.literal("bossbar")
                        .then(CommandManager.literal("on")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    BossFightRuntime.setBossbarVisible(player.getServerWorld(), true);
                                    return 1;
                                }))
                        .then(CommandManager.literal("off")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    BossFightRuntime.setBossbarVisible(player.getServerWorld(), false);
                                    return 1;
                                }))
                        .then(CommandManager.literal("test")
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    BossFightRuntime.testBossbar(player.getServerWorld());
                                    return 1;
                                })))
        );
    }
}
