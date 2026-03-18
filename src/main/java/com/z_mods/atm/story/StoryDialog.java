package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.List;

public record StoryDialog(String name, List<StoryDialogLine> lines) {
    public StoryDialog {
        name = StoryTrigger.normalize(name);
        lines = lines == null ? List.of() : List.copyOf(lines);
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("name", name);
        NbtList list = new NbtList();
        for (StoryDialogLine line : lines) {
            list.add(line.toNbt());
        }
        nbt.put("lines", list);
        return nbt;
    }

    public static StoryDialog fromNbt(NbtCompound nbt) {
        List<StoryDialogLine> lines = new ArrayList<>();
        NbtList list = nbt.getList("lines", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            lines.add(StoryDialogLine.fromNbt(list.getCompound(i)));
        }
        return new StoryDialog(nbt.getString("name"), lines);
    }
}
