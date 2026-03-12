package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;

public final class CameraHudClientState {
    private static boolean savedHudHidden;
    private static int depth;
    private static boolean cameraViewActive;

    private CameraHudClientState() {}

    public static void enterCameraView() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return;
        }
        if (depth == 0) {
            savedHudHidden = client.options.hudHidden;
            client.options.hudHidden = true;
        }
        depth++;
        cameraViewActive = true;
    }

    public static void exitCameraView() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return;
        }
        if (depth > 0) {
            depth--;
        }
        if (depth == 0) {
            client.options.hudHidden = savedHudHidden;
            cameraViewActive = false;
        }
    }

    public static boolean isCameraViewActive() {
        return cameraViewActive;
    }
}
