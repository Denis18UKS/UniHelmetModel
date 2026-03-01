package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.sonic.SonicRingProgressManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class SonicRingsCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("sonicrings")
                .then(CommandManager.literal("resetme").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrThrow();
                    SonicRingProgressManager.resetPlayer(player);
                    ctx.getSource().sendMessage(Text.literal("[Sonic] Ваши кольца сброшены."));
                    return 1;
                }))
                .then(CommandManager.literal("resetall")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ctx -> {
                            SonicRingProgressManager.resetAll(ctx.getSource().getServer());
                            ctx.getSource().sendMessage(Text.literal("[Sonic] Кольца всех игроков сброшены."));
                            return 1;
                        }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    var source = ctx.getSource();
                    var player = source.getPlayer();
                    int total = SonicRingProgressManager.getTotalRings();
                    if (player != null) {
                        int personal = SonicRingProgressManager.getPlayerRings(player);
                        source.sendMessage(Text.literal("[Sonic] " + personal + "/" + SonicRingProgressManager.PERSONAL_GOAL
                                + " | " + total + "/" + SonicRingProgressManager.getTotalGoal(source.getServer())));
                    } else {
                        source.sendMessage(Text.literal("[Sonic] Total: " + total + "/"
                                + SonicRingProgressManager.getTotalGoal(source.getServer())));
                    }
                    return 1;
                })));
    }
}
