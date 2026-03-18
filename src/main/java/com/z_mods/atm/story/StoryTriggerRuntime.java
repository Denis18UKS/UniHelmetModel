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
    }

    private static void tick(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null) {
            return;
        }

        for (StoryTrigger trigger : StoryTriggerState.get(world).all()) {
            if (!trigger.enabled() || trigger.mode() != StoryTriggerMode.AREA) {
                continue;
            }
            if (!VillageSalonStoryController.isTriggerAllowed(trigger.name())) {
                continue;
            }
            if (trigger.oneShot() && trigger.consumed()) {
                continue;
            }
            StoryDialogPhaseState phaseState = StoryDialogPhaseState.get(world);
            String phaseDialogName = phaseState.dialogForTrigger(phaseState.activePhase(), trigger.name());
            String effectiveDialogName = phaseDialogName.isBlank() ? trigger.dialogName() : phaseDialogName;
            if (effectiveDialogName.isBlank() && !trigger.hasCommands()) {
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
                if (!effectiveDialogName.isBlank()) {
                    if (CutsceneDirector.isPlaying()) {
                        StoryDebugState.debug(world, "Dialog skipped: another dialog is currently playing");
                    } else {
                        StoryDialogRuntime.PlayResult result = StoryDialogRuntime.playNamedDialog(world, effectiveDialogName);
                        StoryDebugState.debug(world, "Dialog result for trigger " + trigger.name() + ": " + result);
                        dialogStarted = result == StoryDialogRuntime.PlayResult.STARTED;
                    }
                }

                if (trigger.oneShot() && (commandsRan || dialogStarted)) {
                    trigger.setConsumed(true);
                    StoryTriggerState.get(world).put(trigger);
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
}
