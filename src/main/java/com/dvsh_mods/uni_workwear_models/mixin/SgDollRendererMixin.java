package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mixin(GeoEntityRenderer.class)
public class SgDollRendererMixin {

    private static final Identifier GREEN_EYES_TEXTURE =
            Identifier.of("uni_workwear_models", "textures/entity/sg_doll_greeneyes.png");
    private static final Identifier RED_EYES_TEXTURE =
            Identifier.of("uni_workwear_models", "textures/entity/sg_doll_redeyes.png");

    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void uniworkwear$swapDollEyes(GeoAnimatable animatable, CallbackInfoReturnable<Identifier> cir) {
        if (animatable instanceof SgDollEntity entity) {
            cir.setReturnValue(entity.isScanning() ? RED_EYES_TEXTURE : GREEN_EYES_TEXTURE);
        }
    }
}
