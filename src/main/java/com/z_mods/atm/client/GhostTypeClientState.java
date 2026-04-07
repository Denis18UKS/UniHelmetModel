package com.z_mods.atm.client;

import com.z_mods.atm.ghost.GhostType;

public final class GhostTypeClientState {
    private static GhostType currentType;
    private static String formerName = "";
    private static String deathStory = "";
    private static final long[] cooldownEndMs = new long[5];
    private static String selectedSoundId = "minecraft:ambient.cave";

    private GhostTypeClientState() {
    }

    public static void setState(GhostType type,
                                String name,
                                String story,
                                long cooldownOneMs,
                                long cooldownTwoMs,
                                long cooldownThreeMs,
                                long cooldownFourMs,
                                long cooldownFiveMs) {
        currentType = type;
        formerName = name == null ? "" : name;
        deathStory = story == null ? "" : story;
        long now = System.currentTimeMillis();
        cooldownEndMs[0] = now + Math.max(0L, cooldownOneMs);
        cooldownEndMs[1] = now + Math.max(0L, cooldownTwoMs);
        cooldownEndMs[2] = now + Math.max(0L, cooldownThreeMs);
        cooldownEndMs[3] = now + Math.max(0L, cooldownFourMs);
        cooldownEndMs[4] = now + Math.max(0L, cooldownFiveMs);
    }

    public static GhostType getCurrentType() {
        return currentType;
    }

    public static String getFormerName() {
        return formerName;
    }

    public static String getDeathStory() {
        return deathStory;
    }

    public static String getSelectedSoundId() {
        return selectedSoundId;
    }

    public static void setSelectedSoundId(String soundId) {
        if (soundId != null && !soundId.isBlank()) {
            selectedSoundId = soundId;
        }
    }

    public static long getRemainingCooldownMs(int slot) {
        if (slot < 0 || slot >= cooldownEndMs.length) {
            return 0L;
        }
        return Math.max(0L, cooldownEndMs[slot] - System.currentTimeMillis());
    }

    public static int getCooldownBarSteps(int slot, int steps, long totalMs) {
        long remaining = getRemainingCooldownMs(slot);
        if (remaining <= 0L) {
            return steps;
        }
        double ready = 1.0 - (double) remaining / (double) totalMs;
        ready = Math.max(0.0, Math.min(1.0, ready));
        return Math.max(0, Math.min(steps, (int) Math.round(ready * steps)));
    }
}
