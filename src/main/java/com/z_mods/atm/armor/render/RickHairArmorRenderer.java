package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.RickHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class RickHairArmorRenderer extends GeoArmorRenderer<RickHairItem> {
    public RickHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/rick_hair")));
    }
}
