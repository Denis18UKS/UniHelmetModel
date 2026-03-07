package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.network.OpenStoryDialogEditorPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class StoryDialogEditorManager {
    private StoryDialogEditorManager() {
    }

    public static void openNearest(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        StoryTrigger trigger = StoryTriggerState.get(world).all().stream()
                .min(Comparator.comparingDouble(candidate -> candidate.center().squaredDistanceTo(player.getPos())))
                .orElse(null);
        if (trigger == null || trigger.center().squaredDistanceTo(player.getPos()) > 64.0) {
            player.sendMessage(Text.literal("В§c[DialogTool] No trigger nearby"), true);
            return;
        }

        String dialogName = trigger.dialogName().isBlank() ? trigger.name() + "_dialog" : trigger.dialogName();
        StoryDialog dialog = StoryDialogState.get(world).get(dialogName);
        String dialogEntries = serializeDialogEntries(world, dialogName);
        String triggerOptions = serializeAllTriggerOptions(world);
        String triggerCatalog = serializeTriggerCatalog(world);
        String animationOptions = StoryAnimationBindingState.get(world).all().stream()
                .map(StoryAnimationBinding::groupName)
                .distinct()
                .sorted()
                .reduce("-", (left, right) -> "-".equals(left) ? left + "|" + right : left + "|" + right);
        ServerPlayNetworking.send(player, new OpenStoryDialogEditorPayload(
                trigger.name(),
                dialogName,
                serialize(dialog),
                animationOptions,
                dialogEntries,
                triggerOptions,
                triggerCatalog));
    }

    public static void save(ServerPlayerEntity player, String triggerName, String dialogName, String serializedLines, boolean deleteRequested) {
        ServerWorld world = player.getServerWorld();
        StoryTriggerState triggerState = StoryTriggerState.get(world);
        StoryDialogState dialogState = StoryDialogState.get(world);
        String normalizedDialog = StoryTrigger.normalize(dialogName.isBlank() ? triggerName + "_dialog" : dialogName);

        if (deleteRequested) {
            boolean removed = dialogState.remove(normalizedDialog);
            for (StoryTrigger candidate : triggerState.all()) {
                if (normalizedDialog.equals(candidate.dialogName())) {
                    candidate.setDialogName("");
                    triggerState.put(candidate);
                }
            }
            player.sendMessage(Text.literal(removed
                    ? "В§a[DialogTool] Dialog deleted: В§f" + normalizedDialog
                    : "В§e[DialogTool] Dialog not found: В§f" + normalizedDialog), true);
            return;
        }

        List<StoryDialogLine> lines = deserialize(serializedLines);
        if (lines.isEmpty()) {
            player.sendMessage(Text.literal("В§c[DialogTool] At least one phrase is required"), true);
            return;
        }

        dialogState.put(new StoryDialog(normalizedDialog, lines));

        if ("-".equals(triggerName)) {
            for (StoryTrigger candidate : triggerState.all()) {
                if (normalizedDialog.equals(candidate.dialogName())) {
                    candidate.setDialogName("");
                    triggerState.put(candidate);
                }
            }
            player.sendMessage(Text.literal("В§a[DialogTool] Links cleared for: В§f" + normalizedDialog), true);
            return;
        }

        if (!triggerName.isBlank()) {
            StoryTrigger trigger = triggerState.get(triggerName);
            if (trigger == null) {
                player.sendMessage(Text.literal("В§c[DialogTool] Trigger not found: " + triggerName), true);
                return;
            }
            trigger.setDialogName(normalizedDialog);
            triggerState.put(trigger);
        }

        player.sendMessage(Text.literal("В§a[DialogTool] Dialog saved: В§f" + normalizedDialog), true);
    }

    public static String serialize(StoryDialog dialog) {
        if (dialog == null || dialog.lines().isEmpty()) {
            return "";
        }
        List<String> tokens = new ArrayList<>();
        for (StoryDialogLine line : dialog.lines()) {
            tokens.add(escape(line.speaker()) + "|" + escape(line.message()) + "|" + (line.auto() ? "1" : "0") + "|" + line.delayTicks() + "|" + line.color() + "|" + escape(line.animationGroup()) + "|" + escape(line.teleportKey()) + "|" + escape(line.chatGate()) + "|" + escape(line.triggerLink()) + "|" + escape(line.commands()) + "|" + escape(line.commandTiming()) + "|" + escape(line.delayTiming()));
        }
        return String.join(";;", tokens);
    }

    public static List<StoryDialogLine> deserialize(String serialized) {
        List<StoryDialogLine> result = new ArrayList<>();
        if (serialized == null || serialized.isBlank()) {
            return result;
        }
        for (String token : serialized.split(";;")) {
            String[] parts = token.split("\\|", 12);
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
            result.add(new StoryDialogLine(speaker, message, auto, delay, color, animationGroup, teleportKey, chatGate, triggerLink, commands, commandTiming, delayTiming));
        }
        if (!result.isEmpty()) {
            StoryDialogLine first = result.get(0);
            result.set(0, new StoryDialogLine(first.speaker(), first.message(), true, first.delayTicks(), first.color(), first.animationGroup(), first.teleportKey(), "-", first.triggerLink(), first.commands(), first.commandTiming(), first.delayTiming()));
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

    private static String serializeDialogEntries(ServerWorld world, String activeDialogName) {
        List<String> tokens = new ArrayList<>();
        StoryDialogState state = StoryDialogState.get(world);
        state.all().stream()
                .sorted(Comparator.comparing(StoryDialog::name))
                .forEach(dialog -> tokens.add(escape(dialog.name()) + "|" + escape(serialize(dialog)) + "|" + escape(findLinkedTriggerNames(world, dialog.name(), activeDialogName))));
        if (state.get(activeDialogName) == null) {
            tokens.add(escape(activeDialogName) + "||-");
        }
        return String.join(";;", tokens);
    }

    private static String findLinkedTriggerNames(ServerWorld world, String dialogName, String preferredDialogName) {
        String normalizedDialog = StoryTrigger.normalize(dialogName);
        String preferred = StoryTrigger.normalize(preferredDialogName);
        List<String> links = StoryTriggerState.get(world).all().stream()
                .filter(trigger -> normalizedDialog.equals(trigger.dialogName()))
                .map(StoryTrigger::name)
                .distinct()
                .sorted()
                .toList();
        if (links.isEmpty()) {
            return "-";
        }
        StoryTrigger preferredTrigger = StoryTriggerState.get(world).all().stream()
                .filter(trigger -> preferred.equals(trigger.dialogName()))
                .findFirst()
                .orElse(null);
        if (preferredTrigger == null || !normalizedDialog.equals(preferredTrigger.dialogName())) {
            return String.join(",", links);
        }
        List<String> reordered = new ArrayList<>();
        reordered.add(preferredTrigger.name());
        for (String name : links) {
            if (!name.equals(preferredTrigger.name())) {
                reordered.add(name);
            }
        }
        return String.join(",", reordered);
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
}
