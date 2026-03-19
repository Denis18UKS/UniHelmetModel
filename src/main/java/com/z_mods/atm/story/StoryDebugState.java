package com.z_mods.atm.story;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class StoryDebugState {
    private static boolean triggerDebugEnabled = false;

    private StoryDebugState() {
    }

    public static boolean triggerDebugEnabled() {
        return triggerDebugEnabled;
    }

    public static void setTriggerDebugEnabled(boolean enabled) {
        triggerDebugEnabled = enabled;
    }

    public static void debug(ServerWorld world, String message) {
        if (!triggerDebugEnabled || world == null) {
            return;
        }
        Text text = Text.literal("В§8[TriggerDebug] В§f" + message);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.hasPermissionLevel(2)) {
                player.sendMessage(text, false);
            }
        }
    }
}
