package com.z_mods.atm.init;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public final class ModDevItemGroup {
    public static ItemGroup DEV_GROUP;

    private ModDevItemGroup() {
    }

    public static void init() {
        DEV_GROUP = Registry.register(Registries.ITEM_GROUP,
                Identifier.of(MOD_ID, "dev_tools"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.atm.dev"))
                        .icon(() -> new ItemStack(Items.DEBUG_STICK))
                        .entries((enabledFeatures, entries) -> entries.add(ModItems.GHOST_PHASE_TOOL))
                        .build());
    }
}
