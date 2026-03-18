package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.init.ModItems;
import com.dvsh_mods.uni_workwear_models.network.CapturePhotoPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PhotoCameraCapture {
    private static final int PHOTO_WIDTH = 160;
    private static final int PHOTO_HEIGHT = 90;

    private PhotoCameraCapture() {
    }

    public static boolean captureHeldCamera(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            return false;
        }

        Hand hand = findCameraHand(client.player);
        if (hand == null || !ClientPlayNetworking.canSend(CapturePhotoPayload.ID)) {
            return false;
        }

        try {
            byte[] bytes = captureFrame(client.getFramebuffer());
            ClientPlayNetworking.send(new CapturePhotoPayload(hand == Hand.MAIN_HAND, PHOTO_WIDTH, PHOTO_HEIGHT, bytes));
            client.player.sendMessage(Text.literal("§a[Camera] Щёлк."), true);
            return true;
        } catch (IOException | RuntimeException ex) {
            client.player.sendMessage(Text.literal("§c[Camera] Не удалось сохранить снимок."), true);
            return false;
        }
    }

    private static Hand findCameraHand(PlayerEntity player) {
        ItemStack mainHand = player.getMainHandStack();
        if (mainHand.isOf(ModItems.CAMERA)) {
            return Hand.MAIN_HAND;
        }
        ItemStack offHand = player.getOffHandStack();
        if (offHand.isOf(ModItems.CAMERA)) {
            return Hand.OFF_HAND;
        }
        return null;
    }

    private static byte[] captureFrame(Framebuffer framebuffer) throws IOException {
        NativeImage screenshot = ScreenshotRecorder.takeScreenshot(framebuffer);
        NativeImage scaled = new NativeImage(PHOTO_WIDTH, PHOTO_HEIGHT, false);
        Path tempFile = Files.createTempFile("atm_camera_photo", ".png");
        try (screenshot; scaled; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            for (int y = 0; y < PHOTO_HEIGHT; y++) {
                int srcY = y * screenshot.getHeight() / PHOTO_HEIGHT;
                for (int x = 0; x < PHOTO_WIDTH; x++) {
                    int srcX = x * screenshot.getWidth() / PHOTO_WIDTH;
                    scaled.setColor(x, y, screenshot.getColor(srcX, srcY));
                }
            }
            scaled.writeTo(tempFile);
            output.write(Files.readAllBytes(tempFile));
            return output.toByteArray();
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
