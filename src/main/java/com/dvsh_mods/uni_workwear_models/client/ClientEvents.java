package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.shaders.SamantaGlitch;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.util.InputUtil;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;
import org.ladysnake.satin.api.event.PostWorldRenderCallback;

public class ClientEvents implements ClientModInitializer {

    private static KeyBinding glitchKeyBinding;

    @Override
    public void onInitializeClient() {

        // Регистрируем клавишу
        glitchKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.uni_workwear_models.glitch",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.uni_workwear_models.main"
        ));

        // Получение скримера
        ClientPlayNetworking.registerGlobalReceiver(ScarePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.setScreen(new ScareScreen(mc.currentScreen, payload.type()));
            });
        });

        // Обработка нажатия клавиши
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (glitchKeyBinding.wasPressed()) {
                SamantaGlitch.INSTANCE.active = !SamantaGlitch.INSTANCE.active;

                if (SamantaGlitch.INSTANCE.active && client.player != null) {
                    client.player.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.5f, 2.0f);
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(SamantaGlitch.INSTANCE);
        PostWorldRenderCallback.EVENT.register(SamantaGlitch.INSTANCE);
    }
}
