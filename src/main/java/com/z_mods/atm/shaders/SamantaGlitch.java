package com.z_mods.atm.shaders;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.render.Camera;
import org.ladysnake.satin.api.event.PostWorldRenderCallback;

public final class SamantaGlitch implements ClientTickEvents.EndTick, PostWorldRenderCallback {
    public static final SamantaGlitch INSTANCE = new SamantaGlitch();

    public boolean active;

    private SamantaGlitch() {
    }

    @Override
    public void onEndTick(net.minecraft.client.MinecraftClient client) {
    }

    @Override
    public void onWorldRendered(Camera camera, float tickDelta) {
    }
}
