package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CutsceneRecordPrompt {
    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    private CutsceneRecordPrompt() {
    }

    public static void requestName(ServerPlayerEntity player, ArmorStandEntity camera) {
        if (player == null || camera == null) {
            return;
        }
        PENDING.put(player.getUuid(), new Pending(camera.getUuid()));
        player.sendMessage(Text.literal("[Cutscene] Enter recording name in chat."), false);
    }

    public static boolean consumeName(ServerPlayerEntity player, String message) {
        if (player == null || message == null) {
            return false;
        }
        Pending pending = PENDING.remove(player.getUuid());
        if (pending == null) {
            return false;
        }

        ArmorStandEntity cam = null;
        for (var entity : player.getServerWorld().iterateEntities()) {
            if (entity instanceof ArmorStandEntity stand && stand.getUuid().equals(pending.cameraId())) {
                cam = stand;
                break;
            }
        }
        if (cam == null) {
            player.sendMessage(Text.literal("[Cutscene] Camera not found."), false);
            return true;
        }

        String name = message.trim();
        if (name.isEmpty()) {
            player.sendMessage(Text.literal("[Cutscene] Empty name, recording cancelled."), false);
            return true;
        }

        String actual = CameraRecordingManager.startWithName(player, cam, name);
        if (actual == null) {
            player.sendMessage(Text.literal("[Cutscene] Failed to start recording."), false);
        } else {
            player.sendMessage(Text.literal("[Cutscene] Recording started: " + actual), false);
        }
        return true;
    }

    private record Pending(UUID cameraId) {
    }
}
