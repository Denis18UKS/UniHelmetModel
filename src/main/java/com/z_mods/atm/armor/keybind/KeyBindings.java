package com.z_mods.atm.armor.keybind;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding superJumpKey;
    public static KeyBinding storyNextKey;
    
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
    }
}
