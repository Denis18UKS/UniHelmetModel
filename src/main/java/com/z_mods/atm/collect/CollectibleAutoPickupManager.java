package com.dvsh_mods.uni_workwear_models.collect;

import com.dvsh_mods.uni_workwear_models.armor.item.GorgonaHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.RickHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import com.dvsh_mods.uni_workwear_models.init.ModItems;
import com.dvsh_mods.uni_workwear_models.sonic.SonicRingProgressManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;

public final class CollectibleAutoPickupManager {
    private static final double PICKUP_RADIUS = 1.4D;

    private CollectibleAutoPickupManager() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerWorld world : server.getWorlds()) {
                tickWorld(world);
            }
        });
    }

    private static void tickWorld(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box box = player.getBoundingBox().expand(PICKUP_RADIUS);
            for (ItemEntity itemEntity : world.getEntitiesByClass(ItemEntity.class, box,
                    it -> it.isAlive() && !it.getStack().isEmpty())) {
                ItemStack stack = itemEntity.getStack();
                Item item = stack.getItem();
                if (isManagedCollectible(item)) {
                    itemEntity.setPickupDelay(32767);
                }

                if (item == ModBlocks.SONIC_RING.asItem() && isWearing(player, SonicHairItem.class)) {
                    collectSonic(player, stack.getCount());
                    itemEntity.discard();
                    continue;
                }

                if (item == ModBlocks.MARIO_COIN.asItem() && isWearing(player, SuperMarioHairItem.class)) {
                    SonicRingProgressManager.addMarioCoin(player, stack.getCount());
                    pickupFx(world, player);
                    itemEntity.discard();
                    continue;
                }

                if (item == ModItems.GOLD_DUST && isWearing(player, GorgonaHairItem.class)) {
                    SonicRingProgressManager.addGorgonaDust(player, stack.getCount());
                    pickupFx(world, player);
                    itemEntity.discard();
                    continue;
                }

                if (item == ModItems.REACTIVE && isWearing(player, RickHairItem.class)) {
                    SonicRingProgressManager.addReactive(player, stack.getCount());
                    pickupFx(world, player);
                    itemEntity.discard();
                }
            }
        }
    }

    private static void collectSonic(ServerPlayerEntity player, int count) {
        for (int i = 0; i < count; i++) {
            SonicRingProgressManager.addRing(player);
        }
        pickupFx(player.getServerWorld(), player);
    }

    private static void pickupFx(ServerWorld world, PlayerEntity player) {
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.5F, 1.8F);
    }

    private static boolean isWearing(PlayerEntity player, Class<?> itemClass) {
        ItemStack head = player.getEquippedStack(EquipmentSlot.HEAD);
        return itemClass.isInstance(head.getItem());
    }

    private static boolean isManagedCollectible(Item item) {
        return item == ModBlocks.SONIC_RING.asItem()
                || item == ModBlocks.MARIO_COIN.asItem()
                || item == ModItems.GOLD_DUST
                || item == ModItems.REACTIVE;
    }
}
