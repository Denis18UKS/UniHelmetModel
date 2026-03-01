package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerSonicExhaustionMixin {

    @Inject(method = "addExhaustion", at = @At("HEAD"), cancellable = true)
    private void uni_workwear_models$disableSprintHunger(float exhaustion, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.isSprinting() && player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem) {
            ci.cancel();
        }
    }
}
