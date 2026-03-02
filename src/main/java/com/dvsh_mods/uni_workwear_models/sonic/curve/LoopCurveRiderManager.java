package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LoopCurveRiderManager {
    private static final Map<UUID, LoopCurveRider> RIDERS = new HashMap<>();

    public static void startRiding(PlayerEntity player, LoopCurve curve) {
        RIDERS.put(player.getUuid(), new LoopCurveRider(curve));
    }

    public static boolean isRiding(PlayerEntity player) {
        LoopCurveRider rider = RIDERS.get(player.getUuid());
        return rider != null && rider.isActive();
    }

    public static void tick(PlayerEntity player) {
        LoopCurveRider rider = RIDERS.get(player.getUuid());
        if (rider != null) {
            if (rider.isActive()) {
                rider.tick(player);
            } else {
                RIDERS.remove(player.getUuid());
            }
        }
    }

    public static void stopRiding(PlayerEntity player) {
        RIDERS.remove(player.getUuid());
    }

    public static LoopCurveRider getRider(PlayerEntity player) {
        return RIDERS.get(player.getUuid());
    }
}
