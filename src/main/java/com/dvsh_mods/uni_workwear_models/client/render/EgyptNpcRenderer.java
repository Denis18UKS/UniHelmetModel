package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.EgyptNpcModel;
import com.dvsh_mods.uni_workwear_models.entities.EgyptNpcEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EgyptNpcRenderer extends GeoEntityRenderer<EgyptNpcEntity> {
    public EgyptNpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new EgyptNpcModel());
    }
}
