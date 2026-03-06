package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryAnimationEditorPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryAnimationCatalog;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class StoryAnimationEditorScreen extends Screen {
    private static final int MAX_ROWS = 4;
    private static final int ROW_HEIGHT = 36;

    private final List<String> triggers = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private final String initialGroupName;

    private TextFieldWidget groupNameField;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;

    public StoryAnimationEditorScreen(String groupName, String serializedRows, String triggerOptions) {
        super(Text.literal("Animation Editor"));
        this.initialGroupName = groupName == null ? "" : groupName;
        this.triggers.addAll(parseOptions(triggerOptions));
        if (this.triggers.isEmpty()) {
            this.triggers.add("-");
        }
        deserializeRows(serializedRows);
        if (rows.isEmpty()) {
            rows.add(new Row(0, 0, 0, true, "0"));
        }
    }

    @Override
    protected void init() {
        clearChildren();

        panelWidth = Math.min(280, this.width - 12);
        panelLeft = this.width / 2 - panelWidth / 2;
        panelTop = 12;
        int halfWidth = (panelWidth - 4) / 2;
        int bottomMainWidth = panelWidth - 88;

        groupNameField = new TextFieldWidget(this.textRenderer, panelLeft, panelTop, panelWidth, 18, Text.literal("Group"));
        groupNameField.setMaxLength(128);
        groupNameField.setText(initialGroupName);
        addSelectableChild(groupNameField);

        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = panelTop + 26 + (i * ROW_HEIGHT);

            addDrawableChild(ButtonWidget.builder(Text.literal(shortLabel("T", triggerLabel(row.triggerIndex), 13)), button -> {
                row.triggerIndex = (row.triggerIndex + 1) % triggers.size();
                button.setMessage(Text.literal(shortLabel("T", triggerLabel(row.triggerIndex), 13)));
            }).dimensions(panelLeft, y, halfWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(shortLabel("E", entityLabel(row.entityIndex), 13)), button -> {
                row.entityIndex = (row.entityIndex + 1) % StoryAnimationCatalog.ENTITY_OPTIONS.size();
                button.setMessage(Text.literal(shortLabel("E", entityLabel(row.entityIndex), 13)));
            }).dimensions(panelLeft + halfWidth + 4, y, panelWidth - halfWidth - 4, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(shortLabel("A", StoryAnimationCatalog.ANIMATIONS.get(row.animationIndex), 18)), button -> {
                row.animationIndex = (row.animationIndex + 1) % StoryAnimationCatalog.ANIMATIONS.size();
                button.setMessage(Text.literal(shortLabel("A", StoryAnimationCatalog.ANIMATIONS.get(row.animationIndex), 18)));
            }).dimensions(panelLeft, y + 18, bottomMainWidth, 18).build());

            addDrawableChild(ButtonWidget.builder(Text.literal(row.enabled ? "ON" : "OFF"), button -> {
                row.enabled = !row.enabled;
                button.setMessage(Text.literal(row.enabled ? "ON" : "OFF"));
            }).dimensions(panelLeft + bottomMainWidth + 4, y + 18, 32, 18).build());

            row.delaySecondsField = new TextFieldWidget(this.textRenderer, panelLeft + bottomMainWidth + 40, y + 18, 48, 18, Text.literal("sec"));
            row.delaySecondsField.setMaxLength(4);
            row.delaySecondsField.setText(row.delaySeconds);
            addSelectableChild(row.delaySecondsField);
        }

        int bottom = panelTop + 26 + (MAX_ROWS * ROW_HEIGHT) + 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> addRow())
                .dimensions(panelLeft, bottom, 36, 18).build()).active = rows.size() < MAX_ROWS;
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), button -> removeRow())
                .dimensions(panelLeft + 42, bottom, 36, 18).build()).active = rows.size() > 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> submit(false))
                .dimensions(panelLeft + 82, bottom, 64, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), button -> submit(true))
                .dimensions(panelLeft + 150, bottom, 64, 18).build()).active = !groupNameField.getText().trim().isBlank();
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> close())
                .dimensions(panelLeft + 218, bottom, 62, 18).build());
    }

    private void addRow() {
        if (rows.size() < MAX_ROWS) {
            rows.add(new Row(0, 0, 0, true, "0"));
            init();
        }
    }

    private void removeRow() {
        if (rows.size() > 1) {
            rows.removeLast();
            init();
        }
    }

    private void submit(boolean applyAfterSave) {
        if (ClientPlayNetworking.canSend(SubmitStoryAnimationEditorPayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryAnimationEditorPayload(
                    groupNameField.getText().trim(),
                    serializeRows(),
                    applyAfterSave
            ));
        }
        close();
    }

    private String serializeRows() {
        List<String> parts = new ArrayList<>();
        for (Row row : rows) {
            String delay = row.delaySecondsField == null ? row.delaySeconds : row.delaySecondsField.getText().trim();
            parts.add(row.triggerIndex + "|" + row.entityIndex + "|" + row.animationIndex + "|" + (row.enabled ? "1" : "0") + "|" + sanitizeDelay(delay));
        }
        return String.join(";;", parts);
    }

    private void deserializeRows(String raw) {
        rows.clear();
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(";;")) {
            String[] parts = token.split("\\|");
            if (parts.length != 4 && parts.length != 5) {
                continue;
            }
            rows.add(new Row(
                    parseIndex(parts[0], triggers.size()),
                    parseIndex(parts[1], StoryAnimationCatalog.ENTITY_OPTIONS.size()),
                    parseIndex(parts[2], StoryAnimationCatalog.ANIMATIONS.size()),
                    "1".equals(parts[3]),
                    parts.length == 5 ? sanitizeDelay(parts[4]) : "0"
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

    private String triggerLabel(int index) {
        return triggers.get(index);
    }

    private String entityLabel(int index) {
        return StoryAnimationCatalog.ENTITY_OPTIONS.get(index);
    }

    private static String shortLabel(String prefix, String value, int maxValueChars) {
        String clean = value == null ? "-" : value;
        if (clean.length() > maxValueChars) {
            clean = clean.substring(0, Math.max(0, maxValueChars - 1)) + ".";
        }
        return prefix + ":" + clean;
    }

    private static String sanitizeDelay(String raw) {
        try {
            return Integer.toString(Math.max(0, Integer.parseInt(raw == null || raw.isBlank() ? "0" : raw.trim())));
        } catch (NumberFormatException ex) {
            return "0";
        }
    }

    private static List<String> parseOptions(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String token : raw.split("\\|")) {
            if (!token.isBlank()) {
                result.add(token);
            }
        }
        return result;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Animation Bindings", this.width / 2, 5, 0xFFFFFF);
        int hintY = Math.min(this.height - 22, panelTop + 172);
        context.drawCenteredTextWithShadow(textRenderer, "T=trigger E=entity A=anim", this.width / 2, hintY, 0xD6D6A0);
        groupNameField.render(context, mouseX, mouseY, delta);
        for (Row row : rows) {
            if (row.delaySecondsField != null) {
                row.delaySecondsField.render(context, mouseX, mouseY, delta);
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class Row {
        private int triggerIndex;
        private int entityIndex;
        private int animationIndex;
        private boolean enabled;
        private String delaySeconds;
        private TextFieldWidget delaySecondsField;

        private Row(int triggerIndex, int entityIndex, int animationIndex, boolean enabled, String delaySeconds) {
            this.triggerIndex = triggerIndex;
            this.entityIndex = entityIndex;
            this.animationIndex = animationIndex;
            this.enabled = enabled;
            this.delaySeconds = delaySeconds;
        }
    }
}
