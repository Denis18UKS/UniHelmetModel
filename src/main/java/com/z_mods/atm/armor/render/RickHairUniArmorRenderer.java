package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.RickHairItem;
import com.z_mods.atm.armor.model.RickHairUniModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RickHairUniArmorRenderer extends GeoArmorRenderer<RickHairItem> {
    public RickHairUniArmorRenderer() {
        super(new RickHairUniModel());
    }
}