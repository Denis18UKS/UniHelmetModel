package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.dvsh_mods.uni_workwear_models.item.PhotoCameraItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class PhotoCameraScreen extends Screen {
    private final ItemStack stack;
    private Identifier textureId;
    private NativeImageBackedTexture texture;

    public PhotoCameraScreen(ItemStack stack) {
        super(Text.literal("Photo"));
        this.stack = stack;
    }

    @Override
    protected void init() {
        closeTexture();
        if (!PhotoCameraItem.hasPhoto(stack)) {
            return;
        }
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(PhotoCameraItem.getPhotoBytes(stack)));
            texture = new NativeImageBackedTexture(image);
            textureId = MinecraftClient.getInstance().getTextureManager()
                    .registerDynamicTexture(UniWorkwearModels.MOD_ID + "_camera_photo", texture);
        } catch (IOException ex) {
            textureId = null;
            texture = null;
        }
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

        int photoWidth = Math.max(1, PhotoCameraItem.getPhotoWidth(stack));
        int photoHeight = Math.max(1, PhotoCameraItem.getPhotoHeight(stack));
        int panelWidth = Math.min(this.width - 40, 360);
        int panelHeight = Math.min((panelWidth * photoHeight) / photoWidth, this.height - 60);
        panelWidth = (panelHeight * photoWidth) / photoHeight;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        context.fill(x - 6, y - 6, x + panelWidth + 6, y + panelHeight + 6, 0xCC101010);
        if (textureId != null) {
            context.drawTexture(textureId, x, y, 0, 0, panelWidth, panelHeight, panelWidth, panelHeight);
        } else {
            context.fill(x, y, x + panelWidth, y + panelHeight, 0xFF202020);
            context.drawCenteredTextWithShadow(textRenderer, "Фото повреждено", this.width / 2, this.height / 2 - 4, 0xFFFFFF);
        }
        context.drawCenteredTextWithShadow(textRenderer, "ESC / click: close", this.width / 2, y + panelHeight + 12, 0xD0D0D0);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        close();
        return true;
    }

    private void closeTexture() {
        if (texture != null) {
            texture.close();
            texture = null;
        }
        textureId = null;
    }
}
