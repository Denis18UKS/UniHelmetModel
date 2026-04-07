package com.z_mods.atm.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class GhostRoleTransitionHud {
    private GhostRoleTransitionHud() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(GhostRoleTransitionHud::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        if (!GhostRoleTransitionState.isActive()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        int alpha = (int) (GhostRoleTransitionState.alpha() * 255.0F) << 24;
        context.fill(0, 0, width, height, alpha | 0x140814);
        context.fill(0, height / 2 - 1, width, height / 2 + 1, (alpha & 0xFC000000) | 0x664466);
        if (client.player != null) {
            context.drawCenteredTextWithShadow(client.textRenderer, client.player.getName(), width / 2, height / 2 - 20, 0xE8D0E8);
        }
    }
}
