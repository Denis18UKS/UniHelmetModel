package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.network.MarioPackPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.Collection;
import java.util.List;

public final class MarioPackCommand {
    private MarioPackCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("mariopack")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on")
                        .executes(ctx -> set(ctx, List.of(ctx.getSource().getPlayerOrThrow()), true))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> set(ctx, EntityArgumentType.getPlayers(ctx, "targets"), true))))
                .then(CommandManager.literal("off")
                        .executes(ctx -> set(ctx, List.of(ctx.getSource().getPlayerOrThrow()), false))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> set(ctx, EntityArgumentType.getPlayers(ctx, "targets"), false))))
                .then(CommandManager.literal("toggle")
                        .executes(ctx -> toggle(ctx, List.of(ctx.getSource().getPlayerOrThrow())))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> toggle(ctx, EntityArgumentType.getPlayers(ctx, "targets"))))));
    }

    private static int set(CommandContext<ServerCommandSource> ctx, Collection<ServerPlayerEntity> targets, boolean enable) {
        for (ServerPlayerEntity player : targets) {
            ServerPlayNetworking.send(player, new MarioPackPayload(enable));
        }
        ctx.getSource().sendFeedback(() -> Text.literal("[MarioPack] " + (enable ? "ON" : "OFF")), false);
        return targets.size();
    }

    private static int toggle(CommandContext<ServerCommandSource> ctx, Collection<ServerPlayerEntity> targets) {
        ctx.getSource().sendFeedback(() -> Text.literal("[MarioPack] use on/off"), false);
        return 0;
    }
}
