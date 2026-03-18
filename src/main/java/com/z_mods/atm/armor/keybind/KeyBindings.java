package com.dvsh_mods.uni_workwear_models.armor.keybind;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding superJumpKey;
    public static KeyBinding storyNextKey;
    
    public static void register() {
        superJumpKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.uni_workwear_models.super_jump",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "category.uni_workwear_models.armor"
        ));

        storyNextKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.uni_workwear_models.story_next",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_ENTER,
            "category.uni_workwear_models.armor"
        ));
    }
}
