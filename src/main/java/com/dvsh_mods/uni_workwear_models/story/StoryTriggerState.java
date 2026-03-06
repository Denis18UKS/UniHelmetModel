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

public class StoryTriggerState extends PersistentState {
    private static final String DATA_ID = "uni_story_triggers";

    private final Map<String, StoryTrigger> triggers = new LinkedHashMap<>();
    private boolean visualizationEnabled = true;

    public static StoryTriggerState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryTriggerState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public void put(StoryTrigger trigger) {
        triggers.put(trigger.name(), trigger);
        markDirty();
    }

    public StoryTrigger get(String name) {
        return triggers.get(StoryTrigger.normalize(name));
    }

    public boolean remove(String name) {
        boolean removed = triggers.remove(StoryTrigger.normalize(name)) != null;
        if (removed) {
            markDirty();
        }
        return removed;
    }

    public Collection<StoryTrigger> all() {
        return triggers.values();
    }

    public boolean visualizationEnabled() {
        return visualizationEnabled;
    }

    public void setVisualizationEnabled(boolean enabled) {
        visualizationEnabled = enabled;
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (StoryTrigger trigger : triggers.values()) {
            list.add(trigger.toNbt());
        }
        nbt.put("triggers", list);
        nbt.putBoolean("visualizationEnabled", visualizationEnabled);
        return nbt;
    }

    private static StoryTriggerState fromNbt(NbtCompound nbt) {
        StoryTriggerState state = new StoryTriggerState();
        NbtList list = nbt.getList("triggers", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            StoryTrigger trigger = StoryTrigger.fromNbt(list.getCompound(i));
            state.triggers.put(trigger.name(), trigger);
        }
        if (nbt.contains("visualizationEnabled", NbtElement.BYTE_TYPE)) {
            state.visualizationEnabled = nbt.getBoolean("visualizationEnabled");
        }
        return state;
    }
}
