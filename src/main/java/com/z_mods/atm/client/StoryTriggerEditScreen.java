package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryTriggerEditorPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryTriggerEditScreen extends Screen {
    private final StoryTriggerEditorScreen parent;
    private final String modeKey;
    private final String modeName;
    private final String positionSummary;
    private final StoryTriggerEditorScreen.Entry entry;

    private TextFieldWidget nameField;
    private TextFieldWidget commandsField;
    private boolean visibleValue;
    private boolean enabledValue;
    private boolean oneShotValue;

    public StoryTriggerEditScreen(StoryTriggerEditorScreen parent, String modeKey, String modeName,
                                  String positionSummary, StoryTriggerEditorScreen.Entry entry) {
        super(Text.literal("Trigger Edit"));
        this.parent = parent;
        this.modeKey = modeKey;
        this.modeName = modeName;
        this.positionSummary = positionSummary;
        this.entry = entry;
        this.visibleValue = entry.visible;
        this.enabledValue = entry.enabled;
        this.oneShotValue = entry.oneShot;
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(280, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 88;

        nameField = new TextFieldWidget(this.textRenderer, left, top, panelWidth, 18, Text.literal("Trigger Name"));
        nameField.setMaxLength(128);
        nameField.setText(entry.name);
        addSelectableChild(nameField);

        commandsField = new TextFieldWidget(this.textRenderer, left, top + 22, panelWidth, 18, Text.literal("Command(s)"));
        commandsField.setMaxLength(512);
        commandsField.setText(entry.commands == null ? "" : entry.commands);
        addSelectableChild(commandsField);

        addDrawableChild(ButtonWidget.builder(buttonText("Visible", visibleValue), button -> {
            visibleValue = !visibleValue;
            button.setMessage(buttonText("Visible", visibleValue));
        }).dimensions(left, top + 46, 90, 18).build());

        addDrawableChild(ButtonWidget.builder(buttonText("Enabled", enabledValue), button -> {
            enabledValue = !enabledValue;
            button.setMessage(buttonText("Enabled", enabledValue));
        }).dimensions(left + 95, top + 46, 90, 18).build());

        addDrawableChild(ButtonWidget.builder(buttonText("OneShot", oneShotValue), button -> {
            oneShotValue = !oneShotValue;
            button.setMessage(buttonText("OneShot", oneShotValue));
        }).dimensions(left + 190, top + 46, 90, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> submit(false))
                .dimensions(left, top + 72, 90, 18).build());

        ButtonWidget deleteButton = addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), b -> submit(true))
                .dimensions(left + 95, top + 72, 70, 18).build());
        deleteButton.active = !entry.originalName.isBlank();

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(left + 170, top + 72, 80, 18).build());
    }

    private void submit(boolean deleteRequested) {
        entry.name = nameField.getText().trim();
        entry.visible = visibleValue;
        entry.enabled = enabledValue;
        entry.oneShot = oneShotValue;
        entry.commands = commandsField == null ? "" : commandsField.getText().trim();

        if (!ClientPlayNetworking.canSend(SubmitStoryTriggerEditorPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(new SubmitStoryTriggerEditorPayload(
                entry.originalName,
                entry.name,
                entry.visible,
                entry.enabled,
                entry.oneShot,
                entry.commands,
                entry.anchorName,
                deleteRequested
        ));
        if (client != null) {
            client.setScreen(null);
        }
    }

    private static Text buttonText(String key, boolean value) {
        return Text.literal(key + ": " + (value ? "ON" : "OFF"));
    }

    @Override
    public void close() {
        if (client != null) {
            parent.reopenFromChild();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 92;
        context.drawCenteredTextWithShadow(this.textRenderer, "Trigger Edit | " + modeName + " | " + modeKey, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Position: " + positionSummary, cx, top + 11, 0xB8B8B8);
        context.drawCenteredTextWithShadow(this.textRenderer, "Command(s): /tp ... ;; /say ...", cx, top + 22, 0xD6D6A0);
        nameField.render(context, mouseX, mouseY, delta);
        commandsField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
