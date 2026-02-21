package com.dvsh_mods.uni_workwear_models.init;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ModBlockGroup {
    public static ItemGroup BLOCK_GROUP; // Исправлено: ItemGroup, а не ModBlockGroup

    public static void init() {
        BLOCK_GROUP = Registry.register(Registries.ITEM_GROUP, // Исправлено: ITEM_GROUP
                Identifier.of(MOD_ID, "uni_workwear_models_blocks"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.uni_workwear_models.blocks"))
                        .icon(() -> new ItemStack(Items.DIAMOND))
                        .entries((enabledFeatures, entries) -> {
                            addBlocks(entries);
                        }).build()
        );
    }

    private static void addBlocks(ItemGroup.Entries entries) { // Исправлено: ItemGroup.Entries
        entries.add(ModBlocks.MARIO_COIN);
        entries.add(ModBlocks.SONIC_RING);
    }
}