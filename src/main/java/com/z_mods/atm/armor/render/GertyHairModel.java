package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.GertyHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class GertyHairModel extends GeoModel<GertyHairItem> {

    @Override
    public Identifier getModelResource(GertyHairItem animatable) {
        return Identifier.of(MOD_ID, "geo/item/armor/gerty_hair.geo.json");
    }

    @Override
    public Identifier getTextureResource(GertyHairItem animatable) {
        return Identifier.of(MOD_ID, "textures/item/armor/gerty_hair.png");
    }

    @Override
    public Identifier getAnimationResource(GertyHairItem animatable) {
        return Identifier.of(MOD_ID, "animations/item/armor/gerty_hair.animation.json");
    }
}
