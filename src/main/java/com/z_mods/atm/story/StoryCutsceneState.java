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

    public int clearAll() {
        int count = cutscenes.size();
        cutscenes.clear();
        markDirty();
        return count;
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

    public record Cutscene(String name, List<CutscenePoint> points, List<Frame> frames) {
        public Cutscene(String name) {
            this(name, new ArrayList<>(), new ArrayList<>());
        }
    }

    public record CutscenePoint(double x, double y, double z, float yaw, float pitch, int durationTicks) {
        public CutscenePoint withDuration(int durationTicks) {
            return new CutscenePoint(x, y, z, yaw, pitch, durationTicks);
        }
    }

    public record Frame(int tickIndex, List<EntitySnapshot> entities) {
    }

    public record EntitySnapshot(String uuid, String type, double x, double y, double z, float yaw, float pitch) {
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
            if (!cutscene.frames().isEmpty()) {
                NbtList frames = new NbtList();
                for (Frame frame : cutscene.frames()) {
                    NbtCompound frameNbt = new NbtCompound();
                    frameNbt.putInt("tick", frame.tickIndex());
                    NbtList entities = new NbtList();
                    for (EntitySnapshot snapshot : frame.entities()) {
                        NbtCompound en = new NbtCompound();
                        en.putString("uuid", snapshot.uuid());
                        en.putString("type", snapshot.type());
                        en.putDouble("x", snapshot.x());
                        en.putDouble("y", snapshot.y());
                        en.putDouble("z", snapshot.z());
                        en.putFloat("yaw", snapshot.yaw());
                        en.putFloat("pitch", snapshot.pitch());
                        entities.add(en);
                    }
                    frameNbt.put("entities", entities);
                    frames.add(frameNbt);
                }
                entry.put("frames", frames);
            }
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
            List<Frame> frames = new ArrayList<>();
            if (entry.contains("frames", NbtElement.LIST_TYPE)) {
                NbtList framesTag = entry.getList("frames", NbtElement.COMPOUND_TYPE);
                for (int f = 0; f < framesTag.size(); f++) {
                    NbtCompound frameNbt = framesTag.getCompound(f);
                    int tick = frameNbt.getInt("tick");
                    List<EntitySnapshot> entities = new ArrayList<>();
                    NbtList entitiesTag = frameNbt.getList("entities", NbtElement.COMPOUND_TYPE);
                    for (int e = 0; e < entitiesTag.size(); e++) {
                        NbtCompound en = entitiesTag.getCompound(e);
                        entities.add(new EntitySnapshot(
                                en.getString("uuid"),
                                en.getString("type"),
                                en.getDouble("x"),
                                en.getDouble("y"),
                                en.getDouble("z"),
                                en.getFloat("yaw"),
                                en.getFloat("pitch")
                        ));
                    }
                    frames.add(new Frame(tick, entities));
                }
            }
            state.cutscenes.put(name, new Cutscene(name, points, frames));
        }
        return state;
    }
}
