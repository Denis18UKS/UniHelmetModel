package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.ScareType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ScareScreen extends Screen {

    private final Screen parent;
    private final ScareType type;

    // ========== НАСТРОЙКИ ВРЕМЕНИ ==========
    // Время показа скримера в тиках (20 тиков = 1 секунда)
    private static final int SCARE_DURATION_TICKS = 100; // 3 секунды (было 40 = 2 секунды)
    // ========================================

    private int ticks = 0;

    public ScareScreen(Screen parent, ScareType type) {
        super(Text.empty());
        this.parent = parent;
        this.type = type;
    }

    @Override
    protected void init() {
        ticks = 0;
    }

    private Identifier getTexture() {
        return switch (type) {
            case FACE1 -> Identifier.of("uni_workwear_models", "textures/gui/scare1.png");
            case FACE2 -> Identifier.of("uni_workwear_models", "textures/gui/scare2.png");
            case FACE3 -> Identifier.of("uni_workwear_models", "textures/gui/scare3.png");
            case FACE4 -> Identifier.of("uni_workwear_models", "textures/gui/scare4.png");
            case FACE5 -> Identifier.of("uni_workwear_models", "textures/gui/scare5.png");
            case FACE6 -> Identifier.of("uni_workwear_models", "textures/gui/scare6.png");
            case FACE7 -> Identifier.of("uni_workwear_models", "textures/gui/scare7.png");
            case FACE8 -> Identifier.of("uni_workwear_models", "textures/gui/scare8.png");
        };
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Чёрный фон
        context.fill(0, 0, width, height, 0xFF000000);

        // Рисуем PNG на весь экран
        context.drawTexture(
                getTexture(),
                0,
                0,
                0,
                0,
                width,
                height,
                width,
                height
        );

        ticks++;

        // Закрываем через SCARE_DURATION_TICKS (3 секунды вместо 2)
        if (ticks > SCARE_DURATION_TICKS) {
            MinecraftClient.getInstance().setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}