package com.dvsh_mods.uni_workwear_models.client.model;

import com.dvsh_mods.uni_workwear_models.entities.EgyptNpcEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class EgyptNpcModel extends GeoModel<EgyptNpcEntity> {
    @Override
    public Identifier getModelResource(EgyptNpcEntity animatable) {
        String typePath = Registries.ENTITY_TYPE.getId(animatable.getType()).getPath();
        return switch (typePath) {
            case "egypth_anubis" -> Identifier.of(MOD_ID, "geo/entity/egypth_anubis.geo.json");
            case "egypth_bastet" -> Identifier.of(MOD_ID, "geo/entity/egypth_bastet.geo.json");
            case "egypth_horus" -> Identifier.of(MOD_ID, "geo/entity/egypth_horus.geo.json");
            default -> Identifier.of(MOD_ID, "geo/entity/egypth_anubis.geo.json");
        };
    }

    @Override
    public Identifier getTextureResource(EgyptNpcEntity animatable) {
        String typePath = Registries.ENTITY_TYPE.getId(animatable.getType()).getPath();
        return switch (typePath) {
            case "egypth_anubis" -> Identifier.of(MOD_ID, "textures/entity/egypth_anubis.png");
            case "egypth_bastet" -> Identifier.of(MOD_ID, "textures/entity/egypth_bastet.png");
            case "egypth_horus" -> Identifier.of(MOD_ID, "textures/entity/egypth_horus.png");
            default -> Identifier.of(MOD_ID, "textures/entity/egypth_anubis.png");
        };
    }

    @Override
    public Identifier getAnimationResource(EgyptNpcEntity animatable) {
        return Identifier.of(MOD_ID, "animations/entity/egypth_combat.animation.json");
    }
}
