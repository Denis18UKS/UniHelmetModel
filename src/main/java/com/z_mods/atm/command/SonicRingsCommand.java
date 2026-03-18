package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.sonic.SonicRingProgressManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class SonicRingsCommand {
    private static final SuggestionProvider<ServerCommandSource> COUNTER_SUGGESTIONS =
            (context, builder) -> CommandSource.suggestMatching(
                    java.util.List.of("sonic", "mario", "reactive", "gorgona"), builder);

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("sonicrings")
                .then(CommandManager.literal("resetme").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrThrow();
                    SonicRingProgressManager.resetPlayer(player);
                    ctx.getSource().sendMessage(Text.literal("[Sonic] Your counters were reset."));
                    return 1;
                }))
                .then(CommandManager.literal("resetall")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ctx -> {
                            SonicRingProgressManager.resetAll(ctx.getSource().getServer());
                            ctx.getSource().sendMessage(Text.literal("[Sonic] All counters were reset."));
                            return 1;
                        }))
                .then(CommandManager.literal("reset")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("type", StringArgumentType.word())
                                        .suggests(COUNTER_SUGGESTIONS)
                                        .executes(ctx -> {
                                            var target = EntityArgumentType.getPlayer(ctx, "player");
                                            var type = StringArgumentType.getString(ctx, "type").toLowerCase();
                                            if (!SonicRingProgressManager.setCounter(target, type, 0)) {
                                                ctx.getSource().sendError(Text.literal("Unknown counter type: " + type));
                                                return 0;
                                            }
                                            ctx.getSource().sendMessage(Text.literal("[Counters] Reset " + type + " for " + target.getName().getString()));
                                            return 1;
                                        }))))
                .then(CommandManager.literal("set")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("type", StringArgumentType.word())
                                        .suggests(COUNTER_SUGGESTIONS)
                                        .then(CommandManager.argument("value", IntegerArgumentType.integer(0))
                                                .executes(ctx -> {
                                                    var target = EntityArgumentType.getPlayer(ctx, "player");
                                                    var type = StringArgumentType.getString(ctx, "type").toLowerCase();
                                                    int value = IntegerArgumentType.getInteger(ctx, "value");
                                                    if (!SonicRingProgressManager.setCounter(target, type, value)) {
                                                        ctx.getSource().sendError(Text.literal("Unknown counter type: " + type));
                                                        return 0;
                                                    }
                                                    ctx.getSource().sendMessage(Text.literal("[Counters] Set " + type + "=" + value + " for " + target.getName().getString()));
                                                    return 1;
                                                })))))
                .then(CommandManager.literal("status").executes(ctx -> {
                    var source = ctx.getSource();
                    var player = source.getPlayer();
                    int total = SonicRingProgressManager.getTotalRings();
                    if (player != null) {
                        int personal = SonicRingProgressManager.getPlayerRings(player);
                        source.sendMessage(Text.literal("[Sonic] " + personal + "/" + SonicRingProgressManager.PERSONAL_GOAL
                                + " | " + total + "/" + SonicRingProgressManager.getTotalGoal(source.getServer())));
                        source.sendMessage(Text.literal("[Counters] Mario=" + SonicRingProgressManager.getMarioCoins(player)
                                + " | Reactive=" + SonicRingProgressManager.getReactiveBalance(player)
                                + " | Gorgona=" + SonicRingProgressManager.getGorgonaDust(player)));
                    } else {
                        source.sendMessage(Text.literal("[Sonic] Total: " + total + "/"
                                + SonicRingProgressManager.getTotalGoal(source.getServer())));
                    }
                    return 1;
                })));
    }
}
