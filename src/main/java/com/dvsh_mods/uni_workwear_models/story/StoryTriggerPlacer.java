package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.OpenStoryTriggerEditorPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StoryTriggerPlacer {
    private static final Map<UUID, StoryTriggerMode> MODES = new HashMap<>();
    private static final Map<UUID, BlockPos> AREA_FIRST = new HashMap<>();
    private static final Map<UUID, PendingPlacement> PENDING = new HashMap<>();
    private static final Map<UUID, String> ACTIVE_ROUTES = new HashMap<>();

    private StoryTriggerPlacer() {
    }

    public static StoryTriggerMode getMode(ServerPlayerEntity player) {
        return MODES.getOrDefault(player.getUuid(), StoryTriggerMode.POINT);
    }

    public static StoryTriggerMode cycleMode(ServerPlayerEntity player) {
        clearPendingSelections(player);
        StoryTriggerMode next = getMode(player).next();
        MODES.put(player.getUuid(), next);
        player.sendMessage(Text.literal("§e[StoryTrigger] Режим: §f" + next.displayName()), true);
        return next;
    }

    public static void clearPendingSelections(ServerPlayerEntity player) {
        AREA_FIRST.remove(player.getUuid());
        PENDING.remove(player.getUuid());
    }

    public static void finishActiveRoute(ServerPlayerEntity player) {
        String routeName = ACTIVE_ROUTES.remove(player.getUuid());
        if (routeName != null) {
            player.sendMessage(Text.literal("§e[StoryTrigger] Маршрут §f" + routeName + " §eзавершён"), true);
        }
    }

    public static void handleBlockUse(ServerPlayerEntity player, BlockPos pos) {
        StoryTriggerMode mode = getMode(player);
        switch (mode) {
            case POINT -> {
                PENDING.put(player.getUuid(), PendingPlacement.point(pos));
                openEditorForPending(player, mode, pos.toShortString());
            }
            case AREA -> {
                BlockPos first = AREA_FIRST.get(player.getUuid());
                if (first == null) {
                    AREA_FIRST.put(player.getUuid(), pos.toImmutable());
                    player.sendMessage(Text.literal("§a[StoryTrigger] Первая точка области: §f" + pos.toShortString()), true);
                    return;
                }
                AREA_FIRST.remove(player.getUuid());
                PENDING.put(player.getUuid(), PendingPlacement.area(first, pos));
                openEditorForPending(player, mode, first.toShortString() + " -> " + pos.toShortString());
            }
            case ROUTE -> {
                String routeName = ACTIVE_ROUTES.get(player.getUuid());
                if (routeName == null) {
                    PENDING.put(player.getUuid(), PendingPlacement.routePoint(pos));
                    openEditorForPending(player, mode, "points=1");
                    return;
                }
                appendRoutePoint(player.getServerWorld(), routeName, pos);
                player.sendMessage(Text.literal("§a[StoryTrigger] Точка маршрута §f" + routeName + " §aдобавлена: §b" + pos.toShortString()), true);
            }
        }
    }

    public static void openNearestEditor(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        StoryTrigger trigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .orElse(null);
        if (trigger == null || trigger.center().squaredDistanceTo(player.getPos()) > 64.0) {
            player.sendMessage(Text.literal("§c[StoryTrigger] Рядом нет trigger для редактирования"), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void openEditorByName(ServerPlayerEntity player, String name) {
        StoryTrigger trigger = StoryTriggerState.get(player.getServerWorld()).get(name);
        if (trigger == null) {
            player.sendMessage(Text.literal("§c[StoryTrigger] Не найден: " + name), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void saveEditor(ServerPlayerEntity player, String originalName, String newName, String dialogName, String dialogScript,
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
                player.sendMessage(Text.literal("§c[StoryTrigger] Нет данных для сохранения"), true);
                return;
            }
            base = createFromPending(newName, pending);
        }

        String normalizedName = StoryTrigger.normalize(newName);
        if (normalizedName.isBlank()) {
            player.sendMessage(Text.literal("§c[StoryTrigger] Имя trigger не может быть пустым"), true);
            return;
        }

        StoryTrigger updated = base.withEditorFields(normalizedName, dialogName, visible, enabled, oneShot);
        if (originalName != null && !originalName.isBlank() && !StoryTrigger.normalize(originalName).equals(normalizedName)) {
            triggerState.remove(originalName);
        }
        triggerState.put(updated);

        if (!dialogName.isBlank() || !dialogScript.isBlank()) {
            String finalDialogName = StoryTrigger.normalize(dialogName.isBlank() ? normalizedName + "_dialog" : dialogName);
            updated.setDialogName(finalDialogName);
            triggerState.put(updated);
            StoryDialogState.get(world).put(new StoryDialog(finalDialogName, dialogScript));
        }

        player.sendMessage(Text.literal("§a[StoryTrigger] Сохранён: §f" + updated.name()), true);
    }

    private static StoryTrigger createFromPending(String name, PendingPlacement pending) {
        return switch (pending.mode) {
            case POINT -> StoryTrigger.point(name, pending.points.get(0));
            case AREA -> StoryTrigger.area(name, pending.points.get(0), pending.points.get(1));
            case ROUTE -> StoryTrigger.route(name, pending.points);
        };
    }

    private static void appendRoutePoint(ServerWorld world, String name, BlockPos pos) {
        StoryTriggerState state = StoryTriggerState.get(world);
        StoryTrigger existing = state.get(name);
        List<BlockPos> points = new ArrayList<>();
        if (existing != null && existing.mode() == StoryTriggerMode.ROUTE) {
            points.addAll(existing.routePoints());
        }
        points.add(pos.toImmutable());
        state.put(StoryTrigger.route(name, points));
    }

    private static void openEditorForPending(ServerPlayerEntity player, StoryTriggerMode mode, String positionSummary) {
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload(
                "",
                "",
                mode.displayName(),
                positionSummary,
                "",
                "",
                true,
                true,
                false
        ));
    }

    private static void openExistingEditor(ServerPlayerEntity player, StoryTrigger trigger) {
        StoryDialog dialog = trigger.dialogName().isBlank() ? null : StoryDialogState.get(player.getServerWorld()).get(trigger.dialogName());
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload(
                trigger.name(),
                trigger.name(),
                trigger.mode().displayName(),
                trigger.positionSummary(),
                trigger.dialogName(),
                dialog == null ? "" : dialog.script(),
                trigger.visible(),
                trigger.enabled(),
                trigger.oneShot()
        ));
    }

    private record PendingPlacement(StoryTriggerMode mode, List<BlockPos> points) {
        private static PendingPlacement point(BlockPos pos) {
            return new PendingPlacement(StoryTriggerMode.POINT, List.of(pos.toImmutable()));
        }

        private static PendingPlacement area(BlockPos first, BlockPos second) {
            return new PendingPlacement(StoryTriggerMode.AREA, List.of(first.toImmutable(), second.toImmutable()));
        }

        private static PendingPlacement routePoint(BlockPos pos) {
            return new PendingPlacement(StoryTriggerMode.ROUTE, List.of(pos.toImmutable()));
        }
    }
}
