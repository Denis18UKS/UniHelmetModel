package com.dvsh_mods.uni_workwear_models.client.ring;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class RingCourseHudRenderer {
    private RingCourseHudRenderer() {}

    public static void register() {
        HudRenderCallback.EVENT.register(RingCourseHudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        if (!RingCourseClientState.isActive()) {
            return;
        }
        int width = client.getWindow().getScaledWidth();
        String text = "RINGS: " + RingCourseClientState.current() + "/" + RingCourseClientState.total();
        int x = width - client.textRenderer.getWidth(text) - 12;
        int y = 12;
        context.drawTextWithShadow(client.textRenderer, text, x, y, 0xFF4B4B);
    }
}
