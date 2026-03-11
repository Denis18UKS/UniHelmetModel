package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;

import java.util.Map;

public final class HorrorAnimationRegistry {
    private static final Map<String, String> IDLE = Map.ofEntries(
            Map.entry("apollyon", "animation.theDamned.idle"),
            Map.entry("the_damned", "animation.theDamned.idle"),
            Map.entry("the_infector", "animation.theInfector.idle"),
            Map.entry("the_rake", "animation.the_rake.idle"),
            Map.entry("cooooosareall", "idle"),
            Map.entry("manthingnueva", "idle"),
            Map.entry("modelodefinitivo1", "idle"),
            Map.entry("nooone", "idle"),
            Map.entry("nuevoturbio", "idle"),
            Map.entry("the_silence", "idle"),
            Map.entry("thecosa", "idle"),
            Map.entry("vhstele0", "idle"),
            Map.entry("psycho", "Idle")
    );

    private HorrorAnimationRegistry() {}

    public static String idleAnimationFor(Entity entity) {
        if (entity == null) {
            return "";
        }
        String path = Registries.ENTITY_TYPE.getId(entity.getType()).getPath();
        return IDLE.getOrDefault(path, "idle");
    }
}
