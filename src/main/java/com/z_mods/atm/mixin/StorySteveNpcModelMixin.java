package com.z_mods.atm.mixin;

import com.z_mods.atm.client.model.StorySteveNpcModel;
import com.z_mods.atm.entities.StorySteveNpcEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

@Mixin(StorySteveNpcModel.class)
public class StorySteveNpcModelMixin {
    @Inject(method = "getTextureResource", at = @At("HEAD"), cancellable = true)
    private void atm$overrideNpcSkin(StorySteveNpcEntity animatable,
                                                      CallbackInfoReturnable<Identifier> cir) {
        String override = animatable.skinOverride();
        if (override == null || override.isBlank()) {
            return;
        }

        String skin = override.trim().toLowerCase(Locale.ROOT);
        if ("fred_yizli".equals(skin) || "fred_bruki_akuma".equals(skin) || "frontman_steve".equals(skin)) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/skins/" + skin + ".png"));
            return;
        }

        if (skin.startsWith("igrok")) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/skins/npc_squadgame/" + skin + ".png"));
            return;
        }

        if ("reklamzhik_steve".equalsIgnoreCase(skin)) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/entity/reklamzhik_steve.png"));
            return;
        }

        if (skin.matches("[a-z0-9_./-]+")) {
            cir.setReturnValue(Identifier.of(MOD_ID, "textures/skins/" + skin + ".png"));
        }
    }
}
