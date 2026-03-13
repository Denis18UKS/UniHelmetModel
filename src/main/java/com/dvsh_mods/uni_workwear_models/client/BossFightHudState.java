package com.dvsh_mods.uni_workwear_models.client;

public final class BossFightHudState {
    private static boolean visible = false;
    private static float progress = 0.0f;
    private static int stage = 0;
    private static int stages = 6;

    private BossFightHudState() {}

    public static void update(boolean show, float pct, int currentStage, int totalStages) {
        visible = show;
        progress = Math.max(0.0f, Math.min(1.0f, pct));
        stage = Math.max(0, currentStage);
        stages = Math.max(1, totalStages);
    }

    public static boolean visible() {
        return visible;
    }

    public static float progress() {
        return progress;
    }

    public static int stage() {
        return stage;
    }

    public static int stages() {
        return stages;
    }
}
