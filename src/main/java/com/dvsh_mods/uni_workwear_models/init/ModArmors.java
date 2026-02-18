package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.armor.item.*;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;
import static net.minecraft.item.ArmorItem.Type.*;

public class ModArmors {

    public static Item SONIC_X_HAIR;
    public static Item GORGONA_HAIR;
    public static Item SAMANTA_HAIR;
    public static Item GERTY_HAIR;
    public static Item SUPERMARIO_HAIR;
    public static Item LADYBAG_HAIR;
    public static Item CATNOIR_HAIR;
    public static Item TANOS_HAIR;
    public static Item RICK_HAIR;

    private static Item.Settings armorSettings() {
        return new Item.Settings().maxCount(1);
    }

    public static <I extends Item> I registerItem(String name, I item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(MOD_ID, name),
                item
        );
    }

    public static void init() {
        RegistryEntry<ArmorMaterial> diamondMaterial =
                Registries.ARMOR_MATERIAL.getEntry(ArmorMaterials.DIAMOND.value());

        initHairArmors(diamondMaterial);
    }

    private static void initHairArmors(RegistryEntry<ArmorMaterial> material) {

        SONIC_X_HAIR = registerItem("sonic_hair",new SonicHairItem(material, HELMET, armorSettings()));
        GORGONA_HAIR = registerItem("gorgona_hair", new GorgonaHairItem(material, HELMET, armorSettings()));
        SAMANTA_HAIR = registerItem("samanta_hair", new SamantaHairItem(material, HELMET, armorSettings()));
        GERTY_HAIR = registerItem("gerty_hair", new GertyHairItem(material, HELMET, armorSettings()));
        SUPERMARIO_HAIR = registerItem("super_mario_hair", new SuperMarioHairItem(material, HELMET, armorSettings()));
        LADYBAG_HAIR = registerItem("ladybag_hair", new LadybagHairItem(material, HELMET, armorSettings()));
        CATNOIR_HAIR = registerItem("catnoir_hair", new CatNoirHairItem(material, HELMET, armorSettings()));
        TANOS_HAIR = registerItem("tanos_hair", new TanosHairItem(material, HELMET, armorSettings()));
        RICK_HAIR = registerItem("rick_hair", new RickHairItem(material, HELMET, armorSettings()));

    }
}
