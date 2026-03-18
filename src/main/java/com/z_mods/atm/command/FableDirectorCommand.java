package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.CutsceneDirector;
import com.dvsh_mods.uni_workwear_models.story.StartGameSequenceController;
import com.dvsh_mods.uni_workwear_models.story.StoryDebugState;
import com.dvsh_mods.uni_workwear_models.story.StoryMarkerState;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerPlacer;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerRuntime;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerState;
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
        source.sendFeedback(() -> Text.literal("§a[Marker] §f" + name + " §a= " + pos.toShortString()), false);
        return 1;
    }

    private static int tpToMarker(ServerCommandSource source, String name) {
        ServerWorld world = source.getWorld();
        BlockPos pos = StoryMarkerState.get(world).getMarker(name);
        if (pos == null) {
            source.sendError(Text.literal("§c[Marker] Не найден: " + name));
            return 0;
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            player.teleport(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYaw(), player.getPitch());
        }
        source.sendFeedback(() -> Text.literal("§a[Marker] Телепорт всех на: §f" + name), true);
        return 1;
    }

    private static int removeMarker(ServerCommandSource source, String name) {
        boolean removed = StoryMarkerState.get(source.getWorld()).removeMarker(name);
        if (!removed) {
            source.sendError(Text.literal("§c[Marker] Не найден: " + name));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("§a[Marker] Удалён: §f" + name), false);
        return 1;
    }

    private static int listMarkers(ServerCommandSource source) {
        Map<String, BlockPos> markers = StoryMarkerState.get(source.getWorld()).getMarkers();
        if (markers.isEmpty()) {
            source.sendMessage(Text.literal("§7[Marker] Список пуст."));
            return 1;
        }
        source.sendMessage(Text.literal("§e[Marker] Список:"));
        markers.forEach((name, pos) -> source.sendMessage(Text.literal("§f- " + name + " §7=> §b" + pos.toShortString())));
        return 1;
    }

    private static int setTriggerPoint(ServerCommandSource source, String name, BlockPos pos) {
        StoryTriggerState.get(source.getWorld()).put(StoryTrigger.point(name, pos));
        source.sendFeedback(() -> Text.literal("§a[Trigger] Точка §f" + name + " §a= §b" + pos.toShortString()), false);
        return 1;
    }

    private static int setTriggerArea(ServerCommandSource source, String name, BlockPos from, BlockPos to) {
        StoryTriggerState.get(source.getWorld()).put(StoryTrigger.area(name, from, to));
        source.sendFeedback(() -> Text.literal("§a[Trigger] Область §f" + name + " §aсохранена"), false);
        return 1;
    }

    private static int removeTrigger(ServerCommandSource source, String name) {
        boolean removed = StoryTriggerState.get(source.getWorld()).remove(name);
        if (!removed) {
            source.sendError(Text.literal("§c[Trigger] Не найден: " + name));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("§a[Trigger] Удалён: §f" + name), false);
        return 1;
    }

    private static int editTrigger(ServerCommandSource source, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("§c[Trigger] Команду должен выполнить игрок"));
            return 0;
        }
        StoryTriggerPlacer.openEditorByName(player, name);
        return 1;
    }

    private static int toggleTriggerEnabled(ServerCommandSource source, String name) {
        StoryTrigger trigger = findTriggerByName(source, name);
        if (trigger == null) {
            source.sendError(Text.literal("§c[Trigger] Не найден: " + name));
            return 0;
        }
        trigger.setEnabled(!trigger.enabled());
        StoryTriggerState.get(source.getWorld()).put(trigger);
        source.sendFeedback(() -> Text.literal("§a[Trigger] Включен = " + trigger.enabled() + " | " + trigger.name()), false);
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
        source.sendFeedback(() -> Text.literal("§a[Trigger] Общая визуализация: " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int setTriggerDebug(ServerCommandSource source, boolean enabled) {
        StoryDebugState.setTriggerDebugEnabled(enabled);
        source.sendFeedback(() -> Text.literal("§a[TriggerDebug] " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }

    private static int triggerDebugStatus(ServerCommandSource source) {
        source.sendMessage(Text.literal("§e[TriggerDebug] " + (StoryDebugState.triggerDebugEnabled() ? "ON" : "OFF")));
        return 1;
    }

    private static int listTriggers(ServerCommandSource source) {
        var triggers = StoryTriggerState.get(source.getWorld()).all();
        if (triggers.isEmpty()) {
            source.sendMessage(Text.literal("§7[Trigger] Список пуст."));
            return 1;
        }
        source.sendMessage(Text.literal("§e[Trigger] Список:"));
        for (StoryTrigger trigger : triggers) {
            source.sendMessage(Text.literal("§f- " + trigger.name() + " §7[" + trigger.mode()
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
        source.sendFeedback(() -> Text.literal("В§a[Trigger] Story reset complete. Updated triggers: " + updated), true);
        return 1;
    }

    private static int clearDialog(ServerCommandSource source) {
        CutsceneDirector.clear();
        source.sendFeedback(() -> Text.literal("§a[Dialog] Очередь очищена"), false);
        return 1;
    }

    private static int addAutoDialog(ServerCommandSource source, int delay, String speaker, int color, String message) {
        CutsceneDirector.addAuto(speaker, color, message, delay);
        source.sendFeedback(() -> Text.literal("§a[Dialog] +AUTO (" + delay + "t): " + speaker + " -> " + message), false);
        return 1;
    }

    private static int addButtonDialog(ServerCommandSource source, String speaker, int color, String message) {
        CutsceneDirector.addButton(speaker, color, message);
        source.sendFeedback(() -> Text.literal("§a[Dialog] +BUTTON: " + speaker + " -> " + message), false);
        return 1;
    }

    private static int playDialog(ServerCommandSource source) {
        if (CutsceneDirector.size() == 0) {
            source.sendError(Text.literal("§c[Dialog] Очередь пуста"));
            return 0;
        }
        CutsceneDirector.play(source.getWorld());
        source.sendFeedback(() -> Text.literal("§a[Dialog] Старт"), true);
        return 1;
    }

    private static int nextDialog(ServerCommandSource source) {
        CutsceneDirector.next(source.getWorld());
        source.sendFeedback(() -> Text.literal("§a[Dialog] Next"), false);
        return 1;
    }

    private static int stopDialog(ServerCommandSource source) {
        CutsceneDirector.stop();
        source.sendFeedback(() -> Text.literal("§a[Dialog] Остановлено"), false);
        return 1;
    }

    private static int statusDialog(ServerCommandSource source) {
        source.sendMessage(Text.literal("§e[Dialog] steps=" + CutsceneDirector.size()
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
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_markers applied"), true);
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
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_triggers applied"), true);
        return 1;
    }

    private static int presetChapter1Countdown(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("System", 0xAAAAAA, "3...", 0);
        CutsceneDirector.addAuto("System", 0xAAAAAA, "2...", 20);
        CutsceneDirector.addAuto("System", 0xAAAAAA, "1...", 20);
        CutsceneDirector.addAuto("System", 0x55FF55, "Start!", 20);
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_countdown loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1IntroAuto(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Внимание-внимание!", 400);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Самый крутой салон красоты в этой деревне приглашает новых клиентов!", 50);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Причёски, которые меняют не только внешность, но и судьбу!", 50);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Только сегодня, только сейчас!", 50);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Испытайте на себе магическую укладку от мастера Фреда!", 50);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Первые модели — бесплатно!", 50);
        CutsceneDirector.addAuto("Рекламщик", 0xFFAA00, "Измените свою жизнь… с головы!", 50);
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_intro_auto loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1AdmanButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addButton("Рекламщик", 0xFFAA00, "Добрый день!");
        CutsceneDirector.addButton("Рекламщик", 0xFFAA00, "Приглашаем вас посетить салон красоты \"Штрих\"!");
        CutsceneDirector.addButton("Рекламщик", 0xFFAA00, "Магия, стиль и изменения — всё в одном флаконе!");
        CutsceneDirector.addButton("Рекламщик", 0xFFAA00, "Вот, держите — флаер с маршрутом.");
        CutsceneDirector.addButton("Рекламщик", 0xFFAA00, "Только не заблудитесь!");
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_adman_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1ResidentButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Житель", 0xAAAAAA, "Добрый день. Вы тут новенькие?", 0);
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Не видел вас раньше…");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Но вы выглядите как люди, которым можно довериться.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Так вот, слушайте…");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "С тех пор как в нашей деревне появился Фред со своим салоном — все мы стали выглядеть шикарно.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Как будто сошли с обложки модных журналов!");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Но потом началось странное…");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Каждый день стал как под копирку. Всё повторяется.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Я не помню, что делал вчера.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "И было ли \"вчера\" вообще…");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Мы словно заперты в ловушке.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Если вы действительно не отсюда — может, вы сможете нам помочь.");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Пожалуйста…");
        CutsceneDirector.addButton("Житель", 0xAAAAAA, "Просто сходите туда. Посмотрите, что это за Фред такой.");
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_resident_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int presetChapter1FredButton(ServerCommandSource source) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Фред", 0xF9CB9C, "О, а вот и новые клиенты!", 0);
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Какие… интересные головы пожаловали в мою обитель стиля.");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Неужели по объявлению?");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Вы же понимаете, к кому пришли?");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Я — Фред.");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Стилист, маг и…");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Немного манипулятор.");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "Я тот самый человек, который может превратить любой пучок на вашей голове…");
        CutsceneDirector.addButton("Фред", 0xF9CB9C, "В настоящую легенду!");
        source.sendFeedback(() -> Text.literal("§a[Preset] chapter1_fred_button loaded. Use /fable dialog play"), false);
        return 1;
    }

    private static int startIntro(ServerCommandSource source) {
        StartGameSequenceController.openStartScreen(source.getWorld());
        source.sendFeedback(() -> Text.literal("§a[Start] Intro screen opened for all players"), true);
        return 1;
    }
}
