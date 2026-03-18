package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.AkumaModel;
import com.dvsh_mods.uni_workwear_models.entities.AkumaEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AkumaRenderer extends GeoEntityRenderer<AkumaEntity> {
    public AkumaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AkumaModel());
    }
}
