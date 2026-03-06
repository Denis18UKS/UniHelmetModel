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

    public StoryDialogLineEditScreen(StoryDialogContentScreen parent, int index) {
        super(Text.literal("Dialog Row Edit"));
        this.parent = parent;
        this.index = index;
        this.row = parent.rowAt(index);
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 88;

        speakerField = new TextFieldWidget(this.textRenderer, left, top, panelWidth, 18, Text.literal("Speaker"));
        speakerField.setMaxLength(48);
        speakerField.setText(row.speaker);
        addSelectableChild(speakerField);

        messageField = new TextFieldWidget(this.textRenderer, left, top + 22, panelWidth, 18, Text.literal("Text"));
        messageField.setMaxLength(256);
        messageField.setText(row.message);
        addSelectableChild(messageField);

        delayField = new TextFieldWidget(this.textRenderer, left, top + 44, 56, 18, Text.literal("sec"));
        delayField.setMaxLength(4);
        delayField.setText(Integer.toString(row.delaySeconds));
        addSelectableChild(delayField);

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.PALETTE[row.colorIndex].label()),
                b -> {
                    row.colorIndex = (row.colorIndex + 1) % StoryDialogContentScreen.PALETTE.length;
                    b.setMessage(Text.literal(StoryDialogContentScreen.PALETTE[row.colorIndex].label()));
                }).dimensions(left + 60, top + 44, 64, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.animationLabel(row.animationIndex)),
                b -> {
                    row.animationIndex = (row.animationIndex + 1) % parent.animationCount();
                    b.setMessage(Text.literal(parent.animationLabel(row.animationIndex)));
                }).dimensions(left + 128, top + 44, 74, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(parent.teleportLabel(row.teleportIndex)),
                b -> {
                    row.teleportIndex = (row.teleportIndex + 1) % parent.teleportCount();
                    b.setMessage(Text.literal(parent.teleportLabel(row.teleportIndex)));
                }).dimensions(left + 206, top + 44, 74, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(StoryDialogContentScreen.modeLabel(row)),
                b -> {
                    if (index == 0) return;
                    StoryDialogContentScreen.cycleMode(row);
                    b.setMessage(Text.literal(StoryDialogContentScreen.modeLabel(row)));
                }).dimensions(left, top + 66, 84, 18).build()).active = index != 0;

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            row.speaker = speakerField.getText().trim();
            row.message = messageField.getText().trim();
            row.delaySeconds = StoryDialogContentScreen.sanitizeDelay(delayField.getText().trim(), row.auto);
            parent.normalizeOrders();
            close();
        }).dimensions(left + panelWidth - 146, top + 66, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 66, 70, 18).build());
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 102;
        context.drawCenteredTextWithShadow(this.textRenderer, "Phrase #" + row.order + " editor", cx, top, 0xFFFFFF);
        speakerField.render(context, mouseX, mouseY, delta);
        messageField.render(context, mouseX, mouseY, delta);
        delayField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
