package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoryCutsceneState extends PersistentState {
    private static final String DATA_ID = "uni_story_cutscenes";
    private final Map<String, Cutscene> cutscenes = new LinkedHashMap<>();

    public static StoryCutsceneState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryCutsceneState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public boolean create(String name) {
        String key = StoryTrigger.normalize(name);
        if (key.isBlank()) {
            return false;
        }
        if (cutscenes.containsKey(key)) {
            return false;
        }
        cutscenes.put(key, new Cutscene(key));
        markDirty();
        return true;
    }

    public boolean delete(String name) {
        String key = StoryTrigger.normalize(name);
        if (cutscenes.remove(key) != null) {
            markDirty();
            return true;
        }
        return false;
    }

    public List<String> names() {
        return new ArrayList<>(cutscenes.keySet());
    }

    public Cutscene get(String name) {
        return cutscenes.get(StoryTrigger.normalize(name));
    }

    public boolean addPoint(String name, CutscenePoint point) {
        Cutscene cutscene = get(name);
        if (cutscene == null || point == null) {
            return false;
        }
        cutscene.points().add(point);
        markDirty();
        return true;
    }

    public boolean clearPoints(String name) {
        Cutscene cutscene = get(name);
        if (cutscene == null) {
            return false;
        }
        cutscene.points().clear();
        markDirty();
        return true;
    }

    public record Cutscene(String name, List<CutscenePoint> points) {
        public Cutscene(String name) {
            this(name, new ArrayList<>());
        }
    }

    public record CutscenePoint(double x, double y, double z, float yaw, float pitch, int durationTicks) {
        public CutscenePoint withDuration(int durationTicks) {
            return new CutscenePoint(x, y, z, yaw, pitch, durationTicks);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (Cutscene cutscene : cutscenes.values()) {
            NbtCompound entry = new NbtCompound();
            entry.putString("name", cutscene.name());
            NbtList points = new NbtList();
            for (CutscenePoint point : cutscene.points()) {
                NbtCompound p = new NbtCompound();
                p.putDouble("x", point.x());
                p.putDouble("y", point.y());
                p.putDouble("z", point.z());
                p.putFloat("yaw", point.yaw());
                p.putFloat("pitch", point.pitch());
                p.putInt("duration", point.durationTicks());
                points.add(p);
            }
            entry.put("points", points);
            list.add(entry);
        }
        nbt.put("cutscenes", list);
        return nbt;
    }

    private static StoryCutsceneState fromNbt(NbtCompound nbt) {
        StoryCutsceneState state = new StoryCutsceneState();
        NbtList list = nbt.getList("cutscenes", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound entry = list.getCompound(i);
            String name = StoryTrigger.normalize(entry.getString("name"));
            if (name.isBlank()) {
                continue;
            }
            List<CutscenePoint> points = new ArrayList<>();
            NbtList pointsTag = entry.getList("points", NbtElement.COMPOUND_TYPE);
            for (int p = 0; p < pointsTag.size(); p++) {
                NbtCompound pointNbt = pointsTag.getCompound(p);
                points.add(new CutscenePoint(
                        pointNbt.getDouble("x"),
                        pointNbt.getDouble("y"),
                        pointNbt.getDouble("z"),
                        pointNbt.getFloat("yaw"),
                        pointNbt.getFloat("pitch"),
                        Math.max(1, pointNbt.getInt("duration"))
                ));
            }
            state.cutscenes.put(name, new Cutscene(name, points));
        }
        return state;
    }
}
