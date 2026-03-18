package com.dvsh_mods.uni_workwear_models.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public final class StartTransitionClientState {
    private static int totalTicks = 0;
    private static int ticksLeft = 0;
    private static float prevAlpha = 0.0F;
    private static float alpha = 0.0F;
    private static boolean forceHudHidden = false;
    private static boolean hudOverrideActive = false;
    private static boolean previousHudHidden = false;
    private static final List<OverlayLine> OVERLAY_LINES = new ArrayList<>();

    private record OverlayLine(String message, int color, int ticksLeft) {}

    private StartTransitionClientState() {
    }

    public static void start(int ticks, boolean forceHud) {
        totalTicks = Math.max(1, ticks);
        ticksLeft = totalTicks;
        prevAlpha = 0.0F;
        alpha = 0.0F;
        forceHudHidden = forceHud;
        if (forceHudHidden) {
            applyHudOverride();
        }
    }

    public static void tick() {
        prevAlpha = alpha;
        if (ticksLeft <= 0) {
            alpha = 0.0F;
            if (hudOverrideActive) {
                restoreHudOverride();
            }
            tickOverlayLines();
            return;
        }

        if (forceHudHidden) {
            applyHudOverride();
        }

        float progress = 1.0F - (ticksLeft / (float) totalTicks);
        alpha = computeSmoothAlpha(progress);
        ticksLeft--;
        tickOverlayLines();
    }

    public static boolean isActive() {
        return ticksLeft > 0 || alpha > 0.001F || prevAlpha > 0.001F;
    }

    public static float getLerpedAlpha(float tickDelta) {
        return MathHelper.clamp(MathHelper.lerp(tickDelta, prevAlpha, alpha), 0.0F, 1.0F);
    }

    public static void addOverlayMessage(String message, int color, int ttlTicks) {
        OVERLAY_LINES.add(new OverlayLine(message, color, Math.max(1, ttlTicks)));
    }

    public static void renderOverlayMessages(DrawContext context) {
        if (OVERLAY_LINES.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer tr = client.textRenderer;
        int lineHeight = tr.fontHeight + 2;
        int y = context.getScaledWindowHeight() - 54;
        for (int i = OVERLAY_LINES.size() - 1; i >= 0; i--) {
            OverlayLine line = OVERLAY_LINES.get(i);
            context.drawTextWithShadow(tr, line.message(), 8, y, line.color());
            y -= lineHeight;
        }
    }

    private static float computeSmoothAlpha(float progress) {
        // Faster fade-in so blackout is almost complete by countdown "2".
        // Fade in (0..18%), hold (18..62%), fade out (62..100%).
        if (progress < 0.18F) {
            return progress / 0.18F;
        }
        if (progress < 0.62F) {
            return 1.0F;
        }
        return 1.0F - ((progress - 0.62F) / 0.38F);
    }

    private static void tickOverlayLines() {
        for (int i = OVERLAY_LINES.size() - 1; i >= 0; i--) {
            OverlayLine line = OVERLAY_LINES.get(i);
            int left = line.ticksLeft() - 1;
            if (left <= 0) {
                OVERLAY_LINES.remove(i);
            } else {
                OVERLAY_LINES.set(i, new OverlayLine(line.message(), line.color(), left));
            }
        }
    }

    private static void applyHudOverride() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null) return;
        if (!hudOverrideActive) {
            previousHudHidden = client.options.hudHidden;
            hudOverrideActive = true;
        }
        client.options.hudHidden = true;
    }

    private static void restoreHudOverride() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.options == null) return;
        client.options.hudHidden = previousHudHidden;
        hudOverrideActive = false;
        forceHudHidden = false;
    }
}
