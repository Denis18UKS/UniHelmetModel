package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public final class SonicHairArmorRenderer extends GeoArmorRenderer<SonicHairItem> {
    public SonicHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/sonic_hair")));
        this.withScale(1.3F);
    }
}
