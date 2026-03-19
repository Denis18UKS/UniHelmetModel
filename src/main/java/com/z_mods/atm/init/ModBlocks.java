package com.z_mods.atm.init;

import com.z_mods.atm.block.MarioCoinBlock;
import com.z_mods.atm.block.PhotoWallBlock;
import com.z_mods.atm.block.SonicGravityPlateBlock;
import com.z_mods.atm.block.SonicLoopTriggerBlock;
import com.z_mods.atm.block.SonicRingBlock;
import com.z_mods.atm.block.ZerkaloBlock;
import com.z_mods.atm.block.ZerkaloShardsBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class ModBlocks {

    // Р вЂР В»Р С•Р С”Р С‘
    public static Block MARIO_COIN;
    public static Block SONIC_RING;
    public static Block SONIC_GRAVITY_PLATE;
    public static Block SONIC_LOOP_TRIGGER;
    public static Block ZERKALO;
    public static Block ZERKALO_SHARDS;
    public static Block PHOTO_WALL;

    private static Item.Settings defaultItemSettings() {
        return new Item.Settings();
    }

    private static AbstractBlock.Settings defaultBlockSettings() {
        return AbstractBlock.Settings.create()
                .strength(0.5f, 0.5f)
                .requiresTool()
                .nonOpaque();
    }

    public static <B extends Block> B registerBlock(String name, B block) {
        return Registry.register(
                Registries.BLOCK,
                Identifier.of(MOD_ID, name),
                block);
    }

    public static <I extends Item> I registerBlockItem(String name, I item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(MOD_ID, name),
                item);
    }

    public static Block registerBlockWithItem(String name, Block block) {
        registerBlock(name, block);
        registerBlockItem(name, new BlockItem(block, defaultItemSettings()));
        return block;
    }

    public static void init() {
        initBlocks();
    }

    private static void initBlocks() {
        MARIO_COIN = registerBlockWithItem("mario_coin",
                new MarioCoinBlock(defaultBlockSettings()));

        SONIC_RING = registerBlockWithItem("sonic_ring",
                new SonicRingBlock(defaultBlockSettings()));

        SONIC_GRAVITY_PLATE = registerBlockWithItem("sonic_gravity_plate",
                new SonicGravityPlateBlock(AbstractBlock.Settings.create().noCollision().breakInstantly()));

        SONIC_LOOP_TRIGGER = registerBlockWithItem("sonic_loop_trigger",
                new SonicLoopTriggerBlock(AbstractBlock.Settings.create().strength(1.0f).nonOpaque()));

        ZERKALO = registerBlockWithItem("zerkalo",
                new ZerkaloBlock(AbstractBlock.Settings.create().strength(0.8f).nonOpaque()));

        ZERKALO_SHARDS = registerBlock("zerkalo_shards",
                new ZerkaloShardsBlock(AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()));

        PHOTO_WALL = registerBlock("photo_wall",
                new PhotoWallBlock(AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()));
    }
}
