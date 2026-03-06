package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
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
            if (trigger.dialogName().isBlank()) {
                continue;
            }

            Set<UUID> previous = INSIDE.computeIfAbsent(trigger.name(), key -> new HashSet<>());
            Set<UUID> current = new HashSet<>();
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (!trigger.contains(player.getPos())) {
                    continue;
                }
                current.add(player.getUuid());
                if (!previous.contains(player.getUuid())) {
                    StoryDebugState.debug(world, "Игрок " + player.getName().getString() + " вошёл в trigger " + trigger.name());
                    StoryAnimationRuntime.trigger(world, trigger.name());
                    if (CutsceneDirector.isPlaying()) {
                        StoryDebugState.debug(world, "Диалог не запущен: уже играет другой диалог");
                        continue;
                    }
                    StoryDialogRuntime.PlayResult result = StoryDialogRuntime.playNamedDialog(world, trigger.dialogName());
                    StoryDebugState.debug(world, "Результат запуска trigger " + trigger.name() + ": " + result);
                    if (result == StoryDialogRuntime.PlayResult.STARTED && trigger.oneShot()) {
                        trigger.setConsumed(true);
                        StoryTriggerState.get(world).put(trigger);
                        PENDING_CHAIN_ENABLE.add(trigger.name());
                    }
                    if (result == StoryDialogRuntime.PlayResult.STARTED) {
                        break;
                    }
                }
            }
            previous.clear();
            previous.addAll(current);
        }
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
            if (candidate.dialogName().isBlank()) {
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
            StoryDebugState.debug(world, "Автовключение next-trigger после " + source.name() + ": " + enabledCount);
        }
    }
}
