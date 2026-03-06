package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.server.world.ServerWorld;

public final class StoryEntityAnimationResolver {
    private StoryEntityAnimationResolver() {
    }

    public static String resolveForcedAnimation(ServerWorld world, String entityName) {
        return StoryAppliedAnimationState.get(world).byEntity(entityName).stream()
                .findFirst()
                .map(binding -> mapAnimation(entityName, binding.animationName()))
                .orElse("");
    }

    public static String mapAnimation(String entityName, String animationName) {
        String entity = StoryTrigger.normalize(entityName);
        String animation = StoryTrigger.normalize(animationName);

        if ("reklamshik_steve".equals(entity)) {
            return switch (animation) {
                case "", "-", "idle" -> "";
                case "wave", "talk_1", "talk_2", "happy_emote", "point_2", "work" -> "reklamzhik_waves";
                default -> "reklamzhik_waves";
            };
        }

        return "";
    }
}
