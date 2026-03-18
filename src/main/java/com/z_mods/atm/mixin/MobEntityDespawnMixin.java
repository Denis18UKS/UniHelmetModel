package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.command.DespawnCommand;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public class MobEntityDespawnMixin {
    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void uni_workwear_models$checkDespawnNoop(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        if (self.getCommandTags().contains(DespawnCommand.NO_DESPAWN_TAG)) {
            ci.cancel();
        }
    }

    @Inject(method = "canImmediatelyDespawn", at = @At("HEAD"), cancellable = true)
    private void uni_workwear_models$preventImmediateDespawn(double distanceSquared, CallbackInfoReturnable<Boolean> cir) {
        MobEntity self = (MobEntity) (Object) this;
        if (self.getCommandTags().contains(DespawnCommand.NO_DESPAWN_TAG)) {
            cir.setReturnValue(false);
        }
    }
}
