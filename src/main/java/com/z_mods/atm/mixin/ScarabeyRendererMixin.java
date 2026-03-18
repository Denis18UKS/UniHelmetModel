package com.dvsh_mods.uni_workwear_models.mixin;

import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mixin(GeoEntityRenderer.class)
public class ScarabeyRendererMixin {

    private static final Identifier PETRIFIED_TEXTURE =
            Identifier.of("uni_workwear_models", "textures/entity/scarabey_stone.png");

    /**
     * Внедряется в метод getTextureLocation и возвращает текстуру окаменелого жука.
     */
    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void uniworkwear$swapTexture(GeoAnimatable animatable, CallbackInfoReturnable<Identifier> cir) {
        if (animatable instanceof ScarabeyEntity entity && entity.isPetrified()) {
            cir.setReturnValue(PETRIFIED_TEXTURE);
        }
    }
}