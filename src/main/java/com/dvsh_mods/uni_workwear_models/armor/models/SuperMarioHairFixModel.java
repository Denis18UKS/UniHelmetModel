package com.dvsh_mods.uni_workwear_models.armor.model;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class SuperMarioHairFixModel extends GeoModel<SuperMarioHairItem> {
    @Override
    public Identifier getModelResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "geo/armor/mario_hair_fixplay.geo.json");
    }

    @Override
    public Identifier getTextureResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "textures/armor/mario_hair_fixplay.png");
    }

    @Override
    public Identifier getAnimationResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "animations/armor/mario_hair.animation.json");
    }
}