package com.z_mods.atm.client;

import com.z_mods.atm.init.ModSounds;
import com.z_mods.atm.network.ScarePayload;
import com.z_mods.atm.network.GlitchPayload;
import com.z_mods.atm.network.GhostBlackoutPayload;
import com.z_mods.atm.network.PlayGhostSoundPayload;
import com.z_mods.atm.shaders.SamantaGlitch;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.event.PostWorldRenderCallback;

public class ClientEvents implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ClientPlayNetworking.registerGlobalReceiver(ScarePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.getSoundManager().play(PositionedSoundInstance.master(ModSounds.SCREAMER, 1.0f, 1.0f));
                mc.setScreen(new ScareScreen(mc.currentScreen, payload.type()));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(GlitchPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                SamantaGlitch.INSTANCE.active = payload.active();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(GhostBlackoutPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.setScreen(new BlackoutScreen(payload.ticks()));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(PlayGhostSoundPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                Identifier id = Identifier.tryParse(payload.soundId());
                if (id == null || !Registries.SOUND_EVENT.containsId(id)) {
                    return;
                }
                SoundEvent sound = Registries.SOUND_EVENT.get(id);
                MinecraftClient.getInstance().getSoundManager().play(
                        PositionedSoundInstance.master(sound, payload.volume(), payload.pitch()));
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(SamantaGlitch.INSTANCE);
        PostWorldRenderCallback.EVENT.register(SamantaGlitch.INSTANCE);
    }
}
