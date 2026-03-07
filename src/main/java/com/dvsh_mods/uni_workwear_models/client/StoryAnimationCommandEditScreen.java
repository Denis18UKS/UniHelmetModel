package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryAnimationCommandEditScreen extends Screen {
    private final StoryAnimationContentScreen parent;
    private final StoryAnimationContentScreen.Row row;
    private final int index;
    private TextFieldWidget commandField;

    public StoryAnimationCommandEditScreen(StoryAnimationContentScreen parent, int index) {
        super(Text.literal("Animation Command"));
        this.parent = parent;
        this.index = index;
        this.row = parent.rowAt(index);
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(320, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 50;

        commandField = new TextFieldWidget(this.textRenderer, left, top, panelWidth, 18, Text.literal("Command after animation"));
        commandField.setMaxLength(512);
        commandField.setText(row.command == null ? "" : row.command);
        addSelectableChild(commandField);
        setInitialFocus(commandField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            row.command = commandField.getText().trim();
            close();
        }).dimensions(left + panelWidth - 146, top + 24, 70, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + panelWidth - 72, top + 24, 70, 18).build());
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
        int top = this.height / 2 - 66;
        context.drawCenteredTextWithShadow(this.textRenderer, "Command for row #" + (index + 1), cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Runs after this animation row is applied", cx, top + 10, 0xD6D6A0);
        commandField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
