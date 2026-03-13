package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.PlayerVisibilityService;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.List;

public final class PlayerVisibilityCommand {
    private PlayerVisibilityCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("playervis")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on")
                        .executes(ctx -> applyVisibility(ctx.getSource(),
                                List.of(ctx.getSource().getPlayerOrThrow()), true, false))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> applyVisibility(ctx.getSource(),
                                        EntityArgumentType.getPlayers(ctx, "targets"), true, false))))
                .then(CommandManager.literal("off")
                        .executes(ctx -> applyVisibility(ctx.getSource(),
                                List.of(ctx.getSource().getPlayerOrThrow()), false, false))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> applyVisibility(ctx.getSource(),
                                        EntityArgumentType.getPlayers(ctx, "targets"), false, false)))));
    }

    public static int applyVisibility(ServerCommandSource source,
                                      Collection<ServerPlayerEntity> targets,
                                      boolean visible,
                                      boolean silent) {
        for (ServerPlayerEntity player : targets) {
            PlayerVisibilityService.setVisible(player.getServerWorld(), player.getUuid(), visible);
        }
        if (!silent) {
            final int count = targets.size();
            source.sendFeedback(() -> Text.literal("[PlayerVis] visible=" + visible + " count=" + count), false);
        }
        return targets.size();
    }
}
