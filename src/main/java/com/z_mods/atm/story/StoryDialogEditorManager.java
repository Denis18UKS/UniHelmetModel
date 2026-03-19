package com.z_mods.atm.story;

import com.z_mods.atm.network.OpenStoryDialogEditorPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StoryDialogEditorManager {
    private static final String SET_PHASE_OP = "__set_phase__";
    private static final String ADD_PHASE_OP = "__add_phase__";
    private static final String DEL_PHASE_OP = "__del_phase__";

    private StoryDialogEditorManager() {
    }

    public static void openNearest(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        StoryTrigger trigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .orElse(null);
        if (trigger == null || trigger.center().squaredDistanceTo(player.getPos()) > 64.0) {
            player.sendMessage(Text.literal("Р’В§c[DialogTool] No trigger nearby"), true);
            return;
        }

        StoryDialogPhaseState phaseState = StoryDialogPhaseState.get(world);
        String activePhase = phaseState.activePhase();
        String mappedStorage = phaseState.dialogForTrigger(activePhase, trigger.name());
        String effectiveStorage = mappedStorage.isBlank() ? trigger.dialogName() : mappedStorage;
        String fallbackName = trigger.name() + "_dialog";
        DialogRef activeRef = parseStorageName(effectiveStorage, StoryDialogPhaseState.DEFAULT_PHASE, fallbackName);

        StoryDialog dialog = StoryDialogState.get(world).get(activeRef.storageName);
        String dialogEntries = serializeDialogEntries(world, activePhase, activeRef.dialogName);
        String triggerOptions = serializeAllTriggerOptions(world);
        String triggerCatalog = serializeTriggerCatalog(world);
        String phaseOptions = serializePhaseOptions(phaseState);
        String setOptions = StoryAnimationBindingState.get(world).all().stream()
                .map(StoryAnimationBinding::groupName)
                .distinct()
                .sorted()
                .reduce("-", (left, right) -> "-".equals(left) ? right : left + "|" + right);
        String animOptions = StoryAnimationCatalog.linkedAnimationKeys(world.getServer()).stream()
                .distinct()
                .sorted()
                .reduce("-", (left, right) -> "-".equals(left) ? right : left + "|" + right);
        String entityOptions = StoryAnimationCatalog.previewEntityKeys(world.getServer()).stream()
                .distinct()
                .sorted()
                .reduce("-", (left, right) -> "-".equals(left) ? right : left + "|" + right);
        String animationOptions = "anim=" + animOptions + ";;set=" + setOptions + ";;entity=" + entityOptions;

        ServerPlayNetworking.send(player, new OpenStoryDialogEditorPayload(
                trigger.name(),
                activeRef.dialogName,
                serialize(dialog),
                animationOptions,
                dialogEntries,
                triggerOptions,
                triggerCatalog,
                phaseOptions,
                activePhase));
    }

    public static void save(ServerPlayerEntity player, String triggerName, String dialogName, String serializedLines, boolean deleteRequested) {
        ServerWorld world = player.getServerWorld();
        StoryTriggerState triggerState = StoryTriggerState.get(world);
        StoryDialogState dialogState = StoryDialogState.get(world);
        StoryDialogPhaseState phaseState = StoryDialogPhaseState.get(world);

        String normalizedTrigger = StoryTrigger.normalize(triggerName);
        if (SET_PHASE_OP.equals(normalizedTrigger)) {
            phaseState.setActivePhase(dialogName);
            player.sendMessage(Text.literal("Р’В§a[DialogTool] Active phase: Р’В§f" + phaseState.activePhase()), true);
            return;
        }
        if (ADD_PHASE_OP.equals(normalizedTrigger)) {
            String phaseName = StoryTrigger.normalize(dialogName);
            if (phaseName.isBlank()) {
                return;
            }
            phaseState.addPhase(phaseName);
            player.sendMessage(Text.literal("Р’В§a[DialogTool] Phase added: Р’В§f" + phaseName), true);
            return;
        }
        if (DEL_PHASE_OP.equals(normalizedTrigger)) {
            String phaseName = StoryTrigger.normalize(dialogName);
            if (phaseName.isBlank()) {
                return;
            }
            phaseState.removePhase(phaseName);
            player.sendMessage(Text.literal("Р’В§a[DialogTool] Phase removed: Р’В§f" + phaseName), true);
            return;
        }

        String fallbackDialogName = triggerName + "_dialog";
        DialogRef ref = parseDialogName(dialogName, phaseState.activePhase(), fallbackDialogName);
        String displayName = ref.dialogName;

        if (deleteRequested) {
            Set<String> aliases = dialogNameAliases(ref);
            boolean removed = false;
            for (String alias : aliases) {
                removed |= dialogState.remove(alias);
            }
            for (String alias : aliases) {
                phaseState.unbindDialog(ref.phase, alias);
            }
            if (ref.phase.equals(phaseState.activePhase())) {
                for (StoryTrigger candidate : triggerState.all()) {
                    if (aliases.contains(candidate.dialogName())) {
                        candidate.setDialogName("");
                        triggerState.put(candidate);
                    }
                }
            }
            player.sendMessage(Text.literal(removed
                    ? "Р’В§a[DialogTool] Dialog deleted: Р’В§f" + displayName + " Р’В§7(" + ref.phase + ")"
                    : "Р’В§e[DialogTool] Dialog not found: Р’В§f" + displayName + " Р’В§7(" + ref.phase + ")"), true);
            return;
        }

        List<StoryDialogLine> lines = deserialize(serializedLines);
        if (lines.isEmpty()) {
            player.sendMessage(Text.literal("Р’В§c[DialogTool] At least one phrase is required"), true);
            return;
        }

        dialogState.put(new StoryDialog(ref.storageName, lines));

        if ("-".equals(normalizedTrigger)) {
            phaseState.unbindDialog(ref.phase, ref.storageName);
            player.sendMessage(Text.literal("Р’В§a[DialogTool] Links cleared for: Р’В§f" + displayName + " Р’В§7(" + ref.phase + ")"), true);
            return;
        }

        if (!normalizedTrigger.isBlank()) {
            StoryTrigger trigger = triggerState.get(normalizedTrigger);
            if (trigger == null) {
                player.sendMessage(Text.literal("Р’В§c[DialogTool] Trigger not found: " + normalizedTrigger), true);
                return;
            }
            phaseState.bind(ref.phase, trigger.name(), ref.storageName);
            if (ref.phase.equals(phaseState.activePhase())) {
                trigger.setDialogName(ref.storageName);
                triggerState.put(trigger);
            }
        }

        player.sendMessage(Text.literal("Р’В§a[DialogTool] Dialog saved: Р’В§f" + displayName + " Р’В§7(" + ref.phase + ")"), true);
    }

    public static String serialize(StoryDialog dialog) {
        if (dialog == null || dialog.lines().isEmpty()) {
            return "";
        }
        List<String> tokens = new ArrayList<>();
        for (StoryDialogLine line : dialog.lines()) {
            tokens.add(escape(line.speaker()) + "|" + escape(line.message()) + "|" + (line.auto() ? "1" : "0") + "|" + line.delayTicks() + "|" + line.color() + "|" + escape(line.animationGroup()) + "|" + escape(line.teleportKey()) + "|" + escape(line.chatGate()) + "|" + escape(line.triggerLink()) + "|" + escape(line.commands()) + "|" + escape(line.commandTiming()) + "|" + escape(line.delayTiming()) + "|" + escape(line.phaseAction()) + "|" + escape(line.phaseName()) + "|" + escape(line.phaseTiming()));
        }
        return String.join(";;", tokens);
    }

    public static List<StoryDialogLine> deserialize(String serialized) {
        List<StoryDialogLine> result = new ArrayList<>();
        if (serialized == null || serialized.isBlank()) {
            return result;
        }
        for (String token : serialized.split(";;")) {
            String[] parts = token.split("\\|", 15);
            if (parts.length < 4) {
                continue;
            }
            String speaker = unescape(parts[0]);
            String message = unescape(parts[1]);
            boolean auto = "1".equals(parts[2]);
            int delay = parseDelay(parts[3]);
            int color = parts.length >= 5 ? parseColor(parts[4], speaker) : StoryUtils.colorForSpeakerName(speaker);
            String animationGroup = parts.length >= 6 ? unescape(parts[5]) : "";
            String teleportKey = parts.length >= 7 ? unescape(parts[6]) : "-";
            String chatGate = parts.length >= 8 ? unescape(parts[7]) : "-";
            String triggerLink = parts.length >= 9 ? unescape(parts[8]) : "-";
            String commands = parts.length >= 10 ? unescape(parts[9]) : "";
            String commandTiming = parts.length >= 11 ? unescape(parts[10]) : StoryDialogLine.COMMAND_DURING;
            String delayTiming = parts.length >= 12 ? unescape(parts[11]) : StoryDialogLine.DELAY_AFTER;
            String phaseAction = parts.length >= 13 ? unescape(parts[12]) : StoryDialogLine.PHASE_NONE;
            String phaseName = parts.length >= 14 ? unescape(parts[13]) : "";
            String phaseTiming = parts.length >= 15 ? unescape(parts[14]) : StoryDialogLine.PHASE_AFTER;
            result.add(new StoryDialogLine(speaker, message, auto, delay, color, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, delayTiming, phaseAction, phaseName, phaseTiming));
        }
        if (!result.isEmpty()) {
            StoryDialogLine first = result.get(0);
            result.set(0, new StoryDialogLine(first.speaker(), first.message(), true, first.delayTicks(), first.color(), first.animationGroup(), first.teleportKey(), "-", first.triggerLink(), first.commands(), first.commandTiming(), first.delayTiming(), first.phaseAction(), first.phaseName(), first.phaseTiming()));
        }
        return result;
    }

    private static int parseDelay(String raw) {
        try {
            return Math.max(0, Integer.parseInt(raw));
        } catch (NumberFormatException ex) {
            return 20;
        }
    }

    private static int parseColor(String raw, String speaker) {
        try {
            return Integer.parseInt(raw) & 0xFFFFFF;
        } catch (NumberFormatException ex) {
            return StoryUtils.colorForSpeakerName(speaker);
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    private static String serializeDialogEntries(ServerWorld world, String activePhase, String activeDialogName) {
        StoryDialogState dialogState = StoryDialogState.get(world);
        StoryDialogPhaseState phaseState = StoryDialogPhaseState.get(world);

        Map<String, EntryData> entries = new LinkedHashMap<>();

        for (StoryDialog dialog : dialogState.all()) {
            DialogRef ref = parseStorageName(dialog.name(), StoryDialogPhaseState.DEFAULT_PHASE, dialog.name());
            String key = ref.phase + "|" + ref.dialogName;
            EntryData data = entries.computeIfAbsent(key, ignored -> new EntryData(ref.dialogName, ref.phase));
            data.serialized = serialize(dialog);
        }

        for (String phase : phaseState.phases()) {
            for (Map.Entry<String, String> binding : phaseState.bindings(phase)) {
                DialogRef ref = parseStorageName(binding.getValue(), phase, binding.getValue());
                String key = ref.phase + "|" + ref.dialogName;
                EntryData data = entries.computeIfAbsent(key, ignored -> new EntryData(ref.dialogName, ref.phase));
                data.links.add(binding.getKey());
            }
        }

        String activeKey = StoryTrigger.normalize(activePhase) + "|" + StoryTrigger.normalize(activeDialogName);
        entries.computeIfAbsent(activeKey, ignored -> new EntryData(StoryTrigger.normalize(activeDialogName), StoryTrigger.normalize(activePhase)));

        List<String> tokens = new ArrayList<>();
        entries.values().stream()
                .sorted(Comparator.comparing((EntryData e) -> e.phase).thenComparing(e -> e.name))
                .forEach(entry -> tokens.add(
                        escape(entry.name) + "|" +
                                escape(entry.serialized) + "|" +
                                escape(entry.links.isEmpty() ? "-" : String.join(",", entry.links)) + "|" +
                                escape(entry.phase)));
        return String.join(";;", tokens);
    }

    private static String serializeAllTriggerOptions(ServerWorld world) {
        List<String> names = new ArrayList<>();
        names.add("-");
        StoryTriggerState.get(world).all().stream()
                .map(StoryTrigger::name)
                .distinct()
                .sorted()
                .forEach(names::add);
        return String.join("|", names);
    }

    private static String serializeTriggerCatalog(ServerWorld world) {
        List<String> tokens = new ArrayList<>();
        StoryTriggerState.get(world).all().stream()
                .sorted(Comparator.comparing((StoryTrigger trigger) -> trigger.mode().name()).thenComparing(StoryTrigger::name))
                .forEach(trigger -> tokens.add(escape(trigger.name()) + "|" + trigger.mode().name()));
        return String.join(";;", tokens);
    }

    private static String serializePhaseOptions(StoryDialogPhaseState phaseState) {
        List<String> phases = new ArrayList<>(phaseState.phases());
        phases.sort(String::compareToIgnoreCase);
        if (phases.isEmpty()) {
            phases.add(StoryDialogPhaseState.DEFAULT_PHASE);
        }
        return String.join("|", phases);
    }

    private static DialogRef parseDialogName(String rawDialogName, String fallbackPhase, String fallbackDialogName) {
        String raw = rawDialogName == null ? "" : rawDialogName.trim();
        if (raw.contains("::")) {
            String[] parts = raw.split("::", 2);
            String phase = normalizePhase(parts[0], fallbackPhase);
            String dialog = normalizeDialog(parts.length > 1 ? parts[1] : "", fallbackDialogName);
            return new DialogRef(phase, dialog, phase + "::" + dialog);
        }
        String phase = normalizePhase(fallbackPhase, StoryDialogPhaseState.DEFAULT_PHASE);
        String dialog = normalizeDialog(raw, fallbackDialogName);
        return new DialogRef(phase, dialog, phase + "::" + dialog);
    }

    private static DialogRef parseStorageName(String rawStorageName, String fallbackPhase, String fallbackDialogName) {
        String raw = rawStorageName == null ? "" : rawStorageName.trim();
        if (raw.contains("::")) {
            String[] parts = raw.split("::", 2);
            String phase = normalizePhase(parts[0], fallbackPhase);
            String dialog = normalizeDialog(parts.length > 1 ? parts[1] : "", fallbackDialogName);
            return new DialogRef(phase, dialog, phase + "::" + dialog);
        }
        String phase = normalizePhase(fallbackPhase, StoryDialogPhaseState.DEFAULT_PHASE);
        String dialog = normalizeDialog(raw, fallbackDialogName);
        return new DialogRef(phase, dialog, phase + "::" + dialog);
    }

    private static String normalizePhase(String phase, String fallback) {
        String normalized = StoryTrigger.normalize(phase);
        if (normalized.isBlank()) {
            normalized = StoryTrigger.normalize(fallback);
        }
        return normalized.isBlank() ? StoryDialogPhaseState.DEFAULT_PHASE : normalized;
    }

    private static String normalizeDialog(String dialog, String fallback) {
        String normalized = StoryTrigger.normalize(dialog);
        if (normalized.isBlank()) {
            normalized = StoryTrigger.normalize(fallback);
        }
        return normalized;
    }

    private static Set<String> dialogNameAliases(DialogRef ref) {
        Set<String> aliases = new LinkedHashSet<>();
        if (!ref.storageName.isBlank()) {
            aliases.add(ref.storageName);
        }
        if (StoryDialogPhaseState.DEFAULT_PHASE.equals(ref.phase) && !ref.dialogName.isBlank()) {
            aliases.add(ref.dialogName);
            aliases.add(StoryDialogPhaseState.DEFAULT_PHASE + "::" + ref.dialogName);
        }
        return aliases;
    }

    private record DialogRef(String phase, String dialogName, String storageName) {
    }

    private static final class EntryData {
        private final String name;
        private final String phase;
        private String serialized = "";
        private final Set<String> links = new LinkedHashSet<>();

        private EntryData(String name, String phase) {
            this.name = name;
            this.phase = phase;
        }
    }
}

