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
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class PrintedPhotoRenderer implements BuiltinItemRenderer {
    public static final PrintedPhotoRenderer INSTANCE = new PrintedPhotoRenderer();

    private static final float PHOTO_HALF_WIDTH = 0.42F;
    private static final float PHOTO_HALF_HEIGHT = PHOTO_HALF_WIDTH * 90.0F / 160.0F;

    private final Map<Integer, CachedTexture> cache = new HashMap<>();

    private PrintedPhotoRenderer() {
    }

    @Override
    public void render(ItemStack stack, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        renderPhoto(stack, matrices, vertexConsumers, light, overlay);
    }

    public void renderForMode(ItemStack stack,
                              ModelTransformationMode mode,
                              MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers,
                              int light,
                              int overlay) {
        matrices.push();
        if (mode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND) {
            matrices.translate(0.26F, 0.42F, 0.0F);
            matrices.scale(1.15F, 1.15F, 1.0F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        } else if (mode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND) {
            matrices.translate(-0.10F, 0.42F, 0.0F);
            matrices.scale(1.15F, 1.15F, 1.0F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        }
        if (mode == ModelTransformationMode.GUI || mode == ModelTransformationMode.GROUND) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        }
        renderPhoto(stack, matrices, vertexConsumers, light, overlay);
        matrices.pop();
    }

    private void renderPhoto(ItemStack stack, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        matrices.push();
        matrices.scale(1.0F, -1.0F, 1.0F);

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

    private void drawPhoto(MatrixStack matrices, VertexConsumer consumer, int light) {
        drawDoubleSidedQuad(matrices.peek(), consumer,
                -PHOTO_HALF_WIDTH, -PHOTO_HALF_HEIGHT, PHOTO_HALF_WIDTH, PHOTO_HALF_HEIGHT,
                1.0F, 1.0F, 1.0F, 1.0F, light);
    }

    private void drawDoubleSidedQuad(MatrixStack.Entry entry,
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
        drawQuad(entry, consumer, minX, minY, maxX, maxY, red, green, blue, alpha, light);

        Matrix4f positionMatrix = entry.getPositionMatrix();
        consumer.vertex(positionMatrix, minX, minY, -0.001F).color(red, green, blue, alpha).texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, -1.0F);
        consumer.vertex(positionMatrix, maxX, minY, -0.001F).color(red, green, blue, alpha).texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, -1.0F);
        consumer.vertex(positionMatrix, maxX, maxY, -0.001F).color(red, green, blue, alpha).texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, -1.0F);
        consumer.vertex(positionMatrix, minX, maxY, -0.001F).color(red, green, blue, alpha).texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0.0F, 0.0F, -1.0F);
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
