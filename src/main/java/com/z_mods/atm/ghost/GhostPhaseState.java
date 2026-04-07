package com.z_mods.atm.ghost;

import com.z_mods.atm.network.SyncGhostPhaseConfigPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Set;
import java.util.TreeSet;

public final class GhostPhaseState extends PersistentState {
    private static final String DATA_ID = "atm_ghost_phase_rules";
    private static final String NBT_KEY = "passable_blocks";

    private final Set<String> passableBlocks = new TreeSet<>();

    public GhostPhaseState() {
    }

    public static GhostPhaseState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(
                new Type<>(GhostPhaseState::new, GhostPhaseState::fromNbt, null),
                DATA_ID);
    }

    public boolean isPassable(String blockId) {
        return passableBlocks.contains(blockId);
    }

    public void setPassable(String blockId, boolean passable) {
        if (blockId == null || blockId.isBlank()) {
            return;
        }
        if (passable) {
            passableBlocks.add(blockId);
        } else {
            passableBlocks.remove(blockId);
        }
        GhostPhaseRules.replaceAll(passableBlocks);
        markDirty();
    }

    public void syncTo(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new SyncGhostPhaseConfigPayload(String.join("\n", passableBlocks)));
    }

    public void syncAll(ServerWorld world) {
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            syncTo(player);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (String blockId : passableBlocks) {
            NbtCompound entry = new NbtCompound();
            entry.putString("id", blockId);
            list.add(entry);
        }
        nbt.put(NBT_KEY, list);
        return nbt;
    }

    private static GhostPhaseState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        GhostPhaseState state = new GhostPhaseState();
        if (nbt.contains(NBT_KEY, NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList(NBT_KEY, NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                NbtCompound entry = list.getCompound(i);
                if (entry.contains("id", NbtElement.STRING_TYPE)) {
                    state.passableBlocks.add(entry.getString("id"));
                }
            }
        }
        GhostPhaseRules.replaceAll(state.passableBlocks);
        return state;
    }
}
