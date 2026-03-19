package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.RickHairItem;
import com.z_mods.atm.armor.model.RickHairFixModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RickHairFixArmorRenderer extends GeoArmorRenderer<RickHairItem> {
    public RickHairFixArmorRenderer() {
        super(new RickHairFixModel());
    }
}