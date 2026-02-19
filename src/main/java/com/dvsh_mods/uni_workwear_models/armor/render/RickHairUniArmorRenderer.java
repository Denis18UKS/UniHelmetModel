package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.RickHairItem;
import com.dvsh_mods.uni_workwear_models.armor.model.RickHairUniModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RickHairUniArmorRenderer extends GeoArmorRenderer<RickHairItem> {
    public RickHairUniArmorRenderer() {
        super(new RickHairUniModel());
    }
}