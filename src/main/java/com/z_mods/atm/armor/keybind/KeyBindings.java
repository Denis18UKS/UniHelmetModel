package com.z_mods.atm.armor.keybind;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding superJumpKey;
    public static KeyBinding storyNextKey;
    public static KeyBinding openGhostMenuKey;
    public static KeyBinding ghostAbilityOneKey;
    public static KeyBinding ghostAbilityTwoKey;
    public static KeyBinding ghostAbilityThreeKey;
    public static KeyBinding ghostAbilityFourKey;
    public static KeyBinding ghostAbilityFiveKey;
    public static KeyBinding ghostMaterializeKey;
    
    public static void register() {
        superJumpKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.super_jump",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "category.atm.armor"
        ));

        storyNextKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.story_next",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_ENTER,
            "category.atm.armor"
        ));

        openGhostMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "category.atm.armor"
        ));

        ghostAbilityOneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_ability_1",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            "category.atm.armor"
        ));

        ghostAbilityTwoKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_ability_2",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "category.atm.armor"
        ));

        ghostAbilityThreeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_ability_3",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.atm.armor"
        ));

        ghostAbilityFourKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_ability_4",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.atm.armor"
        ));

        ghostAbilityFiveKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_ability_5",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "category.atm.armor"
        ));

        ghostMaterializeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.atm.ghost_materialize",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_N,
            "category.atm.armor"
        ));
    }
}
