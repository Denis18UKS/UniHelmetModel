package com.z_mods.atm.client.render;

import com.z_mods.atm.client.model.AkumaModel;
import com.z_mods.atm.entities.AkumaEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AkumaRenderer extends GeoEntityRenderer<AkumaEntity> {
    public AkumaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AkumaModel());
    }
}
