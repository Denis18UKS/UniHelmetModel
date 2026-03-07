package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;

public record StoryDialogLine(String speaker, String message, boolean auto, int delayTicks, int color, String animationGroup, String teleportKey, String chatGate, String triggerLink) {
    public StoryDialogLine {
        speaker = speaker == null ? "" : speaker.trim();
        message = message == null ? "" : message.trim();
        delayTicks = Math.max(0, delayTicks);
        color = color & 0xFFFFFF;
        animationGroup = StoryTrigger.normalize(animationGroup);
        teleportKey = StoryTrigger.normalize(teleportKey);
        chatGate = StoryTrigger.normalize(chatGate);
        triggerLink = StoryTrigger.normalize(triggerLink);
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
                nbt.contains("triggerLink") ? nbt.getString("triggerLink") : "-"
        );
    }
}
