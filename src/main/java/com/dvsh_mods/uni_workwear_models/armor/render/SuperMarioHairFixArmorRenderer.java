package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.armor.model.SuperMarioHairFixModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SuperMarioHairFixArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairFixArmorRenderer() {
        super(new SuperMarioHairFixModel());
    }
}