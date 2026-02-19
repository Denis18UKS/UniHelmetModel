package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.RickHairItem;
import com.dvsh_mods.uni_workwear_models.armor.model.RickHairFixModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RickHairFixArmorRenderer extends GeoArmorRenderer<RickHairItem> {
    public RickHairFixArmorRenderer() {
        super(new RickHairFixModel());
    }
}