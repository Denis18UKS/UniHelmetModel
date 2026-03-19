package com.z_mods.atm.client.render;

import com.z_mods.atm.client.model.SgDollModel;
import com.z_mods.atm.entities.SgDollEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SgDollRenderer extends GeoEntityRenderer<SgDollEntity> {
    private static final float DOLL_SCALE = 1.6F;

    public SgDollRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new SgDollModel());
        this.withScale(DOLL_SCALE);
    }
}
