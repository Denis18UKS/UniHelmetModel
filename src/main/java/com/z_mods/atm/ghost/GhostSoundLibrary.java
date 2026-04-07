package com.z_mods.atm.ghost;

import java.util.List;

public final class GhostSoundLibrary {
    private static final List<String> SOUND_IDS = List.of(
            "minecraft:ambient.cave",
            "minecraft:entity.ghast.scream",
            "minecraft:entity.enderman.scream",
            "minecraft:entity.creeper.primed",
            "minecraft:entity.elder_guardian.curse",
            "minecraft:block.bell.resonate",
            "minecraft:entity.lightning_bolt.thunder"
    );

    private GhostSoundLibrary() {
    }

    public static List<String> ids() {
        return SOUND_IDS;
    }

    public static boolean isAllowed(String soundId) {
        return soundId != null && SOUND_IDS.contains(soundId);
    }

    public static String translationKey(String soundId) {
        return "ghost_sound.atm." + soundId.replace(':', '.').replace('.', '_');
    }
}
