package com.dvsh_mods.uni_workwear_models.client.model;

import com.dvsh_mods.uni_workwear_models.entities.AkumaEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class AkumaModel extends GeoModel<AkumaEntity> {
    @Override
    public Identifier getModelResource(AkumaEntity animatable) {
        return Identifier.of(MOD_ID, "geo/entity/akuma.geo.json");
    }

    @Override
    public Identifier getTextureResource(AkumaEntity animatable) {
        return Identifier.of(MOD_ID, "textures/entity/akyma.png");
    }

    @Override
    public Identifier getAnimationResource(AkumaEntity animatable) {
        return Identifier.of(MOD_ID, "models/animations/akyma_flight.animation.json");
    }
}
