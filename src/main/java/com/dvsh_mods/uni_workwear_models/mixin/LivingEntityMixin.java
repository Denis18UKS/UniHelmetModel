package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity instanceof PlayerEntity player) {
            ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
            if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem hairItem) {
                NbtCompound nbt = hairItem.getOrCreateNbt(helmet);
                if (nbt.getBoolean(com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem.ACTIVE_KEY)) {
                    cir.setReturnValue(false);
                    cir.cancel();
                    return;
                }
            }
        }

        // Проверяем, что это урон от падения
        if (source.isOf(DamageTypes.FALL)) {
            // Проверяем, надет ли наш предмет на голову
            ItemStack helmet = entity.getEquippedStack(EquipmentSlot.HEAD);
            if (helmet.getItem() instanceof SuperMarioHairItem hairItem) {
                
                // Если это игрок, проверяем активен ли суперпрыжок
                if (entity instanceof PlayerEntity player) {
                    handleSuperJumpLanding(player, helmet, hairItem);
                }
                
                // Отменяем урон от падения
                entity.fallDistance = 0;
                cir.setReturnValue(false);
                cir.cancel();
            }
        }
    }
    
    /**
     * Обрабатываем приземление после суперпрыжка
     */
    private void handleSuperJumpLanding(PlayerEntity player, ItemStack helmet, SuperMarioHairItem hairItem) {
        NbtCompound nbt = hairItem.getOrCreateNbt(helmet);
        
        // Проверяем, был ли активен суперпрыжок
        if (nbt.getBoolean(SuperMarioHairItem.SUPER_JUMP_ACTIVE_KEY)) {
            
            // Убиваем мобов вокруг
            if (!player.getWorld().isClient && player.getWorld() instanceof ServerWorld serverWorld) {
                killMobsOnLanding(serverWorld, player);
            }
            
            // Эффекты приземления
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.5F, 1.5F);
            
            if (player.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.1, player.getZ(),
                    40, 1.0, 0.1, 1.0, 0.1
                );
            }
            
            // Деактивируем суперпрыжок
            nbt.remove(SuperMarioHairItem.SUPER_JUMP_ACTIVE_KEY);
            hairItem.setNbt(helmet, nbt);
            
            player.sendMessage(Text.literal("§a✓ Суперпрыжок завершён"), true);
        }
    }
    
    /**
     * Убиваем мобов при приземлении
     */
    private void killMobsOnLanding(ServerWorld world, PlayerEntity player) {
        Box box = player.getBoundingBox().expand(1.5, 0.5, 1.5).offset(0, -1.0, 0);
        List<MobEntity> mobs = world.getEntitiesByClass(MobEntity.class, box, LivingEntity::isAlive);
        
        int killedCount = 0;
        
        for (MobEntity mob : mobs) {
            mob.damage(mob.getDamageSources().playerAttack(player), Float.MAX_VALUE);
            killedCount++;
            
            world.spawnParticles(
                ParticleTypes.SWEEP_ATTACK,
                mob.getX(), mob.getY() + 1, mob.getZ(),
                15, 0.3, 0.3, 0.3, 0.1
            );
        }
        
        if (killedCount > 0) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.8F);
            
            world.spawnParticles(
                ParticleTypes.CLOUD,
                player.getX(), player.getY(), player.getZ(),
                50, 2.0, 0.5, 2.0, 0.1
            );
            
            player.sendMessage(Text.literal("§c💥 РАЗДАВЛЕНО МОБОВ: §e" + killedCount), true);
        }
    }
}