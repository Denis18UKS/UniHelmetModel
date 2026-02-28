package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(LivingEntity.class)
public class SuperJumpMixin {
    
    private static final String SUPER_JUMP_ACTIVE_KEY = "SuperJumpActive";
    private static final double BLOCK_BOUNCE_Y = -0.45D;
    
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity)(Object)this;
        
        // Проверяем, что это игрок
        if (!(entity instanceof PlayerEntity player)) return;
        
        World world = player.getEntityWorld();
        if (world.isClient) return;
        
        // Проверяем, надета ли прическа
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof SuperMarioHairItem)) return;
        
        // Получаем NBT
        NbtComponent component = helmet.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) return;
        
        NbtCompound nbt = component.copyNbt();
        
        // Проверяем, активен ли суперпрыжок
        if (!nbt.getBoolean(SUPER_JUMP_ACTIVE_KEY)) return;
        
        // Защита от урона при падении
        player.fallDistance = 0;

        // Mario-like bump: if the player hits a block while going up, bounce down.
        Vec3d velocity = player.getVelocity();
        if (velocity.y > 0.0D && player.verticalCollision) {
            player.setVelocity(velocity.x * 0.35D, BLOCK_BOUNCE_Y, velocity.z * 0.35D);
            player.velocityModified = true;

            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 0.9F, 1.5F);

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                        new BlockStateParticleEffect(ParticleTypes.BLOCK, player.getSteppingBlockState()),
                        player.getX(), player.getY() + 1.8, player.getZ(),
                        18, 0.25, 0.1, 0.25, 0.02
                );
            }
        }
        
        // Проверяем приземление
        if (player.isOnGround()) {
            // Ищем мобов под игроком
            Box box = player.getBoundingBox().expand(0.5).offset(0, -0.5, 0);
            List<MobEntity> mobs = world.getEntitiesByClass(
                MobEntity.class,
                box,
                mob -> mob.isAlive() && mob.getY() <= player.getY()
            );
            
            // Если есть мобы и падение было значительным
            if (!mobs.isEmpty() && player.fallDistance > 0.5) {
                for (MobEntity mob : mobs) {
                    // Убиваем моба
                    mob.kill();
                    
                    // Эффекты
                    world.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                            SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    
                    if (world instanceof ServerWorld serverWorld) {
                        serverWorld.spawnParticles(
                            ParticleTypes.SWEEP_ATTACK,
                            mob.getX(), mob.getY() + 1.0, mob.getZ(),
                            20, 0.5, 0.5, 0.5, 0.5
                        );
                    }
                    
                    player.sendMessage(Text.literal("§a💥 СУПЕРПРЫЖОК УБИЛ МОБА!"), true);
                }
            }
            
            // Снимаем флаг суперпрыжка
            nbt.remove(SUPER_JUMP_ACTIVE_KEY);
            helmet.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        }
    }
}
