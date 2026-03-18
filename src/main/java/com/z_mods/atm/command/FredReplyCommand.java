package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.CutsceneDirector;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class FredReplyCommand {
    private FredReplyCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("fredreply")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("no_detect")
                        .then(CommandManager.literal("on").executes(ctx -> setNoDetect(ctx.getSource(), true)))
                        .then(CommandManager.literal("off").executes(ctx -> setNoDetect(ctx.getSource(), false)))
                        .then(CommandManager.literal("status").executes(ctx -> statusNoDetect(ctx.getSource())))));
    }

    private static int setNoDetect(ServerCommandSource source, boolean enabled) {
        CutsceneDirector.setFredNoDetectionEnabled(enabled);
        source.sendFeedback(() -> Text.literal("§a[FredReply] no-detect = " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int statusNoDetect(ServerCommandSource source) {
        source.sendMessage(Text.literal("§e[FredReply] no-detect = "
                + (CutsceneDirector.isFredNoDetectionEnabled() ? "ON" : "OFF")));
        return 1;
    }
}
