package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryDialogPhaseNameScreen extends Screen {
    private final StoryDialogEditorScreen parent;
    private TextFieldWidget nameField;

    public StoryDialogPhaseNameScreen(StoryDialogEditorScreen parent) {
        super(Text.literal("New Phase"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = 240;
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 20;

        nameField = new TextFieldWidget(this.textRenderer, left, top, panelWidth, 18, Text.literal("Phase name"));
        nameField.setMaxLength(64);
        addSelectableChild(nameField);
        setInitialFocus(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> submit())
                .dimensions(left, top + 24, 116, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + 124, top + 24, 116, 18).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void submit() {
        parent.addPhaseNamed(nameField == null ? "" : nameField.getText());
        close();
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
        int top = this.height / 2 - 34;
        context.drawCenteredTextWithShadow(this.textRenderer, "Enter phase name", cx, top, 0xFFFFFF);
        if (nameField != null) {
            nameField.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
