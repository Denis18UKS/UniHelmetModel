package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class BossFightHudRenderer {
    private static final Identifier TEX =
            Identifier.of(UniWorkwearModels.MOD_ID, "textures/gui/fred_akuma_bossbar.png");

    private BossFightHudRenderer() {}

    public static void register() {
        HudRenderCallback.EVENT.register(BossFightHudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        if (!BossFightHudState.visible()) {
            return;
        }

        int screenW = client.getWindow().getScaledWidth();
        int barW = 182;
        int barH = 16;
        int x = (screenW - barW) / 2;
        int y = 12;

        // Empty (bottom half)
        context.drawTexture(TEX, x, y, 0, 16, barW, barH, 256, 32);

        // Full (top half) cropped by progress
        int fillW = Math.round(barW * BossFightHudState.progress());
        if (fillW > 0) {
            context.drawTexture(TEX, x, y, 0, 0, fillW, barH, 256, 32);
        }

        // Stage separators
        int stages = BossFightHudState.stages();
        if (stages > 1) {
            for (int i = 1; i < stages; i++) {
                int sx = x + (barW * i) / stages;
                context.fill(sx, y + 2, sx + 1, y + barH - 2, 0xAA000000);
            }
        }

        String text = "Fred " + BossFightHudState.stage() + "/" + BossFightHudState.stages();
        context.drawTextWithShadow(client.textRenderer, text,
                x + barW / 2 - client.textRenderer.getWidth(text) / 2, y - 10, 0xFFFFFF);
    }
}
