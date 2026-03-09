package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.armor.item.GorgonaHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.RickHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class SonicHudRenderer {
    private static final Identifier RINGS_BG = Identifier.of("uni_workwear_models", "textures/gui/gui_rings.png");
    private static final Identifier RING_ICON = Identifier.of("uni_workwear_models", "textures/gui/sonic_gui.png");
    private static final Identifier GORGONA_FRAME = Identifier.of("uni_workwear_models", "textures/gui/golddust_frame.png");
    private static final Identifier MARIO_FRAME = Identifier.of("uni_workwear_models", "textures/gui/mario_gui.png");
    private static final Identifier RICK_FRAME = Identifier.of("uni_workwear_models", "textures/gui/reaktivi_balans.png");

    private static final int MARGIN_X = 12;
    private static final int MARGIN_Y = 12;

    private SonicHudRenderer() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(SonicHudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        ItemStack head = client.player.getEquippedStack(EquipmentSlot.HEAD);
        float scale = hudScale(client);

        if (head.getItem() instanceof SonicHairItem) {
            drawSonic(context, client, scale);
            return;
        }
        if (head.getItem() instanceof GorgonaHairItem) {
            drawSimpleCounter(context, client, scale, GORGONA_FRAME, 106, 41,
                    "x" + SonicHudState.gorgonaDust(), 0xF5D56B);
            return;
        }
        if (head.getItem() instanceof SuperMarioHairItem) {
            drawSimpleCounter(context, client, scale, MARIO_FRAME, 32, 32,
                    "x" + SonicHudState.marioCoins(), 0xFFD35A);
            return;
        }
        if (head.getItem() instanceof RickHairItem) {
            drawSimpleCounter(context, client, scale, RICK_FRAME, 54, 34,
                    "x" + SonicHudState.reactiveBalance(), 0x7CFF79);
        }
    }

    private static float hudScale(MinecraftClient client) {
        int width = client.getWindow().getScaledWidth();
        float scale = width / 1920.0f;
        if (scale < 0.9f) {
            return 0.9f;
        }
        if (scale > 1.35f) {
            return 1.35f;
        }
        return scale;
    }

    private static void drawSonic(DrawContext context, MinecraftClient client, float scale) {
        int texW = 90;
        int texH = 36;
        int icon = 16;
        int gap = 10;
        int width = client.getWindow().getScaledWidth();
        int x = (int) ((width - MARGIN_X) / scale) - texW;
        int y = (int) (MARGIN_Y / scale);

        context.getMatrices().push();
        context.getMatrices().scale(scale, scale, 1.0f);

        context.drawTexture(RINGS_BG, x, y, 0, 0, texW, texH, texW, texH);

        int visible = Math.min(SonicHudState.personalRings(), SonicHudState.personalGoal());
        int startX = x + 7;
        int ringsY = y + 10;
        for (int i = 0; i < visible; i++) {
            context.drawTexture(RING_ICON, startX + i * gap, ringsY, 0, 0, icon, icon, 32, 32);
        }

        context.drawTextWithShadow(client.textRenderer,
                "x" + SonicHudState.personalRings(),
                x + texW - 22, y + 23, 0xFF6A2B);

        context.getMatrices().pop();
    }

    private static void drawSimpleCounter(
            DrawContext context,
            MinecraftClient client,
            float scale,
            Identifier texture,
            int texW,
            int texH,
            String text,
            int color
    ) {
        int width = client.getWindow().getScaledWidth();
        int x = (int) ((width - MARGIN_X) / scale) - texW;
        int y = (int) (MARGIN_Y / scale);

        context.getMatrices().push();
        context.getMatrices().scale(scale, scale, 1.0f);

        context.drawTexture(texture, x, y, 0, 0, texW, texH, texW, texH);
        context.drawTextWithShadow(client.textRenderer, text, x + texW + 4, y + (texH / 2) - 4, color);

        context.getMatrices().pop();
    }
}
