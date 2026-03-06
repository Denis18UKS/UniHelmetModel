package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.OpenStoryTriggerNamePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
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
                openNameScreen(player, mode);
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
                openNameScreen(player, mode);
            }
            case ROUTE -> {
                String routeName = ACTIVE_ROUTES.get(player.getUuid());
                if (routeName == null) {
                    PENDING.put(player.getUuid(), PendingPlacement.routePoint(pos));
                    openNameScreen(player, mode);
                    return;
                }
                appendRoutePoint(player.getServerWorld(), routeName, pos);
                player.sendMessage(Text.literal("§a[StoryTrigger] Точка маршрута §f" + routeName + " §aдобавлена: §b" + pos.toShortString()), true);
            }
        }
    }

    public static void finishPlacement(ServerPlayerEntity player, String rawName) {
        String name = StoryTrigger.normalize(rawName);
        if (name.isEmpty()) {
            player.sendMessage(Text.literal("§c[StoryTrigger] Имя не может быть пустым"), true);
            return;
        }

        PendingPlacement pending = PENDING.remove(player.getUuid());
        if (pending == null) {
            player.sendMessage(Text.literal("§c[StoryTrigger] Нет ожидающей установки"), true);
            return;
        }

        ServerWorld world = player.getServerWorld();
        StoryTriggerState state = StoryTriggerState.get(world);
        switch (pending.mode) {
            case POINT -> {
                BlockPos point = pending.points.get(0);
                state.put(StoryTrigger.point(name, point));
                player.sendMessage(Text.literal("§a[StoryTrigger] Точка §f" + name + " §a= §b" + point.toShortString()), true);
            }
            case AREA -> {
                state.put(StoryTrigger.area(name, pending.points.get(0), pending.points.get(1)));
                player.sendMessage(Text.literal("§a[StoryTrigger] Область §f" + name + " §aсохранена"), true);
            }
            case ROUTE -> {
                StoryTrigger existing = state.get(name);
                if (existing != null && existing.mode() != StoryTriggerMode.ROUTE) {
                    player.sendMessage(Text.literal("§c[StoryTrigger] Имя уже занято не-маршрутом"), true);
                    return;
                }
                appendRoutePoint(world, name, pending.points.get(0));
                ACTIVE_ROUTES.put(player.getUuid(), name);
                player.sendMessage(Text.literal("§a[StoryTrigger] Маршрут §f" + name + " §aначат. Следующие клики добавят новые точки."), true);
            }
        }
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

    private static void openNameScreen(ServerPlayerEntity player, StoryTriggerMode mode) {
        ServerPlayNetworking.send(player, new OpenStoryTriggerNamePayload(mode.displayName(), ""));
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
