package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.GorgonaHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public final class GargonaHairArmorRenderer extends GeoArmorRenderer<GorgonaHairItem> {
    public GargonaHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/gorgona_hair")));
    }
}
