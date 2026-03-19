package com.z_mods.atm.story.sg;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class SgDollStoryController {

    public enum Stage {
        NONE,
        INTRO,
        THANOS_MOTIVATION
    }

    private record Line(String speaker, Formatting color, String message) {}
    private record QueuedLine(long executeTick, String speaker, String message, Formatting color) {}

    private static final List<QueuedLine> QUEUE = new ArrayList<>();

    private static final String DOLL = "РљСѓРєР»Р°";
    private static final String THANOS = "РўР°РЅРѕСЃ";

    private static final List<Line> INTRO_LINES = List.of(
            new Line(DOLL, Formatting.GREEN, "РџСЂР°РІРёР»Р° РїСЂРѕСЃС‚С‹: РљРѕРіРґР° РєСѓРєР»Р° РіРѕРІРѕСЂРёС‚ \"Р—РµР»С‘РЅС‹Р№ СЃРІРµС‚\" вЂ” РІС‹ РјРѕР¶РµС‚Рµ РґРІРёРіР°С‚СЊСЃСЏ."),
            new Line(DOLL, Formatting.RED, "РљРѕРіРґР° РєСѓРєР»Р° РіРѕРІРѕСЂРёС‚ \"РљСЂР°СЃРЅС‹Р№ СЃРІРµС‚\" вЂ” СЃС‚РѕР№С‚Рµ РєР°Рє СЃС‚Р°С‚СѓРё."),
            new Line(DOLL, Formatting.RED, "Р›СЋР±РѕРµ РґРІРёР¶РµРЅРёРµ вЂ” Рё РІС‹вЂ¦ Р±РѕР»СЊС€Рµ РЅРµ СЃ РЅР°РјРё."),
            new Line(DOLL, Formatting.GREEN, "Р РїСѓСЃС‚СЊ СѓРґР°С‡Р° Р±СѓРґРµС‚ РЅР° РІР°С€РµР№ СЃС‚РѕСЂРѕРЅРµ!"),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Р’РѕСѓ-РІРѕСѓ, СЌС‚Рѕ РІР°Рј РЅРµ РґРµС‚СЃРєРёР№ СЃР°Рґ!"),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "РРіСЂР° РїСЂРѕСЃС‚Р°СЏ вЂ” РІС‹Р¶РёР», Р·Р°Р±СЂР°Р» Р±Р°Р±РєРё.")
    );

    private static final List<Line> MOTIVATION_LINES = List.of(
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Р“Р»Р°РІРЅРѕРµ вЂ” РїРѕР№РјР°С‚СЊ Р±РёС‚ Рё СЃРґРµР»Р°С‚СЊ С€Р°Рі РІРїРµСЂС‘Рґ."),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Р”РІРёРіР°Р№С‚РµСЃСЊ, РЅРѕ СЃ СѓРјРѕРј, РЅРµ РєРёРїРёС€СѓР№С‚Рµ."),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Р’РёР¶Сѓ РІ РІР°СЃ СЃРёР»Сѓ, С‡СѓРІСЃС‚РІСѓСЋ РґРІРёР¶.")
    );

    private static boolean initialized = false;
    private static Stage stage = Stage.NONE;
    private static int step = 0;
    private static boolean firstImmuneMoveDone = false;
    private static boolean redBanterDone = false;
    private static boolean gameEnabled = false;

    private SgDollStoryController() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(SgDollStoryController::onServerTick);
    }

    public static void start(ServerWorld world) {
        stage = Stage.INTRO;
        step = 0;
        firstImmuneMoveDone = false;
        redBanterDone = false;
        QUEUE.clear();

        // РђРІС‚Рѕ-С„СЂР°Р·Р° РїРѕСЃР»Рµ РїРѕСЏРІР»РµРЅРёСЏ РЅР° Р»РѕРєР°С†РёРё
        send(world, DOLL, "Р”РѕР±СЂРѕ РїРѕР¶Р°Р»РѕРІР°С‚СЊ РІ \"РљСЂР°СЃРЅС‹Р№ СЃРІРµС‚ вЂ” Р—РµР»С‘РЅС‹Р№ СЃРІРµС‚\".", Formatting.RED);
        sendSystem(world, "РџСЂРѕРґРѕР»Р¶РµРЅРёРµ РїРѕ РєРЅРѕРїРєРµ СЃСЋР¶РµС‚Р° (F8).");
    }

    public static void startStage2(ServerWorld world) {
        stage = Stage.THANOS_MOTIVATION;
        step = 0;

        // РђРІС‚Рѕ-С„СЂР°Р·Р° РІС‚РѕСЂРѕР№ СЃС‚Р°РґРёРё
        send(world, THANOS, "Р’СЂРµРјСЏ вЂ” С„РµР№Рє, Р±СЂРѕ.", Formatting.LIGHT_PURPLE);
        sendSystem(world, "РџСЂРѕРґРѕР»Р¶РµРЅРёРµ РїРѕ РєРЅРѕРїРєРµ СЃСЋР¶РµС‚Р° (F8).");
    }

    public static void next(ServerWorld world) {
        switch (stage) {
            case INTRO -> sendNextFrom(world, INTRO_LINES, "РЎС‚Р°РґРёСЏ INTRO Р·Р°РІРµСЂС€РµРЅР°. Р—Р°РїСѓСЃРєР°Р№С‚Рµ РІС‚РѕСЂСѓСЋ: /sgstory stage2");
            case THANOS_MOTIVATION -> sendNextFrom(world, MOTIVATION_LINES, "РЎС‚Р°РґРёСЏ THANOS_MOTIVATION Р·Р°РІРµСЂС€РµРЅР°. Р¤РёРЅР°Р»: /sgstory finish");
            case NONE -> {
                // Silent: F8 is a global story key and should not spam chat.
            }
        }
    }

    public static void onRedLight(ServerWorld world) {
        if (!redBanterDone) {
            redBanterDone = true;
            send(world, THANOS, "РЇ С€Р°РіРЅСѓР», РєРѕРіРґР° РІРµСЃСЊ РјРёСЂ Р·Р°РјРµСЂ вЂ” Рё РѕСЃС‚Р°Р»СЃСЏ РІ РёРіСЂРµ.", Formatting.LIGHT_PURPLE);
            queue(world, 40, THANOS, "Р—РЅР°С‡РёС‚, Сѓ Р’СЃРµР»РµРЅРЅРѕР№ РєРѕ РјРЅРµ СЂРµСЃРїРµРєС‚, СЃРјРµРєР°РµС‚Рµ?", Formatting.LIGHT_PURPLE);
        }
    }

    public static void onGreenLight(ServerWorld world) {
        // Hook for future scripting.
    }

    public static void onFirstImmuneMove(ServerWorld world) {
        if (firstImmuneMoveDone) return;
        firstImmuneMoveDone = true;
        send(world, THANOS, "РџРѕРєР° РјРёСЂ Р·Р°РјРµСЂ РЅР° РїР°СѓР·Рµ вЂ” РІС‹ РІ РґРІРёР¶РµРЅРёРё.", Formatting.LIGHT_PURPLE);
        queue(world, 40, THANOS, "РќРѕ РЅРµ С‡Р°С‰Рµ, С‡РµРј СЂР°Р· РІ РїРѕР»РјРёРЅСѓС‚С‹. РќРµ Р¶Р°РґРЅРёС‡Р°Р№С‚Рµ.", Formatting.LIGHT_PURPLE);
    }

    public static void finish(ServerWorld world) {
        send(world, THANOS, "Р¤РёРЅРёС€? Р­С‚Рѕ РЅРµ РєРѕРЅРµС†. Р­С‚Рѕ РЅР°С‡Р°Р»Рѕ С…Р°Р№РїР°.", Formatting.LIGHT_PURPLE);
        queue(world, 40, THANOS, "Р’С‹ вЂ” Р»РµРіРµРЅРґС‹. РќРµ Р·Р°Р±С‹РІР°Р№С‚Рµ, РєС‚Рѕ СЌС‚Рѕ СЃРєР°Р·Р°Р».", Formatting.LIGHT_PURPLE);
    }

    public static String getStatus() {
        return stage.name() + " step=" + step + " game=" + (gameEnabled ? "ON" : "OFF");
    }

    public static boolean isActive() {
        return stage != Stage.NONE;
    }

    public static void setGameEnabled(ServerWorld world, boolean enabled) {
        gameEnabled = enabled;
        if (world != null) {
            sendSystem(world, "Р РµР¶РёРј РёРіСЂС‹: " + (gameEnabled ? "ON" : "OFF"));
        }
    }

    public static boolean isGameEnabled() {
        return gameEnabled;
    }

    private static void sendNextFrom(ServerWorld world, List<Line> lines, String doneMessage) {
        if (step < lines.size()) {
            Line line = lines.get(step++);
            send(world, line.speaker(), line.message(), line.color());
            return;
        }
        sendSystem(world, doneMessage);
    }

    private static void sendSystem(ServerWorld world, String msg) {
        Text text = Text.literal("[SG] " + msg).formatted(Formatting.GRAY);
        world.getPlayers().forEach(p -> p.sendMessage(text, false));
    }

    private static void send(ServerWorld world, String speaker, String msg, Formatting color) {
        Text text = Text.literal("<" + speaker + "> ").formatted(color)
                .append(Text.literal(msg).formatted(Formatting.WHITE));
        world.getPlayers().forEach(p -> p.sendMessage(text, false));
    }

    private static void queue(ServerWorld world, int delayTicks, String speaker, String msg, Formatting color) {
        long executeTick = world.getTime() + delayTicks;
        QUEUE.add(new QueuedLine(executeTick, speaker, msg, color));
    }

    private static void onServerTick(MinecraftServer server) {
        if (QUEUE.isEmpty() || server.getOverworld() == null) return;

        long now = server.getOverworld().getTime();
        for (int i = QUEUE.size() - 1; i >= 0; i--) {
            QueuedLine line = QUEUE.get(i);
            if (line.executeTick <= now) {
                send(server.getOverworld(), line.speaker(), line.message(), line.color());
                QUEUE.remove(i);
            }
        }
    }
}
