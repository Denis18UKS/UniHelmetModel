package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;

public record StoryAnimationBinding(
        String name,
        String groupName,
        String triggerName,
        String targetEntity,
        String animationName,
        boolean enabled,
        int delaySeconds,
        String command
) {
    public StoryAnimationBinding {
        name = StoryTrigger.normalize(name);
        groupName = StoryTrigger.normalize(groupName);
        triggerName = StoryTrigger.normalize(triggerName);
        targetEntity = targetEntity == null ? "" : targetEntity.trim().toLowerCase();
        animationName = animationName == null ? "" : animationName.trim();
        delaySeconds = Math.max(0, delaySeconds);
        command = command == null ? "" : command.trim();
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putString("groupName", groupName);
        nbt.putString("triggerName", triggerName);
        nbt.putString("targetEntity", targetEntity);
        nbt.putString("animationName", animationName);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("delaySeconds", delaySeconds);
        nbt.putString("command", command);
        return nbt;
    }

    public static StoryAnimationBinding fromNbt(NbtCompound nbt) {
        return new StoryAnimationBinding(
                nbt.getString("name"),
                nbt.contains("groupName") ? nbt.getString("groupName") : nbt.getString("name"),
                nbt.getString("triggerName"),
                nbt.getString("targetEntity"),
                nbt.getString("animationName"),
                !nbt.contains("enabled") || nbt.getBoolean("enabled"),
                nbt.contains("delaySeconds") ? nbt.getInt("delaySeconds") : 0,
                nbt.contains("command") ? nbt.getString("command") : ""
        );
    }
}
