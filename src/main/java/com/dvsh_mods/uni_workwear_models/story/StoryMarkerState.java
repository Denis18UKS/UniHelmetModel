package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

public class StoryMarkerState extends PersistentState {
    private static final String DATA_ID = "uni_story_markers";
    private final Map<String, BlockPos> markers = new HashMap<>();

    public static StoryMarkerState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryMarkerState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public void setMarker(String name, BlockPos pos) {
        markers.put(normalize(name), pos.toImmutable());
        markDirty();
    }

    public BlockPos getMarker(String name) {
        return markers.get(normalize(name));
    }

    public boolean removeMarker(String name) {
        boolean removed = markers.remove(normalize(name)) != null;
        if (removed) {
            markDirty();
        }
        return removed;
    }

    public Map<String, BlockPos> getMarkers() {
        return markers;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (Map.Entry<String, BlockPos> entry : markers.entrySet()) {
            NbtCompound markerNbt = new NbtCompound();
            markerNbt.putString("name", entry.getKey());
            markerNbt.putInt("x", entry.getValue().getX());
            markerNbt.putInt("y", entry.getValue().getY());
            markerNbt.putInt("z", entry.getValue().getZ());
            list.add(markerNbt);
        }
        nbt.put("markers", list);
        return nbt;
    }

    private static StoryMarkerState fromNbt(NbtCompound nbt) {
        StoryMarkerState state = new StoryMarkerState();
        NbtList list = nbt.getList("markers", 10);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound markerNbt = list.getCompound(i);
            String name = markerNbt.getString("name");
            BlockPos pos = new BlockPos(markerNbt.getInt("x"), markerNbt.getInt("y"), markerNbt.getInt("z"));
            state.markers.put(normalize(name), pos);
        }
        return state;
    }

    private static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
