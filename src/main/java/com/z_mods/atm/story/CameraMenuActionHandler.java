package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.CameraListPayload;
import com.dvsh_mods.uni_workwear_models.network.CameraMenuActionPayload;
import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.network.CutsceneListPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class CameraMenuActionHandler {
    private static final String CAMERA_TAG = "uni_cutscene_camera";

    private CameraMenuActionHandler() {
    }

    public static void handle(ServerPlayerEntity player, CameraMenuActionPayload payload) {
        if (player == null || payload == null) {
            return;
        }
        if (!player.hasPermissionLevel(2)) {
            player.sendMessage(Text.literal("[Camera] no permission"), false);
            return;
        }

        String action = payload.action() == null ? "" : payload.action().toLowerCase();
        String name = payload.name() == null ? "" : payload.name();
        String cameraId = payload.cameraId() == null ? "" : payload.cameraId();

        switch (action) {
            case "spawn" -> {
                StoryCutsceneRuntime.spawnCameraStand(
                        player.getServerWorld(),
                        player.getX(), player.getY(), player.getZ(),
                        player.getYaw(), player.getPitch());
                player.sendMessage(Text.literal("[Camera] spawned"), false);
            }
            case "edit" -> {
                ArmorStandEntity cam = resolveCamera(player, cameraId);
                if (cam == null) {
                    player.sendMessage(Text.literal("[Camera] not found"), false);
                    return;
                }
                ServerPlayNetworking.send(player, new OpenCameraAdjustPayload(cam.getId()));
                player.sendMessage(Text.literal("[Camera] edit"), false);
            }
            case "view_toggle" -> {
                if (isCameraViewActive(player)) {
                    player.setCameraEntity(player);
                    CameraViewState.exit(player);
                    ServerPlayNetworking.send(player, new CameraViewModePayload(false, true));
                    player.sendMessage(Text.literal("[Camera] view OFF"), false);
                } else {
                    ArmorStandEntity cam = resolveCamera(player, cameraId);
                    if (cam == null) {
                        player.sendMessage(Text.literal("[Camera] not found"), false);
                        return;
                    }
                    CameraViewState.enter(player);
                    player.setCameraEntity(cam);
                    ServerPlayNetworking.send(player, new CameraViewModePayload(true, true));
                    player.sendMessage(Text.literal("[Camera] view ON"), false);
                }
            }
            case "record_toggle" -> {
                if (CameraRecordingManager.isRecording(player)) {
                    var session = CameraRecordingManager.stop(player);
                    if (session == null) {
                        player.sendMessage(Text.literal("[Camera] not recording"), false);
                        return;
                    }
                    boolean saved = CameraRecordingManager.save(player.getServerWorld(), session);
                    player.sendMessage(Text.literal(saved
                            ? "[Camera] recording saved: " + session.name()
                            : "[Camera] record empty"), false);
                } else {
                    ArmorStandEntity cam = resolveCamera(player, cameraId);
                    if (cam == null) {
                        player.sendMessage(Text.literal("[Camera] not found"), false);
                        return;
                    }
                    String actual = name.isBlank()
                            ? CameraRecordingManager.start(player, cam)
                            : CameraRecordingManager.startWithName(player, cam, name);
                    if (actual == null) {
                        player.sendMessage(Text.literal("[Camera] failed to start"), false);
                    } else {
                        player.sendMessage(Text.literal("[Camera] recording started: " + actual), false);
                    }
                }
            }
            case "play" -> {
                if (name.isBlank()) {
                    player.sendMessage(Text.literal("[Camera] name required"), false);
                    return;
                }
                String resolved = resolveRecordedName(player, name);
                var cutscene = RecordedCutsceneState.get(player.getServerWorld()).get(resolved);
                if (cutscene == null) {
                    player.sendMessage(Text.literal("[Camera] not found: " + name), false);
                    return;
                }
                boolean ok = RecordedCutsceneRuntime.play(player.getServerWorld(), cutscene);
                player.sendMessage(Text.literal(ok
                        ? "[Camera] playing: " + resolved
                        : "[Camera] cannot play: " + name), false);
            }
            case "set_start" -> {
                if (name.isBlank()) {
                    player.sendMessage(Text.literal("[Camera] name required"), false);
                    return;
                }
                String resolved = resolveRecordedName(player, name);
                var anchor = new RecordedCutsceneState.CutsceneAnchor(
                        player.getX(), player.getY(), player.getZ(),
                        player.getYaw(), player.getPitch());
                boolean ok = RecordedCutsceneState.get(player.getServerWorld()).setStart(resolved, anchor);
                player.sendMessage(Text.literal(ok
                        ? "[Camera] start set: " + resolved
                        : "[Camera] not found: " + name), false);
            }
            case "set_end" -> {
                if (name.isBlank()) {
                    player.sendMessage(Text.literal("[Camera] name required"), false);
                    return;
                }
                String resolved = resolveRecordedName(player, name);
                var anchor = new RecordedCutsceneState.CutsceneAnchor(
                        player.getX(), player.getY(), player.getZ(),
                        player.getYaw(), player.getPitch());
                boolean ok = RecordedCutsceneState.get(player.getServerWorld()).setEnd(resolved, anchor);
                player.sendMessage(Text.literal(ok
                        ? "[Camera] end set: " + resolved
                        : "[Camera] not found: " + name), false);
            }
            case "set_camera_name" -> {
                ArmorStandEntity cam = resolveCamera(player, cameraId);
                if (cam == null) {
                    player.sendMessage(Text.literal("[Camera] not found"), false);
                    return;
                }
                String trimmed = name.trim();
                if (trimmed.isEmpty()) {
                    cam.setCustomName(null);
                    player.sendMessage(Text.literal("[Camera] name cleared"), false);
                } else {
                    cam.setCustomName(Text.literal(trimmed));
                    cam.setCustomNameVisible(false);
                    player.sendMessage(Text.literal("[Camera] named: " + trimmed), false);
                }
            }
            case "delete_camera" -> {
                ArmorStandEntity cam = resolveCamera(player, cameraId);
                if (cam == null) {
                    player.sendMessage(Text.literal("[Camera] not found"), false);
                    return;
                }
                cam.remove(net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                player.sendMessage(Text.literal("[Camera] deleted"), false);
                sendCameraList(player);
            }
            case "list_cameras" -> sendCameraList(player);
            case "list_cutscenes" -> sendCutsceneList(player);
            case "refresh" -> {
                sendCameraList(player);
                sendCutsceneList(player);
            }
            default -> player.sendMessage(Text.literal("[Camera] unknown action"), false);
        }
    }

    private static boolean isCameraViewActive(ServerPlayerEntity player) {
        if (player == null) {
            return false;
        }
        var cam = player.getCameraEntity();
        return cam instanceof ArmorStandEntity stand && stand.getCommandTags().contains(CAMERA_TAG);
    }

    private static String resolveRecordedName(ServerPlayerEntity player, String raw) {
        String trimmed = raw.trim();
        try {
            int index = Integer.parseInt(trimmed);
            List<String> names = RecordedCutsceneState.get(player.getServerWorld()).names();
            if (index >= 0 && index < names.size()) {
                return names.get(index);
            }
        } catch (NumberFormatException ignored) {
        }
        return StoryTrigger.normalize(trimmed);
    }

    private static ArmorStandEntity resolveCamera(ServerPlayerEntity player, String cameraId) {
        if (cameraId != null && !cameraId.isBlank()) {
            for (var entity : player.getServerWorld().iterateEntities()) {
                if (entity instanceof ArmorStandEntity stand
                        && stand.getCommandTags().contains(CAMERA_TAG)
                        && stand.getUuidAsString().equals(cameraId)) {
                    return stand;
                }
            }
        }
        return getLookedAtCamera(player);
    }

    private static ArmorStandEntity getLookedAtCamera(ServerPlayerEntity player) {
        Vec3d eyePos = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        double maxDistance = 32.0D;
        Vec3d end = eyePos.add(look.multiply(maxDistance));
        Box searchBox = player.getBoundingBox().stretch(look.multiply(maxDistance)).expand(1.0D);

        EntityHitResult hit = ProjectileUtil.raycast(
                player,
                eyePos,
                end,
                searchBox,
                candidate -> candidate instanceof ArmorStandEntity && candidate.getCommandTags().contains(CAMERA_TAG),
                maxDistance * maxDistance
        );

        if (hit != null && hit.getEntity() instanceof ArmorStandEntity cam) {
            return cam;
        }
        return null;
    }

    private static void sendCameraList(ServerPlayerEntity player) {
        List<CameraListPayload.CameraInfo> cams = new java.util.ArrayList<>();
        for (var entity : player.getServerWorld().iterateEntities()) {
            if (entity instanceof ArmorStandEntity stand && stand.getCommandTags().contains(CAMERA_TAG)) {
                String name = stand.getCustomName() == null ? "" : stand.getCustomName().getString();
                cams.add(new CameraListPayload.CameraInfo(stand.getUuidAsString(), name));
            }
        }
        ServerPlayNetworking.send(player, new CameraListPayload(cams));
    }

    private static void sendCutsceneList(ServerPlayerEntity player) {
        List<String> names = RecordedCutsceneState.get(player.getServerWorld()).names();
        ServerPlayNetworking.send(player, new CutsceneListPayload(names));
    }
}
