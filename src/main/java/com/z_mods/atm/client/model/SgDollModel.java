package com.z_mods.atm.client.model;

import com.z_mods.atm.entities.SgDollEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class SgDollModel extends GeoModel<SgDollEntity> {
    @Override
    public Identifier getModelResource(SgDollEntity object) {
        return Identifier.of(MOD_ID, "geo/entity/sg_doll.geo.json");
    }

    @Override
    public Identifier getTextureResource(SgDollEntity object) {
        return Identifier.of(MOD_ID, "textures/entity/sg_doll.png");
    }

    @Override
    public Identifier getAnimationResource(SgDollEntity object) {
        if (object.isScanning()) {
            return Identifier.of(MOD_ID, "models/animations/eyesscan.animation.json");
        }
        return Identifier.of(MOD_ID, "models/animations/back_doll.animation.json");
    }
}
