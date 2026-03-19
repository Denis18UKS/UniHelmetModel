package com.z_mods.atm.client.render;

import com.z_mods.atm.client.model.ScarabeyModel;
import com.z_mods.atm.entities.ScarabeyEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ScarabeyRenderer extends GeoEntityRenderer<ScarabeyEntity> {

    public ScarabeyRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ScarabeyModel());
    }
}
