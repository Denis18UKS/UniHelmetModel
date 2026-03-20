package com.z_mods.atm.client.model;

import com.z_mods.atm.client.PhotoCaptureRenderState;
import com.z_mods.atm.entities.HorrorEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class HorrorModel extends GeoModel<HorrorEntity> {
    @Override
    public Identifier getModelResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return Identifier.of(MOD_ID, "geo/entity/" + id + ".geo.json");
    }

    @Override
    public Identifier getTextureResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        if ("ghost_women".equals(id) && PhotoCaptureRenderState.isCapturingPhoto()) {
            return Identifier.of(MOD_ID, "textures/entity/ghost_women_silhouette.png");
        }
        return Identifier.of(MOD_ID, "textures/entity/" + id + ".png");
    }

    @Override
    public Identifier getAnimationResource(HorrorEntity object) {
        String id = Registries.ENTITY_TYPE.getId(object.getType()).getPath();
        return Identifier.of(MOD_ID, "animations/entity/" + id + ".animation.json");
    }
}
