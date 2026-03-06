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

public class StoryAppliedAnimationState extends PersistentState {
    private static final String DATA_ID = "uni_story_applied_animations";
    private final Map<String, StoryAnimationBinding> bindings = new LinkedHashMap<>();

    public static StoryAppliedAnimationState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryAppliedAnimationState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public void replaceForEntity(String entityName, Collection<StoryAnimationBinding> newBindings) {
        String normalized = StoryTrigger.normalize(entityName);
        bindings.entrySet().removeIf(entry -> entry.getValue().targetEntity().equals(normalized));
        for (StoryAnimationBinding binding : newBindings) {
            bindings.put(binding.name(), binding);
        }
        markDirty();
    }

    public Collection<StoryAnimationBinding> byEntity(String entityName) {
        String normalized = StoryTrigger.normalize(entityName);
        return bindings.values().stream()
                .filter(binding -> binding.targetEntity().equals(normalized))
                .collect(Collectors.toList());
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

    private static StoryAppliedAnimationState fromNbt(NbtCompound nbt) {
        StoryAppliedAnimationState state = new StoryAppliedAnimationState();
        NbtList list = nbt.getList("bindings", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            StoryAnimationBinding binding = StoryAnimationBinding.fromNbt(list.getCompound(i));
            state.bindings.put(binding.name(), binding);
        }
        return state;
    }
}
