package com.z_mods.atm.client;

import com.z_mods.atm.armor.keybind.KeyBindings;
import com.z_mods.atm.ghost.GhostSoundLibrary;
import com.z_mods.atm.ghost.GhostType;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GhostTypeScreen extends Screen {
    public GhostTypeScreen() {
        super(Text.translatable("screen.atm.ghost.title"));
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(
                        Text.translatable("screen.atm.ghost.sound_button"),
                        button -> {
                            if (client != null) {
                                client.setScreen(new GhostSoundMenuScreen(this));
                            }
                        })
                .dimensions(width - 150, 18, 130, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        GhostType type = GhostTypeClientState.getCurrentType();
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 28, 0xFFFFFF);

        if (type == null) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("screen.atm.ghost.none"), width / 2, height / 2 - 8, 0xC8C8C8);
            return;
        }

        int left = width / 2 - 120;
        int y = 58;
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.atm.ghost.type", Text.translatable(type.translationKey())), left, y, 0xFFFFFF);
        y += 16;
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.atm.ghost.name", GhostTypeClientState.getFormerName()), left, y, 0xFFB9D6);
        y += 16;
        context.drawText(textRenderer, Text.translatable(type.descriptionKey()), left, y, 0xB8B8B8, false);
        y += 18;
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.atm.ghost.sound_selected",
                        Text.translatable(GhostSoundLibrary.translationKey(GhostTypeClientState.getSelectedSoundId()))),
                left, y, 0xA8D8FF);
        y += 18;
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.atm.ghost.story"), left, y, 0xD8D8D8);
        y += 14;
        context.drawText(textRenderer, Text.literal(GhostTypeClientState.getDeathStory()), left, y, 0xB8B8B8, false);
        y += 28;

        drawAbility(context, left, y, 0, KeyBindings.ghostAbilityOneKey.getBoundKeyLocalizedText(), type);
        y += 34;
        drawAbility(context, left, y, 1, KeyBindings.ghostAbilityTwoKey.getBoundKeyLocalizedText(), type);
        y += 34;
        drawAbility(context, left, y, 2, KeyBindings.ghostAbilityThreeKey.getBoundKeyLocalizedText(), type);
        y += 34;
        drawAbility(context, left, y, 3, KeyBindings.ghostAbilityFourKey.getBoundKeyLocalizedText(), type);
        y += 34;
        drawAbility(context, left, y, 4, KeyBindings.ghostAbilityFiveKey.getBoundKeyLocalizedText(), type);
        y += 44;

        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.atm.ghost.open_hint", KeyBindings.openGhostMenuKey.getBoundKeyLocalizedText()),
                left, y, 0x909090);
    }

    private void drawAbility(DrawContext context, int x, int y, int slot, Text keyText, GhostType type) {
        context.drawTextWithShadow(textRenderer,
                Text.literal("[").append(keyText).append("] ").append(Text.translatable(type.abilityNameKey(slot))),
                x, y, 0xFFE69A);
        context.drawText(textRenderer, Text.translatable(type.abilityDescKey(slot)), x, y + 14, 0xC8C8C8, false);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
