package com.z_mods.atm.item;

import com.z_mods.atm.client.PhotoCameraScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class PhotoCameraItem extends Item {
    public PhotoCameraItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!hasPhoto(stack)) {
            if (world.isClient()) {
                user.sendMessage(Text.translatable("message.atm.camera.capture_hint"), true);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        if (world.isClient()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                client.setScreen(new PhotoCameraScreen(stack.copy(), hand, true));
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int count = PhotoGalleryStorage.getPhotoCount(stack);
        if (count > 0) {
            tooltip.add(Text.translatable("tooltip.atm.camera.photo_count", count, PhotoGalleryStorage.MAX_PHOTOS));
            tooltip.add(Text.translatable("tooltip.atm.camera.open_gallery"));
        } else {
            tooltip.add(Text.translatable("tooltip.atm.camera.capture"));
        }
    }

    public static boolean hasPhoto(ItemStack stack) {
        return PhotoGalleryStorage.hasPhotos(stack);
    }

    public static void storePhoto(ItemStack stack, int width, int height, byte[] pngBytes) {
        PhotoGalleryStorage.addPhoto(stack, width, height, pngBytes);
    }
}
