package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;

public record StoryDialogLine(String speaker, String message, boolean auto, int delayTicks, int color, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String delayTiming, String phaseAction, String phaseName, String phaseTiming) {
    public static final String COMMAND_BEFORE = "before";
    public static final String COMMAND_DURING = "during";
    public static final String COMMAND_AFTER = "after";
    public static final String DELAY_BEFORE = "before";
    public static final String DELAY_AFTER = "after";
    public static final String PHASE_NONE = "none";
    public static final String PHASE_ON = "on";
    public static final String PHASE_OFF = "off";
    public static final String PHASE_BEFORE = "before";
    public static final String PHASE_DURING = "during";
    public static final String PHASE_AFTER = "after";

    public StoryDialogLine {
        speaker = speaker == null ? "" : speaker.trim();
        message = message == null ? "" : message.trim();
        delayTicks = Math.max(0, delayTicks);
        color = color & 0xFFFFFF;
        animationGroup = StoryTrigger.normalize(animationGroup);
        teleportKey = StoryTrigger.normalize(teleportKey);
        chatGate = StoryTrigger.normalize(chatGate);
        triggerLink = StoryTrigger.normalize(triggerLink);
        commands = commands == null ? "" : commands.trim();
        commandTiming = normalizeCommandTiming(commandTiming);
        delayTiming = normalizeDelayTiming(delayTiming);
        phaseAction = normalizePhaseAction(phaseAction);
        phaseName = StoryTrigger.normalize(phaseName);
        phaseTiming = normalizePhaseTiming(phaseTiming);
    }

    public StoryDialogLine(String speaker, String message, boolean auto, int delayTicks, int color, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming) {
        this(speaker, message, auto, delayTicks, color, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, DELAY_AFTER, PHASE_NONE, "", PHASE_AFTER);
    }

    public StoryDialogLine(String speaker, String message, boolean auto, int delayTicks, int color, String animationGroup, String teleportKey, String chatGate, String triggerLink, String commands, String commandTiming, String delayTiming) {
        this(speaker, message, auto, delayTicks, color, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, delayTiming, PHASE_NONE, "", PHASE_AFTER);
    }

    public static String normalizeCommandTiming(String raw) {
        if (raw == null || raw.isBlank()) {
            return COMMAND_DURING;
        }
        String normalized = raw.trim().toLowerCase();
        if (COMMAND_BEFORE.equals(normalized) || COMMAND_AFTER.equals(normalized)) {
            return normalized;
        }
        return COMMAND_DURING;
    }

    public static String normalizeDelayTiming(String raw) {
        if (raw == null || raw.isBlank()) {
            return DELAY_AFTER;
        }
        String normalized = raw.trim().toLowerCase();
        if (DELAY_BEFORE.equals(normalized)) {
            return DELAY_BEFORE;
        }
        return DELAY_AFTER;
    }

    public static String normalizePhaseAction(String raw) {
        if (raw == null || raw.isBlank()) {
            return PHASE_NONE;
        }
        String normalized = raw.trim().toLowerCase();
        if (PHASE_ON.equals(normalized) || PHASE_OFF.equals(normalized)) {
            return normalized;
        }
        return PHASE_NONE;
    }

    public static String normalizePhaseTiming(String raw) {
        if (raw == null || raw.isBlank()) {
            return PHASE_AFTER;
        }
        String normalized = raw.trim().toLowerCase();
        if (PHASE_BEFORE.equals(normalized) || PHASE_DURING.equals(normalized)) {
            return normalized;
        }
        return PHASE_AFTER;
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("speaker", speaker);
        nbt.putString("message", message);
        nbt.putBoolean("auto", auto);
        nbt.putInt("delayTicks", delayTicks);
        nbt.putInt("color", color);
        nbt.putString("animationGroup", animationGroup);
        nbt.putString("teleportKey", teleportKey);
        nbt.putString("chatGate", chatGate);
        nbt.putString("triggerLink", triggerLink);
        nbt.putString("commands", commands);
        nbt.putString("commandTiming", commandTiming);
        nbt.putString("delayTiming", delayTiming);
        nbt.putString("phaseAction", phaseAction);
        nbt.putString("phaseName", phaseName);
        nbt.putString("phaseTiming", phaseTiming);
        return nbt;
    }

    public static StoryDialogLine fromNbt(NbtCompound nbt) {
        return new StoryDialogLine(
                nbt.getString("speaker"),
                nbt.getString("message"),
                !nbt.contains("auto") || nbt.getBoolean("auto"),
                nbt.contains("delayTicks") ? nbt.getInt("delayTicks") : 20,
                nbt.contains("color") ? nbt.getInt("color") : StoryUtils.colorForSpeakerName(nbt.getString("speaker")),
                nbt.contains("animationGroup") ? nbt.getString("animationGroup") : "",
                nbt.contains("teleportKey") ? nbt.getString("teleportKey") : "-",
                nbt.contains("chatGate") ? nbt.getString("chatGate") : "-",
                nbt.contains("triggerLink") ? nbt.getString("triggerLink") : "-",
                nbt.contains("commands") ? nbt.getString("commands") : "",
                nbt.contains("commandTiming") ? nbt.getString("commandTiming") : COMMAND_DURING,
                nbt.contains("delayTiming") ? nbt.getString("delayTiming") : DELAY_AFTER,
                nbt.contains("phaseAction") ? nbt.getString("phaseAction") : PHASE_NONE,
                nbt.contains("phaseName") ? nbt.getString("phaseName") : "",
                nbt.contains("phaseTiming") ? nbt.getString("phaseTiming") : PHASE_AFTER
        );
    }
}
