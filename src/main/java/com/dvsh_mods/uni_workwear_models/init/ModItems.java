package com.dvsh_mods.uni_workwear_models.init;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ModItems {

    // Обычные предметы
    public static Item YOYO_LADYBAG_ITEM;
    // Добавьте другие предметы по мере необходимости

    private static Item.Settings defaultSettings() {
        return new Item.Settings();
    }

    public static <I extends Item> I registerItem(String name, I item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(MOD_ID, name),
                item
        );
    }

    public static void init() {
        initItems();
    }

    private static void initItems() {
        YOYO_LADYBAG_ITEM = registerItem("Yoyo_ladybag_item", new Item(defaultSettings()));
    }
}