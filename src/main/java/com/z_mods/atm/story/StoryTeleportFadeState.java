package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public final class StoryTeleportFadeState extends PersistentState {
    private static final String DATA_ID = "uni_tp_fade_state";
    private boolean enabled = true;

    public StoryTeleportFadeState() {
    }

    public static StoryTeleportFadeState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryTeleportFadeState::new, StoryTeleportFadeState::fromNbt, null),
                DATA_ID);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("enabled", enabled);
        return nbt;
    }

    private static StoryTeleportFadeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        StoryTeleportFadeState state = new StoryTeleportFadeState();
        if (nbt.contains("enabled")) {
            state.enabled = nbt.getBoolean("enabled");
        }
        return state;
    }
}
