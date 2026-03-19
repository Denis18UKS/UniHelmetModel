package com.z_mods.atm.client.render;

import com.z_mods.atm.client.model.EgyptNpcModel;
import com.z_mods.atm.entities.EgyptNpcEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EgyptNpcRenderer extends GeoEntityRenderer<EgyptNpcEntity> {
    public EgyptNpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new EgyptNpcModel());
    }
}
