package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.GertyHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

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
