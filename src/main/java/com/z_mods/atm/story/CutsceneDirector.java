package com.z_mods.atm.story;

import com.z_mods.atm.command.RoleCommand;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class CutsceneDirector {
    private static final List<Step> STEPS = new ArrayList<>();
    private static boolean playing = false;
    private static boolean waitingButton = false;
    private static boolean waitingChat = false;
    private static boolean waitingPreDelay = false;
    private static int index = 0;
    private static long nextTick = 0L;
    private static boolean initialized = false;

    // By default reaction to "РЅРµС‚" is disabled.
    private static boolean fredNoDetectionEnabled = false;

    private CutsceneDirector() {
    }

    public record Step(String speaker, int color, String message, int delayTicks, boolean byButton, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String delayTiming, String phaseAction, String phaseName, String phaseTiming) {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(CutsceneDirector::onTick);
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!playing || !waitingChat) {
                return true;
            }
            String text = message.getContent().getString();
            sender.getServer().execute(() -> onChatReply(sender, text));
            return true;
        });
    }

    public static void clear() {
        STEPS.clear();
        stop();
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks) {
        addAuto(speaker, color, message, delayTicks, "", "-", "-");
    }

    public static void addButton(String speaker, int color, String message) {
        addButton(speaker, color, message, "", "-", "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup) {
        addAuto(speaker, color, message, delayTicks, animationGroup, "-", "-");
    }

    public static void addButton(String speaker, int color, String message, String animationGroup) {
        addButton(speaker, color, message, animationGroup, "-", "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey) {
        addAuto(speaker, color, message, delayTicks, animationGroup, teleportKey, "-");
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey) {
        addButton(speaker, color, message, animationGroup, teleportKey, "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey, String chatGate) {
        addAuto(speaker, color, message, delayTicks, animationGroup, teleportKey, chatGate, "-");
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey, String chatGate) {
        addButton(speaker, color, message, animationGroup, teleportKey, chatGate, "-");
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey, String chatGate, String triggerLink) {
        addAuto(speaker, color, message, delayTicks, animationGroup, teleportKey, chatGate, triggerLink, "", StoryDialogLine.COMMAND_DURING, StoryDialogLine.DELAY_AFTER, StoryDialogLine.PHASE_NONE, "", StoryDialogLine.PHASE_AFTER);
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey, String chatGate, String triggerLink) {
        addButton(speaker, color, message, animationGroup, teleportKey, chatGate, triggerLink, "", StoryDialogLine.COMMAND_DURING, StoryDialogLine.PHASE_NONE, "", StoryDialogLine.PHASE_AFTER);
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String delayTiming) {
        addAuto(speaker, color, message, delayTicks, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, delayTiming, StoryDialogLine.PHASE_NONE, "", StoryDialogLine.PHASE_AFTER);
    }

    public static void addAuto(String speaker, int color, String message, int delayTicks, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String delayTiming, String phaseAction, String phaseName, String phaseTiming) {
        STEPS.add(new Step(
                speaker,
                color,
                message,
                Math.max(0, delayTicks),
                false,
                StoryTrigger.normalize(animationGroup),
                StoryTrigger.normalize(teleportKey),
                StoryTrigger.normalize(chatGate),
                StoryTrigger.normalize(triggerLink),
                commands == null ? "" : commands.trim(),
                StoryDialogLine.normalizeCommandTiming(commandTiming),
                StoryDialogLine.normalizeDelayTiming(delayTiming),
                StoryDialogLine.normalizePhaseAction(phaseAction),
                StoryTrigger.normalize(phaseName),
                StoryDialogLine.normalizePhaseTiming(phaseTiming)));
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming) {
        addButton(speaker, color, message, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, StoryDialogLine.PHASE_NONE, "", StoryDialogLine.PHASE_AFTER);
    }

    public static void addButton(String speaker, int color, String message, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String phaseAction, String phaseName, String phaseTiming) {
        STEPS.add(new Step(
                speaker,
                color,
                message,
                0,
                true,
                StoryTrigger.normalize(animationGroup),
                StoryTrigger.normalize(teleportKey),
                StoryTrigger.normalize(chatGate),
                StoryTrigger.normalize(triggerLink),
                commands == null ? "" : commands.trim(),
                StoryDialogLine.normalizeCommandTiming(commandTiming),
                StoryDialogLine.DELAY_AFTER,
                StoryDialogLine.normalizePhaseAction(phaseAction),
                StoryTrigger.normalize(phaseName),
                StoryDialogLine.normalizePhaseTiming(phaseTiming)));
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

    public static void setFredNoDetectionEnabled(boolean enabled) {
        fredNoDetectionEnabled = enabled;
    }

    public static boolean isFredNoDetectionEnabled() {
        return fredNoDetectionEnabled;
    }

    public static void play(ServerWorld world) {
        if (STEPS.isEmpty()) return;
        playing = true;
        waitingButton = false;
        waitingChat = false;
        waitingPreDelay = false;
        index = 0;
        nextTick = world.getTime();
        process(world);
    }

    public static void stop() {
        playing = false;
        waitingButton = false;
        waitingChat = false;
        waitingPreDelay = false;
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
        if (waitingButton || waitingChat) return;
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
        if (waitingPreDelay) {
            waitingPreDelay = false;
        } else if (!step.byButton()
                && StoryDialogLine.DELAY_BEFORE.equals(step.delayTiming())
                && step.delayTicks() > 0) {
            waitingPreDelay = true;
            nextTick = world.getTime() + step.delayTicks();
            return;
        }

        if (StoryDialogLine.COMMAND_BEFORE.equals(step.commandTiming())) {
            executeCommands(world, step.commands());
        }
        applyDialogAnimation(world, step.animationGroup(), StoryDialogLine.PHASE_BEFORE);
        applyPhaseIfNeeded(world, step, StoryDialogLine.PHASE_BEFORE);
        if (!step.message().isBlank()) {
            send(world, step.speaker(), step.color(), step.message());
        }
        if (StoryDialogLine.COMMAND_DURING.equals(step.commandTiming())) {
            executeCommands(world, step.commands());
        }
        applyPhaseIfNeeded(world, step, StoryDialogLine.PHASE_DURING);

        applyDialogAnimation(world, step.animationGroup(), StoryDialogLine.PHASE_DURING);
        if (!step.teleportKey().isBlank() && !"-".equals(step.teleportKey())) {
            StoryTeleportRuntime.startWithFade(world, step.teleportKey());
        }
        if (!step.triggerLink().isBlank() && !"-".equals(step.triggerLink())) {
            StoryTrigger target = StoryTriggerState.get(world).get(step.triggerLink());
            if (target != null) {
                target.setEnabled(true);
                target.setConsumed(false);
                StoryTriggerState.get(world).put(target);
                StoryDebugState.debug(world, "TrLink ON: " + target.name());
            }
        }
        if (StoryDialogLine.COMMAND_AFTER.equals(step.commandTiming())) {
            executeCommands(world, step.commands());
        }
        applyPhaseIfNeeded(world, step, StoryDialogLine.PHASE_AFTER);
        applyDialogAnimation(world, step.animationGroup(), StoryDialogLine.PHASE_AFTER);

        if (step.byButton()) {
            waitingButton = true;
            return;
        }
        if (!step.chatGate().isBlank() && !"-".equals(step.chatGate())) {
            waitingChat = true;
            return;
        }

        index++;
        if (StoryDialogLine.DELAY_AFTER.equals(step.delayTiming()) && step.delayTicks() > 0) {
            nextTick = world.getTime() + step.delayTicks();
        } else {
            nextTick = world.getTime();
        }
    }

    private static void applyDialogAnimation(ServerWorld world, String rawSpec, String timing) {
        String phaseAnimation = parsePhaseAnimation(rawSpec, timing);
        if (phaseAnimation.isBlank()) {
            return;
        }
        StoryAnimationRuntime.applyDialogAnimation(world, phaseAnimation);
    }

    private static String parsePhaseAnimation(String rawSpec, String timing) {
        String raw = StoryTrigger.normalize(rawSpec);
        if (raw.isBlank() || "-".equals(raw)) {
            return "";
        }
        if (!(raw.contains("before=") || raw.contains("during=") || raw.contains("after="))) {
            // Legacy single value: treat as DURING animation.
            return StoryDialogLine.PHASE_DURING.equals(timing)
                    ? parseSingleEntry(raw)
                    : "";
        }
        String key = timing + "=";
        for (String part : raw.split(";")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(key)) {
                return parseSingleEntry(trimmed.substring(key.length()));
            }
        }
        return "";
    }

    private static String parseSingleEntry(String rawEntry) {
        String entry = StoryTrigger.normalize(rawEntry);
        if (entry.isBlank() || "-".equals(entry) || "none".equals(entry)) {
            return "";
        }
        if (entry.startsWith("anim:")) {
            return StoryTrigger.normalize(entry.substring("anim:".length()));
        }
        if (entry.startsWith("set:")) {
            return StoryTrigger.normalize(entry.substring("set:".length()));
        }
        if (entry.startsWith("common:")) {
            return StoryTrigger.normalize(entry.substring("common:".length()));
        }
        if (entry.startsWith("linked:")) {
            return StoryTrigger.normalize(entry.substring("linked:".length()));
        }
        return entry;
    }

    private static void onChatReply(ServerPlayerEntity sender, String rawText) {
        if (!playing || !waitingChat || index >= STEPS.size()) {
            return;
        }
        Step step = STEPS.get(index);
        if ("fred_yesno".equals(step.chatGate())) {
            handleFredYesNo(sender, rawText);
            return;
        }
        waitingChat = false;
        index++;
        process(sender.getServerWorld());
    }

    private static void handleFredYesNo(ServerPlayerEntity sender, String rawText) {
        ServerWorld world = sender.getServerWorld();
        String text = normalizeReply(rawText);

        if ("\u043d\u0435\u0442".equals(text) || "no".equals(text)) {
            if (fredNoDetectionEnabled) {
                send(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўРµР±СЏ Рё РЅРµ СЃРїСЂР°С€РёРІР°Р»Рё");
            }
            return;
        }

        if (!("\u0434\u0430".equals(text) || "yes".equals(text))) {
            return;
        }

        String role = RoleCommand.getPlayerRole(sender);
        boolean isUnikrol = role != null
                && ("Unikrol".equalsIgnoreCase(role.trim())
                || "unikrol".equalsIgnoreCase(role.trim())
                || "unikroll".equalsIgnoreCase(role.trim()));
        if (!isUnikrol) {
            send(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РћС‚РІРµС‚ \"РґР°\" РјРѕР¶РµС‚ РґР°С‚СЊ С‚РѕР»СЊРєРѕ Р®РЅРё");
            return;
        }

        if (index + 1 >= STEPS.size()) {
            waitingChat = false;
            send(world, "System", 0xFFAA00, "РџРѕСЃР»Рµ CHAT-С„СЂР°Р·С‹ РЅРµС‚ СЃР»РµРґСѓСЋС‰РµР№ СЂРµРїР»РёРєРё. Р”РѕР±Р°РІСЊ С„СЂР°Р·Сѓ РїРѕСЃР»Рµ СЌС‚РѕРіРѕ С€Р°РіР°.");
            stop();
            return;
        }

        waitingChat = false;
        index++;
        process(world);
    }

    private static String normalizeReply(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim().toLowerCase().replaceAll("[^\\p{IsAlphabetic}]", "");
    }

    private static void send(ServerWorld world, String speaker, int colorHex, String message) {
        Text text = Text.literal("<" + speaker + "> ")
                .styled(style -> style.withColor(colorHex))
                .append(Text.literal(message).formatted(Formatting.WHITE));
        world.getPlayers().forEach(p -> p.sendMessage(text, false));
    }

    private static void executeCommands(ServerWorld world, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        ServerCommandSource source = world.getServer().getCommandSource().withWorld(world).withLevel(4).withSilent();
        String[] commands = raw.split(";;");
        for (String token : commands) {
            String command = token.trim();
            if (command.isEmpty()) {
                continue;
            }
            if (command.startsWith("/")) {
                command = command.substring(1).trim();
            }
            if (command.isEmpty()) {
                continue;
            }
            try {
                world.getServer().getCommandManager().executeWithPrefix(source, command);
            } catch (Exception ex) {
                StoryDebugState.debug(world, "Dialog command failed: " + command + " (" + ex.getMessage() + ")");
            }
        }
    }

    private static void applyPhaseIfNeeded(ServerWorld world, Step step, String timing) {
        if (!timing.equals(step.phaseTiming())) {
            return;
        }
        if (StoryDialogLine.PHASE_NONE.equals(step.phaseAction())) {
            return;
        }
        if (step.phaseName().isBlank()) {
            return;
        }
        StoryDialogPhaseState phaseState = StoryDialogPhaseState.get(world);
        if (StoryDialogLine.PHASE_ON.equals(step.phaseAction())) {
            phaseState.setActivePhase(step.phaseName());
            StoryDebugState.debug(world, "Phase ON: " + step.phaseName());
            return;
        }
        if (StoryDialogLine.PHASE_OFF.equals(step.phaseAction())) {
            if (phaseState.activePhase().equals(step.phaseName())) {
                phaseState.setActivePhase(StoryDialogPhaseState.DEFAULT_PHASE);
                StoryDebugState.debug(world, "Phase OFF -> default: " + step.phaseName());
            } else {
                StoryDebugState.debug(world, "Phase OFF ignored (not active): " + step.phaseName());
            }
        }
    }
}
