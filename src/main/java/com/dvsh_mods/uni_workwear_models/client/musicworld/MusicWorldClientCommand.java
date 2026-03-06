package com.dvsh_mods.uni_workwear_models.client.musicworld;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class MusicWorldClientCommand {
    private MusicWorldClientCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal("musicworld")
                .executes(context -> {
                    openMenu(context.getSource());
                    return 1;
                })
                .then(ClientCommandManager.literal("help").executes(context -> {
                    openMenu(context.getSource());
                    return 1;
                }))
                .then(ClientCommandManager.literal("status").executes(context -> {
                    context.getSource().sendFeedback(Text.literal("[MusicWorld] " + MusicWorldController.getStatus()));
                    return 1;
                }))
                .then(ClientCommandManager.literal("play").executes(context -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    context.getSource().sendFeedback(Text.literal("[MusicWorld] " + MusicWorldController.start(client)));
                    return 1;
                }))
                .then(ClientCommandManager.literal("stop").executes(context -> {
                    MusicWorldController.stop();
                    context.getSource().sendFeedback(Text.literal("[MusicWorld] " + MusicWorldController.getStatus()));
                    return 1;
                }))
                .then(ClientCommandManager.literal("load")
                        .then(ClientCommandManager.argument("path", StringArgumentType.greedyString()).executes(context -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            String path = StringArgumentType.getString(context, "path");
                            String result = MusicWorldController.importFromPath(client, stripQuotes(path));
                            context.getSource().sendFeedback(Text.literal("[MusicWorld] " + result));
                            return 1;
                        }))));
    }

    private static void openMenu(FabricClientCommandSource source) {
        source.sendFeedback(Text.literal("=== MusicWorld ==="));
        source.sendFeedback(action("/musicworld status", "Status", "Show current track state"));
        source.sendFeedback(action("/musicworld play", "Play", "Start current imported track"));
        source.sendFeedback(action("/musicworld stop", "Stop", "Stop playback"));
        source.sendFeedback(copyableLoadHint());
        source.sendFeedback(Text.literal("Example: /musicworld load C:\\Music\\song.mp3"));
    }

    private static MutableText action(String command, String label, String hover) {
        return Text.literal(label).setStyle(Style.EMPTY
                .withUnderline(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hover))));
    }

    private static MutableText copyableLoadHint() {
        String template = "/musicworld load C:\\Music\\song.mp3";
        return Text.literal("Load")
                .setStyle(Style.EMPTY
                        .withUnderline(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, template))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Text.literal("Insert load command into chat"))));
    }

    private static String stripQuotes(String path) {
        if (path.length() >= 2 && path.startsWith("\"") && path.endsWith("\"")) {
            return path.substring(1, path.length() - 1);
        }
        return path;
    }
}
