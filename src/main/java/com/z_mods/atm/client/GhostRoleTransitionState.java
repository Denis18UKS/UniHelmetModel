package com.z_mods.atm.client;

public final class GhostRoleTransitionState {
    private static int ticksLeft;
    private static boolean enteringGhost;

    private GhostRoleTransitionState() {
    }

    public static void start(boolean enterGhost) {
        enteringGhost = enterGhost;
        ticksLeft = 30;
    }

    public static void tick() {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    public static boolean isActive() {
        return ticksLeft > 0;
    }

    public static float alpha() {
        if (ticksLeft <= 0) {
            return 0.0F;
        }
        float progress = ticksLeft / 30.0F;
        return enteringGhost ? Math.min(0.7F, progress) : Math.min(0.45F, progress);
    }
}
