package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.StartTransitionClientState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class StartTransitionHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void uni_workwear_models$renderStartTransitionFade(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!StartTransitionClientState.isActive()) {
            return;
        }

        float alpha = StartTransitionClientState.getLerpedAlpha(tickCounter.getTickDelta(false));
        if (alpha <= 0.001F) {
            return;
        }

        int a = Math.max(0, Math.min(255, (int) (alpha * 255.0F)));
        context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), (a << 24));
        StartTransitionClientState.renderOverlayMessages(context);
    }
}
