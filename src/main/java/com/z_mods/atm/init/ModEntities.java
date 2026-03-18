package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.entities.AkumaEntity;
import com.dvsh_mods.uni_workwear_models.entities.EgyptNpcEntity;
import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.dvsh_mods.uni_workwear_models.entities.HorrorEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ModEntities {

    public static EntityType<ScarabeyEntity> SCARABEY;
    public static EntityType<SgDollEntity> SG_DOLL;
    public static EntityType<AkumaEntity> AKYMA;
    public static EntityType<EgyptNpcEntity> EGYPTH_ANUBIS;
    public static EntityType<EgyptNpcEntity> EGYPTH_BASTET;
    public static EntityType<EgyptNpcEntity> EGYPTH_HORUS;
    public static EntityType<StorySteveNpcEntity> REKLAMSHIK_STEVE;
    public static EntityType<StorySteveNpcEntity> SQGAME_CIRCLE;
    public static EntityType<StorySteveNpcEntity> SQGAME_SQUARE;
    public static EntityType<StorySteveNpcEntity> SQGAME_TRIANGLE;

    public static EntityType<StorySteveNpcEntity> FRED;
    public static final Map<String, EntityType<HorrorEntity>> HORROR_TYPES = new LinkedHashMap<>();

    private static final String[] EXTRA_STORY_NPCS = {
            "fred",
            "uni_igrok_steve",
            "fixplay_igrok_steve",
            "villager_presli",
            "igrok1_alex", "igrok1_steve",
            "igrok2_alex", "igrok2_steve",
            "igrok3_alex", "igrok3_steve",
            "igrok4_alex", "igrok4_steve",
            "igrok5_alex", "igrok5_steve",
            "igrok6_alex", "igrok6_steve",
            "igrok7_alex", "igrok7_steve",
            "igrok8_alex", "igrok8_steve",
            "igrok9_alex", "igrok9_steve",
            "igrok10_alex", "igrok10_steve"
    };

    private static final Map<String, EntityType<StorySteveNpcEntity>> STORY_NPC_TYPES = new LinkedHashMap<>();

    private static final String[] HORROR_IDS = {
            "apollyon",
            "the_damned",
            "the_infector",
            "the_rake",
            "cooooosareall",
            "manthingnueva",
            "modelodefinitivo1",
            "nooone",
            "nuevoturbio",
            "the_silence",
            "thecosa",
            "vhstele0",
            "psycho"
    };

    public static void init() {
        initEntities();
        registerAttributes();
        System.out.println("ModEntities initialized");
    }

    public static <T extends net.minecraft.entity.Entity> EntityType<T> registerEntity(String name, EntityType<T> entityType) {
        return Registry.register(
                Registries.ENTITY_TYPE,
                Identifier.of(MOD_ID, name),
                entityType
        );
    }

    private static void initEntities() {
        SCARABEY = registerScarabeyLike("scarabey");
        SG_DOLL = registerEntity("sg_doll",
                FabricEntityTypeBuilder.<SgDollEntity>create(SpawnGroup.CREATURE, SgDollEntity::new)
                        .dimensions(EntityDimensions.changing(0.6f, 1.95f))
                        .trackRangeBlocks(128)
                        .trackRangeChunks(32)
                        .trackedUpdateRate(1)
                        .build());
        AKYMA = registerEntity("akyma",
                FabricEntityTypeBuilder.<AkumaEntity>create(SpawnGroup.CREATURE, AkumaEntity::new)
                        .dimensions(EntityDimensions.changing(0.9f, 0.9f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
        EGYPTH_ANUBIS = registerEgyptNpc("egypth_anubis");
        EGYPTH_BASTET = registerEgyptNpc("egypth_bastet");
        EGYPTH_HORUS = registerEgyptNpc("egypth_horus");

        REKLAMSHIK_STEVE = registerStorySteveNpc("reklamshik_steve");
        SQGAME_CIRCLE = registerStorySteveNpc("sqgame_circle");
        SQGAME_SQUARE = registerStorySteveNpc("sqgame_square");
        SQGAME_TRIANGLE = registerStorySteveNpc("sqgame_triangle");

        for (String id : EXTRA_STORY_NPCS) {
            EntityType<StorySteveNpcEntity> type = registerStorySteveNpc(id);
            STORY_NPC_TYPES.put(id, type);
            if ("fred".equals(id)) {
                FRED = type;
            }
        }

        STORY_NPC_TYPES.put("reklamshik_steve", REKLAMSHIK_STEVE);
        STORY_NPC_TYPES.put("sqgame_circle", SQGAME_CIRCLE);
        STORY_NPC_TYPES.put("sqgame_square", SQGAME_SQUARE);
        STORY_NPC_TYPES.put("sqgame_triangle", SQGAME_TRIANGLE);

        for (String id : HORROR_IDS) {
            EntityType<HorrorEntity> type = registerHorror(id);
            HORROR_TYPES.put(id, type);
        }
    }

    private static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(SCARABEY, ScarabeyEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SG_DOLL, SgDollEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(AKYMA, AkumaEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_ANUBIS, EgyptNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_BASTET, EgyptNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_HORUS, EgyptNpcEntity.createMobAttributes());

        for (EntityType<StorySteveNpcEntity> type : STORY_NPC_TYPES.values()) {
            FabricDefaultAttributeRegistry.register(type, StorySteveNpcEntity.createMobAttributes());
        }
        for (EntityType<HorrorEntity> type : HORROR_TYPES.values()) {
            FabricDefaultAttributeRegistry.register(type, HorrorEntity.createMobAttributes());
        }
    }

    private static EntityType<ScarabeyEntity> registerScarabeyLike(String id) {
        return registerEntity(id,
                FabricEntityTypeBuilder.<ScarabeyEntity>create(SpawnGroup.CREATURE, ScarabeyEntity::new)
                        .dimensions(EntityDimensions.changing(0.9f, 0.5f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
    }

    private static EntityType<EgyptNpcEntity> registerEgyptNpc(String id) {
        return registerEntity(id,
                FabricEntityTypeBuilder.<EgyptNpcEntity>create(SpawnGroup.CREATURE, EgyptNpcEntity::new)
                        .dimensions(EntityDimensions.changing(0.6f, 1.95f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
    }

    private static EntityType<StorySteveNpcEntity> registerStorySteveNpc(String id) {
        return registerEntity(id,
                FabricEntityTypeBuilder.<StorySteveNpcEntity>create(SpawnGroup.CREATURE, StorySteveNpcEntity::new)
                        .dimensions(EntityDimensions.changing(0.6f, 1.95f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
    }

    private static EntityType<HorrorEntity> registerHorror(String id) {
        return registerEntity(id,
                FabricEntityTypeBuilder.<HorrorEntity>create(SpawnGroup.MONSTER, HorrorEntity::new)
                        .dimensions(EntityDimensions.changing(0.6f, 1.95f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
    }

    public static List<Map.Entry<String, EntityType<StorySteveNpcEntity>>> getStoryNpcEntries() {
        return new ArrayList<>(STORY_NPC_TYPES.entrySet());
    }

    public static EntityType<StorySteveNpcEntity> getStoryNpcType(String id) {
        return STORY_NPC_TYPES.get(id);
    }
}
