package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerVisibilityState extends PersistentState {
    private static final String DATA_ID = "uni_player_visibility";
    private static final String NBT_KEY = "hidden_players";

    private final Set<UUID> hidden = new HashSet<>();

    public PlayerVisibilityState() {
    }

    public static PlayerVisibilityState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(PlayerVisibilityState::new, PlayerVisibilityState::fromNbt, null),
                DATA_ID);
    }

    public void setVisible(UUID uuid, boolean visible) {
        if (uuid == null) return;
        if (visible) {
            hidden.remove(uuid);
        } else {
            hidden.add(uuid);
        }
        markDirty();
    }

    public boolean isVisible(UUID uuid) {
        if (uuid == null) return true;
        return !hidden.contains(uuid);
    }

    public Set<UUID> getHiddenPlayers() {
        return Collections.unmodifiableSet(hidden);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (UUID uuid : hidden) {
            NbtCompound entry = new NbtCompound();
            entry.putUuid("uuid", uuid);
            list.add(entry);
        }
        nbt.put(NBT_KEY, list);
        return nbt;
    }

    private static PlayerVisibilityState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        PlayerVisibilityState state = new PlayerVisibilityState();
        if (nbt.contains(NBT_KEY, NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList(NBT_KEY, NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                NbtCompound entry = list.getCompound(i);
                if (entry.containsUuid("uuid")) {
                    state.hidden.add(entry.getUuid("uuid"));
                }
            }
        }
        return state;
    }
}
