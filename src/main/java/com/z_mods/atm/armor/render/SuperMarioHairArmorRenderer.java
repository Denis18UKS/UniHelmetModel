package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.SuperMarioHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class SuperMarioHairArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/super_mario_hair")));
    }
}
