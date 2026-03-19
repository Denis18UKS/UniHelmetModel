package com.z_mods.atm.story;

import com.z_mods.atm.network.OpenStoryAnimationEditorPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class StoryAnimationEditorManager {
    private StoryAnimationEditorManager() {
    }

    public static void open(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        refreshTriggerNames(world);
        List<String> entityOptions = buildEntityOptions(world);
        List<String> animationOptions = buildAnimationOptions(world);
        String nearestTrigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .map(StoryTrigger::name)
                .orElse("-");

        Collection<StoryAnimationBinding> sameTrigger = StoryAnimationBindingState.get(world).all().stream()
                .filter(binding -> binding.triggerName().equals(nearestTrigger))
                .collect(Collectors.toList());

        String groupName = sameTrigger.stream().findFirst().map(StoryAnimationBinding::groupName).orElse("");
        String serializedRows = serializeBindings(
                groupName.isBlank() ? sameTrigger : StoryAnimationBindingState.get(world).byGroup(groupName),
                world,
                entityOptions,
                animationOptions);
        String groupEntries = serializeGroupEntries(world, groupName);
        String options = StoryTriggerState.get(world).all().stream()
                .map(StoryTrigger::name)
                .collect(Collectors.joining("|"));
        String animationToggleEntries = serializeAnimationToggleEntries(world);
        String entityOptionsRaw = String.join("|", entityOptions);
        String animationOptionsRaw = String.join("|", animationOptions);

        ServerPlayNetworking.send(player, new OpenStoryAnimationEditorPayload(
                groupName,
                serializedRows,
                options,
                groupEntries,
                animationToggleEntries,
                entityOptionsRaw,
                animationOptionsRaw));
    }

    public static boolean save(ServerPlayerEntity player, String groupName, String serializedRows) {
        if (groupName == null || groupName.isBlank()) {
            player.sendMessage(Text.literal("В§c[AnimationTool] РРјСЏ РЅР°Р±РѕСЂР° РЅРµ РјРѕР¶РµС‚ Р±С‹С‚СЊ РїСѓСЃС‚С‹Рј"), true);
            return false;
        }

        refreshTriggerNames(player.getServerWorld());
        List<String> entityOptions = buildEntityOptions(player.getServerWorld());
        List<String> animationOptions = buildAnimationOptions(player.getServerWorld());
        List<RowData> rows = deserializeRows(serializedRows, entityOptions, animationOptions);
        if (rows.isEmpty()) {
            player.sendMessage(Text.literal("В§c[AnimationTool] РќСѓР¶РЅР° С…РѕС‚СЏ Р±С‹ РѕРґРЅР° СЃРІСЏР·СЊ"), true);
            return false;
        }

        StoryAnimationBindingState state = StoryAnimationBindingState.get(player.getServerWorld());
        state.removeByGroup(groupName);
        for (int i = 0; i < rows.size(); i++) {
            RowData row = rows.get(i);
            state.put(new StoryAnimationBinding(
                    groupName + "_" + i,
                    groupName,
                    row.triggerName,
                    row.targetEntity,
                    row.animationName,
                    row.enabled,
                    row.delaySeconds,
                    row.command
            ));
        }
        player.sendMessage(Text.literal("В§a[AnimationTool] РќР°Р±РѕСЂ СЃРѕС…СЂР°РЅС‘РЅ: В§f" + groupName), true);
        return true;
    }

    public static void applySavedGroup(ServerPlayerEntity player, String groupName) {
        if (groupName == null || groupName.isBlank()) {
            player.sendMessage(Text.literal("В§c[AnimationTool] РЎРЅР°С‡Р°Р»Р° СЃРѕС…СЂР°РЅРё РЅР°Р±РѕСЂ"), true);
            return;
        }

        ServerWorld world = player.getServerWorld();
        Collection<StoryAnimationBinding> bindings = StoryAnimationBindingState.get(world).byGroup(groupName);
        if (bindings.isEmpty()) {
            player.sendMessage(Text.literal("В§c[AnimationTool] РќРµС‡РµРіРѕ РїСЂРёРјРµРЅСЏС‚СЊ: РЅР°Р±РѕСЂ РїСѓСЃС‚"), true);
            return;
        }
        StoryAnimationRuntime.applySavedGroup(world, groupName);
        player.sendMessage(Text.literal("В§a[AnimationTool] РџСЂРёРјРµРЅРµРЅРѕ: В§f" + groupName), true);
    }

    public static void saveAnimationToggles(ServerPlayerEntity player, String serializedToggles) {
        ServerWorld world = player.getServerWorld();
        StoryAnimationToggleState state = StoryAnimationToggleState.get(world);
        for (ToggleData toggle : deserializeAnimationToggleRows(serializedToggles)) {
            state.setEnabled(toggle.animationKey, toggle.enabled);
        }
        player.sendMessage(Text.literal("В§a[AnimationTool] РџРµСЂРµРєР»СЋС‡Р°С‚РµР»Рё Р°РЅРёРјР°С†РёР№ СЃРѕС…СЂР°РЅРµРЅС‹"), true);
    }

    private static String serializeBindings(Collection<StoryAnimationBinding> bindings, ServerWorld world,
                                            List<String> entityOptions, List<String> animationOptions) {
        if (bindings == null || bindings.isEmpty()) {
            return "";
        }
        List<String> triggerNames = StoryTriggerState.get(world).all().stream().map(StoryTrigger::name).toList();
        if (triggerNames.isEmpty()) {
            triggerNames = List.of("-");
        }
        List<String> rows = new ArrayList<>();
        for (StoryAnimationBinding binding : bindings) {
            int triggerIndex = findIndex(triggerNames, binding.triggerName());
            int entityIndex = findIndex(entityOptions, binding.targetEntity());
            int animationIndex = findIndex(animationOptions, binding.animationName());
            rows.add(triggerNames.get(triggerIndex) + "|" + entityOptions.get(entityIndex) + "|" + animationOptions.get(animationIndex)
                    + "|" + (binding.enabled() ? "1" : "0") + "|" + binding.delaySeconds() + "|" + escape(binding.command()));
        }
        return String.join(";;", rows);
    }

    private static List<RowData> deserializeRows(String raw, List<String> entityOptions, List<String> animationOptions) {
        List<RowData> rows = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return rows;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 6);
            if (parts.length != 4 && parts.length != 5 && parts.length != 6) {
                continue;
            }
            int triggerIndex = parseIndex(parts[0], StoryTriggerStateNames.CURRENT.size());
            int entityIndex = parseIndex(parts[1], entityOptions.size());
            int animationIndex = parseIndex(parts[2], animationOptions.size());
            String triggerName = triggerIndex >= 0 ? StoryTriggerStateNames.CURRENT.get(triggerIndex) : parts[0];
            String entityName = entityIndex >= 0 ? entityOptions.get(entityIndex) : parts[1];
            String animationName = animationIndex >= 0 ? animationOptions.get(animationIndex) : parts[2];
            rows.add(new RowData(
                    normalizeValue(triggerName, "-"),
                    normalizeValue(entityName, "reklamshik_steve"),
                    normalizeValue(animationName, "idle"),
                    "1".equals(parts[3]),
                    parts.length >= 5 ? parseDelay(parts[4]) : 0,
                    parts.length == 6 ? unescape(parts[5]) : ""
            ));
        }
        return rows;
    }

    private static int parseIndex(String raw, int size) {
        try {
            int index = Integer.parseInt(raw);
            return index >= 0 && index < size ? index : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static int findIndex(List<String> values, String current) {
        int index = values.indexOf(current);
        return index >= 0 ? index : 0;
    }

    private static int parseDelay(String raw) {
        try {
            return Math.max(0, Integer.parseInt(raw));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String serializeGroupEntries(ServerWorld world, String activeGroupName) {
        List<String> groupNames = StoryAnimationBindingState.get(world).all().stream()
                .map(StoryAnimationBinding::groupName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        if (!activeGroupName.isBlank() && !groupNames.contains(activeGroupName)) {
            groupNames.add(activeGroupName);
        }
        List<String> tokens = new ArrayList<>();
        for (String group : groupNames) {
            String rows = serializeBindings(
                    StoryAnimationBindingState.get(world).byGroup(group),
                    world,
                    buildEntityOptions(world),
                    buildAnimationOptions(world));
            tokens.add(escape(group) + "|" + escape(rows));
        }
        return String.join(";;", tokens);
    }

    private static String serializeAnimationToggleEntries(ServerWorld world) {
        List<String> tokens = new ArrayList<>();
        StoryAnimationToggleState state = StoryAnimationToggleState.get(world);
        for (String key : StoryAnimationCatalog.allAnimationToggleKeys(world.getServer())) {
            boolean enabled = state.isEnabled(key);
            tokens.add(escape(key) + "|" + (enabled ? "1" : "0"));
        }
        return String.join(";;", tokens);
    }

    private static List<ToggleData> deserializeAnimationToggleRows(String raw) {
        List<ToggleData> rows = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return rows;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            String key = StoryTrigger.normalize(unescape(parts[0]));
            if (key.isBlank()) {
                continue;
            }
            rows.add(new ToggleData(key, "1".equals(parts[1])));
        }
        return rows;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    private record RowData(String triggerName, String targetEntity, String animationName, boolean enabled, int delaySeconds, String command) {
    }

    private record ToggleData(String animationKey, boolean enabled) {
    }

    private static final class StoryTriggerStateNames {
        private static List<String> CURRENT = List.of("-");
    }

    public static void refreshTriggerNames(ServerWorld world) {
        StoryTriggerStateNames.CURRENT = StoryTriggerState.get(world).all().stream()
                .map(StoryTrigger::name)
                .collect(Collectors.toList());
        if (StoryTriggerStateNames.CURRENT.isEmpty()) {
            StoryTriggerStateNames.CURRENT = List.of("-");
        }
    }

    private static List<String> buildEntityOptions(ServerWorld world) {
        List<String> entities = new ArrayList<>(StoryAnimationCatalog.previewEntityKeys(world.getServer()));
        if (entities.isEmpty()) {
            entities.add("reklamshik_steve");
        }
        return entities;
    }

    private static List<String> buildAnimationOptions(ServerWorld world) {
        List<String> animations = new ArrayList<>(StoryAnimationCatalog.linkedAnimationKeys(world.getServer()));
        if (animations.isEmpty()) {
            animations.add("idle");
        }
        return animations;
    }

    private static String normalizeValue(String value, String fallback) {
        String normalized = StoryTrigger.normalize(value);
        return normalized.isBlank() ? fallback : normalized;
    }
}
