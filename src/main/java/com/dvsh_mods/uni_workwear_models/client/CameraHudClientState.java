package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;

public final class CameraHudClientState {
    private static boolean savedHudHidden;
    private static int depth;
    private static boolean cameraViewActive;
    private static boolean hudForced;

    private CameraHudClientState() {}

    public static void enterCameraView() {
        enterCameraView(true);
    }

    public static void enterCameraView(boolean hideHud) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) {
            return;
        }
        if (hideHud && !hudForced) {
            savedHudHidden = client.options.hudHidden;
            client.options.hudHidden = true;
            hudForced = true;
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
            if (hudForced) {
                client.options.hudHidden = savedHudHidden;
                hudForced = false;
            }
            cameraViewActive = false;
        }
    }

    public static boolean isCameraViewActive() {
        return cameraViewActive;
    }
}
