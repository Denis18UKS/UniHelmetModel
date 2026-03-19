package com.z_mods.atm.mixin;

import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.z_mods.atm.entities.ScarabeyEntity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mixin(GeoEntityRenderer.class)
public class ScarabeyRendererMixin {

    private static final Identifier PETRIFIED_TEXTURE =
            Identifier.of("atm", "textures/entity/scarabey_stone.png");

    /**
     * Р’РЅРµРґСЂСЏРµС‚СЃСЏ РІ РјРµС‚РѕРґ getTextureLocation Рё РІРѕР·РІСЂР°С‰Р°РµС‚ С‚РµРєСЃС‚СѓСЂСѓ РѕРєР°РјРµРЅРµР»РѕРіРѕ Р¶СѓРєР°.
     */
    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void uniworkwear$swapTexture(GeoAnimatable animatable, CallbackInfoReturnable<Identifier> cir) {
        if (animatable instanceof ScarabeyEntity entity && entity.isPetrified()) {
            cir.setReturnValue(PETRIFIED_TEXTURE);
        }
    }
}