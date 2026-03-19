package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.SuperMarioHairItem;
import com.z_mods.atm.armor.model.SuperMarioHairFixModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SuperMarioHairFixArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairFixArmorRenderer() {
        super(new SuperMarioHairFixModel());
    }
}