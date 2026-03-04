package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.StartGamePressedPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class StartGameScreen extends Screen {
    private final Text buttonText;
    private final Text subtitleText;

    public StartGameScreen(String buttonText, String subtitle) {
        super(Text.empty());
        this.buttonText = Text.literal(buttonText);
        this.subtitleText = Text.literal(subtitle);
    }

    @Override
    protected void init() {
        int bw = 220;
        int bh = 28;
        int bx = this.width / 2 - bw / 2;
        int by = this.height / 2 - bh / 2;

        addDrawableChild(ButtonWidget.builder(buttonText, b -> {
            if (ClientPlayNetworking.canSend(StartGamePressedPayload.ID)) {
                ClientPlayNetworking.send(new StartGamePressedPayload());
            }
            close();
        }).dimensions(bx, by, bw, bh).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, subtitleText, width / 2, height / 2 + 24, 0xD0D0D0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
