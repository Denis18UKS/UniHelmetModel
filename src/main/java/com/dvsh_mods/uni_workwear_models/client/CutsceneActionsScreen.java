package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.CameraMenuActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CutsceneActionsScreen extends Screen {
    private final Screen parent;

    public CutsceneActionsScreen(Screen parent) {
        super(Text.literal("Cutscene Actions"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int margin = 12;
        int gap = 6;
        int panelWidth = Math.min(320, this.width - 2 * margin);
        int left = (this.width - panelWidth) / 2;
        int rowH = 20;

        int top = margin + 20;
        addBtn(left, top, panelWidth, "Select Cutscene", () -> openCutsceneList());
        top += rowH + gap;
        addBtn(left, top, panelWidth, "Play Cutscene", () -> send("play"));
        top += rowH + gap;
        addBtn(left, top, panelWidth, "Set Start", () -> send("set_start"));
        top += rowH + gap;
        addBtn(left, top, panelWidth, "Set End", () -> send("set_end"));
        top += rowH + gap;
        addBtn(left, top, panelWidth, "Refresh", () -> send("refresh"));

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), btn -> close())
                .dimensions(this.width - margin - 60, margin, 60, 20).build());
    }

    private void addBtn(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    private void openCutsceneList() {
        MinecraftClient.getInstance().setScreen(new CutsceneListScreen(this));
    }

    private void send(String action) {
        if (!ClientPlayNetworking.canSend(CameraMenuActionPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(new CameraMenuActionPayload(
                action,
                CameraCutsceneSelection.cutsceneName(),
                CameraCutsceneSelection.cameraId()));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer,
                "Selected: " + (CameraCutsceneSelection.cutsceneName().isBlank() ? "<none>" : CameraCutsceneSelection.cutsceneName()),
                12, 12, 0xFFFFFF);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
