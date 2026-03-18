package com.dvsh_mods.uni_workwear_models.armor.model;

import com.dvsh_mods.uni_workwear_models.armor.item.RickHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class RickHairUniModel extends GeoModel<RickHairItem> {
    @Override
    public Identifier getModelResource(RickHairItem animatable) {
        return Identifier.of(MOD_ID, "geo/item/armor/rick_hair_uni.geo.json");
    }

    @Override
    public Identifier getTextureResource(RickHairItem animatable) {
        return Identifier.of(MOD_ID, "textures/item/armor/rick_hair.png");
    }

    @Override
    public Identifier getAnimationResource(RickHairItem animatable) {
        return Identifier.of(MOD_ID, "animations/item/armor/rick_hair.animation.json");
    }
}