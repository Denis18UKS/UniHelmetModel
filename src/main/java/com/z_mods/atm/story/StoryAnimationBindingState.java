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
import java.util.stream.Collectors;

public class StoryAnimationBindingState extends PersistentState {
    private static final String DATA_ID = "uni_story_animation_bindings";
    private final Map<String, StoryAnimationBinding> bindings = new LinkedHashMap<>();

    public static StoryAnimationBindingState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryAnimationBindingState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public void put(StoryAnimationBinding binding) {
        bindings.put(binding.name(), binding);
        markDirty();
    }

    public StoryAnimationBinding get(String name) {
        return bindings.get(StoryTrigger.normalize(name));
    }

    public Collection<StoryAnimationBinding> all() {
        return bindings.values();
    }

    public Collection<StoryAnimationBinding> byGroup(String groupName) {
        String normalized = StoryTrigger.normalize(groupName);
        return bindings.values().stream()
                .filter(binding -> binding.groupName().equals(normalized))
                .collect(Collectors.toList());
    }

    public Collection<StoryAnimationBinding> byTrigger(String triggerName) {
        String normalized = StoryTrigger.normalize(triggerName);
        return bindings.values().stream()
                .filter(binding -> binding.enabled() && binding.triggerName().equals(normalized))
                .collect(Collectors.toList());
    }

    public void removeByGroup(String groupName) {
        String normalized = StoryTrigger.normalize(groupName);
        bindings.entrySet().removeIf(entry -> entry.getValue().groupName().equals(normalized));
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (StoryAnimationBinding binding : bindings.values()) {
            list.add(binding.toNbt());
        }
        nbt.put("bindings", list);
        return nbt;
    }

    private static StoryAnimationBindingState fromNbt(NbtCompound nbt) {
        StoryAnimationBindingState state = new StoryAnimationBindingState();
        NbtList list = nbt.getList("bindings", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            StoryAnimationBinding binding = StoryAnimationBinding.fromNbt(list.getCompound(i));
            state.bindings.put(binding.name(), binding);
        }
        return state;
    }
}
