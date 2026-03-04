package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class BlackoutScreen extends Screen {
    private int ticksLeft;

    public BlackoutScreen(int ticks) {
        super(Text.empty());
        this.ticksLeft = Math.max(1, ticks);
    }

    @Override
    public void tick() {
        ticksLeft--;
        if (ticksLeft <= 0) {
            close();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF000000);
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
