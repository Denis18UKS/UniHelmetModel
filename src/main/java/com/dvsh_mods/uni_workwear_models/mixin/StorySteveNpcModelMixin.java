package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.model.StorySteveNpcModel;
import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

@Mixin(StorySteveNpcModel.class)
public class StorySteveNpcModelMixin {
    @Inject(method = "getTextureResource", at = @At("HEAD"), cancellable = true)
    private void uni_workwear_models$overrideNpcSkin(StorySteveNpcEntity animatable,
                                                      CallbackInfoReturnable<Identifier> cir) {
        String override = animatable.skinOverride();
        if (override == null || override.isBlank()) {
            return;
        }

        String skin = override.trim();
        if (skin.startsWith("igrok")) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/skins/npc_squadgame/" + skin + ".png"));
            return;
        }

        if ("reklamzhik_steve".equalsIgnoreCase(skin)) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/entity/reklamzhik_steve.png"));
            return;
        }

        cir.setReturnValue(Identifier.of(MOD_ID, "textures/skins/" + skin + ".png"));
    }
}
