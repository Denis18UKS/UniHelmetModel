package com.z_mods.atm.armor.model;

import com.z_mods.atm.armor.item.SuperMarioHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class SuperMarioHairFixModel extends GeoModel<SuperMarioHairItem> {
    @Override
    public Identifier getModelResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "geo/item/armor/mario_hair_fixplay.geo.json");
    }

    @Override
    public Identifier getTextureResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "textures/item/armor/super_mario_hair.png");
    }

    @Override
    public Identifier getAnimationResource(SuperMarioHairItem animatable) {
        return Identifier.of(MOD_ID, "animations/item/armor/super_mario_hair.animation.json");
    }
}