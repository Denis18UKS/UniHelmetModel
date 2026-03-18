package com.dvsh_mods.uni_workwear_models.story.sg;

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

    private static final String DOLL = "Кукла";
    private static final String THANOS = "Танос";

    private static final List<Line> INTRO_LINES = List.of(
            new Line(DOLL, Formatting.GREEN, "Правила просты: Когда кукла говорит \"Зелёный свет\" — вы можете двигаться."),
            new Line(DOLL, Formatting.RED, "Когда кукла говорит \"Красный свет\" — стойте как статуи."),
            new Line(DOLL, Formatting.RED, "Любое движение — и вы… больше не с нами."),
            new Line(DOLL, Formatting.GREEN, "И пусть удача будет на вашей стороне!"),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Воу-воу, это вам не детский сад!"),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Игра простая — выжил, забрал бабки.")
    );

    private static final List<Line> MOTIVATION_LINES = List.of(
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Главное — поймать бит и сделать шаг вперёд."),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Двигайтесь, но с умом, не кипишуйте."),
            new Line(THANOS, Formatting.LIGHT_PURPLE, "Вижу в вас силу, чувствую движ.")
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

        // Авто-фраза после появления на локации
        send(world, DOLL, "Добро пожаловать в \"Красный свет — Зелёный свет\".", Formatting.RED);
        sendSystem(world, "Продолжение по кнопке сюжета (F8).");
    }

    public static void startStage2(ServerWorld world) {
        stage = Stage.THANOS_MOTIVATION;
        step = 0;

        // Авто-фраза второй стадии
        send(world, THANOS, "Время — фейк, бро.", Formatting.LIGHT_PURPLE);
        sendSystem(world, "Продолжение по кнопке сюжета (F8).");
    }

    public static void next(ServerWorld world) {
        switch (stage) {
            case INTRO -> sendNextFrom(world, INTRO_LINES, "Стадия INTRO завершена. Запускайте вторую: /sgstory stage2");
            case THANOS_MOTIVATION -> sendNextFrom(world, MOTIVATION_LINES, "Стадия THANOS_MOTIVATION завершена. Финал: /sgstory finish");
            case NONE -> {
                // Silent: F8 is a global story key and should not spam chat.
            }
        }
    }

    public static void onRedLight(ServerWorld world) {
        if (!redBanterDone) {
            redBanterDone = true;
            send(world, THANOS, "Я шагнул, когда весь мир замер — и остался в игре.", Formatting.LIGHT_PURPLE);
            queue(world, 40, THANOS, "Значит, у Вселенной ко мне респект, смекаете?", Formatting.LIGHT_PURPLE);
        }
    }

    public static void onGreenLight(ServerWorld world) {
        // Hook for future scripting.
    }

    public static void onFirstImmuneMove(ServerWorld world) {
        if (firstImmuneMoveDone) return;
        firstImmuneMoveDone = true;
        send(world, THANOS, "Пока мир замер на паузе — вы в движении.", Formatting.LIGHT_PURPLE);
        queue(world, 40, THANOS, "Но не чаще, чем раз в полминуты. Не жадничайте.", Formatting.LIGHT_PURPLE);
    }

    public static void finish(ServerWorld world) {
        send(world, THANOS, "Финиш? Это не конец. Это начало хайпа.", Formatting.LIGHT_PURPLE);
        queue(world, 40, THANOS, "Вы — легенды. Не забывайте, кто это сказал.", Formatting.LIGHT_PURPLE);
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
            sendSystem(world, "Режим игры: " + (gameEnabled ? "ON" : "OFF"));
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
