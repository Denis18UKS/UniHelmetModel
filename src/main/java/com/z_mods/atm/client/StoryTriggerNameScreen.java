package com.z_mods.atm.client;

import com.z_mods.atm.network.SubmitStoryTriggerNamePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class StoryTriggerNameScreen extends Screen {
    private final String modeName;
    private final String suggestedName;
    private TextFieldWidget nameField;

    public StoryTriggerNameScreen(String modeName, String suggestedName) {
        super(Text.literal("РРјСЏ story trigger"));
        this.modeName = modeName;
        this.suggestedName = suggestedName == null ? "" : suggestedName;
    }

    @Override
    protected void init() {
        int boxWidth = 220;
        int centerX = this.width / 2;
        int y = this.height / 2 - 10;

        nameField = new TextFieldWidget(this.textRenderer, centerX - boxWidth / 2, y, boxWidth, 20, Text.literal("РРјСЏ"));
        nameField.setMaxLength(64);
        nameField.setText(suggestedName);
        addSelectableChild(nameField);
        setInitialFocus(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("РЎРѕС…СЂР°РЅРёС‚СЊ"), button -> submit())
                .dimensions(centerX - boxWidth / 2, y + 28, 106, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("РћС‚РјРµРЅР°"), button -> close())
                .dimensions(centerX + 4, y + 28, 106, 20)
                .build());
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
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            return;
        }
        if (ClientPlayNetworking.canSend(SubmitStoryTriggerNamePayload.ID)) {
            ClientPlayNetworking.send(new SubmitStoryTriggerNamePayload(name));
        }
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, "РќРѕРІС‹Р№ РѕР±СЉРµРєС‚: " + modeName, this.width / 2, this.height / 2 - 34, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Р’РІРµРґРёС‚Рµ РёРјСЏ С‚РѕС‡РєРё, РѕР±Р»Р°СЃС‚Рё РёР»Рё РјР°СЂС€СЂСѓС‚Р°", this.width / 2, this.height / 2 - 22, 0xB8B8B8);
        nameField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
