package com.z_mods.atm.mixin;

import com.z_mods.atm.client.GhostPossessionClientState;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputPossessionMixin extends Input {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void atm$disableInputWhilePossessed(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (!GhostPossessionClientState.isTarget()) {
            return;
        }
        this.movementForward = 0.0F;
        this.movementSideways = 0.0F;
        this.jumping = false;
        this.sneaking = false;
        ci.cancel();
    }
}
