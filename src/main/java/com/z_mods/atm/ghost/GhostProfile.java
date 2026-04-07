package com.z_mods.atm.ghost;

public record GhostProfile(
        GhostType type,
        String formerName,
        String deathStory,
        long[] cooldownEnds
) {
    public GhostProfile withType(GhostType newType, String newFormerName, String newDeathStory) {
        return new GhostProfile(newType, newFormerName, newDeathStory, cooldownEnds);
    }
}
