package com.z_mods.atm.client.render;

import com.z_mods.atm.client.model.HorrorModel;
import com.z_mods.atm.entities.HorrorEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HorrorRenderer extends GeoEntityRenderer<HorrorEntity> {
    public HorrorRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HorrorModel());
    }
}
