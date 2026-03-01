package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class SonicHudRenderer {
    private static final Identifier FRAME = Identifier.of("uni_workwear_models", "textures/gui/golddust_frame.png");
    private static final Identifier RINGS_BG = Identifier.of("uni_workwear_models", "textures/gui/gui_rings.png");
    private static final Identifier RING_ICON = Identifier.of("uni_workwear_models", "textures/gui/sonic_gui.png");

    private static final int FRAME_TEX_W = 106;
    private static final int FRAME_TEX_H = 41;
    private static final int BG_TEX_W = 90;
    private static final int BG_TEX_H = 36;
    private static final int RING_TEX = 32;

    // Requested fixed GUI size
    private static final int FRAME_W = 16;
    private static final int FRAME_H = 16;
    private static final int BG_W = 16;
    private static final int BG_H = 16;
    private static final int RING_SIZE = 16;
    private static final int RING_GAP = 1;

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
        if (!(head.getItem() instanceof SonicHairItem)) {
            return;
        }

        int x = 12;
        int y = 12;

        context.drawTexture(FRAME, x, y, 0, 0, FRAME_W, FRAME_H, FRAME_TEX_W, FRAME_TEX_H);
        context.drawTexture(RINGS_BG, x, y, 0, 0, BG_W, BG_H, BG_TEX_W, BG_TEX_H);

        int visible = Math.min(SonicHudState.personalRings(), SonicHudState.personalGoal());
        int ringsY = y;
        for (int i = 0; i < visible; i++) {
            int ringX = x + (i * RING_GAP);
            context.drawTexture(RING_ICON, ringX, ringsY, 0, 0, RING_SIZE, RING_SIZE, RING_TEX, RING_TEX);
        }

        TextRenderer tr = client.textRenderer;
        context.drawTextWithShadow(tr,
                "Rings: " + SonicHudState.personalRings() + "/" + SonicHudState.personalGoal(),
                x + 8, y + FRAME_H + 2, 0xFFE36F);
        context.drawTextWithShadow(tr,
                SonicHudState.totalRings() + "/" + SonicHudState.totalGoal(),
                x + 8, y + FRAME_H + 11, 0x66CCFF);
    }
}
