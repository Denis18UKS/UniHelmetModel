package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.armor.item.SamantaHairItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SamantaLookTracker {
    private static final Map<UUID, Float> LOOK_PROGRESS = new HashMap<>();

    private static final float REQUIRED_TICKS = 600f;
    private static final double RADIUS = 10.0;
    private static final double DOT_THRESHOLD = 0.98;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                LOOK_PROGRESS.clear();
                return;
            }

            ItemStack helmet = client.player.getEquippedStack(EquipmentSlot.HEAD);
            if (!(helmet.getItem() instanceof SamantaHairItem)) {
                LOOK_PROGRESS.clear();
                return;
            }

            Vec3d lookVec = client.player.getRotationVec(1.0F);
            Vec3d eyePos = client.player.getEyePos();

            for (MobEntity mob : client.world.getEntitiesByClass(MobEntity.class, new Box(client.player.getBlockPos()).expand(RADIUS), MobEntity::isAlive)) {
                UUID uuid = mob.getUuid();
                Vec3d toMob = mob.getBoundingBox().getCenter().subtract(eyePos).normalize();
                double dot = lookVec.dotProduct(toMob);

                float currentProgress = LOOK_PROGRESS.getOrDefault(uuid, 0f);

                if (dot > DOT_THRESHOLD && client.player.canSee(mob)) {
                    currentProgress += 1.0f / REQUIRED_TICKS;
                    if (currentProgress > 1.0f) currentProgress = 1.0f;
                } else {
                    currentProgress -= 2.0f / REQUIRED_TICKS;
                    if (currentProgress < 0f) currentProgress = 0f;
                }

                if (currentProgress > 0) {
                    LOOK_PROGRESS.put(uuid, currentProgress);
                } else {
                    LOOK_PROGRESS.remove(uuid);
                }
            }
        });
    }

    public static float getProgress(MobEntity mob) {
        return LOOK_PROGRESS.getOrDefault(mob.getUuid(), 0f);
    }
}