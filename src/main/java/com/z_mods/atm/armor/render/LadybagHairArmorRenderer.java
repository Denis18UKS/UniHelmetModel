package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.LadybagHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public final class LadybagHairArmorRenderer extends GeoArmorRenderer<LadybagHairItem> {
    public LadybagHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/ladybag_hair")));
    }
}
