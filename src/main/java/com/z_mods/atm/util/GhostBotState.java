package com.z_mods.atm.util;

public final class GhostBotState {
    private static boolean botEnabled = true;

    private GhostBotState() {
    }

    public static boolean isBotEnabled() {
        return botEnabled;
    }

    public static void setBotEnabled(boolean enabled) {
        botEnabled = enabled;
    }
}
