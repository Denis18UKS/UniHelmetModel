package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class CutsceneDirector {
    private static final List<Step> STEPS = new ArrayList<>();
    private static boolean playing = false;
    private static boolean waitingButton = false;
    private static int index = 0;
    private static long nextTick = 0L;
    private static boolean initialized = false;

    private CutsceneDirector() {
    }

    public record Step(String speaker, int color, String message, int delayTicks, boolean byButton, String animationGroup, String teleportKey) {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(CutsceneDirector::onTick);
    }

    public static void clear() {
        STEPS.clear();
        stop();
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks) {
        addAuto(speaker, color, message, delayTicks, "", "-");
    }

    public static void addButton(String speaker, int color, String message) {
        addButton(speaker, color, message, "", "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup) {
        addAuto(speaker, color, message, delayTicks, animationGroup, "-");
    }

    public static void addButton(String speaker, int color, String message, String animationGroup) {
        addButton(speaker, color, message, animationGroup, "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey) {
        STEPS.add(new Step(speaker, color, message, Math.max(0, delayTicks), false, StoryTrigger.normalize(animationGroup), StoryTrigger.normalize(teleportKey)));
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey) {
        STEPS.add(new Step(speaker, color, message, 0, true, StoryTrigger.normalize(animationGroup), StoryTrigger.normalize(teleportKey)));
    }

    public static int size() {
        return STEPS.size();
    }

    public static boolean isPlaying() {
        return playing;
    }

    public static boolean isWaitingButton() {
        return waitingButton;
    }

    public static int currentIndex() {
        return index;
    }

    public static void play(ServerWorld world) {
        if (STEPS.isEmpty()) return;
        playing = true;
        waitingButton = false;
        index = 0;
        nextTick = world.getTime();
        process(world);
    }

    public static void stop() {
        playing = false;
        waitingButton = false;
        index = 0;
        nextTick = 0L;
    }

    public static void next(ServerWorld world) {
        if (!playing || !waitingButton) return;
        waitingButton = false;
        index++;
        process(world);
    }

    private static void onTick(MinecraftServer server) {
        if (!playing) return;
        ServerWorld world = server.getOverworld();
        if (world == null) return;
        if (waitingButton) return;
        if (world.getTime() < nextTick) return;
        process(world);
    }

    private static void process(ServerWorld world) {
        if (!playing) return;
        if (index >= STEPS.size()) {
            stop();
            return;
        }

        Step step = STEPS.get(index);
        send(world, step.speaker(), step.color(), step.message());
        if (!step.animationGroup().isBlank()) {
            StoryAnimationRuntime.applySavedGroup(world, step.animationGroup());
        }
        if (!step.teleportKey().isBlank() && !"-".equals(step.teleportKey())) {
            StoryTeleportRuntime.startWithFade(world, step.teleportKey());
        }

        if (step.byButton()) {
            waitingButton = true;
        } else {
            index++;
            nextTick = world.getTime() + step.delayTicks();
        }
    }

    private static void send(ServerWorld world, String speaker, int colorHex, String message) {
        Text text = Text.literal("<" + speaker + "> ")
                .styled(style -> style.withColor(colorHex))
                .append(Text.literal(message).formatted(Formatting.WHITE));
        world.getPlayers().forEach(p -> p.sendMessage(text, false));
    }
}
