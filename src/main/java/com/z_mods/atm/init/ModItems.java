package com.z_mods.atm.init;

import com.z_mods.atm.item.SonicGravityPaintItem;
import com.z_mods.atm.item.SonicCurveStickItem;
import com.z_mods.atm.item.ChairTriggerToolItem;
import com.z_mods.atm.item.StoryAnimationToolItem;
import com.z_mods.atm.item.StoryDialogToolItem;
import com.z_mods.atm.item.StoryMarkerToolItem;
import com.z_mods.atm.item.CutsceneCameraToolItem;
import com.z_mods.atm.item.GhostPhaseConfiguratorItem;
import com.z_mods.atm.item.PhotoCameraItem;
import com.z_mods.atm.item.PrintedPhotoItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class ModItems {

    public static Item YOYO_LADYBAG_ITEM;
    public static Item POLE_SUPER_CAT_ITEM;
    public static Item VHS;
    public static Item OSKOLOK;
    public static Item REACTIVE;
    public static Item GOLD_DUST;
    public static Item SG_DOLL_SPAWN_EGG;
    public static Item FRED_SPAWN_EGG;
    public static Item SONIC_GRAVITY_PAINT;
    public static Item SONIC_CURVE_STICK;
    public static Item STORY_MARKER_TOOL;
    public static Item CHAIR_TRIGGER_TOOL;
    public static Item STORY_DIALOG_TOOL;
    public static Item STORY_ANIMATION_TOOL;
    public static Item CUTSCENE_CAMERA_TOOL;
    public static Item CAMERA;
    public static Item PRINTED_PHOTO;
    public static Item GHOST_PHASE_TOOL;
    public static final Map<String, Item> NPC_STORY_SPAWN_EGGS = new LinkedHashMap<>();
    public static final Map<String, Item> HORROR_SPAWN_EGGS = new LinkedHashMap<>();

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
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> {
                    entries.add(SG_DOLL_SPAWN_EGG);
                    entries.add(FRED_SPAWN_EGG);
                    for (Item egg : NPC_STORY_SPAWN_EGGS.values()) {
                        entries.add(egg);
                    }
                    for (Item egg : HORROR_SPAWN_EGGS.values()) {
                        entries.add(egg);
                    }
                });
    }

    private static void initItems() {
        YOYO_LADYBAG_ITEM = registerItem("yoyo_ladybag_item", new Item(defaultSettings()));
        POLE_SUPER_CAT_ITEM = registerItem("pole_super_cat_item", new Item(defaultSettings().maxCount(1)));
        VHS = registerItem("vhs", new Item(defaultSettings()));
        OSKOLOK = registerItem("oskolok", new Item(defaultSettings()));
        REACTIVE = registerItem("reactive", new Item(defaultSettings()));
        GOLD_DUST = registerItem("gold_dust", new Item(defaultSettings()));
        SG_DOLL_SPAWN_EGG = registerItem("sg_doll_spawn_egg",
                new SpawnEggItem(ModEntities.SG_DOLL, 0xE5D8A8, 0xC91F25, defaultSettings()));
        FRED_SPAWN_EGG = registerItem("fred_spawn_egg",
                new SpawnEggItem(ModEntities.FRED, 0x2A2A2A, 0xE85050, defaultSettings()));
        for (var entry : ModEntities.getStoryNpcEntries()) {
            String id = entry.getKey();
            if ("fred".equals(id) || "reklamshik_steve".equals(id)
                    || "sqgame_circle".equals(id) || "sqgame_square".equals(id) || "sqgame_triangle".equals(id)) {
                continue;
            }
            Item egg = registerItem(id + "_spawn_egg",
                    new SpawnEggItem(entry.getValue(), 0x202020, id.endsWith("_alex") ? 0xE0A060 : 0x4EA8E0, defaultSettings()));
            NPC_STORY_SPAWN_EGGS.put(id, egg);
        }
        for (var entry : ModEntities.HORROR_TYPES.entrySet()) {
            String id = entry.getKey();
            Item egg = registerItem(id + "_spawn_egg",
                    new SpawnEggItem(entry.getValue(), 0x202020, 0xB00020, defaultSettings()));
            HORROR_SPAWN_EGGS.put(id, egg);
        }
        SONIC_GRAVITY_PAINT = registerItem("sonic_gravity_paint", new SonicGravityPaintItem(defaultSettings().maxCount(1)));
        SONIC_CURVE_STICK = registerItem("sonic_curve_stick", new SonicCurveStickItem(defaultSettings().maxCount(1)));
        STORY_MARKER_TOOL = registerItem("story_marker_tool", new StoryMarkerToolItem(defaultSettings().maxCount(1)));
        CHAIR_TRIGGER_TOOL = registerItem("chair_trigger_tool", new ChairTriggerToolItem(defaultSettings().maxCount(1)));
        STORY_DIALOG_TOOL = registerItem("story_dialog_tool", new StoryDialogToolItem(defaultSettings().maxCount(1)));
        STORY_ANIMATION_TOOL = registerItem("story_animation_tool", new StoryAnimationToolItem(defaultSettings().maxCount(1)));
        CUTSCENE_CAMERA_TOOL = registerItem("cutscene_camera_tool", new CutsceneCameraToolItem(defaultSettings().maxCount(1)));
        CAMERA = registerItem("camera", new PhotoCameraItem(defaultSettings().maxCount(1)));
        PRINTED_PHOTO = registerItem("printed_photo", new PrintedPhotoItem(defaultSettings().maxCount(16)));
        GHOST_PHASE_TOOL = registerItem("ghost_phase_tool", new GhostPhaseConfiguratorItem(defaultSettings().maxCount(1)));
    }
}
