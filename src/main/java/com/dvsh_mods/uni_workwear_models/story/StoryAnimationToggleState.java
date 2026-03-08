package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

public class StoryAnimationToggleState extends PersistentState {
    private static final String DATA_ID = "uni_story_animation_toggles";
    private final Map<String, Boolean> toggles = new HashMap<>();

    public static StoryAnimationToggleState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryAnimationToggleState::new, StoryAnimationToggleState::fromNbt, null),
                DATA_ID
        );
    }

    public boolean isEnabled(String animationKey) {
        String key = StoryTrigger.normalize(animationKey);
        if (key.isBlank()) {
            return true;
        }
        return toggles.getOrDefault(key, true);
    }

    public void setEnabled(String animationKey, boolean enabled) {
        String key = StoryTrigger.normalize(animationKey);
        if (key.isBlank()) {
            return;
        }
        toggles.put(key, enabled);
        markDirty();
    }

    public Map<String, Boolean> all() {
        return Map.copyOf(toggles);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (Map.Entry<String, Boolean> entry : toggles.entrySet()) {
            NbtCompound row = new NbtCompound();
            row.putString("key", entry.getKey());
            row.putBoolean("enabled", entry.getValue());
            list.add(row);
        }
        nbt.put("toggles", list);
        return nbt;
    }

    private static StoryAnimationToggleState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        StoryAnimationToggleState state = new StoryAnimationToggleState();
        NbtList list = nbt.getList("toggles", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound row = list.getCompound(i);
            String key = StoryTrigger.normalize(row.getString("key"));
            if (!key.isBlank()) {
                state.toggles.put(key, row.getBoolean("enabled"));
            }
        }
        return state;
    }
}

