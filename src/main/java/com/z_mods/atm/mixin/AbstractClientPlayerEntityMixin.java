package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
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
        String playerRole = RoleStorage.getPlayerRole(player.getUuid());

        if (playerRole == null) {
            return;
        }

        Identifier customTexture = SkinManager.getSkinTexture(player.getUuid(), playerRole);
        if (customTexture == null) {
            return;
        }

        SkinTextures original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        var model = SkinManager.getSkinModel(player.getUuid(), playerRole, original.model());
        cir.setReturnValue(new SkinTextures(
                customTexture,
                original.textureUrl(),
                original.capeTexture(),
                original.elytraTexture(),
                model,
                original.secure()
        ));
    }
}
