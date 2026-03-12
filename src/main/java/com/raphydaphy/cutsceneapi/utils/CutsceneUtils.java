package com.raphydaphy.cutsceneapi.utils;

public final class CutsceneUtils {
    private CutsceneUtils() {
    }

    public static float lerp(float from, float to, float time) {
        return from + (to - from) * time;
    }
}
