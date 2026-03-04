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
        String typePath = net.minecraft.registry.Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return switch (typePath) {
            case "akyma" -> Identifier.of(MOD_ID, "textures/entity/akyma.png");
            case "egypth_anubis" -> Identifier.of(MOD_ID, "textures/entity/egypth_anubis.png");
            case "egypth_bastet" -> Identifier.of(MOD_ID, "textures/entity/egypth_bastet.png");
            case "egypth_horus" -> Identifier.of(MOD_ID, "textures/entity/egypth_horus.png");
            default -> Identifier.of(MOD_ID, "textures/entity/scarabey.png");
        };
    }

    @Override
    public Identifier getAnimationResource(ScarabeyEntity object) {
        return Identifier.of(MOD_ID, "animations/entity/scarabey.animation.json");
    }
}
