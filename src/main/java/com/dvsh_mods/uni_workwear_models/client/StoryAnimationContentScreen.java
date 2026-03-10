package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryAnimationEditorPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryAnimationContentScreen extends Screen {
    private static final int MAX_ROWS = 4;

    private final List<String> triggers = new ArrayList<>();
    private final List<String> entities = new ArrayList<>();
    private final List<String> animations = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private final String groupName;

    public StoryAnimationContentScreen(String groupName, String serializedRows, String triggerOptions,
                                       String entityOptions, String animationOptions) {
        super(Text.literal("Animation Content"));
        this.groupName = groupName == null ? "" : groupName;
        this.triggers.addAll(parseOptions(triggerOptions));
        if (this.triggers.isEmpty()) this.triggers.add("-");
        this.entities.addAll(parseOptions(entityOptions));
        if (this.entities.isEmpty()) this.entities.add("-");
        this.animations.addAll(parseOptions(animationOptions));
        if (this.animations.isEmpty()) this.animations.add("-");
        deserializeRows(serializedRows);
        if (rows.isEmpty()) rows.add(new Row(0, 0, 0, true, "0", ""));
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 86;

        int y = top;
        for (int i = 0; i < rows.size(); i++) {
            final int idx = i;
            Row row = rows.get(i);
            String label = (i + 1) + ". " + shortLabel("T", triggerLabel(row.triggerIndex), 6) +
                    " " + shortLabel("E", entityLabel(row.entityIndex), 6) +
                    " " + shortLabel("A", animationLabel(row.animationIndex), 8);
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> openRowEditor(idx))
                    .dimensions(left, y, panelWidth - 24, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("К"), b -> openCommandEditor(idx))
                    .dimensions(left + panelWidth - 22, y, 22, 18).build());
            y += 20;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            if (rows.size() < MAX_ROWS) {
                rows.add(new Row(0, 0, 0, true, "0", ""));
                init();
            }
        }).dimensions(left, top + 112, 30, 18).build()).active = rows.size() < MAX_ROWS;

        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
            if (rows.size() > 1) {
                rows.removeLast();
                init();
            }
        }).dimensions(left + 34, top + 112, 30, 18).build()).active = rows.size() > 1;

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> submit(false))
                .dimensions(left + panelWidth - 216, top + 112, 64, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> submit(true))
                .dimensions(left + panelWidth - 148, top + 112, 64, 18).build()).active = !groupName.isBlank();
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 80, top + 112, 80, 18).build());
    }

    private void openRowEditor(int index) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryAnimationRowEditScreen(this, index));
        }
    }

    private void openCommandEditor(int index) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new StoryAnimationCommandEditScreen(this, index));
        }
    }

    Row rowAt(int index) {
        return rows.get(index);
    }

    int triggerCount() {
        return triggers.size();
    }

    String triggerLabel(int index) {
        return triggers.get(index);
    }

    int entityCount() {
        return entities.size();
    }

    String entityLabel(int index) {
        return entities.get(index);
    }

    int animationCount() {
        return animations.size();
    }

    String animationLabel(int index) {
        return animations.get(index);
    }

    private void submit(boolean applyAfterSave) {
        if (ClientPlayNetworking.canSend(SubmitStoryAnimationEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryAnimationEditorPayload(groupName, serializeRows(), applyAfterSave));
        }
        close();
    }

    private String serializeRows() {
        List<String> parts = new ArrayList<>();
        for (Row row : rows) {
            String trigger = triggerLabel(row.triggerIndex);
            String entity = entityLabel(row.entityIndex);
            String animation = animationLabel(row.animationIndex);
            parts.add(trigger + "|" + entity + "|" + animation + "|" + (row.enabled ? "1" : "0") + "|" + sanitizeDelay(row.delaySeconds) + "|" + escape(row.command));
        }
        return String.join(";;", parts);
    }

    private void deserializeRows(String raw) {
        rows.clear();
        if (raw == null || raw.isBlank()) return;
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|", 6);
            if (parts.length != 4 && parts.length != 5 && parts.length != 6) continue;
            rows.add(new Row(
                    parseIndexOrName(parts[0], triggers),
                    parseIndexOrName(parts[1], entities),
                    parseIndexOrName(parts[2], animations),
                    "1".equals(parts[3]),
                    parts.length >= 5 ? sanitizeDelay(parts[4]) : "0",
                    parts.length == 6 ? unescape(parts[5]) : ""
            ));
        }
    }

    private static int parseIndex(String raw, int size) {
        try {
            int index = Integer.parseInt(raw);
            return index >= 0 && index < size ? index : 0;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static int parseIndexOrName(String raw, List<String> options) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        int numeric = parseIndex(raw, options.size());
        if (isNumeric(raw)) {
            return numeric;
        }
        String normalized = StoryTrigger.normalize(raw);
        for (int i = 0; i < options.size(); i++) {
            if (StoryTrigger.normalize(options.get(i)).equals(normalized)) {
                return i;
            }
        }
        return 0;
    }

    private static boolean isNumeric(String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return !raw.isEmpty();
    }

    static String sanitizeDelay(String raw) {
        try {
            return Integer.toString(Math.max(0, Integer.parseInt(raw == null || raw.isBlank() ? "0" : raw.trim())));
        } catch (NumberFormatException ex) {
            return "0";
        }
    }

    private static List<String> parseOptions(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) return result;
        for (String token : raw.split("\\|")) {
            if (!token.isBlank()) result.add(token);
        }
        return result;
    }

    private static String shortLabel(String prefix, String value, int maxValueChars) {
        String clean = value == null ? "-" : value;
        if (clean.length() > maxValueChars) {
            clean = clean.substring(0, Math.max(0, maxValueChars - 1)) + ".";
        }
        return prefix + ":" + clean;
    }

    private static String escape(String value) {
        String raw = value == null ? "" : value;
        return raw.replace("\\", "\\\\").replace("|", "\\p").replace(";;", "\\s");
    }

    private static String unescape(String value) {
        return value.replace("\\s", ";;").replace("\\p", "|").replace("\\\\", "\\");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 102;
        context.drawCenteredTextWithShadow(textRenderer, "Animation group: " + groupName, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Click link to edit", cx, top + 11, 0xD6D6A0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    static final class Row {
        int triggerIndex;
        int entityIndex;
        int animationIndex;
        boolean enabled;
        String delaySeconds;
        String command;

        Row(int triggerIndex, int entityIndex, int animationIndex, boolean enabled, String delaySeconds, String command) {
            this.triggerIndex = triggerIndex;
            this.entityIndex = entityIndex;
            this.animationIndex = animationIndex;
            this.enabled = enabled;
            this.delaySeconds = delaySeconds;
            this.command = command == null ? "" : command;
        }
    }
}
