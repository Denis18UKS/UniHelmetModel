package com.z_mods.atm.client;

import com.z_mods.atm.UniWorkwearModels;
import com.z_mods.atm.skin.SkinManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class GhostSkinTransitionState {
    private static final int TRANSITION_TICKS = 60;
    private static final int GHOST_ALPHA = 145;
    private static final Map<UUID, Transition> TRANSITIONS = new ConcurrentHashMap<>();

    private GhostSkinTransitionState() {
    }

    public static void start(UUID playerUuid) {
        if (playerUuid != null) {
            replace(playerUuid, TransitionMode.TO_GHOST);
        }
    }

    public static void startReset(UUID playerUuid) {
        if (playerUuid != null) {
            replace(playerUuid, TransitionMode.FROM_GHOST);
        }
    }

    public static void clear(UUID playerUuid) {
        Transition transition = TRANSITIONS.remove(playerUuid);
        if (transition != null) {
            transition.close();
        }
    }

    public static Identifier getGhostTexture(UUID playerUuid, Identifier sourceTexture, Identifier targetTexture,
                                             SkinTextures.Model sourceModel) {
        if (playerUuid == null || targetTexture == null) {
            return targetTexture;
        }

        Transition transition = TRANSITIONS.computeIfAbsent(playerUuid,
                uuid -> new Transition(System.currentTimeMillis(), TransitionMode.STATIC_GHOST));
        if (!transition.mode().rendersGhostOverride()) {
            return targetTexture;
        }
        Identifier id = transition.update(sourceTexture, targetTexture, playerUuid, sourceModel);
        return id == null ? sourceTexture : id;
    }

    public static Identifier getResetTexture(UUID playerUuid, Identifier normalTexture, SkinTextures.Model normalModel) {
        if (playerUuid == null || normalTexture == null) {
            return null;
        }

        Transition transition = TRANSITIONS.get(playerUuid);
        if (transition == null || transition.mode() != TransitionMode.FROM_GHOST) {
            return null;
        }
        if (transition.isComplete()) {
            clear(playerUuid);
            return null;
        }
        return transition.update(SkinManager.GHOST_SKIN, normalTexture, playerUuid, normalModel);
    }

    private static void replace(UUID playerUuid, TransitionMode mode) {
        clear(playerUuid);
        TRANSITIONS.put(playerUuid, new Transition(System.currentTimeMillis(), mode));
    }

    private static NativeImage readImage(Identifier id) throws IOException {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getResourceManager() == null || id == null) {
            return null;
        }
        Optional<Resource> resource = client.getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream stream = resource.get().getInputStream()) {
            return NativeImage.read(stream);
        }
    }

    private static int withGhostAlpha(int color) {
        int originalAlpha = color >>> 24;
        if (originalAlpha == 0) {
            return color;
        }
        int alpha = Math.min(originalAlpha, GHOST_ALPHA);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private enum TransitionMode {
        TO_GHOST,
        FROM_GHOST,
        STATIC_GHOST;

        private boolean rendersGhostOverride() {
            return this == TO_GHOST || this == STATIC_GHOST;
        }
    }

    private static final class Transition implements AutoCloseable {
        private final long startMillis;
        private final TransitionMode mode;
        private NativeImage source;
        private NativeImage target;
        private NativeImage mixed;
        private NativeImageBackedTexture texture;
        private Identifier textureId;
        private int[] pixelDelays;
        private Identifier sourceId;
        private Identifier targetId;

        private Transition(long startMillis, TransitionMode mode) {
            this.startMillis = startMillis;
            this.mode = mode;
        }

        private TransitionMode mode() {
            return mode;
        }

        private boolean isComplete() {
            return elapsedTicks() > TRANSITION_TICKS;
        }

        private Identifier update(Identifier requestedSourceId, Identifier requestedTargetId, UUID playerUuid,
                                  SkinTextures.Model fallbackModel) {
            try {
                ensureImages(requestedSourceId, requestedTargetId, playerUuid, fallbackModel);
                if (mixed == null || texture == null) {
                    return requestedTargetId;
                }

                int elapsedTicks = mode == TransitionMode.STATIC_GHOST ? TRANSITION_TICKS : elapsedTicks();
                int width = mixed.getWidth();
                int height = mixed.getHeight();
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int index = y * width + x;
                        boolean useTarget = elapsedTicks >= pixelDelays[index];
                        NativeImage chosen = useTarget ? target : source;
                        int color = chosen.getColor(x % chosen.getWidth(), y % chosen.getHeight());
                        if (mode == TransitionMode.TO_GHOST || (!useTarget && mode == TransitionMode.FROM_GHOST)) {
                            color = withGhostAlpha(color);
                        }
                        mixed.setColor(x, y, color);
                    }
                }
                texture.upload();
                return textureId;
            } catch (RuntimeException ex) {
                return requestedTargetId;
            }
        }

        private int elapsedTicks() {
            return (int) ((System.currentTimeMillis() - startMillis) / 50L);
        }

        private void ensureImages(Identifier requestedSourceId, Identifier requestedTargetId, UUID playerUuid,
                                  SkinTextures.Model fallbackModel) {
            if (texture != null && requestedSourceId.equals(sourceId) && requestedTargetId.equals(targetId)) {
                return;
            }

            close();
            sourceId = requestedSourceId;
            targetId = requestedTargetId;

            try {
                source = readActualTexture(requestedSourceId);
                target = mode == TransitionMode.TO_GHOST || mode == TransitionMode.STATIC_GHOST
                        ? readImage(requestedTargetId)
                        : readActualTexture(requestedTargetId);
            } catch (IOException ex) {
                target = null;
            }

            if (source == null || target == null) {
                return;
            }

            int width = Math.max(source.getWidth(), target.getWidth());
            int height = Math.max(source.getHeight(), target.getHeight());
            mixed = new NativeImage(width, height, false);
            texture = new NativeImageBackedTexture(mixed);
            textureId = MinecraftClient.getInstance().getTextureManager().registerDynamicTexture(
                    UniWorkwearModels.MOD_ID + "_ghost_skin_" + playerUuid.toString().replace("-", ""), texture);

            pixelDelays = new int[width * height];
            Random random = new Random(playerUuid.getMostSignificantBits() ^ playerUuid.getLeastSignificantBits()
                    ^ mode.ordinal() * 31L);
            for (int i = 0; i < pixelDelays.length; i++) {
                pixelDelays[i] = random.nextInt(TRANSITION_TICKS + 1);
            }
        }

        private NativeImage readActualTexture(Identifier id) throws IOException {
            NativeImage image = readDynamicImage(id);
            if (image != null) {
                return image;
            }
            image = readImage(id);
            if (image != null) {
                return image;
            }
            return readGpuTexture(id);
        }

        private NativeImage readDynamicImage(Identifier id) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.getTextureManager() == null || id == null) {
                return null;
            }
            AbstractTexture abstractTexture = client.getTextureManager().getTexture(id);
            if (!(abstractTexture instanceof NativeImageBackedTexture nativeTexture)) {
                return null;
            }
            NativeImage image = nativeTexture.getImage();
            if (image == null) {
                return null;
            }

            NativeImage copy = new NativeImage(image.getWidth(), image.getHeight(), false);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    copy.setColor(x, y, image.getColor(x, y));
                }
            }
            return copy;
        }

        private NativeImage readGpuTexture(Identifier id) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.getTextureManager() == null || id == null || !RenderSystem.isOnRenderThread()) {
                return null;
            }

            AbstractTexture abstractTexture = client.getTextureManager().getTexture(id);
            if (abstractTexture == null) {
                return null;
            }

            abstractTexture.bindTexture();
            int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            if (width <= 0 || height <= 0 || width > 1024 || height > 1024) {
                return null;
            }

            ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);

            NativeImage image = new NativeImage(width, height, false);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int offset = (y * width + x) * 4;
                    int r = pixels.get(offset) & 0xFF;
                    int g = pixels.get(offset + 1) & 0xFF;
                    int b = pixels.get(offset + 2) & 0xFF;
                    int a = pixels.get(offset + 3) & 0xFF;
                    image.setColor(x, y, (a << 24) | (b << 16) | (g << 8) | r);
                }
            }
            return image;
        }

        @Override
        public void close() {
            if (texture != null) {
                texture.close();
                texture = null;
            }
            if (source != null && source != target) {
                source.close();
            }
            if (target != null) {
                target.close();
            }
            source = null;
            target = null;
            mixed = null;
            textureId = null;
            pixelDelays = null;
        }
    }
}
