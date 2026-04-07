package com.z_mods.atm.client;

import com.z_mods.atm.ghost.GhostSoundLibrary;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GhostSoundMenuScreen extends Screen {
    private final Screen parent;

    public GhostSoundMenuScreen(Screen parent) {
        super(Text.translatable("screen.atm.ghost.sound_menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = 40;
        for (String soundId : GhostSoundLibrary.ids()) {
            final String id = soundId;
            addDrawableChild(ButtonWidget.builder(
                    Text.translatable(GhostSoundLibrary.translationKey(soundId)),
                    button -> {
                        GhostTypeClientState.setSelectedSoundId(id);
                        if (client != null) {
                            client.setScreen(parent);
                        }
                    })
                    .dimensions(width / 2 - 110, y, 220, 20)
                    .build());
            y += 24;
        }

        addDrawableChild(ButtonWidget.builder(Text.translatable("button.atm.camera.close"),
                button -> {
                    if (client != null) {
                        client.setScreen(parent);
                    }
                })
                .dimensions(width / 2 - 60, height - 30, 120, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.atm.ghost.sound_selected",
                        Text.translatable(GhostSoundLibrary.translationKey(GhostTypeClientState.getSelectedSoundId()))),
                width / 2, height - 44, 0xC8C8C8);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
