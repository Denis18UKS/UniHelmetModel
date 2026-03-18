package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.raphydaphy.cutsceneapi.path.RecordedPath;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.registry.Registries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CameraRecordingManager {
    private static final Map<UUID, RecordingSession> ACTIVE = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    private CameraRecordingManager() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(CameraRecordingManager::tick);
    }

    public static boolean isRecording(ServerPlayerEntity player) {
        return ACTIVE.containsKey(player.getUuid());
    }

    public static String start(ServerPlayerEntity player, ArmorStandEntity camera) {
        if (player == null || camera == null || isRecording(player)) {
            return null;
        }
        ServerWorld world = player.getServerWorld();
        String name = nextRecordingName(world);
        return startWithName(player, camera, name);
    }

    public static String startWithName(ServerPlayerEntity player, ArmorStandEntity camera, String rawName) {
        if (player == null || camera == null || isRecording(player)) {
            return null;
        }
        String name = StoryTrigger.normalize(rawName);
        if (name.isBlank()) {
            return null;
        }
        ServerWorld world = player.getServerWorld();
        name = ensureUniqueName(world, name);
        RecordingSession session = new RecordingSession(world.getRegistryKey(), camera.getUuid(), name,
                new ArrayList<>(), new ArrayList<>(), RecordedPath.builder(),
                new java.util.HashMap<>(), new int[]{0});
        ACTIVE.put(player.getUuid(), session);
        return name;
    }

    public static RecordingSession stop(ServerPlayerEntity player) {
        if (player == null) {
            return null;
        }
        return ACTIVE.remove(player.getUuid());
    }

    public static List<String> listRecordings(ServerWorld world) {
        return RecordedCutsceneState.get(world).names();
    }

    public static boolean save(ServerWorld world, RecordingSession session) {
        if (world == null || session == null || session.points().isEmpty()) {
            return false;
        }
        Path pathsDir = getPathsDir();
        try {
            Files.createDirectories(pathsDir);
        } catch (IOException e) {
            return false;
        }

        RecordedPath path = session.pathBuilder().build();
        String pathId = session.name();
        Path file = pathsDir.resolve(pathId + ".cpath");
        try {
            path.writeToFile(file);
        } catch (IOException e) {
            return false;
        }

        RecordedCutsceneState state = RecordedCutsceneState.get(world);
        state.put(new RecordedCutsceneState.RecordedCutscene(
                session.name(),
                pathId,
                path.length(),
                new ArrayList<>(session.frames()),
                session.blockFramesOrdered(),
                null,
                null
        ));
        return true;
    }

    public static boolean play(ServerWorld world, String name) {
        if (world == null) {
            return false;
        }
        RecordedCutsceneState.RecordedCutscene cutscene = RecordedCutsceneState.get(world).get(name);
        if (cutscene == null) {
            return false;
        }
        return RecordedCutsceneRuntime.play(world, cutscene);
    }

    private static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        for (var entry : ACTIVE.entrySet()) {
            UUID playerId = entry.getKey();
            RecordingSession session = entry.getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
            if (player == null) {
                continue;
            }
            ServerWorld world = server.getWorld(session.worldKey());
            if (world == null) {
                continue;
            }
            ArmorStandEntity camera = findCamera(world, session.cameraId());
            if (camera == null) {
                continue;
            }
            Vec3d pos = camera.getPos();
            session.pathBuilder().with(pos, camera.getPitch(), camera.getYaw());
            session.points().add(new StoryCutsceneState.CutscenePoint(
                    pos.x, pos.y, pos.z, camera.getYaw(), camera.getPitch(), 1));

            int tickIndex = session.points().size() - 1;
            double radius = 32.0;
            Box box = new Box(pos.x - radius, pos.y - radius, pos.z - radius,
                    pos.x + radius, pos.y + radius, pos.z + radius);
            List<RecordedCutsceneState.EntitySnapshot> snapshots = new ArrayList<>();
            for (Entity entity : world.getEntitiesByClass(Entity.class, box, e -> true)) {
                if (entity == camera) {
                    continue;
                }
                EntityType<?> type = entity.getType();
                String typeId = Registries.ENTITY_TYPE.getId(type).toString();
                snapshots.add(new RecordedCutsceneState.EntitySnapshot(
                        entity.getUuidAsString(),
                        typeId,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        entity.getYaw(),
                        entity.getPitch()
                ));
            }
            session.frames().add(new RecordedCutsceneState.Frame(tickIndex, snapshots));
            session.advanceTick();
        }
    }

    private static ArmorStandEntity findCamera(ServerWorld world, UUID cameraId) {
        if (world == null || cameraId == null) {
            return null;
        }
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof ArmorStandEntity stand && stand.getUuid().equals(cameraId)) {
                return stand;
            }
        }
        return null;
    }

    private static String nextRecordingName(ServerWorld world) {
        List<String> names = RecordedCutsceneState.get(world).names();
        int max = 0;
        for (String name : names) {
            if (name.startsWith("recording_")) {
                try {
                    int value = Integer.parseInt(name.substring("recording_".length()));
                    if (value > max) {
                        max = value;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "recording_" + (max + 1);
    }

    private static String ensureUniqueName(ServerWorld world, String base) {
        String name = StoryTrigger.normalize(base);
        if (name.isBlank()) {
            return base;
        }
        List<String> names = RecordedCutsceneState.get(world).names();
        if (!names.contains(name)) {
            return name;
        }
        int i = 2;
        String candidate = name + "_" + i;
        while (names.contains(candidate)) {
            i++;
            candidate = name + "_" + i;
        }
        return candidate;
    }

    private static Path getPathsDir() {
        return FabricLoader.getInstance().getGameDir().resolve("cutscenes").resolve("paths");
    }

    public static void deleteRecordedPaths(ServerWorld world) {
        Path dir = getPathsDir();
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            stream.filter(path -> path.getFileName().toString().endsWith(".cpath"))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }

    public static void recordBlockChange(ServerWorld world, net.minecraft.util.math.BlockPos pos,
                                         net.minecraft.block.BlockState state) {
        if (ACTIVE.isEmpty() || world == null || pos == null || state == null) {
            return;
        }
        for (RecordingSession session : ACTIVE.values()) {
            if (!session.worldKey().equals(world.getRegistryKey())) {
                continue;
            }
            ArmorStandEntity camera = findCamera(world, session.cameraId());
            if (camera == null) {
                continue;
            }
            double radius = 32.0;
            if (camera.getPos().squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > radius * radius) {
                continue;
            }
            int tick = session.currentTick();
            var list = session.blockChanges().computeIfAbsent(tick, k -> new ArrayList<>());
            list.add(new RecordedCutsceneState.BlockSnapshot(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    net.minecraft.nbt.NbtHelper.fromBlockState(state)
            ));
        }
    }

    public record RecordingSession(net.minecraft.registry.RegistryKey<World> worldKey,
                                   UUID cameraId,
                                   String name,
                                   List<StoryCutsceneState.CutscenePoint> points,
                                   List<RecordedCutsceneState.Frame> frames,
                                   RecordedPath.Builder pathBuilder,
                                   java.util.Map<Integer, List<RecordedCutsceneState.BlockSnapshot>> blockChanges,
                                   int[] tickIndex) {

        public List<RecordedCutsceneState.BlockFrame> blockFramesOrdered() {
            List<RecordedCutsceneState.BlockFrame> frames = new ArrayList<>();
            for (var entry : blockChanges.entrySet()) {
                frames.add(new RecordedCutsceneState.BlockFrame(entry.getKey(), entry.getValue()));
            }
            frames.sort(java.util.Comparator.comparingInt(RecordedCutsceneState.BlockFrame::tickIndex));
            return frames;
        }

        public int currentTick() {
            return tickIndex[0];
        }

        public void advanceTick() {
            tickIndex[0]++;
        }
    }
}
