package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class StoryTriggerRuntime {
    private static boolean initialized = false;
    private static final Map<String, Set<UUID>> INSIDE = new HashMap<>();
    private static final Set<String> PENDING_CHAIN_ENABLE = new HashSet<>();

    private StoryTriggerRuntime() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(StoryTriggerRuntime::tick);
    }

    public static void resetRuntimeState() {
        INSIDE.clear();
        PENDING_CHAIN_ENABLE.clear();
    }

    private static void tick(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null) {
            return;
        }

        if (!CutsceneDirector.isPlaying() && !PENDING_CHAIN_ENABLE.isEmpty()) {
            StoryTriggerState state = StoryTriggerState.get(world);
            for (String triggerName : new HashSet<>(PENDING_CHAIN_ENABLE)) {
                StoryTrigger source = state.get(triggerName);
                if (source != null) {
                    enableOverlappingDisabledTriggers(world, source);
                }
                PENDING_CHAIN_ENABLE.remove(triggerName);
            }
        }

        for (StoryTrigger trigger : StoryTriggerState.get(world).all()) {
            if (!trigger.enabled() || trigger.mode() != StoryTriggerMode.AREA) {
                continue;
            }
            if (trigger.oneShot() && trigger.consumed()) {
                continue;
            }
            if (trigger.dialogName().isBlank() && !trigger.hasCommands()) {
                continue;
            }

            Set<UUID> previous = INSIDE.computeIfAbsent(trigger.name(), key -> new HashSet<>());
            Set<UUID> current = new HashSet<>();
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (!trigger.contains(player.getPos())) {
                    continue;
                }
                current.add(player.getUuid());
                if (previous.contains(player.getUuid())) {
                    continue;
                }

                StoryDebugState.debug(world, "Player " + player.getName().getString() + " entered trigger " + trigger.name());
                StoryAnimationRuntime.trigger(world, trigger.name());

                boolean commandsRan = executeTriggerCommands(server, player, trigger);
                boolean dialogStarted = false;
                if (!trigger.dialogName().isBlank()) {
                    if (CutsceneDirector.isPlaying()) {
                        StoryDebugState.debug(world, "Dialog skipped: another dialog is currently playing");
                    } else {
                        StoryDialogRuntime.PlayResult result = StoryDialogRuntime.playNamedDialog(world, trigger.dialogName());
                        StoryDebugState.debug(world, "Dialog result for trigger " + trigger.name() + ": " + result);
                        dialogStarted = result == StoryDialogRuntime.PlayResult.STARTED;
                    }
                }

                if (trigger.oneShot() && (commandsRan || dialogStarted)) {
                    trigger.setConsumed(true);
                    StoryTriggerState.get(world).put(trigger);
                    PENDING_CHAIN_ENABLE.add(trigger.name());
                }

                if (dialogStarted || (trigger.oneShot() && trigger.consumed())) {
                    break;
                }
            }
            previous.clear();
            previous.addAll(current);
        }
    }

    private static boolean executeTriggerCommands(MinecraftServer server, ServerPlayerEntity player, StoryTrigger trigger) {
        if (!trigger.hasCommands()) {
            return false;
        }
        boolean executedAny = false;
        ServerCommandSource source = player.getCommandSource().withLevel(4).withSilent();
        String[] commands = trigger.commands().split(";;");
        for (String raw : commands) {
            String command = raw.trim();
            if (command.isEmpty()) {
                continue;
            }
            if (command.startsWith("/")) {
                command = command.substring(1).trim();
            }
            if (command.isEmpty()) {
                continue;
            }
            try {
                server.getCommandManager().executeWithPrefix(source, command);
                executedAny = true;
            } catch (Exception ex) {
                StoryDebugState.debug(player.getServerWorld(), "Trigger command failed [" + trigger.name() + "]: " + command + " (" + ex.getMessage() + ")");
            }
        }
        return executedAny;
    }

    private static void enableOverlappingDisabledTriggers(ServerWorld world, StoryTrigger source) {
        StoryTriggerState state = StoryTriggerState.get(world);
        int enabledCount = 0;
        for (StoryTrigger candidate : state.all()) {
            if (candidate.name().equals(source.name())) {
                continue;
            }
            if (candidate.mode() != StoryTriggerMode.AREA) {
                continue;
            }
            if (candidate.enabled()) {
                continue;
            }
            if (candidate.dialogName().isBlank() && !candidate.hasCommands()) {
                continue;
            }
            if (!candidate.box().intersects(source.box())) {
                continue;
            }
            candidate.setEnabled(true);
            candidate.setConsumed(false);
            state.put(candidate);
            INSIDE.remove(candidate.name());
            enabledCount++;
        }
        if (enabledCount > 0) {
            StoryDebugState.debug(world, "Auto-enabled next triggers after " + source.name() + ": " + enabledCount);
        }
    }
}
