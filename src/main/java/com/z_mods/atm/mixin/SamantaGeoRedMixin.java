package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.SamantaLookTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

@Mixin(GeoEntityRenderer.class)
public class SamantaGeoRedMixin {

    @Inject(method = "getRenderColor", at = @At("RETURN"), cancellable = true, remap = false)
    private void onGetRenderColor(Entity animatable, float partialTick, int packedLight,
            CallbackInfoReturnable<Color> cir) {

        if (animatable instanceof MobEntity mob && mob.getWorld().isClient) {

            float progress = SamantaLookTracker.getProgress(mob);

            if (progress > 0) {
                Color original = cir.getReturnValue();

                int r = original.getRed();
                int g = original.getGreen();
                int b = original.getBlue();
                int a = original.getAlpha();

                g = (int) (g * (1.0f - progress));
                b = (int) (b * (1.0f - progress));

                r = (int) (r + (255 - r) * progress);

                cir.setReturnValue(Color.ofRGBA(r, g, b, a));
            }
        }
    }
}