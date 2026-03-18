package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CutsceneCameraMenuScreen extends Screen {
    public CutsceneCameraMenuScreen() {
        super(Text.literal("Camera & Cutscene"));
    }

    @Override
    protected void init() {
        int margin = 12;
        int gap = 6;
        int panelWidth = Math.min(300, this.width - 2 * margin);
        int left = (this.width - panelWidth) / 2;
        int rowH = 20;

        int top = margin + 18;
        addButton(left, top, panelWidth, "Camera Actions", () -> openCameraActions());
        top += rowH + gap;
        addButton(left, top, panelWidth, "Cutscene Actions", () -> openCutsceneActions());
        top += rowH + gap;
        addButton(left, top, panelWidth, "Refresh Lists", () -> openRefresh());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(this.width - margin - 70, margin, 70, 20).build());
    }

    private void addButton(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    private void openCameraActions() {
        MinecraftClient.getInstance().setScreen(new CameraActionsScreen(this));
    }

    private void openCutsceneActions() {
        MinecraftClient.getInstance().setScreen(new CutsceneActionsScreen(this));
    }

    private void openRefresh() {
        MinecraftClient.getInstance().setScreen(new CameraActionsScreen(this, true));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer,
                "Camera: " + (CameraCutsceneSelection.cameraName().isBlank() ? "<none>" : CameraCutsceneSelection.cameraName()),
                12, this.height - 28, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer,
                "Cutscene: " + (CameraCutsceneSelection.cutsceneName().isBlank() ? "<none>" : CameraCutsceneSelection.cutsceneName()),
                this.width / 2, this.height - 28, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}
