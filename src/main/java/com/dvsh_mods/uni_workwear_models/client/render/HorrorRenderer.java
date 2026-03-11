package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.HorrorModel;
import com.dvsh_mods.uni_workwear_models.entities.HorrorEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HorrorRenderer extends GeoEntityRenderer<HorrorEntity> {
    public HorrorRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HorrorModel());
    }
}
