package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.ScarabeyModel;
import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ScarabeyRenderer extends GeoEntityRenderer<ScarabeyEntity> {

    public ScarabeyRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ScarabeyModel());
    }
}
