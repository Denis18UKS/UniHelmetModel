package com.z_mods.atm.client;

import java.util.UUID;

public final class GhostPossessionClientState {
    private static boolean active;
    private static boolean controller;
    private static UUID counterpartUuid;
    private static String counterpartName = "";
    private static long endAtMs;

    private GhostPossessionClientState() {
    }

    public static void set(boolean activeState, boolean controllerState, UUID otherUuid, String otherName, int ticksLeft) {
        active = activeState;
        controller = controllerState;
        counterpartUuid = otherUuid;
        counterpartName = otherName == null ? "" : otherName;
        endAtMs = activeState ? System.currentTimeMillis() + ticksLeft * 50L : 0L;
    }

    public static boolean isActive() {
        return active && getRemainingTicks() > 0;
    }

    public static boolean isController() {
        return isActive() && controller;
    }

    public static boolean isTarget() {
        return isActive() && !controller;
    }

    public static String getCounterpartName() {
        return counterpartName;
    }

    public static UUID getCounterpartUuid() {
        return counterpartUuid;
    }

    public static int getRemainingTicks() {
        return Math.max(0, (int) ((endAtMs - System.currentTimeMillis()) / 50L));
    }
}
