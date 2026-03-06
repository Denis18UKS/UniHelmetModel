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
        if (dialog.script().isBlank()) {
            return PlayResult.EMPTY_SCRIPT;
        }

        CutsceneDirector.clear();
        int addedSteps = 0;
        String[] entries = dialog.script().split(";;");
        for (String entry : entries) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|", 5);
            if (parts.length < 4) {
                StoryDebugState.debug(world, "Не удалось распарсить реплику: " + trimmed);
                continue;
            }

            String speaker = parts[0].trim();
            int color = parseColor(parts[1].trim());
            String mode = parts[2].trim().toLowerCase();
            if ("auto".equals(mode) && parts.length >= 5) {
                int delay = parseDelay(parts[3].trim());
                String message = parts[4].trim();
                CutsceneDirector.addAuto(speaker, color, message, delay);
                addedSteps++;
            } else if ("button".equals(mode)) {
                String message = parts[3].trim();
                CutsceneDirector.addButton(speaker, color, message);
                addedSteps++;
            } else {
                StoryDebugState.debug(world, "Неизвестный режим реплики: " + trimmed);
            }
        }

        if (CutsceneDirector.size() == 0 || addedSteps == 0) {
            return PlayResult.PARSE_FAILED;
        }
        CutsceneDirector.play(world);
        return PlayResult.STARTED;
    }

    private static int parseColor(String raw) {
        String value = raw.startsWith("#") ? raw.substring(1) : raw;
        try {
            return Integer.parseInt(value, 16);
        } catch (NumberFormatException ex) {
            return 0xFFFFFF;
        }
    }

    private static int parseDelay(String raw) {
        try {
            return Math.max(0, Integer.parseInt(raw));
        } catch (NumberFormatException ex) {
            return 40;
        }
    }
}
