package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.OpenStoryTriggerEditorPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StoryTriggerPlacer {
    private static final Map<UUID, StoryTriggerMode> MODES = new HashMap<>();
    private static final Map<UUID, BlockPos> FIRST_POINTS = new HashMap<>();
    private static final Map<UUID, PendingPlacement> PENDING = new HashMap<>();

    private StoryTriggerPlacer() {
    }

    public static StoryTriggerMode getMode(ServerPlayerEntity player) {
        return MODES.getOrDefault(player.getUuid(), StoryTriggerMode.POINT);
    }

    public static StoryTriggerMode cycleMode(ServerPlayerEntity player) {
        clearPendingSelections(player);
        StoryTriggerMode next = getMode(player).next();
        MODES.put(player.getUuid(), next);
        player.sendMessage(Text.literal("§e[TriggerTool] Режим: §f" + next.displayName()), true);
        return next;
    }

    public static void clearPendingSelections(ServerPlayerEntity player) {
        FIRST_POINTS.remove(player.getUuid());
        PENDING.remove(player.getUuid());
    }

    public static void handleBlockUse(ServerPlayerEntity player, BlockPos pos) {
        StoryTriggerMode mode = getMode(player);
        switch (mode) {
            case POINT -> {
                PENDING.put(player.getUuid(), new PendingPlacement(mode, List.of(pos.toImmutable())));
                openEditorForPending(player, mode, pos.toShortString());
            }
            case AREA, ROUTE -> {
                BlockPos first = FIRST_POINTS.get(player.getUuid());
                if (first == null) {
                    FIRST_POINTS.put(player.getUuid(), pos.toImmutable());
                    String message = mode == StoryTriggerMode.AREA ? "Первая точка области" : "Старт маршрута";
                    player.sendMessage(Text.literal("§a[TriggerTool] " + message + ": §f" + pos.toShortString()), true);
                    return;
                }
                FIRST_POINTS.remove(player.getUuid());
                PENDING.put(player.getUuid(), new PendingPlacement(mode, List.of(first.toImmutable(), pos.toImmutable())));
                String summary = first.toShortString() + " -> " + pos.toShortString();
                openEditorForPending(player, mode, summary);
            }
        }
    }

    public static void openNearestEditor(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        StoryTrigger trigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .orElse(null);
        if (trigger == null || trigger.center().squaredDistanceTo(player.getPos()) > 64.0) {
            player.sendMessage(Text.literal("§c[TriggerTool] Рядом нет trigger для редактирования"), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void openEditorByName(ServerPlayerEntity player, String name) {
        StoryTrigger trigger = StoryTriggerState.get(player.getServerWorld()).get(name);
        if (trigger == null) {
            player.sendMessage(Text.literal("§c[TriggerTool] Не найден: " + name), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void saveEditor(ServerPlayerEntity player, String originalName, String newName,
                                  boolean visible, boolean enabled, boolean oneShot) {
        ServerWorld world = player.getServerWorld();
        StoryTriggerState triggerState = StoryTriggerState.get(world);
        StoryTrigger base = null;
        if (originalName != null && !originalName.isBlank()) {
            base = triggerState.get(originalName);
        }
        if (base == null) {
            PendingPlacement pending = PENDING.remove(player.getUuid());
            if (pending == null) {
                player.sendMessage(Text.literal("§c[TriggerTool] Нет данных для сохранения"), true);
                return;
            }
            base = createFromPending(newName, pending);
        }

        String normalizedName = StoryTrigger.normalize(newName);
        if (normalizedName.isBlank()) {
            player.sendMessage(Text.literal("§c[TriggerTool] Имя trigger не может быть пустым"), true);
            return;
        }

        StoryTrigger updated = base.withEditorFields(normalizedName, base.dialogName(), visible, enabled, oneShot);
        if (originalName != null && !originalName.isBlank() && !StoryTrigger.normalize(originalName).equals(normalizedName)) {
            triggerState.remove(originalName);
        }
        triggerState.put(updated);
        player.sendMessage(Text.literal("§a[TriggerTool] Сохранён: §f" + updated.name()), true);
    }

    private static StoryTrigger createFromPending(String name, PendingPlacement pending) {
        return switch (pending.mode) {
            case POINT -> StoryTrigger.point(name, pending.points.get(0));
            case AREA -> StoryTrigger.area(name, pending.points.get(0), pending.points.get(1));
            case ROUTE -> StoryTrigger.route(name, pending.points);
        };
    }

    private static void openEditorForPending(ServerPlayerEntity player, StoryTriggerMode mode, String positionSummary) {
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload("", "", mode.displayName(), positionSummary, true, true, false));
    }

    private static void openExistingEditor(ServerPlayerEntity player, StoryTrigger trigger) {
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload(
                trigger.name(),
                trigger.name(),
                trigger.mode().displayName(),
                trigger.positionSummary(),
                trigger.visible(),
                trigger.enabled(),
                trigger.oneShot()
        ));
    }

    private record PendingPlacement(StoryTriggerMode mode, List<BlockPos> points) {
    }
}
