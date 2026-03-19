package com.z_mods.atm.item;

import com.z_mods.atm.client.PhotoCameraScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class PhotoCameraItem extends Item {
    private static final String PHOTO_WIDTH_KEY = "PhotoWidth";
    private static final String PHOTO_HEIGHT_KEY = "PhotoHeight";
    private static final String PHOTO_BYTES_KEY = "PhotoPng";
    private static final String PHOTO_TIME_KEY = "PhotoTime";

    public PhotoCameraItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!hasPhoto(stack)) {
            if (world.isClient()) {
                user.sendMessage(Text.literal("В§e[Camera] РЎРЅР°С‡Р°Р»Р° СЃРґРµР»Р°Р№ СЃРЅРёРјРѕРє РЅР° G."), true);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        if (world.isClient()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                client.setScreen(new PhotoCameraScreen(stack.copy()));
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if (hasPhoto(stack)) {
            tooltip.add(Text.literal("В§7РџРљРњ: РѕС‚РєСЂС‹С‚СЊ С„РѕС‚Рѕ"));
        } else {
            tooltip.add(Text.literal("В§7G: СЃРґРµР»Р°С‚СЊ СЃРЅРёРјРѕРє"));
        }
    }

    public static boolean hasPhoto(ItemStack stack) {
        NbtCompound nbt = getCustomData(stack);
        return nbt.contains(PHOTO_WIDTH_KEY, NbtElement.INT_TYPE)
                && nbt.contains(PHOTO_HEIGHT_KEY, NbtElement.INT_TYPE)
                && nbt.contains(PHOTO_BYTES_KEY, NbtElement.BYTE_ARRAY_TYPE);
    }

    public static void storePhoto(ItemStack stack, int width, int height, byte[] pngBytes) {
        NbtCompound nbt = getCustomData(stack);
        nbt.putInt(PHOTO_WIDTH_KEY, width);
        nbt.putInt(PHOTO_HEIGHT_KEY, height);
        nbt.putByteArray(PHOTO_BYTES_KEY, pngBytes);
        nbt.putLong(PHOTO_TIME_KEY, System.currentTimeMillis());
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    public static int getPhotoWidth(ItemStack stack) {
        return getCustomData(stack).getInt(PHOTO_WIDTH_KEY);
    }

    public static int getPhotoHeight(ItemStack stack) {
        return getCustomData(stack).getInt(PHOTO_HEIGHT_KEY);
    }

    public static byte[] getPhotoBytes(ItemStack stack) {
        return getCustomData(stack).getByteArray(PHOTO_BYTES_KEY);
    }

    private static NbtCompound getCustomData(ItemStack stack) {
        NbtComponent component = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return component.copyNbt();
    }
}
