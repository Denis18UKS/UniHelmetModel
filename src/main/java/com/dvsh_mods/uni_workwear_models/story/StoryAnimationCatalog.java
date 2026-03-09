package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.resource.Resource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StoryAnimationCatalog {
    private static final String UNIFIED_ANIMATIONS_PATH = "animations/entity/animations.animation.json";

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
            "zerkalo_razbilos",
            "angry_emote",
            "angry_pose",
            "arms_back",
            "checking_out",
            "clean_up_tears",
            "cry",
            "cute_emote",
            "dead_body",
            "eye_blink",
            "fall_down",
            "fall_down_idle",
            "fear_emote",
            "greetings",
            "hands_up",
            "head_shaking",
            "head_tilted",
            "injured_hold_pose",
            "injured_pose",
            "joy",
            "kung",
            "laugh",
            "lay_classic",
            "lay_leaning",
            "leg_beat",
            "look_down",
            "look_up",
            "looting",
            "lower_eyes",
            "mad_about_you",
            "military_salute",
            "misunderstanding",
            "negative",
            "offended",
            "pain_emote",
            "pickup",
            "pocket_search",
            "point_1",
            "question_emote",
            "reverence",
            "roll_eyes_emote",
            "sad_emote",
            "shoulder_rub",
            "shrugs",
            "sit",
            "sitting_chair",
            "sitting_ground",
            "sleep_emote",
            "smug_face_emote",
            "stab",
            "stand_upright",
            "surprise",
            "surprised_emote",
            "talk_pose",
            "test_onlyformulas",
            "think",
            "walk_only_legs",
            "wall_lay",
            "workout",
            "wounded_walk"
    );

    private static List<String> cachedCommon = List.of();
    private static List<String> cachedLinked = List.of();
    private static List<String> cachedPreviewEntities = List.of();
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

    public static List<String> previewEntityKeys(MinecraftServer server) {
        refreshCaches(server);
        return cachedPreviewEntities;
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

        List<String> all = parseAnimationKeys(server, UNIFIED_ANIMATIONS_PATH);
        cachedCommon = all.stream()
                .filter(key -> key.startsWith("animation.promoter."))
                .sorted()
                .collect(Collectors.toList());

        List<String> linked = all.stream()
                .filter(key -> !key.startsWith("animation.promoter."))
                .collect(Collectors.toCollection(ArrayList::new));
        // Promote selected storyteller animations into dialog editor list.
        List<String> promoter = cachedCommon.stream()
                .map(StoryAnimationCatalog::promoterAlias)
                .filter(alias -> !alias.isBlank())
                .filter(alias -> "give_flyer".equals(alias) || "hold_flyers".equals(alias))
                .collect(Collectors.toList());
        linked.addAll(promoter);
        // Hard guarantees for dialog editor list (even if resource parsing format changes).
        linked.add("reklamzhik_waves");
        linked.add("give_flyer");
        linked.add("hold_flyers");
        if (linked.isEmpty()) {
            // Keep the editor usable even if unified animation file is invalid/missing at runtime.
            linked = new ArrayList<>(ANIMATIONS);
        }
        if (!linked.contains("zerkalo_razbilos")) {
            linked.add("zerkalo_razbilos");
        }
        linked = linked.stream().distinct().collect(Collectors.toCollection(ArrayList::new));
        linked.sort(String::compareTo);
        cachedLinked = linked;

        cachedPreviewEntities = parsePreviewEntityKeys(server);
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

    private static List<String> parsePreviewEntityKeys(MinecraftServer server) {
        LinkedHashSet<String> values = new LinkedHashSet<>(ENTITY_OPTIONS);
        try {
            Map<Identifier, Resource> resources = server.getResourceManager().findResources(
                    "geo/entity",
                    id -> UniWorkwearModels.MOD_ID.equals(id.getNamespace()) && id.getPath().endsWith(".geo.json"));
            for (Identifier id : resources.keySet()) {
                String path = id.getPath();
                int slash = path.lastIndexOf('/');
                String fileName = slash >= 0 ? path.substring(slash + 1) : path;
                if (!fileName.endsWith(".geo.json")) {
                    continue;
                }
                String base = fileName.substring(0, fileName.length() - ".geo.json".length()).trim().toLowerCase();
                if (!base.isBlank()) {
                    values.add(base);
                }
            }
        } catch (Exception ignored) {
            // Fallback to static ENTITY_OPTIONS only.
        }
        return values.stream().sorted().collect(Collectors.toList());
    }

    private static String promoterAlias(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }
        String normalized = key.trim().toLowerCase();
        String prefix = "animation.promoter.";
        if (normalized.startsWith(prefix)) {
            return normalized.substring(prefix.length());
        }
        return normalized;
    }
}
