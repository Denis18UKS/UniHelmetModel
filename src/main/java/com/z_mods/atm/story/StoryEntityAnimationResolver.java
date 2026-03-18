package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.server.world.ServerWorld;

public final class StoryEntityAnimationResolver {
    private StoryEntityAnimationResolver() {
    }

    public record ResolvedAnimation(String source, String animation) {
    }

    public static String resolveForcedAnimation(ServerWorld world, String entityName) {
        return resolve(world, entityName).animation();
    }

    public static ResolvedAnimation resolve(ServerWorld world, String entityName) {
        var all = resolveAll(world, entityName);
        if (!all.isEmpty()) {
            return all.get(0);
        }
        return new ResolvedAnimation("linked", "");
    }

    public static java.util.List<ResolvedAnimation> resolveAll(ServerWorld world, String entityName) {
        StoryAppliedAnimationState state = StoryAppliedAnimationState.get(world);
        java.util.List<ResolvedAnimation> direct = state.byEntity(entityName).stream()
                .filter(binding -> isEnabled(world, binding.animationName()))
                .map(binding -> mapAnimation(entityName, binding.animationName()))
                .toList();
        if (!direct.isEmpty()) {
            return direct;
        }
        return state.byEntity("all_npc").stream()
                .filter(binding -> isEnabled(world, binding.animationName()))
                .map(binding -> mapAnimation(entityName, binding.animationName()))
                .toList();
    }

    private static boolean isEnabled(ServerWorld world, String animationName) {
        String raw = StoryTrigger.normalize(animationName);
        if (raw.isBlank()) {
            return true;
        }
        StoryAnimationToggleState state = StoryAnimationToggleState.get(world);
        if (raw.startsWith("common:") || raw.startsWith("linked:")) {
            return state.isEnabled(raw);
        }
        return state.isEnabled("linked:" + raw) && state.isEnabled(raw);
    }

    public static ResolvedAnimation mapAnimation(String entityName, String animationName) {
        String entity = StoryTrigger.normalize(entityName);
        String animation = StoryTrigger.normalize(animationName);
        if (animation.startsWith("common:")) {
            String resolved = animation.substring("common:".length());
            return new ResolvedAnimation("common", resolved);
        }
        if (animation.startsWith("linked:")) {
            animation = animation.substring("linked:".length());
        }

        String resolved = switch (animation) {
            case "", "-", "idle" -> "";
            case "reklamzhik_waves" -> "wave";
            case "blink" -> "eye_blink";
            case "zerkalo_razbilos" -> "animation.unknown.new";
            default -> animation;
        };
        return new ResolvedAnimation("linked", resolved);
    }
}
