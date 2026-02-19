package com.dvsh_mods.uni_workwear_models.armor.event;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public class SuperMarioEventHandler {
    
    public static void register() {
        // Обработка атаки с руки (домаживание)
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && entity instanceof LivingEntity target) {
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                if (helmet.getItem() instanceof SuperMarioHairItem) {
                    if (target.getHealth() > 0) {
                        // Эффекты при ударе
                        world.playSound(null, target.getX(), target.getY(), target.getZ(),
                                SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK,
                                SoundCategory.PLAYERS, 0.7F, 1.2F);
                        
                        if (world instanceof ServerWorld serverWorld) {
                            serverWorld.spawnParticles(
                                ParticleTypes.CRIT,
                                target.getX(), target.getY() + 1.0, target.getZ(),
                                10, 0.3, 0.3, 0.3, 0.1
                            );
                        }
                        
                        // Небольшой отброс
                        target.takeKnockback(0.3, player.getX() - target.getX(), player.getZ() - target.getZ());
                    }
                }
            }
            return ActionResult.PASS;
        });
        
        // Обработка смерти мобов для выпадения монеток
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            SuperMarioHairItem.onMobDeath(entity, damageSource);
        });
    }
}