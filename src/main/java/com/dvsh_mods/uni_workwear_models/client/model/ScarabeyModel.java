package com.dvsh_mods.uni_workwear_models.client.model;

import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ScarabeyModel extends GeoModel<ScarabeyEntity> {
    @Override
    public Identifier getModelResource(ScarabeyEntity object) {
        return Identifier.of(MOD_ID, "geo/entity/scarabey.geo.json");
    }

    @Override
    public Identifier getTextureResource(ScarabeyEntity object) {
        return Identifier.of(MOD_ID, "textures/entity/scarabey.png");
    }

    @Override
    public Identifier getAnimationResource(ScarabeyEntity object) {
        return Identifier.of(MOD_ID, "animations/entity/scarabey.animation.json");
    }
}
