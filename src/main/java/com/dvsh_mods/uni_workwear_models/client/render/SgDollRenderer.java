package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.SgDollModel;
import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SgDollRenderer extends GeoEntityRenderer<SgDollEntity> {
    private static final float DOLL_SCALE = 1.6F;

    public SgDollRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new SgDollModel());
        this.withScale(DOLL_SCALE);
    }
}
