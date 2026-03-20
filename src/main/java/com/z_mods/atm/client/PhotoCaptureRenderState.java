package com.z_mods.atm.client;

import net.minecraft.util.Hand;

public final class PhotoCaptureRenderState {
    private static Hand pendingHand;
    private static boolean captureInProgress;
    private static boolean previousHudHidden;

    private PhotoCaptureRenderState() {
    }

    public static void request(Hand hand, boolean hudHidden) {
        pendingHand = hand;
        captureInProgress = true;
        previousHudHidden = hudHidden;
    }

    public static boolean shouldHideHand() {
        return captureInProgress;
    }

    public static boolean isCapturingPhoto() {
        return captureInProgress;
    }

    public static boolean hasPendingCapture() {
        return captureInProgress && pendingHand != null;
    }

    public static Hand consumeHand() {
        Hand hand = pendingHand;
        pendingHand = null;
        captureInProgress = false;
        return hand;
    }

    public static boolean getPreviousHudHidden() {
        return previousHudHidden;
    }
}
