package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.armor.model.SuperMarioHairUniModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SuperMarioHairUniArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairUniArmorRenderer() {
        super(new SuperMarioHairUniModel());
    }
}