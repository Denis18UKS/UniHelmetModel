package com.dvsh_mods.uni_workwear_models.client.model;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class StorySteveNpcModel extends GeoModel<StorySteveNpcEntity> {
    @Override
    public Identifier getModelResource(StorySteveNpcEntity animatable) {
        String typePath = Registries.ENTITY_TYPE.getId(animatable.getType()).getPath();
        if (typePath.endsWith("_alex")) {
            return Identifier.of(MOD_ID, "geo/entity/rig_alex.geo.json");
        }
        if (typePath.endsWith("_steve")) {
            return Identifier.of(MOD_ID, "geo/entity/story_steve.geo.json");
        }
        return Identifier.of(MOD_ID, "geo/entity/story_steve.geo.json");
    }

    @Override
    public Identifier getTextureResource(StorySteveNpcEntity animatable) {
        String typePath = Registries.ENTITY_TYPE.getId(animatable.getType()).getPath();
        if (typePath.startsWith("igrok")) {
            return Identifier.of(MOD_ID, "textures/skins/npc_squadgame/" + typePath + ".png");
        }
        if ("uni_igrok_steve".equals(typePath)) {
            return Identifier.of(MOD_ID, "textures/skins/unikrol/uni_igrok.png");
        }
        if ("fixplay_igrok_steve".equals(typePath)) {
            return Identifier.of(MOD_ID, "textures/skins/f1xplay/fixplay_igrok.png");
        }
        if ("fred".equals(typePath)) {
            return Identifier.of(MOD_ID, "textures/skins/fred_yizli.png");
        }
        if ("villager_presli".equals(typePath)) {
            return Identifier.of(MOD_ID, "textures/item/armor/villager_presli.png");
        }
        return switch (typePath) {
            case "reklamshik_steve" -> Identifier.of(MOD_ID, "textures/entity/reklamzhik_steve.png");
            case "sqgame_circle" -> Identifier.of(MOD_ID, "textures/entity/sqgame_circle.png");
            case "sqgame_square" -> Identifier.of(MOD_ID, "textures/entity/sqgame_square.png");
            case "sqgame_triangle" -> Identifier.of(MOD_ID, "textures/entity/sqgame_triangle.png");
            default -> Identifier.of(MOD_ID, "textures/entity/reklamzhik_steve.png");
        };
    }

    @Override
    public Identifier getAnimationResource(StorySteveNpcEntity animatable) {
        if ("common".equalsIgnoreCase(animatable.animationSource())) {
            return Identifier.of(MOD_ID, "animations/entity/animations_list.animation.json");
        }
        return Identifier.of(MOD_ID, "animations/entity/rig_human.animation.json");
    }
}
