package com.dvsh_mods.uni_workwear_models.client.model;

import com.dvsh_mods.uni_workwear_models.entities.HorrorEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class HorrorModel extends GeoModel<HorrorEntity> {
    @Override
    public Identifier getModelResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return Identifier.of(MOD_ID, "geo/entity/" + id + ".geo.json");
    }

    @Override
    public Identifier getTextureResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return Identifier.of(MOD_ID, "textures/entity/" + id + ".png");
    }

    @Override
    public Identifier getAnimationResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return Identifier.of(MOD_ID, "animations/entity/" + id + ".animation.json");
    }
}
