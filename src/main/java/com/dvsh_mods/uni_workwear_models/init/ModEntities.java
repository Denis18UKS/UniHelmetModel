package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.entities.AkumaEntity;
import com.dvsh_mods.uni_workwear_models.entities.EgyptNpcEntity;
import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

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

    public static void init() {
        initEntities();
        registerAttributes();
        System.out.println("ModEntities инициализирован (скарабей зарегистрирован)");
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
    }

    private static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(SCARABEY, ScarabeyEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SG_DOLL, SgDollEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(AKYMA, AkumaEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_ANUBIS, EgyptNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_BASTET, EgyptNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(EGYPTH_HORUS, EgyptNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(REKLAMSHIK_STEVE, StorySteveNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SQGAME_CIRCLE, StorySteveNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SQGAME_SQUARE, StorySteveNpcEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SQGAME_TRIANGLE, StorySteveNpcEntity.createMobAttributes());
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
}
