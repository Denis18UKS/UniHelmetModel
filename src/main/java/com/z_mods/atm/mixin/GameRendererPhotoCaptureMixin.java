package com.z_mods.atm.mixin;

import com.z_mods.atm.client.PhotoCameraCapture;
import com.z_mods.atm.client.PhotoCaptureRenderState;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererPhotoCaptureMixin {
    @Inject(method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V", at = @At("TAIL"))
    private void atm$finishPhotoCapture(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (PhotoCaptureRenderState.hasPendingCapture()) {
            PhotoCameraCapture.finishPendingCapture();
        }
    }
}
