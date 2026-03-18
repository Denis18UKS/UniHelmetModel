package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.ShowStartGameScreenPayload;
import com.dvsh_mods.uni_workwear_models.network.StartOverlayChatPayload;
import com.dvsh_mods.uni_workwear_models.network.StartTransitionPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class StartGameSequenceController {
    private static boolean initialized = false;
    private static boolean countdownActive = false;
    private static int countdownValue = 3;
    private static int ticksUntilNext = 0;
    private static final int START_TRANSITION_TOTAL_TICKS = 100;

    private static final String START_MARKER = "start_lobby";
    private static final String VILLAGE_MARKER = "village_spawn";

    // Default points provided by user.
    private static final double START_X = 102.26D;
    private static final double START_Y = -63.00D;
    private static final double START_Z = -107.50D;
    private static final float START_YAW = 87.75F;
    private static final float START_PITCH = -0.45F;

    private static final double VILLAGE_X = 8.63D;
    private static final double VILLAGE_Y = -40.06D;
    private static final double VILLAGE_Z = 122.77D;
    private static final float VILLAGE_YAW = 270.15F;
    private static final float VILLAGE_PITCH = 6.75F;

    private StartGameSequenceController() {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(StartGameSequenceController::onTick);
    }

    public static void openStartScreen(ServerWorld world) {
        countdownActive = false;
        teleportAllToStart(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, new ShowStartGameScreenPayload("Начать игру", "создали игру Fable Unity"));
        }
    }

    public static void onStartButtonPressed(MinecraftServer server) {
        if (countdownActive) return;
        ServerWorld world = server.getOverworld();
        if (world == null) return;
        countdownActive = true;
        countdownValue = 3;
        ticksUntilNext = 0;
        VillageSalonStoryController.onStartPressed(world);

        // Start smooth fade immediately with countdown.
        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, new StartTransitionPayload(START_TRANSITION_TOTAL_TICKS, false, true));
        }
    }

    private static void onTick(MinecraftServer server) {
        if (!countdownActive) return;
        ServerWorld world = server.getOverworld();
        if (world == null) return;

        if (ticksUntilNext > 0) {
            ticksUntilNext--;
            return;
        }

        if (countdownValue > 0) {
            broadcast(world, "§e" + countdownValue + "...");
            countdownValue--;
            ticksUntilNext = 20;
            return;
        }

        // Clear chat exactly at teleport moment.
        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, new StartTransitionPayload(0, true, true));
        }
        teleportAllToVillage(world);
        countdownActive = false;
    }

    private static void teleportAllToStart(ServerWorld world) {
        BlockPos marker = StoryMarkerState.get(world).getMarker(START_MARKER);
        if (marker != null) {
            StoryUtils.teleportAll(world, marker.getX() + 0.5, marker.getY(), marker.getZ() + 0.5, START_YAW, START_PITCH);
            return;
        }
        StoryUtils.teleportAll(world, START_X, START_Y, START_Z, START_YAW, START_PITCH);
    }

    private static void teleportAllToVillage(ServerWorld world) {
        BlockPos marker = StoryMarkerState.get(world).getMarker(VILLAGE_MARKER);
        if (marker != null) {
            StoryUtils.teleportAll(world, marker.getX() + 0.5, marker.getY(), marker.getZ() + 0.5, VILLAGE_YAW, VILLAGE_PITCH);
            return;
        }
        StoryUtils.teleportAll(world, VILLAGE_X, VILLAGE_Y, VILLAGE_Z, VILLAGE_YAW, VILLAGE_PITCH);
    }

    private static void broadcast(ServerWorld world, String message) {
        Text text = Text.literal(message);
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.sendMessage(text, false);
            ServerPlayNetworking.send(player, new StartOverlayChatPayload(message, 0xFFFFFF, 40));
        }
    }
}
