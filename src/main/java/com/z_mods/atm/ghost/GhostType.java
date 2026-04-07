package com.z_mods.atm.ghost;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public enum GhostType {
    DROWNED("drowned"),
    ELECTRIC("electric"),
    BURNED("burned"),
    FALLEN("fallen"),
    POISONED("poisoned"),
    FROZEN("frozen"),
    SUFFOCATED("suffocated"),
    STARVED("starved"),
    WANDERING("wandering");

    private final String id;

    GhostType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "ghost_type.atm." + id;
    }

    public String descriptionKey() {
        return "ghost_type.atm." + id + ".desc";
    }

    public String abilityNameKey(int slot) {
        if (slot == 0) {
            return "ghost_ability.atm." + id + ".0";
        }
        return "ghost_ability_common.atm." + slot;
    }

    public String abilityDescKey(int slot) {
        if (slot == 0) {
            return "ghost_ability.atm." + id + ".0.desc";
        }
        return "ghost_ability_common.atm." + slot + ".desc";
    }

    public static GhostType random() {
        GhostType[] values = values();
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

    public static GhostType byId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String normalized = id.toLowerCase(Locale.ROOT).trim();
        for (GhostType type : values()) {
            if (type.id.equals(normalized)) {
                return type;
            }
        }
        return null;
    }

    public static GhostType fromDamageSource(DamageSource source) {
        if (source == null) {
            return random();
        }
        if (source.isOf(DamageTypes.DROWN)) {
            return DROWNED;
        }
        if (source.isOf(DamageTypes.LIGHTNING_BOLT)) {
            return ELECTRIC;
        }
        if (source.isOf(DamageTypes.FALL)) {
            return FALLEN;
        }
        if (source.isOf(DamageTypes.MAGIC)
                || source.isOf(DamageTypes.INDIRECT_MAGIC)
                || source.isOf(DamageTypes.WITHER)) {
            return POISONED;
        }
        if (source.isOf(DamageTypes.FREEZE)) {
            return FROZEN;
        }
        if (source.isOf(DamageTypes.IN_WALL)) {
            return SUFFOCATED;
        }
        if (source.isOf(DamageTypes.STARVE)) {
            return STARVED;
        }
        if (source.isOf(DamageTypes.IN_FIRE)
                || source.isOf(DamageTypes.ON_FIRE)
                || source.isOf(DamageTypes.LAVA)
                || source.isOf(DamageTypes.HOT_FLOOR)
                || source.isOf(DamageTypes.UNATTRIBUTED_FIREBALL)
                || source.isOf(DamageTypes.FIREBALL)) {
            return BURNED;
        }
        return WANDERING;
    }
}
