package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.sonic.SonicSurfaceClientState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraSonicRollMixin {
    @Shadow
    private Quaternionf rotation;

    @Inject(method = "update", at = @At("TAIL"))
    private void uni_workwear_models$applySonicRoll(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        Camera self = (Camera) (Object) this;
        if (self.getFocusedEntity() != client.player) {
            return;
        }

        float roll = SonicSurfaceClientState.getCurrentRollDeg();
        if (Math.abs(roll) > 0.01F) {
            this.rotation.rotateZ((float) Math.toRadians(roll));
        }
    }
}
