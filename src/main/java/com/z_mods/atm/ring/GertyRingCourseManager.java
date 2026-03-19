package com.z_mods.atm.ring;

import com.z_mods.atm.network.RingCourseStatePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class GertyRingCourseManager {
    private static boolean active;

    private GertyRingCourseManager() {
    }

    public static void init() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void setActive(MinecraftServer server, boolean value) {
        active = value;
        if (server == null) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(player, new RingCourseStatePayload(active, 0, 0));
        }
    }
}
