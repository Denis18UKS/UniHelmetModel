package com.dvsh_mods.uni_workwear_models.client.ring;

public final class RingCourseClientState {
    private static boolean active = false;
    private static int current = 0;
    private static int total = 0;

    private RingCourseClientState() {}

    public static void update(boolean isActive, int currentRing, int totalRings) {
        active = isActive;
        current = Math.max(0, currentRing);
        total = Math.max(0, totalRings);
    }

    public static boolean isActive() {
        return active;
    }

    public static int current() {
        return current;
    }

    public static int total() {
        return total;
    }
}
