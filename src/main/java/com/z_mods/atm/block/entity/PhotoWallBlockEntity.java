package com.z_mods.atm.block.entity;

import com.z_mods.atm.init.ModBlockEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.DefaultedList;

public class PhotoWallBlockEntity extends BlockEntity {
    public static final int MAX_PHOTOS = 3;

    private final DefaultedList<ItemStack> photos = DefaultedList.ofSize(MAX_PHOTOS, ItemStack.EMPTY);

    public PhotoWallBlockEntity(net.minecraft.util.math.BlockPos pos, BlockState state) {
        super(ModBlockEntities.PHOTO_WALL, pos, state);
    }

    public DefaultedList<ItemStack> getPhotos() {
        return photos;
    }

    public boolean addPhoto(ItemStack stack) {
        for (int i = 0; i < photos.size(); i++) {
            if (photos.get(i).isEmpty()) {
                photos.set(i, stack.copyWithCount(1));
                markAndSync();
                return true;
            }
        }
        return false;
    }

    public ItemStack removeLastPhoto() {
        for (int i = photos.size() - 1; i >= 0; i--) {
            ItemStack stack = photos.get(i);
            if (!stack.isEmpty()) {
                photos.set(i, ItemStack.EMPTY);
                markAndSync();
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack removePhoto(int index) {
        if (index < 0 || index >= photos.size()) {
            return ItemStack.EMPTY;
        }

        ItemStack removed = photos.get(index);
        if (removed.isEmpty()) {
            return ItemStack.EMPTY;
        }

        photos.set(index, ItemStack.EMPTY);
        markAndSync();
        return removed;
    }

    public boolean isEmpty() {
        for (ItemStack stack : photos) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void markAndSync() {
        markDirty();
        if (world != null) {
            BlockState state = getCachedState();
            world.updateListeners(pos, state, state, Block.NOTIFY_ALL);
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.getChunkManager().markForUpdate(pos);
            }
        }
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        Inventories.readNbt(nbt, photos, registryLookup);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        Inventories.writeNbt(nbt, photos, registryLookup);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
