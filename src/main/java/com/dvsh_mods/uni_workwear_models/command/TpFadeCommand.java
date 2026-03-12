package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.StoryTeleportFadeState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class TpFadeCommand {
    private TpFadeCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("tpfade")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on")
                        .executes(ctx -> set(ctx, true)))
                .then(CommandManager.literal("off")
                        .executes(ctx -> set(ctx, false)))
                .then(CommandManager.literal("status")
                        .executes(TpFadeCommand::status)));
    }

    private static int set(CommandContext<ServerCommandSource> ctx, boolean enabled) {
        StoryTeleportFadeState.get(ctx.getSource().getWorld()).setEnabled(enabled);
        ctx.getSource().sendFeedback(() -> Text.literal("[TP Fade] " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int status(CommandContext<ServerCommandSource> ctx) {
        boolean enabled = StoryTeleportFadeState.get(ctx.getSource().getWorld()).isEnabled();
        ctx.getSource().sendFeedback(() -> Text.literal("[TP Fade] " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }
}
