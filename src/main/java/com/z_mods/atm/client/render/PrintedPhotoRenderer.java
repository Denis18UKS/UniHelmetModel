package com.z_mods.atm.client.render;

import com.z_mods.atm.UniWorkwearModels;
import com.z_mods.atm.item.PhotoGalleryStorage;
import com.z_mods.atm.item.PrintedPhotoItem;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class PrintedPhotoRenderer implements BuiltinItemRenderer {
    public static final PrintedPhotoRenderer INSTANCE = new PrintedPhotoRenderer();

    private static final float FRAME_HALF_WIDTH = 0.5F;
    private static final float PHOTO_HALF_WIDTH = 0.42F;
    private static final float PHOTO_HALF_HEIGHT = PHOTO_HALF_WIDTH * 90.0F / 160.0F;

    private final Map<Integer, CachedTexture> cache = new HashMap<>();

    private PrintedPhotoRenderer() {
    }

    @Override
    public void render(ItemStack stack, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        matrices.push();
        matrices.scale(1.0F, -1.0F, 1.0F);

        drawPaperFrame(matrices, vertexConsumers.getBuffer(RenderLayer.getEntitySolid(Identifier.of("minecraft", "textures/item/paper.png"))), light);

        if (stack.getItem() instanceof PrintedPhotoItem && PhotoGalleryStorage.hasPhotos(stack)) {
            Identifier textureId = getTexture(stack);
            if (textureId != null) {
                drawPhoto(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(textureId)), light);
            }
        }

        matrices.pop();
    }

    private Identifier getTexture(ItemStack stack) {
        byte[] bytes = PhotoGalleryStorage.getPhotoBytes(stack, 0);
        if (bytes.length == 0) {
            return null;
        }
        int key = java.util.Arrays.hashCode(bytes);
        CachedTexture cached = cache.get(key);
        if (cached != null) {
            return cached.id;
        }
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes));
            NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
            Identifier id = MinecraftClient.getInstance().getTextureManager()
                    .registerDynamicTexture(UniWorkwearModels.MOD_ID + "_printed_photo_" + key, texture);
            cache.put(key, new CachedTexture(id, texture));
            return id;
        } catch (IOException ignored) {
            return null;
        }
    }

    private void drawPaperFrame(MatrixStack matrices, VertexConsumer consumer, int light) {
        drawQuad(matrices.peek(), consumer,
                -FRAME_HALF_WIDTH, -FRAME_HALF_WIDTH, FRAME_HALF_WIDTH, FRAME_HALF_WIDTH,
                1.0F, 1.0F, 1.0F, 1.0F, light);
    }

    private void drawPhoto(MatrixStack matrices, VertexConsumer consumer, int light) {
        drawQuad(matrices.peek(), consumer,
                -PHOTO_HALF_WIDTH, -PHOTO_HALF_HEIGHT, PHOTO_HALF_WIDTH, PHOTO_HALF_HEIGHT,
                1.0F, 1.0F, 1.0F, 1.0F, light);
    }

    private void drawQuad(MatrixStack.Entry entry,
                          VertexConsumer consumer,
                          float minX,
                          float minY,
                          float maxX,
                          float maxY,
                          float red,
                          float green,
                          float blue,
                          float alpha,
                          int light) {
        Matrix4f positionMatrix = entry.getPositionMatrix();
        consumer.vertex(positionMatrix, minX, maxY, 0.0F).color(red, green, blue, alpha).texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, 1.0F);
        consumer.vertex(positionMatrix, maxX, maxY, 0.0F).color(red, green, blue, alpha).texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, 1.0F);
        consumer.vertex(positionMatrix, maxX, minY, 0.0F).color(red, green, blue, alpha).texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, 1.0F);
        consumer.vertex(positionMatrix, minX, minY, 0.0F).color(red, green, blue, alpha).texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, 1.0F);
    }

    private record CachedTexture(Identifier id, NativeImageBackedTexture texture) {
    }
}
