package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.raphydaphy.cutsceneapi.path.RecordedPath;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class RecordedCutsceneRuntime {
    private static ActiveCutscene active;
    private static boolean initialized = false;

    private RecordedCutsceneRuntime() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(RecordedCutsceneRuntime::onTick);
    }

    public static boolean isPlaying() {
        return active != null;
    }

    public static boolean play(ServerWorld world, RecordedCutsceneState.RecordedCutscene cutscene) {
        if (world == null || cutscene == null) {
            return false;
        }
        RecordedPath path = loadPath(cutscene.pathId());
        if (path == null || path.length() == 0) {
            return false;
        }

        stop(world.getServer());
        RecordedCutsceneState.CutsceneAnchor start = cutscene.start();
        RecordedCutsceneState.CutsceneAnchor end = cutscene.end();
        Vec3d first = vec(path.getPointAtIndex(0));
        float yaw = path.getYawAtIndex(0);
        float pitch = path.getPitchAtIndex(0);
        ArmorStandEntity camera = spawnCameraStand(world, first.x, first.y, first.z, yaw, pitch);
        Set<UUID> autoHidden = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (start != null) {
                player.teleport(world, start.x(), start.y(), start.z(), start.yaw(), start.pitch());
            }
            if (PlayerVisibilityService.isVisible(world, player.getUuid())) {
                PlayerVisibilityService.setVisible(world, player.getUuid(), false);
                autoHidden.add(player.getUuid());
            }
            CameraViewState.enter(player);
            player.setCameraEntity(camera);
            ServerPlayNetworking.send(player, new CameraViewModePayload(true, false));
        }
        active = new ActiveCutscene(world.getRegistryKey(), camera.getUuid(), path,
                cutscene.frames(), cutscene.blockFrames(), start, end, autoHidden, 0);
        return true;
    }

    public static void stop(MinecraftServer server) {
        if (active == null) {
            return;
        }
        ServerWorld world = server.getWorld(active.worldKey());
        if (world != null) {
            Entity camera = world.getEntity(active.cameraId());
            for (ServerPlayerEntity player : world.getPlayers()) {
                player.setCameraEntity(player);
                CameraViewState.exit(player);
                ServerPlayNetworking.send(player, new CameraViewModePayload(false, false));
                if (active.end() != null) {
                    RecordedCutsceneState.CutsceneAnchor end = active.end();
                    player.teleport(world, end.x(), end.y(), end.z(), end.yaw(), end.pitch());
                }
                if (active.autoHidden().contains(player.getUuid())) {
                    PlayerVisibilityService.setVisible(world, player.getUuid(), true);
                }
            }
            if (camera != null) {
                camera.remove(Entity.RemovalReason.DISCARDED);
            }
        }
        active = null;
    }

    private static void onTick(MinecraftServer server) {
        if (active == null) {
            return;
        }
        ServerWorld world = server.getWorld(active.worldKey());
        if (world == null) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (active.autoHidden().contains(player.getUuid())) {
                    PlayerVisibilityService.setVisible(player.getServerWorld(), player.getUuid(), true);
                }
            }
            active = null;
            return;
        }
        Entity cameraEntity = world.getEntity(active.cameraId());
        if (!(cameraEntity instanceof ArmorStandEntity camera)) {
            stop(server);
            return;
        }

        int tick = active.tickIndex();
        RecordedPath path = active.path();
        if (tick >= path.length()) {
            stop(server);
            return;
        }

        Vec3d pos = vec(path.getPointAtIndex(tick));
        float yaw = path.getYawAtIndex(tick);
        float pitch = path.getPitchAtIndex(tick);
        camera.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, pitch);

        List<RecordedCutsceneState.Frame> frames = active.frames();
        if (!frames.isEmpty()) {
            int frameIndex = Math.min(frames.size() - 1, tick);
            applyFrame(world, frames.get(frameIndex));
        }

        List<RecordedCutsceneState.BlockFrame> blockFrames = active.blockFrames();
        if (!blockFrames.isEmpty()) {
            applyBlockFrame(world, tick, blockFrames);
        }

        active = active.advance();
    }

    private static void applyFrame(ServerWorld world, RecordedCutsceneState.Frame frame) {
        for (RecordedCutsceneState.EntitySnapshot snapshot : frame.entities()) {
            Entity entity = world.getEntity(UUID.fromString(snapshot.uuid()));
            if (entity == null) {
                continue;
            }
            if (entity instanceof ServerPlayerEntity player) {
                player.teleport(world, snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch());
                continue;
            }
            entity.refreshPositionAndAngles(snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch());
            entity.setVelocity(0, 0, 0);
        }
    }

    private static void applyBlockFrame(ServerWorld world, int tick, List<RecordedCutsceneState.BlockFrame> frames) {
        for (RecordedCutsceneState.BlockFrame frame : frames) {
            if (frame.tickIndex() != tick) {
                continue;
            }
            for (RecordedCutsceneState.BlockSnapshot snapshot : frame.blocks()) {
                var pos = new net.minecraft.util.math.BlockPos(snapshot.x(), snapshot.y(), snapshot.z());
                var state = net.minecraft.nbt.NbtHelper.toBlockState(
                        world.getRegistryManager().getWrapperOrThrow(net.minecraft.registry.RegistryKeys.BLOCK),
                        snapshot.state());
                world.setBlockState(pos, state, 3);
            }
            break;
        }
    }

    private static Vec3d vec(org.joml.Vector3f v) {
        return new Vec3d(v.x, v.y, v.z);
    }

    private static RecordedPath loadPath(String pathId) {
        if (pathId == null || pathId.isBlank()) {
            return null;
        }
        Path file = getPathsDir().resolve(pathId.endsWith(".cpath") ? pathId : pathId + ".cpath");
        if (!java.nio.file.Files.exists(file)) {
            return null;
        }
        try {
            return RecordedPath.fromFile(file);
        } catch (IOException e) {
            return null;
        }
    }

    private static Path getPathsDir() {
        return FabricLoader.getInstance().getGameDir().resolve("cutscenes").resolve("paths");
    }

    public static ArmorStandEntity spawnCameraStand(ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        ArmorStandEntity stand = new ArmorStandEntity(EntityType.ARMOR_STAND, world);
        stand.refreshPositionAndAngles(x, y, z, yaw, pitch);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.addCommandTag("uni_cutscene_camera");
        world.spawnEntity(stand);
        return stand;
    }

    private record ActiveCutscene(RegistryKey<World> worldKey,
                                  UUID cameraId,
                                  RecordedPath path,
                                  List<RecordedCutsceneState.Frame> frames,
                                  List<RecordedCutsceneState.BlockFrame> blockFrames,
                                  RecordedCutsceneState.CutsceneAnchor start,
                                  RecordedCutsceneState.CutsceneAnchor end,
                                  Set<UUID> autoHidden,
                                  int tickIndex) {
        ActiveCutscene advance() {
            return new ActiveCutscene(worldKey, cameraId, path, frames, blockFrames, start, end, autoHidden, tickIndex + 1);
        }
    }
}
