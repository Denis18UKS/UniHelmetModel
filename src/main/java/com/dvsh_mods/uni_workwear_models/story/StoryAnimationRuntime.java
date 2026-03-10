package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class StoryAnimationRuntime {
    private static final List<PendingAnimation> PENDING = new ArrayList<>();

    private StoryAnimationRuntime() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<PendingAnimation> iterator = PENDING.iterator();
            while (iterator.hasNext()) {
                PendingAnimation pending = iterator.next();
                ServerWorld world = server.getWorld(pending.worldKey());
                if (world == null) {
                    iterator.remove();
                    continue;
                }
                if (world.getTime() < pending.fireAtTick()) {
                    continue;
                }
                applySavedGroup(world, pending.binding().groupName());
                StoryDebugState.debug(world, "Animation binding fired: " + pending.binding().name()
                        + " targetEntity=" + pending.binding().targetEntity()
                        + " animation=" + pending.binding().animationName()
                        + " delay=" + pending.binding().delaySeconds() + "s");
                iterator.remove();
            }
        });
    }

    public static void trigger(ServerWorld world, String triggerName) {
        for (StoryAnimationBinding binding : StoryAnimationBindingState.get(world).byTrigger(triggerName)) {
            if (!binding.enabled()) {
                continue;
            }
            if (binding.delaySeconds() <= 0) {
                applySavedGroup(world, binding.groupName());
                StoryDebugState.debug(world, "Animation binding fired: " + binding.name()
                        + " targetEntity=" + binding.targetEntity()
                        + " animation=" + binding.animationName()
                        + " delay=0s");
                continue;
            }
            PENDING.removeIf(pending -> pending.binding().name().equals(binding.name())
                    && Objects.equals(pending.worldKey(), world.getRegistryKey()));
            PENDING.add(new PendingAnimation(world.getRegistryKey(), world.getTime() + (binding.delaySeconds() * 20L), binding));
            StoryDebugState.debug(world, "Animation binding scheduled: " + binding.name()
                    + " targetEntity=" + binding.targetEntity()
                    + " animation=" + binding.animationName()
                    + " delay=" + binding.delaySeconds() + "s");
        }
    }

    public static void applySavedGroup(ServerWorld world, String groupName) {
        String normalizedGroup = StoryTrigger.normalize(groupName);
        if (normalizedGroup.isBlank()) {
            return;
        }

        if (normalizedGroup.startsWith("common:")) {
            String commonAnimation = normalizedGroup.substring("common:".length());
            applyCommonAnimation(world, commonAnimation);
            StoryDebugState.debug(world, "Common animation applied: " + commonAnimation);
            return;
        }

        if (normalizedGroup.startsWith("linked:")) {
            normalizedGroup = normalizedGroup.substring("linked:".length());
        }
        final String appliedGroup = normalizedGroup;

        var bindings = StoryAnimationBindingState.get(world).byGroup(appliedGroup);
        if (bindings.isEmpty()) {
            return;
        }

        StoryAppliedAnimationState appliedState = StoryAppliedAnimationState.get(world);
        bindings.stream()
                .filter(binding -> binding.enabled() && isAnimationEnabled(world, binding.animationName()))
                .collect(java.util.stream.Collectors.groupingBy(StoryAnimationBinding::targetEntity))
                .forEach((entityName, entityBindings) -> {
                    List<StoryAnimationBinding> applied = entityBindings.stream()
                            .map(binding -> new StoryAnimationBinding(
                                    "applied_" + appliedGroup + "_" + entityName + "_" + binding.animationName(),
                                    appliedGroup,
                                    binding.triggerName(),
                                    binding.targetEntity(),
                                    binding.animationName(),
                                    true,
                                    binding.delaySeconds(),
                                    binding.command()))
                            .toList();
                    if (!applied.isEmpty()) {
                        appliedState.replaceForEntity(entityName, applied);
                    }
                });
        for (StoryAnimationBinding binding : bindings) {
            if (binding.enabled() && isAnimationEnabled(world, binding.animationName())) {
                executeBindingCommand(world, binding);
            }
        }

        StoryDebugState.debug(world, "Animation group applied: " + appliedGroup);
    }

    public static void applyDialogAnimation(ServerWorld world, String animationName) {
        String normalizedValue = StoryTrigger.normalize(animationName);
        if (normalizedValue.isBlank() || "-".equals(normalizedValue)) {
            return;
        }
        applyDirectAnimation(world, normalizedValue);
        StoryDebugState.debug(world, "Dialog animation applied: " + normalizedValue);
    }

    public static void previewEntityAnimation(ServerWorld world, String entityName, String animationName) {
        String selectedEntity = StoryTrigger.normalize(entityName);
        if (selectedEntity.isBlank() || "-".equals(selectedEntity)) {
            return;
        }

        StoryAppliedAnimationState appliedState = StoryAppliedAnimationState.get(world);
        List<String> targets = resolvePreviewTargets(selectedEntity);
        String normalizedAnimation = StoryTrigger.normalize(animationName);
        for (String target : targets) {
            if (normalizedAnimation.isBlank() || "-".equals(normalizedAnimation)) {
                appliedState.replaceForEntity(target, List.of());
                continue;
            }
            if (!isAnimationEnabled(world, normalizedAnimation)) {
                continue;
            }
            StoryAnimationBinding binding = new StoryAnimationBinding(
                    "dialog_preview_" + target + "_" + normalizedAnimation,
                    "dialog_preview",
                    "-",
                    target,
                    normalizedAnimation,
                    true,
                    0,
                    "");
            appliedState.replaceForEntity(target, List.of(binding));
        }
    }

    private static void applyCommonAnimation(ServerWorld world, String animationName) {
        String animation = StoryTrigger.normalize(animationName);
        if (animation.isBlank()) {
            return;
        }
        if (!StoryAnimationToggleState.get(world).isEnabled("common:" + animation)) {
            return;
        }
        StoryAppliedAnimationState appliedState = StoryAppliedAnimationState.get(world);
        for (String entityName : StoryAnimationCatalog.previewEntityKeys(world.getServer())) {
            StoryAnimationBinding binding = new StoryAnimationBinding(
                    "applied_common_" + entityName + "_" + animation,
                    "common",
                    "-",
                    entityName,
                    "common:" + animation,
                    true,
                    0,
                    "");
            appliedState.replaceForEntity(entityName, List.of(binding));
        }
    }

    private static void applyDirectAnimation(ServerWorld world, String animationName) {
        String animation = StoryTrigger.normalize(animationName);
        if (animation.isBlank()) {
            return;
        }
        if (!isAnimationEnabled(world, animation)) {
            return;
        }
        StoryAppliedAnimationState appliedState = StoryAppliedAnimationState.get(world);
        for (String entityName : StoryAnimationCatalog.previewEntityKeys(world.getServer())) {
            StoryAnimationBinding binding = new StoryAnimationBinding(
                    "applied_direct_" + entityName + "_" + animation,
                    "direct",
                    "-",
                    entityName,
                    animation,
                    true,
                    0,
                    "");
            appliedState.replaceForEntity(entityName, List.of(binding));
        }
    }

    private static boolean isAnimationEnabled(ServerWorld world, String animationName) {
        String raw = StoryTrigger.normalize(animationName);
        if (raw.isBlank()) {
            return true;
        }
        StoryAnimationToggleState state = StoryAnimationToggleState.get(world);
        if (raw.startsWith("common:") || raw.startsWith("linked:")) {
            String plain = raw.substring(raw.indexOf(':') + 1);
            return state.isEnabled(raw) && state.isEnabled(plain);
        }
        return state.isEnabled(raw) && state.isEnabled("linked:" + raw);
    }

    private static List<String> resolvePreviewTargets(String selectedEntity) {
        if ("story_steve".equals(selectedEntity)) {
            return List.of("reklamshik_steve", "sqgame_circle", "sqgame_square", "sqgame_triangle");
        }
        if ("akuma".equals(selectedEntity)) {
            return List.of("akyma");
        }
        LinkedHashSet<String> result = new LinkedHashSet<>();
        result.add(selectedEntity);
        return new ArrayList<>(result);
    }

    private record PendingAnimation(RegistryKey<World> worldKey, long fireAtTick, StoryAnimationBinding binding) {
    }

    private static void executeBindingCommand(ServerWorld world, StoryAnimationBinding binding) {
        String raw = binding.command();
        if (raw == null || raw.isBlank()) {
            return;
        }
        ServerCommandSource source = world.getServer().getCommandSource().withWorld(world).withLevel(4).withSilent();
        String[] commands = raw.split(";;");
        for (String token : commands) {
            String command = token.trim();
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
                world.getServer().getCommandManager().executeWithPrefix(source, command);
            } catch (Exception ex) {
                StoryDebugState.debug(world, "Animation command failed [" + binding.name() + "]: " + command + " (" + ex.getMessage() + ")");
            }
        }
    }
}
