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
        player.sendMessage(Text.literal("§e[TriggerTool] Mode: §f" + next.displayName()), true);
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
                    String message = mode == StoryTriggerMode.AREA ? "First area point" : "Route start point";
                    player.sendMessage(Text.literal("§a[TriggerTool] " + message + ": §f" + pos.toShortString()), true);
                    return;
                }
                FIRST_POINTS.remove(player.getUuid());
                PENDING.put(player.getUuid(), new PendingPlacement(mode, List.of(first.toImmutable(), pos.toImmutable())));
                openEditorForPending(player, mode, first.toShortString() + " -> " + pos.toShortString());
            }
        }
    }

    public static void openNearestEditor(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        StoryTrigger trigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .orElse(null);
        if (trigger == null || trigger.center().squaredDistanceTo(player.getPos()) > 64.0) {
            player.sendMessage(Text.literal("§c[TriggerTool] No nearby trigger"), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void openEditorByName(ServerPlayerEntity player, String name) {
        StoryTrigger trigger = StoryTriggerState.get(player.getServerWorld()).get(name);
        if (trigger == null) {
            player.sendMessage(Text.literal("§c[TriggerTool] Not found: " + name), true);
            return;
        }
        openExistingEditor(player, trigger);
    }

    public static void saveEditor(ServerPlayerEntity player, String originalName, String newName,
                                  boolean visible, boolean enabled, boolean oneShot,
                                  String commands,
                                  String anchorName, boolean deleteRequested) {
        ServerWorld world = player.getServerWorld();
        StoryTriggerState triggerState = StoryTriggerState.get(world);

        if (deleteRequested) {
            if (originalName == null || originalName.isBlank()) {
                player.sendMessage(Text.literal("§c[TriggerTool] Nothing to delete"), true);
                return;
            }
            boolean removed = triggerState.remove(originalName);
            player.sendMessage(Text.literal(removed ? "§a[TriggerTool] Deleted: §f" + originalName : "§c[TriggerTool] Not found: " + originalName), true);
            return;
        }

        StoryTrigger base = null;
        if (originalName != null && !originalName.isBlank()) {
            base = triggerState.get(originalName);
        }
        if (base == null) {
            PendingPlacement pending = PENDING.remove(player.getUuid());
            if (pending != null) {
                base = createFromPending(newName, pending);
            } else {
                StoryTrigger anchor = triggerState.get(anchorName);
                if (anchor != null) {
                    base = cloneGeometry(anchor, newName);
                } else {
                    player.sendMessage(Text.literal("§c[TriggerTool] No geometry source for save"), true);
                    return;
                }
            }
        }

        String normalizedName = StoryTrigger.normalize(newName);
        if (normalizedName.isBlank()) {
            player.sendMessage(Text.literal("§c[TriggerTool] Trigger name cannot be empty"), true);
            return;
        }

        StoryTrigger updated = base.withEditorFields(normalizedName, base.dialogName(), visible, enabled, oneShot, commands);
        if (originalName != null && !originalName.isBlank() && !StoryTrigger.normalize(originalName).equals(normalizedName)) {
            triggerState.remove(originalName);
        }
        triggerState.put(updated);
        player.sendMessage(Text.literal("§a[TriggerTool] Saved: §f" + updated.name()), true);
    }

    private static StoryTrigger createFromPending(String name, PendingPlacement pending) {
        return switch (pending.mode) {
            case POINT -> StoryTrigger.point(name, pending.points.get(0));
            case AREA -> StoryTrigger.area(name, pending.points.get(0), pending.points.get(1));
            case ROUTE -> StoryTrigger.route(name, pending.points);
        };
    }

    private static StoryTrigger cloneGeometry(StoryTrigger anchor, String name) {
        return switch (anchor.mode()) {
            case POINT -> StoryTrigger.point(name, anchor.min());
            case AREA -> StoryTrigger.area(name, anchor.min(), anchor.max());
            case ROUTE -> StoryTrigger.route(name, anchor.routePoints());
        };
    }

    private static void openEditorForPending(ServerPlayerEntity player, StoryTriggerMode mode, String positionSummary) {
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload(
                "", "", mode.name(), mode.displayName(), positionSummary, true, true, false,
                "", "", ""));
    }

    private static void openExistingEditor(ServerPlayerEntity player, StoryTrigger trigger) {
        TriggerGroups groups = collectGroups(player.getServerWorld(), trigger);
        ServerPlayNetworking.send(player, new OpenStoryTriggerEditorPayload(
                trigger.name(),
                trigger.name(),
                trigger.mode().name(),
                trigger.mode().displayName(),
                trigger.positionSummary(),
                trigger.visible(),
                trigger.enabled(),
                trigger.oneShot(),
                groups.point(),
                groups.area(),
                groups.route()
        ));
    }

    private static TriggerGroups collectGroups(ServerWorld world, StoryTrigger anchor) {
        List<StoryTrigger> point = new ArrayList<>();
        List<StoryTrigger> area = new ArrayList<>();
        List<StoryTrigger> route = new ArrayList<>();
        for (StoryTrigger trigger : StoryTriggerState.get(world).all()) {
            if (!isRelated(anchor, trigger)) continue;
            switch (trigger.mode()) {
                case POINT -> point.add(trigger);
                case AREA -> area.add(trigger);
                case ROUTE -> route.add(trigger);
            }
        }
        if (point.isEmpty() && anchor.mode() == StoryTriggerMode.POINT) point.add(anchor);
        if (area.isEmpty() && anchor.mode() == StoryTriggerMode.AREA) area.add(anchor);
        if (route.isEmpty() && anchor.mode() == StoryTriggerMode.ROUTE) route.add(anchor);
        return new TriggerGroups(serializeGroup(point), serializeGroup(area), serializeGroup(route));
    }

    private static boolean isRelated(StoryTrigger anchor, StoryTrigger candidate) {
        if (anchor.mode() == candidate.mode() && sameGeometry(anchor, candidate)) {
            return true;
        }
        return anchor.center().squaredDistanceTo(candidate.center()) <= 4.0;
    }

    private static boolean sameGeometry(StoryTrigger a, StoryTrigger b) {
        if (a.mode() != b.mode()) return false;
        if (a.mode() == StoryTriggerMode.ROUTE) {
            return a.routePoints().equals(b.routePoints());
        }
        return a.min().equals(b.min()) && a.max().equals(b.max());
    }

    private static String serializeGroup(List<StoryTrigger> group) {
        List<String> tokens = new ArrayList<>();
        for (StoryTrigger trigger : group.stream().sorted(Comparator.comparing(StoryTrigger::name)).toList()) {
            tokens.add(escape(trigger.name()) + "|" + escape(trigger.name()) + "|" +
                    (trigger.visible() ? "1" : "0") + "|" +
                    (trigger.enabled() ? "1" : "0") + "|" +
                    (trigger.oneShot() ? "1" : "0") + "|" +
                    escape(trigger.positionSummary()) + "|" +
                    escape(trigger.commands()));
        }
        return String.join(";;", tokens);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private record PendingPlacement(StoryTriggerMode mode, List<BlockPos> points) {
    }

    private record TriggerGroups(String point, String area, String route) {
    }
}
