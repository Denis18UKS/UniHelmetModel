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

public class RecordedCutsceneState extends PersistentState {
    private static final String DATA_ID = "uni_recorded_cutscenes";
    private final Map<String, RecordedCutscene> cutscenes = new LinkedHashMap<>();

    public static RecordedCutsceneState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(RecordedCutsceneState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public boolean put(RecordedCutscene cutscene) {
        if (cutscene == null || cutscene.name().isBlank()) {
            return false;
        }
        cutscenes.put(StoryTrigger.normalize(cutscene.name()), cutscene);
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

    public RecordedCutscene get(String name) {
        return cutscenes.get(StoryTrigger.normalize(name));
    }

    public boolean setStart(String name, CutsceneAnchor anchor) {
        String key = StoryTrigger.normalize(name);
        RecordedCutscene cutscene = cutscenes.get(key);
        if (cutscene == null) {
            return false;
        }
        cutscenes.put(key, new RecordedCutscene(
                cutscene.name(), cutscene.pathId(), cutscene.length(),
                cutscene.frames(), cutscene.blockFrames(),
                anchor, cutscene.end()));
        markDirty();
        return true;
    }

    public boolean setEnd(String name, CutsceneAnchor anchor) {
        String key = StoryTrigger.normalize(name);
        RecordedCutscene cutscene = cutscenes.get(key);
        if (cutscene == null) {
            return false;
        }
        cutscenes.put(key, new RecordedCutscene(
                cutscene.name(), cutscene.pathId(), cutscene.length(),
                cutscene.frames(), cutscene.blockFrames(),
                cutscene.start(), anchor));
        markDirty();
        return true;
    }

    public int clearAll() {
        int count = cutscenes.size();
        cutscenes.clear();
        markDirty();
        return count;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();
        for (RecordedCutscene cutscene : cutscenes.values()) {
            NbtCompound entry = new NbtCompound();
            entry.putString("name", cutscene.name());
            entry.putString("pathId", cutscene.pathId());
            entry.putInt("length", cutscene.length());
            if (cutscene.start() != null) {
                entry.put("start", cutscene.start().toNbt());
            }
            if (cutscene.end() != null) {
                entry.put("end", cutscene.end().toNbt());
            }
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
            NbtList blockFrames = new NbtList();
            for (BlockFrame frame : cutscene.blockFrames()) {
                NbtCompound frameNbt = new NbtCompound();
                frameNbt.putInt("tick", frame.tickIndex());
                NbtList blocks = new NbtList();
                for (BlockSnapshot snapshot : frame.blocks()) {
                    NbtCompound b = new NbtCompound();
                    b.putInt("x", snapshot.x());
                    b.putInt("y", snapshot.y());
                    b.putInt("z", snapshot.z());
                    b.put("state", snapshot.state());
                    blocks.add(b);
                }
                frameNbt.put("blocks", blocks);
                blockFrames.add(frameNbt);
            }
            entry.put("blockFrames", blockFrames);
            list.add(entry);
        }
        nbt.put("cutscenes", list);
        return nbt;
    }

    private static RecordedCutsceneState fromNbt(NbtCompound nbt) {
        RecordedCutsceneState state = new RecordedCutsceneState();
        NbtList list = nbt.getList("cutscenes", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound entry = list.getCompound(i);
            String name = StoryTrigger.normalize(entry.getString("name"));
            if (name.isBlank()) {
                continue;
            }
            String pathId = entry.getString("pathId");
            int length = entry.getInt("length");
            CutsceneAnchor start = null;
            if (entry.contains("start", NbtElement.COMPOUND_TYPE)) {
                start = CutsceneAnchor.fromNbt(entry.getCompound("start"));
            }
            CutsceneAnchor end = null;
            if (entry.contains("end", NbtElement.COMPOUND_TYPE)) {
                end = CutsceneAnchor.fromNbt(entry.getCompound("end"));
            }
            List<Frame> frames = new ArrayList<>();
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
            List<BlockFrame> blockFrames = new ArrayList<>();
            if (entry.contains("blockFrames", NbtElement.LIST_TYPE)) {
                NbtList blockTag = entry.getList("blockFrames", NbtElement.COMPOUND_TYPE);
                for (int f = 0; f < blockTag.size(); f++) {
                    NbtCompound frameNbt = blockTag.getCompound(f);
                    int tick = frameNbt.getInt("tick");
                    List<BlockSnapshot> blocks = new ArrayList<>();
                    NbtList blocksTag = frameNbt.getList("blocks", NbtElement.COMPOUND_TYPE);
                    for (int b = 0; b < blocksTag.size(); b++) {
                        NbtCompound bn = blocksTag.getCompound(b);
                        NbtCompound stateTag = bn.getCompound("state");
                        blocks.add(new BlockSnapshot(
                                bn.getInt("x"),
                                bn.getInt("y"),
                                bn.getInt("z"),
                                stateTag
                        ));
                    }
                    blockFrames.add(new BlockFrame(tick, blocks));
                }
            }
            state.cutscenes.put(name, new RecordedCutscene(name, pathId, length, frames, blockFrames, start, end));
        }
        return state;
    }

    public record RecordedCutscene(String name, String pathId, int length, List<Frame> frames,
                                   List<BlockFrame> blockFrames, CutsceneAnchor start, CutsceneAnchor end) {
    }

    public record CutsceneAnchor(double x, double y, double z, float yaw, float pitch) {
        public NbtCompound toNbt() {
            NbtCompound tag = new NbtCompound();
            tag.putDouble("x", x);
            tag.putDouble("y", y);
            tag.putDouble("z", z);
            tag.putFloat("yaw", yaw);
            tag.putFloat("pitch", pitch);
            return tag;
        }

        public static CutsceneAnchor fromNbt(NbtCompound tag) {
            return new CutsceneAnchor(
                    tag.getDouble("x"),
                    tag.getDouble("y"),
                    tag.getDouble("z"),
                    tag.getFloat("yaw"),
                    tag.getFloat("pitch"));
        }
    }

    public record Frame(int tickIndex, List<EntitySnapshot> entities) {
    }

    public record EntitySnapshot(String uuid, String type, double x, double y, double z, float yaw, float pitch) {
    }

    public record BlockFrame(int tickIndex, List<BlockSnapshot> blocks) {
    }

    public record BlockSnapshot(int x, int y, int z, NbtCompound state) {
    }
}
