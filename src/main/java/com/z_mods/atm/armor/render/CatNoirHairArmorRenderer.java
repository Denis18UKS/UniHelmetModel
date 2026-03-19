package com.z_mods.atm.armor.render;

import com.z_mods.atm.armor.item.CatNoirHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class CatNoirHairArmorRenderer extends GeoArmorRenderer<CatNoirHairItem> {
    public CatNoirHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/catnoir_hair")));
    }
}
