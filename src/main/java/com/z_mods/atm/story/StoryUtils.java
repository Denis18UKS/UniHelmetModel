package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class StoryUtils {

    public static final int COLOR_THANOS = 0x8e7cc3;
    public static final int COLOR_FRED = 0xf9cb9c;
    public static final int COLOR_ADMAN = 0xFFAA00;
    public static final int COLOR_RESIDENT = 0xAAAAAA;
    public static final int COLOR_GERTY = 0xFF55FF;
    public static final int COLOR_MARIO = 0xFF0000;
    public static final int COLOR_RICK = 0x00AAAA;
    public static final int COLOR_DOLL = 0xFF0000;

    public static void broadcast(ServerWorld world, String name, int colorHex, String message) {
        if (world == null || world.getServer() == null) return;

        Text formattedText = Text.literal("<" + name + "> ")
                .styled(style -> style.withColor(colorHex))
                .append(Text.literal(message).styled(style -> style.withColor(Formatting.WHITE)));

        for (ServerPlayerEntity player : world.getPlayers()) {
            player.sendMessage(formattedText, false);
        }
    }

    public static void teleportAll(ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        StoryTeleportRuntime.startWithFadeCoords(world, x, y, z, yaw, pitch);
    }

    public static void teleportAllImmediate(ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.teleport(world, x, y, z, yaw, pitch);
        }
    }

    public static void setTime(ServerWorld world, long time) {
        world.setTimeOfDay(time);
    }

    public static int colorForSpeakerName(String speaker) {
        String normalized = StoryTrigger.normalize(speaker);
        return switch (normalized) {
            case "фред", "fred" -> COLOR_FRED;
            case "рекламщик", "reklamshik", "adman" -> COLOR_ADMAN;
            case "житель", "resident" -> COLOR_RESIDENT;
            default -> 0xFFFFFF;
        };
    }
}
