package com.dvsh_mods.uni_workwear_models.story.sg;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class SgDollStoryController {

    private static final List<QueuedLine> QUEUE = new ArrayList<>();
    private static boolean initialized = false;
    private static int phase = 0;
    private static int step = 0;
    private static boolean firstImmuneMoveDone = false;
    private static boolean redBanterDone = false;

    private static final String DOLL = "Кукла";
    private static final String THANOS = "Танос";

    private SgDollStoryController() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(SgDollStoryController::onServerTick);
    }

    public static void start(ServerWorld world) {
        phase = 1;
        step = 0;
        firstImmuneMoveDone = false;
        redBanterDone = false;
        QUEUE.clear();
        sendDoll(world, "Добро пожаловать в \"Красный свет — Зелёный свет\".", Formatting.RED);
    }

    public static void startPhase2(ServerWorld world) {
        phase = 2;
        step = 0;
        sendThanos(world, "Время — фейк, бро.");
    }

    public static void next(ServerWorld world) {
        if (phase == 1) {
            switch (step++) {
                case 0 -> sendDoll(world, "Правила просты: Когда кукла говорит \"Зелёный свет\" — вы можете двигаться.", Formatting.GREEN);
                case 1 -> sendDoll(world, "Когда кукла говорит \"Красный свет\" — стойте как статуи.", Formatting.RED);
                case 2 -> sendDoll(world, "Любое движение — и вы… больше не с нами.", Formatting.RED);
                case 3 -> sendDoll(world, "И пусть удача будет на вашей стороне!", Formatting.GREEN);
                case 4 -> sendThanos(world, "Воу-воу, это вам не детский сад!");
                case 5 -> sendThanos(world, "Игра простая — выжил, забрал бабки.");
                default -> sendSystem(world, "Сцена 1 завершена. Используйте /sgstory phase2 для следующего блока.");
            }
            return;
        }

        if (phase == 2) {
            switch (step++) {
                case 0 -> sendThanos(world, "Главное — поймать бит и сделать шаг вперёд.");
                case 1 -> sendThanos(world, "Двигайтесь, но с умом, не кипишуйте.");
                case 2 -> sendThanos(world, "Вижу в вас силу, чувствую движ.");
                default -> sendSystem(world, "Сцена 2 завершена. Финал: /sgstory finish");
            }
            return;
        }

        sendSystem(world, "Сначала запустите сцену: /sgstory start");
    }

    public static void onRedLight(ServerWorld world) {
        if (!redBanterDone) {
            redBanterDone = true;
            sendThanos(world, "Я шагнул, когда весь мир замер — и остался в игре.");
            queue(world, 40, THANOS, "Значит, у Вселенной ко мне респект, смекаете?", Formatting.LIGHT_PURPLE);
        }
    }

    public static void onGreenLight(ServerWorld world) {
        // Hook for future scene logic.
    }

    public static void onFirstImmuneMove(ServerWorld world) {
        if (firstImmuneMoveDone) return;
        firstImmuneMoveDone = true;
        sendThanos(world, "Пока мир замер на паузе — вы в движении.");
        queue(world, 40, THANOS, "Но не чаще, чем раз в полминуты. Не жадничайте.", Formatting.LIGHT_PURPLE);
    }

    public static void finish(ServerWorld world) {
        sendThanos(world, "Финиш? Это не конец. Это начало хайпа.");
        queue(world, 40, THANOS, "Вы — легенды. Не забывайте, кто это сказал.", Formatting.LIGHT_PURPLE);
    }

    private static void sendDoll(ServerWorld world, String msg, Formatting color) {
        send(world, DOLL, msg, color);
    }

    private static void sendThanos(ServerWorld world, String msg) {
        send(world, THANOS, msg, Formatting.LIGHT_PURPLE);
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
        long executeTick = world.getServer().getOverworld().getTime() + delayTicks;
        QUEUE.add(new QueuedLine(executeTick, speaker, msg, color));
    }

    private static void onServerTick(MinecraftServer server) {
        if (QUEUE.isEmpty() || server.getOverworld() == null) return;

        long now = server.getOverworld().getTime();
        for (int i = QUEUE.size() - 1; i >= 0; i--) {
            QueuedLine line = QUEUE.get(i);
            if (line.executeTick <= now) {
                send(server.getOverworld(), line.speaker, line.message, line.color);
                QUEUE.remove(i);
            }
        }
    }

    private record QueuedLine(long executeTick, String speaker, String message, Formatting color) {}
}
