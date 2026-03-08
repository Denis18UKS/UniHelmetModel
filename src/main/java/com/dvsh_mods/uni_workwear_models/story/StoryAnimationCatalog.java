package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public final class StoryAnimationCatalog {
    public static final List<String> ENTITY_OPTIONS = List.of(
            "reklamshik_steve",
            "villager_generic",
            "fred",
            "resident",
            "uni",
            "fix"
    );

    public static final List<String> ANIMATIONS = List.of(
            "idle",
            "eyes",
            "walk",
            "run",
            "wave",
            "point_2",
            "talk_1",
            "talk_2",
            "happy_emote",
            "holding_head",
            "disguss",
            "work",
            "blink",
            "breath"
    );
    private static List<String> cachedCommon = List.of();
    private static long lastServerTick = -1L;

    private StoryAnimationCatalog() {
    }

    public static List<String> commonAnimationKeys(MinecraftServer server) {
        long tick = server.getTicks();
        if (tick == lastServerTick && !cachedCommon.isEmpty()) {
            return cachedCommon;
        }
        lastServerTick = tick;
        try {
            Identifier id = Identifier.of(UniWorkwearModels.MOD_ID, "animations/entity/animations_list.animation.json");
            var resourceOpt = server.getResourceManager().getResource(id);
            if (resourceOpt.isEmpty()) {
                cachedCommon = List.of();
                return cachedCommon;
            }
            try (var stream = resourceOpt.get().getInputStream();
                 var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                JsonObject animations = root.has("animations") && root.get("animations").isJsonObject()
                        ? root.getAsJsonObject("animations")
                        : new JsonObject();
                cachedCommon = animations.entrySet().stream()
                        .map(java.util.Map.Entry::getKey)
                        .filter(key -> key != null && !key.isBlank())
                        .sorted()
                        .collect(Collectors.toList());
                return cachedCommon;
            }
        } catch (Exception ignored) {
            cachedCommon = List.of();
            return cachedCommon;
        }
    }
}
