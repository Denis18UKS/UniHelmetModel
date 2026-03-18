package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class StoryDialogState extends PersistentState {
    private static final String DATA_ID = "uni_story_dialogs";
    private final Map<String, StoryDialog> dialogs = new LinkedHashMap<>();

    public static StoryDialogState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryDialogState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public void put(StoryDialog dialog) {
        dialogs.put(StoryTrigger.normalize(dialog.name()), dialog);
        markDirty();
    }

    public StoryDialog get(String name) {
        return dialogs.get(StoryTrigger.normalize(name));
    }

    public boolean remove(String name) {
        boolean removed = dialogs.remove(StoryTrigger.normalize(name)) != null;
        if (removed) {
            markDirty();
        }
        return removed;
    }

    public Collection<StoryDialog> all() {
        return dialogs.values();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (StoryDialog dialog : dialogs.values()) {
            list.add(dialog.toNbt());
        }
        nbt.put("dialogs", list);
        return nbt;
    }

    private static StoryDialogState fromNbt(NbtCompound nbt) {
        StoryDialogState state = new StoryDialogState();
        NbtList list = nbt.getList("dialogs", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            StoryDialog dialog = StoryDialog.fromNbt(list.getCompound(i));
            state.dialogs.put(dialog.name(), dialog);
        }
        return state;
    }
}
