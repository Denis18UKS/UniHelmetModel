package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitStoryTriggerEditorPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryTriggerEditorScreen extends Screen {
    private final String originalName;
    private final String initialName;
    private final String modeName;
    private final String positionSummary;
    private boolean visibleValue;
    private boolean enabledValue;
    private boolean oneShotValue;

    private TextFieldWidget nameField;

    public StoryTriggerEditorScreen(String originalName, String name, String modeName, String positionSummary,
                                    boolean visible, boolean enabled, boolean oneShot) {
        super(Text.literal("Редактор trigger"));
        this.originalName = originalName == null ? "" : originalName;
        this.initialName = name == null ? "" : name;
        this.modeName = modeName;
        this.positionSummary = positionSummary;
        this.visibleValue = visible;
        this.enabledValue = enabled;
        this.oneShotValue = oneShot;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 130;
        int y = this.height / 2 - 50;
        this.nameField = new TextFieldWidget(this.textRenderer, left, y, 260, 20, Text.literal("Имя trigger"));
        this.nameField.setMaxLength(128);
        this.nameField.setText(initialName);
        addSelectableChild(nameField);

        addDrawableChild(ButtonWidget.builder(buttonText("Visible", visibleValue), button -> {
            visibleValue = !visibleValue;
            button.setMessage(buttonText("Visible", visibleValue));
        }).dimensions(left, y + 30, 84, 20).build());

        addDrawableChild(ButtonWidget.builder(buttonText("Enabled", enabledValue), button -> {
            enabledValue = !enabledValue;
            button.setMessage(buttonText("Enabled", enabledValue));
        }).dimensions(left + 88, y + 30, 84, 20).build());

        addDrawableChild(ButtonWidget.builder(buttonText("OneShot", oneShotValue), button -> {
            oneShotValue = !oneShotValue;
            button.setMessage(buttonText("OneShot", oneShotValue));
        }).dimensions(left + 176, y + 30, 84, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить"), button -> submit())
                .dimensions(left, y + 60, 128, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Отмена"), button -> close())
                .dimensions(left + 132, y + 60, 128, 20).build());
    }

    private Text buttonText(String key, boolean value) {
        return Text.literal(key + ": " + (value ? "ON" : "OFF"));
    }

    private void submit() {
        if (!ClientPlayNetworking.canSend(SubmitStoryTriggerEditorPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(new SubmitStoryTriggerEditorPayload(
                originalName,
                nameField.getText().trim(),
                visibleValue,
                enabledValue,
                oneShotValue
        ));
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 82;
        context.drawCenteredTextWithShadow(this.textRenderer, "Trigger: " + modeName, cx, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Позиция: " + positionSummary, cx, top + 12, 0xB8B8B8);
        context.drawCenteredTextWithShadow(this.textRenderer, "Диалоги и анимации теперь на отдельных инструментах", cx, top + 24, 0xD6D6A0);
        nameField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
