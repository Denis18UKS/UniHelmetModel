package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.network.GlitchPayload;
import com.dvsh_mods.uni_workwear_models.shaders.SamantaGlitch;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.ladysnake.satin.api.event.PostWorldRenderCallback;

public class ClientEvents implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        // Получение скримера
        ClientPlayNetworking.registerGlobalReceiver(ScarePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.getSoundManager().play(PositionedSoundInstance.master(ModSounds.SCREAMER, 1.0f, 1.0f));
                mc.setScreen(new ScareScreen(mc.currentScreen, payload.type()));
            });
        });

        // Получение сигнала глитча с сервера
        ClientPlayNetworking.registerGlobalReceiver(GlitchPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                SamantaGlitch.INSTANCE.active = payload.active();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(SamantaGlitch.INSTANCE);
        PostWorldRenderCallback.EVENT.register(SamantaGlitch.INSTANCE);
    }
}
