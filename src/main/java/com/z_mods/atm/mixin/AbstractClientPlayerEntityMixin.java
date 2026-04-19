package com.z_mods.atm.mixin;

import com.z_mods.atm.client.GhostSkinTransitionState;
import com.z_mods.atm.skin.SkinManager;
import com.z_mods.atm.util.RoleStorage;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void uniWorkwearModels$overrideSkinTextures(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;
        SkinTextures original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        Identifier resetTexture = GhostSkinTransitionState.getResetTexture(player.getUuid(), original.texture(), original.model());
        if (resetTexture != null) {
            cir.setReturnValue(new SkinTextures(
                    resetTexture,
                    original.textureUrl(),
                    original.capeTexture(),
                    original.elytraTexture(),
                    original.model(),
                    original.secure()
            ));
            return;
        }

        String playerRole = RoleStorage.getPlayerRole(player.getUuid());
        if (playerRole == null) {
            return;
        }

        Identifier customTexture = SkinManager.getSkinTexture(player.getUuid(), playerRole);
        if (customTexture == null) {
            return;
        }

        var model = SkinManager.getSkinModel(player.getUuid(), playerRole, original.model());
        Identifier texture = "ghost".equals(playerRole)
                ? GhostSkinTransitionState.getGhostTexture(player.getUuid(), original.texture(), customTexture, original.model())
                : customTexture;

        cir.setReturnValue(new SkinTextures(
                texture,
                original.textureUrl(),
                original.capeTexture(),
                original.elytraTexture(),
                model,
                original.secure()
        ));
    }
}
