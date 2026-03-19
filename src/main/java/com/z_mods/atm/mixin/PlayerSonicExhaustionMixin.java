package com.z_mods.atm.mixin;

import com.z_mods.atm.armor.item.SonicHairItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerSonicExhaustionMixin {

    @Inject(method = "addExhaustion", at = @At("HEAD"), cancellable = true)
    private void atm$disableSprintHunger(float exhaustion, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.isSprinting() && player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem) {
            ci.cancel();
        }
    }
}
