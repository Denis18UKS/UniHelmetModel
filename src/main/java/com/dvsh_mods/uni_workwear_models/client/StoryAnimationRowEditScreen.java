package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryAnimationRowEditScreen extends Screen {
    private final StoryAnimationContentScreen parent;
    private final StoryAnimationContentScreen.Row row;
    private final int index;
    private TextFieldWidget delayField;

    public StoryAnimationRowEditScreen(StoryAnimationContentScreen parent, int index) {
        super(Text.literal("Animation Row Edit"));
        this.parent = parent;
        this.index = index;
        this.row = parent.rowAt(index);
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 74;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("T:" + parent.triggerLabel(row.triggerIndex)),
                b -> {
                    row.triggerIndex = (row.triggerIndex + 1) % parent.triggerCount();
                    b.setMessage(Text.literal("T:" + parent.triggerLabel(row.triggerIndex)));
                }).dimensions(left, top, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("E:" + parent.entityLabel(row.entityIndex)),
                b -> {
                    row.entityIndex = (row.entityIndex + 1) % parent.entityCount();
                    b.setMessage(Text.literal("E:" + parent.entityLabel(row.entityIndex)));
                }).dimensions(left, top + 22, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("A:" + parent.animationLabel(row.animationIndex)),
                b -> {
                    row.animationIndex = (row.animationIndex + 1) % parent.animationCount();
                    b.setMessage(Text.literal("A:" + parent.animationLabel(row.animationIndex)));
                }).dimensions(left, top + 44, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(row.enabled ? "Enabled: ON" : "Enabled: OFF"),
                b -> {
                    row.enabled = !row.enabled;
                    b.setMessage(Text.literal(row.enabled ? "Enabled: ON" : "Enabled: OFF"));
                }).dimensions(left, top + 66, 130, 18).build());

        delayField = new TextFieldWidget(this.textRenderer, left + 134, top + 66, panelWidth - 134, 18, Text.literal("sec"));
        delayField.setMaxLength(4);
        delayField.setText(row.delaySeconds);
        addSelectableChild(delayField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            row.delaySeconds = StoryAnimationContentScreen.sanitizeDelay(delayField.getText().trim());
            close();
        }).dimensions(left + panelWidth - 146, top + 90, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 90, 70, 18).build());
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
        int top = this.height / 2 - 90;
        context.drawCenteredTextWithShadow(this.textRenderer, "Animation row #" + (index + 1), cx, top, 0xFFFFFF);
        delayField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
