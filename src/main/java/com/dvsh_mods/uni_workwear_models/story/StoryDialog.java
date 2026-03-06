package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;

public record StoryDialog(String name, String script) {
    public StoryDialog {
        name = StoryTrigger.normalize(name);
        script = script == null ? "" : script.trim();
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        nbt.putString("script", script);
        return nbt;
    }

    public static StoryDialog fromNbt(NbtCompound nbt) {
        return new StoryDialog(nbt.getString("name"), nbt.getString("script"));
    }
}
