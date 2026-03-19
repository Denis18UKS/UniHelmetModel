package com.z_mods.atm.command;

import com.z_mods.atm.story.CutsceneDirector;
import com.z_mods.atm.story.StartGameSequenceController;
import com.z_mods.atm.story.StoryDebugState;
import com.z_mods.atm.story.StoryMarkerState;
import com.z_mods.atm.story.StoryTrigger;
import com.z_mods.atm.story.StoryTriggerPlacer;
import com.z_mods.atm.story.StoryTriggerRuntime;
import com.z_mods.atm.story.StoryTriggerState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.ColorArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class FableDirectorCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("fable")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("marker")
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> setMarkerAtPlayer(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))
                                        .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                                                .executes(ctx -> setMarker(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "name"),
                                                        BlockPosArgumentType.getBlockPos(ctx, "pos"))))))
                        .then(CommandManager.literal("tp")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> tpToMarker(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))))
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> removeMarker(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))))
                        .then(CommandManager.literal("list")
                                .executes(ctx -> listMarkers(ctx.getSource()))))
                .then(CommandManager.literal("trigger")
                        .then(CommandManager.literal("point")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                                                .executes(ctx -> setTriggerPoint(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "name"),
                                                        BlockPosArgumentType.getBlockPos(ctx, "pos"))))))
                        .then(CommandManager.literal("area")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .then(CommandManager.argument("from", BlockPosArgumentType.blockPos())
                                                .then(CommandManager.argument("to", BlockPosArgumentType.blockPos())
                                                        .executes(ctx -> setTriggerArea(ctx.getSource(),
                                                                StringArgumentType.getString(ctx, "name"),
                                                                BlockPosArgumentType.getBlockPos(ctx, "from"),
                                                                BlockPosArgumentType.getBlockPos(ctx, "to")))))))
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> removeTrigger(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))))
                        .then(CommandManager.literal("edit")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> editTrigger(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))))
                        .then(CommandManager.literal("toggle")
                                .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                        .suggests(suggestTriggerNames())
                                        .executes(ctx -> toggleTriggerEnabled(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "name")))))
                        .then(CommandManager.literal("visuals")
                                .then(CommandManager.literal("on").executes(ctx -> setTriggerVisuals(ctx.getSource(), true)))
                                .then(CommandManager.literal("off").executes(ctx -> setTriggerVisuals(ctx.getSource(), false))))
                        .then(CommandManager.literal("debug")
                                .then(CommandManager.literal("on").executes(ctx -> setTriggerDebug(ctx.getSource(), true)))
                                .then(CommandManager.literal("off").executes(ctx -> setTriggerDebug(ctx.getSource(), false)))
                                .then(CommandManager.literal("status").executes(ctx -> triggerDebugStatus(ctx.getSource()))))
                        .then(CommandManager.literal("list")
                                .executes(ctx -> listTriggers(ctx.getSource())))
                        .then(CommandManager.literal("resetstory")
                                .executes(ctx -> resetStory(ctx.getSource()))))
                .then(CommandManager.literal("dialog")
                        .then(CommandManager.literal("clear")
                                .executes(ctx -> clearDialog(ctx.getSource())))
                        .then(CommandManager.literal("addauto")
                                .then(CommandManager.argument("delay_ticks", IntegerArgumentType.integer(0))
                                        .then(CommandManager.argument("speaker", StringArgumentType.word())
                                                .then(CommandManager.argument("color", ColorArgumentType.color())
                                                        .then(CommandManager.argument("message", StringArgumentType.greedyString())
                                                                .executes(ctx -> addAutoDialog(
                                                                        ctx.getSource(),
                                                                        IntegerArgumentType.getInteger(ctx, "delay_ticks"),
                                                                        StringArgumentType.getString(ctx, "speaker"),
                                                                        colorToRgb(ColorArgumentType.getColor(ctx, "color")),
                                                                        StringArgumentType.getString(ctx, "message"))))))))
                        .then(CommandManager.literal("addbutton")
                                .then(CommandManager.argument("speaker", StringArgumentType.word())
                                        .then(CommandManager.argument("color", ColorArgumentType.color())
                                                .then(CommandManager.argument("message", StringArgumentType.greedyString())
                                                        .executes(ctx -> addButtonDialog(
                                                                ctx.getSource(),
                                                                StringArgumentType.getString(ctx, "speaker"),
                                                                colorToRgb(ColorArgumentType.getColor(ctx, "color")),
                                                                StringArgumentType.getString(ctx, "message")))))))
                        .then(CommandManager.literal("play")
                                .executes(ctx -> playDialog(ctx.getSource())))
                        .then(CommandManager.literal("next")
                                .executes(ctx -> nextDialog(ctx.getSource())))
                        .then(CommandManager.literal("stop")
                                .executes(ctx -> stopDialog(ctx.getSource())))
                        .then(CommandManager.literal("status")
                                .executes(ctx -> statusDialog(ctx.getSource()))))
                .then(CommandManager.literal("preset")
                        .then(CommandManager.literal("chapter1_markers")
                                .executes(ctx -> presetChapter1Markers(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_triggers")
                                .executes(ctx -> presetChapter1Triggers(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_countdown")
                                .executes(ctx -> presetChapter1Countdown(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_intro_auto")
                                .executes(ctx -> presetChapter1IntroAuto(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_adman_button")
                                .executes(ctx -> presetChapter1AdmanButton(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_resident_button")
                                .executes(ctx -> presetChapter1ResidentButton(ctx.getSource())))
                        .then(CommandManager.literal("chapter1_fred_button")
                                .executes(ctx -> presetChapter1FredButton(ctx.getSource()))))
                .then(CommandManager.literal("start")
                        .then(CommandManager.literal("intro")
                                .executes(ctx -> startIntro(ctx.getSource())))));
    }

    private static int setMarkerAtPlayer(ServerCommandSource source, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;
        return setMarker(source, name, player.getBlockPos());
    }

    private static int setMarker(ServerCommandSource source, String name, BlockPos pos) {
        StoryMarkerState.get(source.getWorld()).setMarker(name, pos);
        source.sendFeedback(() -> Text.literal("В§a[Marker] В§f" + name + " В§a= " + pos.toShortString()), false);
        return 1;
    }

    private static int tpToMarker(ServerCommandSource source, String name) {
        ServerWorld world = source.getWorld();
        BlockPos pos = StoryMarkerState.get(world).getMarker(name);
        if (pos == null) {
            source.sendError(Text.literal("В§c[Marker] РќРµ РЅР°Р№РґРµРЅ: " + name));
            return 0;
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            player.teleport(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYaw(), player.getPitch());
        }
        source.sendFeedback(() -> Text.literal("В§a[Marker] РўРµР»РµРїРѕСЂС‚ РІСЃРµС… РЅР°: В§f" + name), true);
        return 1;
    }

    private static int removeMarker(ServerCommandSource source, String name) {
        boolean removed = StoryMarkerState.get(source.getWorld()).removeMarker(name);
        if (!removed) {
            source.sendError(Text.literal("В§c[Marker] РќРµ РЅР°Р№РґРµРЅ: " + name));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("В§a[Marker] РЈРґР°Р»С‘РЅ: В§f" + name), false);
        return 1;
    }

    private static int listMarkers(ServerCommandSource source) {
        Map<String, BlockPos> markers = StoryMarkerState.get(source.getWorld()).getMarkers();
        if (markers.isEmpty()) {
            source.sendMessage(Text.literal("В§7[Marker] РЎРїРёСЃРѕРє РїСѓСЃС‚."));
            return 1;
        }
        source.sendMessage(Text.literal("В§e[Marker] РЎРїРёСЃРѕРє:"));
        markers.forEach((name, pos) -> source.sendMessage(Text.literal("В§f- " + name + " В§7=> В§b" + pos.toShortString())));
        return 1;
    }

    private static int setTriggerPoint(ServerCommandSource source, String name, BlockPos pos) {
        StoryTriggerState.get(source.getWorld()).put(StoryTrigger.point(name, pos));
        source.sendFeedback(() -> Text.literal("В§a[Trigger] РўРѕС‡РєР° В§f" + name + " В§a= В§b" + pos.toShortString()), false);
        return 1;
    }

    private static int setTriggerArea(ServerCommandSource source, String name, BlockPos from, BlockPos to) {
        StoryTriggerState.get(source.getWorld()).put(StoryTrigger.area(name, from, to));
        source.sendFeedback(() -> Text.literal("В§a[Trigger] РћР±Р»Р°СЃС‚СЊ В§f" + name + " В§aСЃРѕС…СЂР°РЅРµРЅР°"), false);
        return 1;
    }

    private static int removeTrigger(ServerCommandSource source, String name) {
        boolean removed = StoryTriggerState.get(source.getWorld()).remove(name);
        if (!removed) {
            source.sendError(Text.literal("В§c[Trigger] РќРµ РЅР°Р№РґРµРЅ: " + name));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("В§a[Trigger] РЈРґР°Р»С‘РЅ: В§f" + name), false);
        return 1;
    }

    private static int editTrigger(ServerCommandSource source, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("В§c[Trigger] РљРѕРјР°РЅРґСѓ РґРѕР»Р¶РµРЅ РІС‹РїРѕР»РЅРёС‚СЊ РёРіСЂРѕРє"));
            return 0;
        }
        StoryTriggerPlacer.openEditorByName(player, name);
        return 1;
    }

    private static int toggleTriggerEnabled(ServerCommandSource source, String name) {
        StoryTrigger trigger = findTriggerByName(source, name);
        if (trigger == null) {
            source.sendError(Text.literal("В§c[Trigger] РќРµ РЅР°Р№РґРµРЅ: " + name));
            return 0;
        }
        trigger.setEnabled(!trigger.enabled());
        StoryTriggerState.get(source.getWorld()).put(trigger);
        source.sendFeedback(() -> Text.literal("В§a[Trigger] Р’РєР»СЋС‡РµРЅ = " + trigger.enabled() + " | " + trigger.name()), false);
        return 1;
    }

    private static StoryTrigger findTriggerByName(ServerCommandSource source, String rawName) {
        StoryTriggerState state = StoryTriggerState.get(source.getWorld());
        String normalized = StoryTrigger.normalize(rawName);
        StoryTrigger trigger = state.get(normalized);
        if (trigger != null) {
            return trigger;
        }
        for (StoryTrigger candidate : state.all()) {
            if (candidate.name().equalsIgnoreCase(rawName.trim())) {
                return candidate;
            }
        }
        return null;
    }

    private static SuggestionProvider<ServerCommandSource> suggestTriggerNames() {
        return (context, builder) -> {
            var state = StoryTriggerState.get(context.getSource().getWorld());
            for (StoryTrigger trigger : state.all()) {
                builder.suggest(trigger.name());
            }
            return CompletableFuture.completedFuture(builder.build());
        };
    }

    private static int setTriggerVisuals(ServerCommandSource source, boolean enabled) {
        StoryTriggerState.get(source.getWorld()).setVisualizationEnabled(enabled);
        source.sendFeedback(() -> Text.literal("В§a[Trigger] РћР±С‰Р°СЏ РІРёР·СѓР°Р»РёР·Р°С†РёСЏ: " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int setTriggerDebug(ServerCommandSource source, boolean enabled) {
        StoryDebugState.setTriggerDebugEnabled(enabled);
        source.sendFeedback(() -> Text.literal("В§a[TriggerDebug] " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int triggerDebugStatus(ServerCommandSource source) {
        source.sendMessage(Text.literal("В§e[TriggerDebug] " + (StoryDebugState.triggerDebugEnabled() ? "ON" : "OFF")));
        return 1;
    }

    private static int listTriggers(ServerCommandSource source) {
        var triggers = StoryTriggerState.get(source.getWorld()).all();
        if (triggers.isEmpty()) {
            source.sendMessage(Text.literal("В§7[Trigger] РЎРїРёСЃРѕРє РїСѓСЃС‚."));
            return 1;
        }
        source.sendMessage(Text.literal("В§e[Trigger] РЎРїРёСЃРѕРє:"));
        for (StoryTrigger trigger : triggers) {
            source.sendMessage(Text.literal("В§f- " + trigger.name() + " В§7[" + trigger.mode()
                    + "] visible=" + trigger.visible()
                    + " enabled=" + trigger.enabled()
                    + " oneShot=" + trigger.oneShot()
                    + " dialog=" + (trigger.dialogName().isBlank() ? "-" : trigger.dialogName())));
        }
        return 1;
    }

    private static int resetStory(ServerCommandSource source) {
        StoryTriggerState state = StoryTriggerState.get(source.getWorld());
        int changed = 0;
        for (StoryTrigger trigger : state.all()) {
            boolean beforeConsumed = trigger.consumed();
            boolean beforeEnabled = trigger.enabled();
            trigger.setConsumed(false);
            trigger.setEnabled(true);
            if (beforeConsumed || !beforeEnabled) {
                state.put(trigger);
                changed++;
            }
        }
        StoryTriggerRuntime.resetRuntimeState();
        final int updated = changed;
        source.sendFeedback(() -> Text.literal("Р’В§a[Trigger] Story reset complete. Updated triggers: " + updated), true);
        return 1;
    }

    private static int clearDialog(ServerCommandSource source) {
        CutsceneDirector.clear();
        source.sendFeedback(() -> Text.literal("В§a[Dialog] РћС‡РµСЂРµРґСЊ РѕС‡РёС‰РµРЅР°"), false);
        return 1;
    }

    private static int addAutoDialog(ServerCommandSource source, int delay, String speaker, int color, String message) {
        CutsceneDirector.addAuto(speaker, color, message, delay);
        source.sendFeedback(() -> Text.literal("В§a[Dialog] +AUTO (" + delay + "t): " + speaker + " -> " + message), false);
        return 1;
    }

    private static int addButtonDialog(ServerCommandSource source, String speaker, int color, String message) {
        CutsceneDirector.addButton(speaker, color, message);
        source.sendFeedback(() -> Text.literal("В§a[Dialog] +BUTTON: " + speaker + " -> " + message), false);
        return 1;
    }

    private static int playDialog(ServerCommandSource source) {
        if (CutsceneDirector.size() == 0) {
            source.sendError(Text.literal("В§c[Dialog] РћС‡РµСЂРµРґСЊ РїСѓСЃС‚Р°"));
            return 0;
        }
        CutsceneDirector.play(source.getWorld());
        source.sendFeedback(() -> Text.literal("В§a[Dialog] РЎС‚Р°СЂС‚"), true);
        return 1;
    }

    private static int nextDialog(ServerCommandSource source) {
        CutsceneDirector.next(source.getWorld());
        source.sendFeedback(() -> Text.literal("В§a[Dialog] Next"), false);
        return 1;
    }

    private static int stopDialog(ServerCommandSource source) {
        CutsceneDirector.stop();
        source.sendFeedback(() -> Text.literal("В§a[Dialog] РћСЃС‚Р°РЅРѕРІР»РµРЅРѕ"), false);
        return 1;
    }

    private static int statusDialog(ServerCommandSource source) {
        source.sendMessage(Text.literal("В§e[Dialog] steps=" + CutsceneDirector.size()
                + " playing=" + CutsceneDirector.isPlaying()
                + " waitingButton=" + CutsceneDirector.isWaitingButton()
                + " index=" + CutsceneDirector.currentIndex()));
        return 1;
    }

    private static int colorToRgb(net.minecraft.util.Formatting color) {
        Integer value = color.getColorValue();
        return value != null ? value : 0xFFFFFF;
    }

    private static int presetChapter1Markers(ServerCommandSource source) {
        StoryMarkerState state = StoryMarkerState.get(source.getWorld());
        state.setMarker("start_lobby", new BlockPos(102, -63, -107));
        state.setMarker("village_spawn", new BlockPos(8, -40, 122));
        state.setMarker("adman_square", new BlockPos(58, -40, 117));
        state.setMarker("adman_exit", new BlockPos(96, -39, 127));
        state.setMarker("salon_entry", new BlockPos(167, -40, 140));
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_markers applied"), true);
        return 1;
    }

    private static int presetChapter1Triggers(ServerCommandSource source) {
        StoryTriggerState state = StoryTriggerState.get(source.getWorld());
        state.put(StoryTrigger.area("chapter1_adman_approach",
                new BlockPos(56, -40, 115), new BlockPos(60, -38, 119)));
        state.put(StoryTrigger.area("chapter1_resident_approach",
                new BlockPos(64, -40, 120), new BlockPos(69, -38, 125)));
        state.put(StoryTrigger.area("chapter1_fred_approach",
                new BlockPos(165, -40, 138), new BlockPos(170, -38, 143)));
        state.put(StoryTrigger.area("chair_uni",
                new BlockPos(171, -40, 145), new BlockPos(171, -39, 145)));
        state.put(StoryTrigger.area("chair_fix",
                new BlockPos(173, -40, 145), new BlockPos(173, -39, 145)));
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_triggers applied"), true);
        return 1;
    }

    private static int presetChapter1Countdown(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("System", 0xAAAAAA, "3...", 0);
        CutsceneDirector.addAuto("System", 0xAAAAAA, "2...", 20);
        CutsceneDirector.addAuto("System", 0xAAAAAA, "1...", 20);
        CutsceneDirector.addAuto("System", 0x55FF55, "Start!", 20);
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_countdown loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1IntroAuto(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "Р’РЅРёРјР°РЅРёРµ-РІРЅРёРјР°РЅРёРµ!", 400);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РЎР°РјС‹Р№ РєСЂСѓС‚РѕР№ СЃР°Р»РѕРЅ РєСЂР°СЃРѕС‚С‹ РІ СЌС‚РѕР№ РґРµСЂРµРІРЅРµ РїСЂРёРіР»Р°С€Р°РµС‚ РЅРѕРІС‹С… РєР»РёРµРЅС‚РѕРІ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РџСЂРёС‡С‘СЃРєРё, РєРѕС‚РѕСЂС‹Рµ РјРµРЅСЏСЋС‚ РЅРµ С‚РѕР»СЊРєРѕ РІРЅРµС€РЅРѕСЃС‚СЊ, РЅРѕ Рё СЃСѓРґСЊР±Сѓ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РўРѕР»СЊРєРѕ СЃРµРіРѕРґРЅСЏ, С‚РѕР»СЊРєРѕ СЃРµР№С‡Р°СЃ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РСЃРїС‹С‚Р°Р№С‚Рµ РЅР° СЃРµР±Рµ РјР°РіРёС‡РµСЃРєСѓСЋ СѓРєР»Р°РґРєСѓ РѕС‚ РјР°СЃС‚РµСЂР° Р¤СЂРµРґР°!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РџРµСЂРІС‹Рµ РјРѕРґРµР»Рё вЂ” Р±РµСЃРїР»Р°С‚РЅРѕ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РР·РјРµРЅРёС‚Рµ СЃРІРѕСЋ Р¶РёР·РЅСЊвЂ¦ СЃ РіРѕР»РѕРІС‹!", 50);
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_intro_auto loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1AdmanButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "Р”РѕР±СЂС‹Р№ РґРµРЅСЊ!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РџСЂРёРіР»Р°С€Р°РµРј РІР°СЃ РїРѕСЃРµС‚РёС‚СЊ СЃР°Р»РѕРЅ РєСЂР°СЃРѕС‚С‹ \"РЁС‚СЂРёС…\"!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РњР°РіРёСЏ, СЃС‚РёР»СЊ Рё РёР·РјРµРЅРµРЅРёСЏ вЂ” РІСЃС‘ РІ РѕРґРЅРѕРј С„Р»Р°РєРѕРЅРµ!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "Р’РѕС‚, РґРµСЂР¶РёС‚Рµ вЂ” С„Р»Р°РµСЂ СЃ РјР°СЂС€СЂСѓС‚РѕРј.");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", 0xFFAA00, "РўРѕР»СЊРєРѕ РЅРµ Р·Р°Р±Р»СѓРґРёС‚РµСЃСЊ!");
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_adman_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1ResidentButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р–РёС‚РµР»СЊ", 0xAAAAAA, "Р”РѕР±СЂС‹Р№ РґРµРЅСЊ. Р’С‹ С‚СѓС‚ РЅРѕРІРµРЅСЊРєРёРµ?", 0);
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РќРµ РІРёРґРµР» РІР°СЃ СЂР°РЅСЊС€РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РќРѕ РІС‹ РІС‹РіР»СЏРґРёС‚Рµ РєР°Рє Р»СЋРґРё, РєРѕС‚РѕСЂС‹Рј РјРѕР¶РЅРѕ РґРѕРІРµСЂРёС‚СЊСЃСЏ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РўР°Рє РІРѕС‚, СЃР»СѓС€Р°Р№С‚РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РЎ С‚РµС… РїРѕСЂ РєР°Рє РІ РЅР°С€РµР№ РґРµСЂРµРІРЅРµ РїРѕСЏРІРёР»СЃСЏ Р¤СЂРµРґ СЃРѕ СЃРІРѕРёРј СЃР°Р»РѕРЅРѕРј вЂ” РІСЃРµ РјС‹ СЃС‚Р°Р»Рё РІС‹РіР»СЏРґРµС‚СЊ С€РёРєР°СЂРЅРѕ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РљР°Рє Р±СѓРґС‚Рѕ СЃРѕС€Р»Рё СЃ РѕР±Р»РѕР¶РєРё РјРѕРґРЅС‹С… Р¶СѓСЂРЅР°Р»РѕРІ!");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РќРѕ РїРѕС‚РѕРј РЅР°С‡Р°Р»РѕСЃСЊ СЃС‚СЂР°РЅРЅРѕРµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РљР°Р¶РґС‹Р№ РґРµРЅСЊ СЃС‚Р°Р» РєР°Рє РїРѕРґ РєРѕРїРёСЂРєСѓ. Р’СЃС‘ РїРѕРІС‚РѕСЂСЏРµС‚СЃСЏ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РЇ РЅРµ РїРѕРјРЅСЋ, С‡С‚Рѕ РґРµР»Р°Р» РІС‡РµСЂР°.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "Р Р±С‹Р»Рѕ Р»Рё \"РІС‡РµСЂР°\" РІРѕРѕР±С‰РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РњС‹ СЃР»РѕРІРЅРѕ Р·Р°РїРµСЂС‚С‹ РІ Р»РѕРІСѓС€РєРµ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "Р•СЃР»Рё РІС‹ РґРµР№СЃС‚РІРёС‚РµР»СЊРЅРѕ РЅРµ РѕС‚СЃСЋРґР° вЂ” РјРѕР¶РµС‚, РІС‹ СЃРјРѕР¶РµС‚Рµ РЅР°Рј РїРѕРјРѕС‡СЊ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РџРѕР¶Р°Р»СѓР№СЃС‚Р°вЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", 0xAAAAAA, "РџСЂРѕСЃС‚Рѕ СЃС…РѕРґРёС‚Рµ С‚СѓРґР°. РџРѕСЃРјРѕС‚СЂРёС‚Рµ, С‡С‚Рѕ СЌС‚Рѕ Р·Р° Р¤СЂРµРґ С‚Р°РєРѕР№.");
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_resident_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1FredButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р¤СЂРµРґ", 0xF9CB9C, "Рћ, Р° РІРѕС‚ Рё РЅРѕРІС‹Рµ РєР»РёРµРЅС‚С‹!", 0);
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РљР°РєРёРµвЂ¦ РёРЅС‚РµСЂРµСЃРЅС‹Рµ РіРѕР»РѕРІС‹ РїРѕР¶Р°Р»РѕРІР°Р»Рё РІ РјРѕСЋ РѕР±РёС‚РµР»СЊ СЃС‚РёР»СЏ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РќРµСѓР¶РµР»Рё РїРѕ РѕР±СЉСЏРІР»РµРЅРёСЋ?");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "Р’С‹ Р¶Рµ РїРѕРЅРёРјР°РµС‚Рµ, Рє РєРѕРјСѓ РїСЂРёС€Р»Рё?");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РЇ вЂ” Р¤СЂРµРґ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РЎС‚РёР»РёСЃС‚, РјР°Рі РёвЂ¦");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РќРµРјРЅРѕРіРѕ РјР°РЅРёРїСѓР»СЏС‚РѕСЂ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "РЇ С‚РѕС‚ СЃР°РјС‹Р№ С‡РµР»РѕРІРµРє, РєРѕС‚РѕСЂС‹Р№ РјРѕР¶РµС‚ РїСЂРµРІСЂР°С‚РёС‚СЊ Р»СЋР±РѕР№ РїСѓС‡РѕРє РЅР° РІР°С€РµР№ РіРѕР»РѕРІРµвЂ¦");
        CutsceneDirector.addButton("Р¤СЂРµРґ", 0xF9CB9C, "Р’ РЅР°СЃС‚РѕСЏС‰СѓСЋ Р»РµРіРµРЅРґСѓ!");
        source.sendFeedback(() -> Text.literal("В§a[Preset] chapter1_fred_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int startIntro(ServerCommandSource source) {
        StartGameSequenceController.openStartScreen(source.getWorld());
        source.sendFeedback(() -> Text.literal("В§a[Start] Intro screen opened for all players"), true);
        return 1;
    }
}
