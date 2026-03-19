package com.z_mods.atm.client;

import com.z_mods.atm.UniWorkwearModels;
import com.z_mods.atm.item.PhotoGalleryStorage;
import com.z_mods.atm.network.PrintPhotoPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class PhotoCameraScreen extends Screen {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    private final ItemStack stack;
    private final Hand sourceHand;
    private final boolean allowPrint;
    private int selectedIndex;
    private Identifier textureId;
    private NativeImageBackedTexture texture;

    public PhotoCameraScreen(ItemStack stack, Hand sourceHand, boolean allowPrint) {
        super(Text.translatable("screen.atm.camera.gallery"));
        this.stack = stack;
        this.sourceHand = sourceHand;
        this.allowPrint = allowPrint;
        this.selectedIndex = PhotoGalleryStorage.getLastPhotoIndex(stack);
    }

    @Override
    protected void init() {
        if (allowPrint) {
            addDrawableChild(ButtonWidget.builder(Text.translatable("button.atm.camera.previous"),
                    button -> changePhoto(-1)).dimensions(20, this.height - 28, 70, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.translatable("button.atm.camera.next"),
                    button -> changePhoto(1)).dimensions(96, this.height - 28, 70, 20).build());
            ButtonWidget printButton = addDrawableChild(ButtonWidget.builder(Text.translatable("button.atm.camera.print"),
                    button -> printCurrentPhoto()).dimensions(this.width - 170, this.height - 28, 70, 20).build());
            printButton.active = true;
            addDrawableChild(ButtonWidget.builder(Text.translatable("button.atm.camera.close"),
                    button -> close()).dimensions(this.width - 94, this.height - 28, 70, 20).build());
        }
        reloadTexture();
    }

    @Override
    public void close() {
        closeTexture();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(null);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        closeTexture();
        super.removed();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        int count = PhotoGalleryStorage.getPhotoCount(stack);
        if (count <= 0) {
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.atm.camera.empty"),
                    this.width / 2, this.height / 2 - 10, 0xFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.atm.camera.empty_hint"),
                    this.width / 2, this.height / 2 + 8, 0xCFCFCF);
            return;
        }

        int photoWidth = Math.max(1, PhotoGalleryStorage.getPhotoWidth(stack, selectedIndex));
        int photoHeight = Math.max(1, PhotoGalleryStorage.getPhotoHeight(stack, selectedIndex));
        int panelWidth = Math.min(this.width - 40, 360);
        int panelHeight = Math.min((panelWidth * photoHeight) / photoWidth, this.height - 86);
        panelWidth = (panelHeight * photoWidth) / photoHeight;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.atm.camera.counter", selectedIndex + 1, count),
                this.width / 2, y - 24, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(TIME_FORMAT.format(Instant.ofEpochMilli(PhotoGalleryStorage.getPhotoTime(stack, selectedIndex)))),
                this.width / 2, y - 12, 0xCFCFCF);

        context.fill(x - 6, y - 6, x + panelWidth + 6, y + panelHeight + 6, 0xCC101010);
        if (textureId != null) {
            context.drawTexture(textureId, x, y, 0, 0, panelWidth, panelHeight, panelWidth, panelHeight);
        } else {
            context.fill(x, y, x + panelWidth, y + panelHeight, 0xFF202020);
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.atm.camera.unavailable"),
                    this.width / 2, this.height / 2 - 4, 0xFFFFFF);
        }
        if (allowPrint) {
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.atm.camera.controls"),
                    this.width / 2, y + panelHeight + 12, 0xD0D0D0);
        } else {
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.atm.photo.controls"),
                    this.width / 2, y + panelHeight + 12, 0xD0D0D0);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 263) {
            if (!allowPrint) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            changePhoto(-1);
            return true;
        }
        if (keyCode == 262) {
            if (!allowPrint) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            changePhoto(1);
            return true;
        }
        if (keyCode == 80) {
            if (!allowPrint) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            printCurrentPhoto();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void changePhoto(int direction) {
        int count = PhotoGalleryStorage.getPhotoCount(stack);
        if (count <= 0) {
            return;
        }
        selectedIndex = Math.floorMod(selectedIndex + direction, count);
        reloadTexture();
    }

    private void printCurrentPhoto() {
        if (!allowPrint || sourceHand == null || !PhotoGalleryStorage.hasPhotos(stack)) {
            return;
        }
        if (ClientPlayNetworking.canSend(PrintPhotoPayload.ID)) {
            ClientPlayNetworking.send(new PrintPhotoPayload(sourceHand == Hand.MAIN_HAND, selectedIndex));
        }
    }

    private void reloadTexture() {
        closeTexture();
        if (!PhotoGalleryStorage.hasPhotos(stack)) {
            return;
        }
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(PhotoGalleryStorage.getPhotoBytes(stack, selectedIndex)));
            texture = new NativeImageBackedTexture(image);
            textureId = MinecraftClient.getInstance().getTextureManager()
                    .registerDynamicTexture(UniWorkwearModels.MOD_ID + "_camera_photo_" + selectedIndex, texture);
        } catch (IOException ex) {
            textureId = null;
            texture = null;
        }
    }

    private void closeTexture() {
        if (texture != null) {
            texture.close();
            texture = null;
        }
        textureId = null;
    }
}
