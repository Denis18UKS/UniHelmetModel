package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import com.dvsh_mods.uni_workwear_models.entities.SgDollEntity;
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
        SCARABEY = registerEntity("scarabey",
                FabricEntityTypeBuilder.<ScarabeyEntity>create(SpawnGroup.CREATURE, ScarabeyEntity::new)
                        .dimensions(EntityDimensions.changing(0.9f, 0.5f))
                        .trackRangeBlocks(64)
                        .trackedUpdateRate(1)
                        .build());
        SG_DOLL = registerEntity("sg_doll",
                FabricEntityTypeBuilder.<SgDollEntity>create(SpawnGroup.CREATURE, SgDollEntity::new)
                        .dimensions(EntityDimensions.changing(0.6f, 1.95f))
                        .trackRangeBlocks(128)
                        .trackRangeChunks(32)
                        .trackedUpdateRate(1)
                        .build());
    }

    private static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(SCARABEY, ScarabeyEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(SG_DOLL, SgDollEntity.createMobAttributes());
    }
}
