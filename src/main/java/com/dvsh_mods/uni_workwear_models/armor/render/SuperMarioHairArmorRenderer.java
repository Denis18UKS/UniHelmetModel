package com.dvsh_mods.uni_workwear_models.armor.render;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public final class SuperMarioHairArmorRenderer extends GeoArmorRenderer<SuperMarioHairItem> {
    public SuperMarioHairArmorRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.of(MOD_ID, "armor/super_mario_hair")));
    }
}
