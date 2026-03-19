package com.z_mods.atm.init;

import com.z_mods.atm.block.entity.PhotoWallBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class ModBlockEntities {
    public static BlockEntityType<PhotoWallBlockEntity> PHOTO_WALL;

    private ModBlockEntities() {
    }

    public static void init() {
        PHOTO_WALL = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                Identifier.of(MOD_ID, "photo_wall"),
                FabricBlockEntityTypeBuilder.create(PhotoWallBlockEntity::new, ModBlocks.PHOTO_WALL).build()
        );
    }
}
