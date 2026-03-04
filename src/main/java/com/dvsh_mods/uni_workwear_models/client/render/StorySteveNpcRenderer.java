package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.StorySteveNpcModel;
import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StorySteveNpcRenderer extends GeoEntityRenderer<StorySteveNpcEntity> {
    public StorySteveNpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StorySteveNpcModel());
    }
}
