package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.CameraMenuActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class CameraActionsScreen extends Screen {
    private final Screen parent;
    private final boolean refreshOnOpen;
    private TextFieldWidget nameField;

    public CameraActionsScreen(Screen parent) {
        this(parent, false);
    }

    public CameraActionsScreen(Screen parent, boolean refreshOnOpen) {
        super(Text.literal("Camera Actions"));
        this.parent = parent;
        this.refreshOnOpen = refreshOnOpen;
    }

    @Override
    protected void init() {
        int margin = 12;
        int gap = 6;
        int panelWidth = Math.min(360, this.width - 2 * margin);
        int left = (this.width - panelWidth) / 2;
        int colW = (panelWidth - gap) / 2;
        int rowH = 20;

        int nameY = margin + 10;
        nameField = new TextFieldWidget(this.textRenderer, left, nameY, panelWidth, 20, Text.literal(""));
        nameField.setMaxLength(64);
        this.addSelectableChild(nameField);

        int top = nameY + 28;
        addBtn(left, top, colW, "Select Camera", () -> openCameraList());
        addBtn(left + colW + gap, top, colW, "Spawn Camera", () -> send("spawn"));

        top += rowH + gap;
        addBtn(left, top, colW, "Edit Camera", () -> send("edit"));
        addBtn(left + colW + gap, top, colW, "View/Stop", () -> send("view_toggle"));

        top += rowH + gap;
        addBtn(left, top, colW, "Record Start/Stop", () -> send("record_toggle"));
        addBtn(left + colW + gap, top, colW, "Name Camera", () -> send("set_camera_name"));

        top += rowH + gap;
        addBtn(left, top, colW, "Delete Camera", () -> send("delete_camera"));
        addBtn(left + colW + gap, top, colW, "Refresh", () -> send("refresh"));

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), btn -> close())
                .dimensions(this.width - margin - 60, margin, 60, 20).build());

        if (refreshOnOpen) {
            send("refresh");
        }
    }

    private void addBtn(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    private void openCameraList() {
        MinecraftClient.getInstance().setScreen(new CameraListScreen(this));
    }

    private void send(String action) {
        if (!ClientPlayNetworking.canSend(CameraMenuActionPayload.ID)) {
            return;
        }
        String name = nameField == null ? "" : nameField.getText();
        ClientPlayNetworking.send(new CameraMenuActionPayload(
                action,
                name == null ? "" : name,
                CameraCutsceneSelection.cameraId()));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer, "Name", nameField.getX(), nameField.getY() - 10, 0xFFFFFF);
        if (nameField != null) {
            nameField.render(context, mouseX, mouseY, delta);
        }
        context.drawTextWithShadow(this.textRenderer,
                "Selected: " + (CameraCutsceneSelection.cameraName().isBlank() ? "<none>" : CameraCutsceneSelection.cameraName()),
                nameField.getX(), nameField.getY() - 26, 0xFFFFFF);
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
