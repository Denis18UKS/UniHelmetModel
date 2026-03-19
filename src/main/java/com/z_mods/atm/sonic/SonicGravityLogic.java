package com.z_mods.atm.sonic;

import com.z_mods.atm.armor.item.SonicHairItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Direction;
import org.joml.Quaternionf;

public final class SonicGravityLogic {
    private SonicGravityLogic() {
    }

    public static boolean hasSonicHair(PlayerEntity player) {
        return player != null && player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem;
    }

    public static Direction resolveGravityDirection(PlayerEntity player) {
        return Direction.DOWN;
    }

    public static float directionToRoll(Direction direction) {
        return switch (direction) {
            case EAST -> -90.0F;
            case WEST -> 90.0F;
            case UP -> 180.0F;
            default -> 0.0F;
        };
    }

    public static Quaternionf getCameraRotationQuaternion(Direction direction) {
        return switch (direction) {
            case EAST -> new Quaternionf().rotateZ((float) Math.toRadians(-90.0F));
            case WEST -> new Quaternionf().rotateZ((float) Math.toRadians(90.0F));
            case UP -> new Quaternionf().rotateZ((float) Math.toRadians(180.0F));
            case NORTH -> new Quaternionf().rotateX((float) Math.toRadians(90.0F));
            case SOUTH -> new Quaternionf().rotateX((float) Math.toRadians(-90.0F));
            default -> new Quaternionf();
        };
    }
}
