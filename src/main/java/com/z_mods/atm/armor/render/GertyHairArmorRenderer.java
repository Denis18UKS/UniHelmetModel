package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.GertyHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class GertyHairArmorRenderer extends GeoArmorRenderer<GertyHairItem> {

    public GertyHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/gerty_hair")));
    }

}