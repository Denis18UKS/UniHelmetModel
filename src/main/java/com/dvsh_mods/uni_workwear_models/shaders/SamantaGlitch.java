package com.dvsh_mods.uni_workwear_models.shaders;

import org.ladysnake.satin.api.event.PostWorldRenderCallback;
import org.ladysnake.satin.api.experimental.ReadableDepthFramebuffer;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.Identifier;

public class SamantaGlitch implements PostWorldRenderCallback, ClientTickEvents.EndTick {
    public static final SamantaGlitch INSTANCE = new SamantaGlitch();
    private final MinecraftClient client = MinecraftClient.getInstance();

    public boolean active = false;
    private int ticks = 0;

    private final ManagedShaderEffect SHADER = ShaderEffectManager.getInstance().manage(
            Identifier.of("uni_workwear_models", "shaders/post/glitch.json"),
            shader -> shader.setSamplerUniform("DepthSampler",
                    ((ReadableDepthFramebuffer) client.getFramebuffer()).getStillDepthMap()));

    private final Uniform1f uniformTime = SHADER.findUniform1f("iTime");
    private final Uniform1f uniformIntensity = SHADER.findUniform1f("Intensity");

    @Override
    public void onEndTick(MinecraftClient minecraftClient) {
        if (active) {
            ticks++;
        } else {
            ticks = 0;
        }
    }

    @Override
    public void onWorldRendered(Camera camera, float tickDelta) {
        if (active && client.world != null) {
            uniformTime.set((ticks + tickDelta) / 20f);
            float intensity = 1.0f + 0.3f * (float)Math.sin((ticks + tickDelta) * 0.15f);
            uniformIntensity.set(intensity);

            SHADER.render(tickDelta);
        }
    }
}