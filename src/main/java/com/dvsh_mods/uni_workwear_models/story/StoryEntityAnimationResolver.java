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
        return StoryAppliedAnimationState.get(world).byEntity(entityName).stream()
                .filter(binding -> isEnabled(world, binding.animationName()))
                .findFirst()
                .map(binding -> mapAnimation(entityName, binding.animationName()))
                .orElse(new ResolvedAnimation("linked", ""));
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

        if ("reklamshik_steve".equals(entity)) {
            String resolved = switch (animation) {
                case "", "-", "idle" -> "";
                case "wave", "talk_1", "talk_2", "happy_emote", "point_2", "work" -> "reklamzhik_waves";
                default -> "reklamzhik_waves";
            };
            return new ResolvedAnimation("linked", resolved);
        }

        return new ResolvedAnimation("linked", "");
    }
}
