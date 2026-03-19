package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.SuperMarioHairItem;
import com.z_mods.atm.armor.model.SuperMarioHairUniModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SuperMarioHairUniArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairUniArmorRenderer() {
        super(new SuperMarioHairUniModel());
    }
}