package com.z_mods.atm.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public final class PhotoGalleryStorage {
    private static final String PHOTOS_KEY = "Photos";
    private static final String PHOTO_WIDTH_KEY = "Width";
    private static final String PHOTO_HEIGHT_KEY = "Height";
    private static final String PHOTO_BYTES_KEY = "Png";
    private static final String PHOTO_TIME_KEY = "Time";

    public static final int MAX_PHOTOS = 12;

    private PhotoGalleryStorage() {
    }

    public static boolean hasPhotos(ItemStack stack) {
        return getPhotoCount(stack) > 0;
    }

    public static int getPhotoCount(ItemStack stack) {
        return getPhotos(stack).size();
    }

    public static int getLastPhotoIndex(ItemStack stack) {
        return Math.max(0, getPhotoCount(stack) - 1);
    }

    public static void addPhoto(ItemStack stack, int width, int height, byte[] pngBytes) {
        NbtCompound root = getCustomData(stack);
        NbtList photos = root.getList(PHOTOS_KEY, NbtElement.COMPOUND_TYPE);

        NbtCompound photo = new NbtCompound();
        photo.putInt(PHOTO_WIDTH_KEY, width);
        photo.putInt(PHOTO_HEIGHT_KEY, height);
        photo.putByteArray(PHOTO_BYTES_KEY, pngBytes);
        photo.putLong(PHOTO_TIME_KEY, System.currentTimeMillis());
        photos.add(photo);

        while (photos.size() > MAX_PHOTOS) {
            photos.remove(0);
        }

        root.put(PHOTOS_KEY, photos);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
    }

    public static void setSinglePhoto(ItemStack stack, int width, int height, byte[] pngBytes, long time) {
        NbtCompound root = getCustomData(stack);
        NbtList photos = new NbtList();
        NbtCompound photo = new NbtCompound();
        photo.putInt(PHOTO_WIDTH_KEY, width);
        photo.putInt(PHOTO_HEIGHT_KEY, height);
        photo.putByteArray(PHOTO_BYTES_KEY, pngBytes);
        photo.putLong(PHOTO_TIME_KEY, time);
        photos.add(photo);
        root.put(PHOTOS_KEY, photos);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
    }

    public static int getPhotoWidth(ItemStack stack, int index) {
        return getPhoto(stack, index).getInt(PHOTO_WIDTH_KEY);
    }

    public static int getPhotoHeight(ItemStack stack, int index) {
        return getPhoto(stack, index).getInt(PHOTO_HEIGHT_KEY);
    }

    public static byte[] getPhotoBytes(ItemStack stack, int index) {
        return getPhoto(stack, index).getByteArray(PHOTO_BYTES_KEY);
    }

    public static long getPhotoTime(ItemStack stack, int index) {
        return getPhoto(stack, index).getLong(PHOTO_TIME_KEY);
    }

    private static NbtCompound getPhoto(ItemStack stack, int index) {
        NbtList photos = getPhotos(stack);
        if (photos.isEmpty()) {
            return new NbtCompound();
        }
        int safeIndex = Math.max(0, Math.min(index, photos.size() - 1));
        return photos.getCompound(safeIndex);
    }

    private static NbtList getPhotos(ItemStack stack) {
        NbtCompound root = getCustomData(stack);
        return root.getList(PHOTOS_KEY, NbtElement.COMPOUND_TYPE);
    }

    private static NbtCompound getCustomData(ItemStack stack) {
        NbtComponent component = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return component.copyNbt();
    }
}
