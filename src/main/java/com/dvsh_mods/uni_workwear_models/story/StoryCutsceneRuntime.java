package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public final class StoryCutsceneRuntime {
    private static final int DEFAULT_DURATION = 40;
    private static ActiveCutscene active;
    private static boolean initialized = false;

    private StoryCutsceneRuntime() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(StoryCutsceneRuntime::onTick);
    }

    public static boolean isPlaying() {
        return active != null;
    }

    public static boolean play(ServerWorld world, StoryCutsceneState.Cutscene cutscene) {
        if (world == null || cutscene == null || cutscene.points().isEmpty()) {
            return false;
        }
        stop(world.getServer());
        StoryCutsceneState.CutscenePoint first = cutscene.points().get(0);
        ArmorStandEntity camera = spawnCameraStand(world, first.x(), first.y(), first.z(), first.yaw(), first.pitch());
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.setCameraEntity(camera);
        }
        active = new ActiveCutscene(world.getRegistryKey(), camera.getUuid(), cutscene.points(), cutscene.frames(),
                0, world.getTime());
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
            active = null;
            return;
        }
        Entity cameraEntity = world.getEntity(active.cameraId());
        if (!(cameraEntity instanceof ArmorStandEntity camera)) {
            stop(server);
            return;
        }
        List<StoryCutsceneState.CutscenePoint> points = active.points();
        List<StoryCutsceneState.Frame> frames = active.frames();
        if (points.isEmpty()) {
            stop(server);
            return;
        }
        long elapsed = world.getTime() - active.segmentStartTick();
        int index = active.segmentIndex();

        if (!frames.isEmpty()) {
            int frameIndex = (int) Math.min(frames.size() - 1, Math.max(0, elapsed));
            applyFrame(world, frames.get(frameIndex));
        }

        if (points.size() == 1) {
            int duration = Math.max(1, points.get(0).durationTicks());
            if (elapsed >= duration) {
                stop(server);
            }
            return;
        }

        if (index >= points.size() - 1) {
            int duration = Math.max(1, points.get(points.size() - 1).durationTicks());
            if (elapsed >= duration) {
                stop(server);
            }
            return;
        }

        StoryCutsceneState.CutscenePoint from = points.get(index);
        StoryCutsceneState.CutscenePoint to = points.get(index + 1);
        int duration = Math.max(1, from.durationTicks() == 0 ? DEFAULT_DURATION : from.durationTicks());
        float t = MathHelper.clamp((float) elapsed / (float) duration, 0.0F, 1.0F);

        double x = MathHelper.lerp(t, from.x(), to.x());
        double y = MathHelper.lerp(t, from.y(), to.y());
        double z = MathHelper.lerp(t, from.z(), to.z());
        float yaw = MathHelper.lerp(t, from.yaw(), to.yaw());
        float pitch = MathHelper.lerp(t, from.pitch(), to.pitch());
        camera.refreshPositionAndAngles(x, y, z, yaw, pitch);

        if (elapsed >= duration) {
            active = active.advance(world.getTime());
        }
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

    private static void applyFrame(ServerWorld world, StoryCutsceneState.Frame frame) {
        for (StoryCutsceneState.EntitySnapshot snapshot : frame.entities()) {
            Entity entity = world.getEntity(java.util.UUID.fromString(snapshot.uuid()));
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

    private record ActiveCutscene(RegistryKey<World> worldKey,
                                  UUID cameraId,
                                  List<StoryCutsceneState.CutscenePoint> points,
                                  List<StoryCutsceneState.Frame> frames,
                                  int segmentIndex,
                                  long segmentStartTick) {
        ActiveCutscene advance(long tickNow) {
            int next = segmentIndex + 1;
            if (next >= points.size() - 1) {
                return new ActiveCutscene(worldKey, cameraId, points, frames, next, tickNow);
            }
            return new ActiveCutscene(worldKey, cameraId, points, frames, next, tickNow);
        }
    }
}
