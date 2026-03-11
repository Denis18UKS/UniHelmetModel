package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryDialogLineEditScreen extends Screen {
    private final StoryDialogContentScreen parent;
    private final int index;
    private final StoryDialogContentScreen.Row row;

    private TextFieldWidget speakerField;
    private TextFieldWidget messageField;
    private TextFieldWidget delayField;
    private TextFieldWidget commandsField;
    private ButtonWidget animBeforeButton;
    private ButtonWidget animDuringButton;
    private ButtonWidget animAfterButton;
    private ButtonWidget colorButton;

    public StoryDialogLineEditScreen(StoryDialogContentScreen parent, int index) {
        super(Text.literal("Dialog Row Edit"));
        this.parent = parent;
        this.index = index;
        this.row = parent.rowAt(index);
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(320, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 132;
        int gap = 4;
        int half = (panelWidth - gap) / 2;
        int searchWidth = 68;
        int searchGap = 4;
        int leftAnimWidth = Math.max(40, half - searchWidth - searchGap);
        int rightHalf = panelWidth - half - gap;
        int rightAnimWidth = Math.max(40, rightHalf - searchWidth - searchGap);
        int y1 = top;
        int y2 = y1 + 22;
        int y3 = y2 + 22;
        int y4 = y3 + 22;
        int y5 = y4 + 22;
        int y6 = y5 + 22;
        int y7 = y6 + 22;
        int y8 = y7 + 22;
        int y9 = y8 + 22;
        int y10 = y9 + 24;

        speakerField = new TextFieldWidget(this.textRenderer, left, y1, panelWidth, 18, Text.literal("Speaker"));
        speakerField.setMaxLength(48);
        speakerField.setText(row.speaker);
        addSelectableChild(speakerField);

        messageField = new TextFieldWidget(this.textRenderer, left, y2, panelWidth, 18, Text.literal("Text"));
        messageField.setMaxLength(256);
        messageField.setText(row.message);
        addSelectableChild(messageField);

        delayField = new TextFieldWidget(this.textRenderer, left, y3, 58, 18, Text.literal("sec"));
        delayField.setMaxLength(4);
        delayField.setText(Integer.toString(row.delaySeconds));
        addSelectableChild(delayField);

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.delayTimingLabel(row.delayTiming)),
                b -> {
                    row.delayTiming = StoryDialogContentScreen.cycleDelayTiming(row.delayTiming);
                    b.setMessage(Text.literal(StoryDialogContentScreen.delayTimingLabel(row.delayTiming)));
                }).dimensions(left + 62, y3, 76, 18).build());

        colorButton = addDrawableChild(ButtonWidget.builder(
                Text.literal("P"),
                b -> openColorSearch())
                .dimensions(left + 142, y3, 30, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.triggerLinkLabel(row.triggerLinkIndex)),
                b -> {
                    row.triggerLinkIndex = (row.triggerLinkIndex + 1) % parent.triggerLinkCount();
                    b.setMessage(Text.literal(parent.triggerLinkLabel(row.triggerLinkIndex)));
                }).dimensions(left + 216, y3, panelWidth - 216, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.modeLabel(row)),
                b -> {
                    if (index == 0) return;
                    StoryDialogContentScreen.cycleMode(row);
                    b.setMessage(Text.literal(StoryDialogContentScreen.modeLabel(row)));
                }).dimensions(left, y4, half, 18).build()).active = index != 0;

        animBeforeButton = addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.animationTimingLabel(row, "before")),
                b -> {
                    parent.cycleAnimationValue(row, "before");
                    updateAnimationLabels();
                }).dimensions(left + half + gap, y4, rightAnimWidth, 18).build());
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Search A."),
                b -> openAnimationSearch("before"))
                .dimensions(left + half + gap + rightAnimWidth + searchGap, y4, searchWidth, 18).build());

        animDuringButton = addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.animationTimingLabel(row, "during")),
                b -> {
                    parent.cycleAnimationValue(row, "during");
                    updateAnimationLabels();
                }).dimensions(left, y5, leftAnimWidth, 18).build());
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Search A."),
                b -> openAnimationSearch("during"))
                .dimensions(left + leftAnimWidth + searchGap, y5, searchWidth, 18).build());

        animAfterButton = addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.animationTimingLabel(row, "after")),
                b -> {
                    parent.cycleAnimationValue(row, "after");
                    updateAnimationLabels();
                }).dimensions(left + half + gap, y5, rightAnimWidth, 18).build());
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Search A."),
                b -> openAnimationSearch("after"))
                .dimensions(left + half + gap + rightAnimWidth + searchGap, y5, searchWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.previewEntityLabel()),
                b -> {
                    parent.cyclePreviewEntity(row);
                    b.setMessage(Text.literal(parent.previewEntityLabel()));
                }).dimensions(left, y6, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.teleportLabel(row.teleportIndex)),
                b -> {
                    row.teleportIndex = (row.teleportIndex + 1) % parent.teleportCount();
                    b.setMessage(Text.literal(parent.teleportLabel(row.teleportIndex)));
                }).dimensions(left, y7, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.commandTimingLabel(row.commandTiming)),
                b -> {
                    row.commandTiming = StoryDialogContentScreen.cycleCommandTiming(row.commandTiming);
                    b.setMessage(Text.literal(StoryDialogContentScreen.commandTimingLabel(row.commandTiming)));
                }).dimensions(left, y8, half, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.phaseActionLabel(row.phaseAction)),
                b -> {
                    row.phaseAction = StoryDialogContentScreen.cyclePhaseAction(row.phaseAction);
                    b.setMessage(Text.literal(StoryDialogContentScreen.phaseActionLabel(row.phaseAction)));
                }).dimensions(left + half + gap, y8, panelWidth - half - gap, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.phaseLabel(row.phaseIndex)),
                b -> {
                    row.phaseIndex = (row.phaseIndex + 1) % parent.phaseCount();
                    b.setMessage(Text.literal(parent.phaseLabel(row.phaseIndex)));
                }).dimensions(left, y9, half, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.phaseTimingLabel(row.phaseTiming)),
                b -> {
                    row.phaseTiming = StoryDialogContentScreen.cyclePhaseTiming(row.phaseTiming);
                    b.setMessage(Text.literal(StoryDialogContentScreen.phaseTimingLabel(row.phaseTiming)));
                }).dimensions(left + half + gap, y9, panelWidth - half - gap, 18).build());

        commandsField = new TextFieldWidget(this.textRenderer, left, y9 + 22, panelWidth, 18, Text.literal("Commands (;; separator)"));
        commandsField.setMaxLength(512);
        commandsField.setText(row.commands == null ? "" : row.commands);
        addSelectableChild(commandsField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            row.speaker = speakerField.getText().trim();
            row.message = messageField.getText().trim();
            row.delaySeconds = StoryDialogContentScreen.sanitizeDelay(delayField.getText().trim(), row.auto);
            row.delayTiming = StoryDialogContentScreen.normalizeDelayTiming(row.delayTiming);
            row.commands = commandsField.getText().trim();
            row.commandTiming = StoryDialogContentScreen.normalizeCommandTiming(row.commandTiming);
            row.phaseAction = StoryDialogContentScreen.normalizePhaseAction(row.phaseAction);
            row.phaseTiming = StoryDialogContentScreen.normalizePhaseTiming(row.phaseTiming);
            parent.normalizeOrders();
            close();
        }).dimensions(left + panelWidth - 146, y10, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, y10, 70, 18).build());
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private void openAnimationSearch(String timing) {
        if (client != null) {
            client.setScreen(new StoryDialogAnimationSearchScreen(this, parent, row, timing));
        }
    }

    private void openColorSearch() {
        if (client != null) {
            client.setScreen(new StoryDialogColorPickerScreen(this, row));
        }
    }

    void updateAnimationLabels() {
        if (animBeforeButton != null) {
            animBeforeButton.setMessage(Text.literal(parent.animationTimingLabel(row, "before")));
        }
        if (animDuringButton != null) {
            animDuringButton.setMessage(Text.literal(parent.animationTimingLabel(row, "during")));
        }
        if (animAfterButton != null) {
            animAfterButton.setMessage(Text.literal(parent.animationTimingLabel(row, "after")));
        }
    }

    void updateColorLabel() {
        if (colorButton != null) {
            colorButton.setMessage(Text.literal("P"));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 138;
        context.drawCenteredTextWithShadow(this.textRenderer, "Phrase #" + row.order + " editor", cx, top, 0xFFFFFF);
        speakerField.render(context, mouseX, mouseY, delta);
        messageField.render(context, mouseX, mouseY, delta);
        delayField.render(context, mouseX, mouseY, delta);
        commandsField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
