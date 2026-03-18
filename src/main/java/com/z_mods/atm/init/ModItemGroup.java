    package com.dvsh_mods.uni_workwear_models.init;

    import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
    import net.minecraft.item.Items;
    import net.minecraft.item.ItemGroup;
    import net.minecraft.item.ItemStack;
    import net.minecraft.registry.Registries;
    import net.minecraft.registry.Registry;
    import net.minecraft.text.Text;
    import net.minecraft.util.Identifier;
    import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

    public class ModItemGroup {
        public static ItemGroup ITEM_GROUP;

        public static void init() {
            ITEM_GROUP = Registry.register(Registries.ITEM_GROUP,
                    Identifier.of(MOD_ID, "uni_workwear_models_items"),
                    FabricItemGroup.builder()
                            .displayName(Text.translatable("itemGroup.uni_workwear_models.uni_workwear_models"))
                            .icon(() -> new ItemStack(Items.DIAMOND))
                            .entries((enabledFeatures, entries) -> {
                                addHairs(entries);
                                entries.add(ModItems.YOYO_LADYBAG_ITEM);
                                entries.add(ModItems.POLE_SUPER_CAT_ITEM);
                                entries.add(ModItems.VHS);
                                entries.add(ModItems.OSKOLOK);
                                entries.add(ModItems.REACTIVE);
                                entries.add(ModItems.GOLD_DUST);
                                entries.add(ModItems.SG_DOLL_SPAWN_EGG);
                                entries.add(ModItems.FRED_SPAWN_EGG);
                                entries.add(ModItems.SONIC_GRAVITY_PAINT);
                                entries.add(ModItems.SONIC_CURVE_STICK);
                                entries.add(ModItems.STORY_MARKER_TOOL);
                                entries.add(ModItems.CHAIR_TRIGGER_TOOL);
                                entries.add(ModItems.STORY_DIALOG_TOOL);
                                entries.add(ModItems.STORY_ANIMATION_TOOL);
                                entries.add(ModItems.CUTSCENE_CAMERA_TOOL);
                                entries.add(ModItems.CAMERA);
                            }).build()
            );
        }

        private static void addHairs(ItemGroup.Entries entries) {
            entries.add(ModArmors.SONIC_X_HAIR);
            entries.add(ModArmors.GORGONA_HAIR);
            entries.add(ModArmors.SAMANTA_HAIR);
            entries.add(ModArmors.GERTY_HAIR);
            entries.add(ModArmors.SUPERMARIO_HAIR);
            entries.add(ModArmors.LADYBAG_HAIR);
            entries.add(ModArmors.CATNOIR_HAIR);
            entries.add(ModArmors.TANOS_HAIR);
            entries.add(ModArmors.RICK_HAIR);
        }
    }
