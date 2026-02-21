package com.dvsh_mods.uni_workwear_models.init;

// import com.dvsh_mods.uni_workwear_models.entities.*;
// import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
// import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
// import net.minecraft.entity.EntityDimensions;
// import net.minecraft.entity.EntityType;
// import net.minecraft.entity.SpawnGroup;
// import net.minecraft.registry.Registries;
// import net.minecraft.registry.Registry;
// import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ModEntities {

    // Сущности (закомментировано до создания классов сущностей)
    // public static EntityType<MarioCoinEntity> MARIO_COIN;
    // public static EntityType<SonicRingEntity> SONIC_RING;

    public static void init() {
        // initEntities();
        // registerAttributes();
        System.out.println("ModEntities инициализирован (сущности пока не зарегистрированы)");
    }

    /*
    public static <T extends Entity> EntityType<T> registerEntity(String name, EntityType<T> entityType) {
        return Registry.register(
                Registries.ENTITY_TYPE,
                Identifier.of(MOD_ID, name),
                entityType
        );
    }

    private static void initEntities() {
        MARIO_COIN = registerEntity("mario_coin",
                FabricEntityTypeBuilder.<MarioCoinEntity>create(SpawnGroup.MISC, MarioCoinEntity::new)
                        .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());

        SONIC_RING = registerEntity("sonic_ring",
                FabricEntityTypeBuilder.<SonicRingEntity>create(SpawnGroup.MISC, SonicRingEntity::new)
                        .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
    }

    private static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(MARIO_COIN, MarioCoinEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SONIC_RING, SonicRingEntity.createMobAttributes());
    }
    */
}