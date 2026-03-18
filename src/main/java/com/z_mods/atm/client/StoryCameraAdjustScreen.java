package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.SubmitCameraAdjustPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class StoryCameraAdjustScreen extends Screen {
    private static final double[] POS_STEPS = new double[]{0.1, 0.25, 0.5, 1.0};
    private static final float[] ROT_STEPS = new float[]{1.0F, 2.5F, 5.0F, 15.0F};

    private final int entityId;
    private int posStepIndex = 0;
    private int rotStepIndex = 1;

    public StoryCameraAdjustScreen(int entityId) {
        super(Text.literal("Camera Adjust"));
        this.entityId = entityId;
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(260, this.width - 20);
        int left = this.width / 2 - panelWidth / 2;
        int top = this.height / 2 - 80;

        addDrawableChild(ButtonWidget.builder(Text.literal("Pos Step: " + POS_STEPS[posStepIndex]), b -> {
            posStepIndex = (posStepIndex + 1) % POS_STEPS.length;
            b.setMessage(Text.literal("Pos Step: " + POS_STEPS[posStepIndex]));
        }).dimensions(left, top, panelWidth, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Rot Step: " + ROT_STEPS[rotStepIndex]), b -> {
            rotStepIndex = (rotStepIndex + 1) % ROT_STEPS.length;
            b.setMessage(Text.literal("Rot Step: " + ROT_STEPS[rotStepIndex]));
        }).dimensions(left, top + 22, panelWidth, 18).build());

        int mid = left + panelWidth / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("X-"), b -> send(-posStep(), 0, 0, 0, 0))
                .dimensions(mid - 70, top + 50, 36, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("X+"), b -> send(posStep(), 0, 0, 0, 0))
                .dimensions(mid + 34, top + 50, 36, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Y-"), b -> send(0, -posStep(), 0, 0, 0))
                .dimensions(mid - 70, top + 72, 36, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Y+"), b -> send(0, posStep(), 0, 0, 0))
                .dimensions(mid + 34, top + 72, 36, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Z-"), b -> send(0, 0, -posStep(), 0, 0))
                .dimensions(mid - 70, top + 94, 36, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Z+"), b -> send(0, 0, posStep(), 0, 0))
                .dimensions(mid + 34, top + 94, 36, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Yaw-"), b -> send(0, 0, 0, -rotStep(), 0))
                .dimensions(mid - 90, top + 120, 50, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Yaw+"), b -> send(0, 0, 0, rotStep(), 0))
                .dimensions(mid + 40, top + 120, 50, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Pitch-"), b -> send(0, 0, 0, 0, -rotStep()))
                .dimensions(mid - 90, top + 142, 50, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Pitch+"), b -> send(0, 0, 0, 0, rotStep()))
                .dimensions(mid + 40, top + 142, 50, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(left + panelWidth - 70, top + 166, 70, 18).build());
    }

    private double posStep() {
        return POS_STEPS[posStepIndex];
    }

    private float rotStep() {
        return ROT_STEPS[rotStepIndex];
    }

    private void send(double dx, double dy, double dz, float dyaw, float dpitch) {
        if (ClientPlayNetworking.canSend(SubmitCameraAdjustPayload.ID)) {
            ClientPlayNetworking.send(new SubmitCameraAdjustPayload(entityId, dx, dy, dz, dyaw, dpitch));
        }
    }

    @Override
    public void close() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(null);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, "Camera Adjust", this.width / 2, this.height / 2 - 100, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
