package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.server.world.ServerWorld;

public final class StoryDialogRuntime {
    public enum PlayResult {
        STARTED,
        EMPTY_NAME,
        DIALOG_NOT_FOUND,
        EMPTY_SCRIPT,
        PARSE_FAILED
    }

    private StoryDialogRuntime() {
    }

    public static PlayResult playNamedDialog(ServerWorld world, String dialogName) {
        if (dialogName == null || dialogName.isBlank()) {
            return PlayResult.EMPTY_NAME;
        }
        StoryDialog dialog = StoryDialogState.get(world).get(dialogName);
        if (dialog == null) {
            return PlayResult.DIALOG_NOT_FOUND;
        }
        if (dialog.lines().isEmpty()) {
            return PlayResult.EMPTY_SCRIPT;
        }

        CutsceneDirector.clear();
        int addedSteps = 0;
        for (StoryDialogLine line : dialog.lines()) {
            boolean hasMessage = !line.message().isBlank();
            boolean hasSpeaker = !line.speaker().isBlank();
            boolean hasCommands = line.commands() != null && !line.commands().isBlank();
            boolean hasTeleport = !line.teleportKey().isBlank() && !"-".equals(line.teleportKey());
            boolean hasTrigger = !line.triggerLink().isBlank() && !"-".equals(line.triggerLink());
            boolean hasPhase = !StoryDialogLine.PHASE_NONE.equals(line.phaseAction()) && !line.phaseName().isBlank();
            boolean hasAnimation = !line.animationGroup().isBlank() && !"-".equals(line.animationGroup());
            boolean hasActions = hasCommands || hasTeleport || hasTrigger || hasPhase || hasAnimation;

            if (!hasMessage && !hasActions) {
                StoryDebugState.debug(world, "Empty dialog line in " + dialog.name());
                continue;
            }
            if (hasMessage && !hasSpeaker) {
                StoryDebugState.debug(world, "Missing speaker for dialog line in " + dialog.name());
                continue;
            }
            if (!line.chatGate().isBlank() && !"-".equals(line.chatGate())) {
                CutsceneDirector.addAuto(line.speaker(), line.color(), line.message(), 0, line.animationGroup(), line.teleportKey(), line.chatGate(), line.triggerLink(), line.commands(), line.commandTiming(), line.delayTiming(), line.phaseAction(), line.phaseName(), line.phaseTiming());
                addedSteps++;
            } else if (line.auto()) {
                CutsceneDirector.addAuto(line.speaker(), line.color(), line.message(), line.delayTicks(), line.animationGroup(), line.teleportKey(), line.chatGate(), line.triggerLink(), line.commands(), line.commandTiming(), line.delayTiming(), line.phaseAction(), line.phaseName(), line.phaseTiming());
                addedSteps++;
            } else {
                CutsceneDirector.addButton(line.speaker(), line.color(), line.message(), line.animationGroup(), line.teleportKey(), line.chatGate(), line.triggerLink(), line.commands(), line.commandTiming(), line.phaseAction(), line.phaseName(), line.phaseTiming());
                addedSteps++;
            }
        }

        if (CutsceneDirector.size() == 0 || addedSteps == 0) {
            return PlayResult.PARSE_FAILED;
        }
        CutsceneDirector.play(world);
        return PlayResult.STARTED;
    }
}
