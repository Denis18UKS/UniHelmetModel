package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    
    @Inject(method = "getTexture(Lnet/minecraft/client/network/AbstractClientPlayerEntity;)Lnet/minecraft/util/Identifier;", 
            at = @At("HEAD"), 
            cancellable = true)
    private void onGetTexture(AbstractClientPlayerEntity player, CallbackInfoReturnable<Identifier> cir) {
        // Используем RoleStorage вместо RoleCommand
        String playerRole = RoleStorage.getPlayerRole(player.getUuid());
        
        if (playerRole != null) {
            Identifier customTexture = SkinManager.getSkinTexture(player.getUuid(), playerRole);
            
            if (customTexture != null) {
                cir.setReturnValue(customTexture);
            }
        }
    }
}