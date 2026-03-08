package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
            "breath",
            "zerkalo_razbilos"
    );
    private static List<String> cachedCommon = List.of();
    private static List<String> cachedLinked = List.of();
    private static long lastServerTick = -1L;

    private StoryAnimationCatalog() {
    }

    public static List<String> commonAnimationKeys(MinecraftServer server) {
        refreshCaches(server);
        return cachedCommon;
    }

    public static List<String> linkedAnimationKeys(MinecraftServer server) {
        refreshCaches(server);
        return cachedLinked;
    }

    public static List<String> allAnimationToggleKeys(MinecraftServer server) {
        refreshCaches(server);
        List<String> result = new ArrayList<>();
        for (String key : cachedCommon) {
            result.add("common:" + key);
        }
        for (String key : cachedLinked) {
            result.add("linked:" + key);
        }
        return result;
    }

    private static void refreshCaches(MinecraftServer server) {
        long tick = server.getTicks();
        if (tick == lastServerTick && (!cachedCommon.isEmpty() || !cachedLinked.isEmpty())) {
            return;
        }
        lastServerTick = tick;
        cachedCommon = parseAnimationKeys(server, "animations/entity/animations_list.animation.json");
        List<String> linked = new ArrayList<>(parseAnimationKeys(server, "animations/entity/rig_human.animation.json"));
        if (!linked.contains("zerkalo_razbilos")) {
            linked.add("zerkalo_razbilos");
        }
        linked.sort(String::compareTo);
        cachedLinked = linked;
    }

    private static List<String> parseAnimationKeys(MinecraftServer server, String path) {
        try {
            Identifier id = Identifier.of(UniWorkwearModels.MOD_ID, path);
            var resourceOpt = server.getResourceManager().getResource(id);
            if (resourceOpt.isEmpty()) {
                return List.of();
            }
            try (var stream = resourceOpt.get().getInputStream();
                 var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                JsonObject animations = root.has("animations") && root.get("animations").isJsonObject()
                        ? root.getAsJsonObject("animations")
                        : new JsonObject();
                return animations.entrySet().stream()
                        .map(java.util.Map.Entry::getKey)
                        .filter(key -> key != null && !key.isBlank())
                        .sorted()
                        .collect(Collectors.toList());
            }
        } catch (Exception ignored) {
            return List.of();
        }
    }
}
