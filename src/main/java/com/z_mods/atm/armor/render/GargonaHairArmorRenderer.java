package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.GorgonaHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class GargonaHairArmorRenderer extends GeoArmorRenderer<GorgonaHairItem> {
    public GargonaHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/gorgona_hair")));
    }
}
