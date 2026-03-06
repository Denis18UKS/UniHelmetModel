package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.client.musicworld.MusicWorldController;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (source.isOf(DamageTypes.FALL)) {
            ItemStack helmet = entity.getEquippedStack(EquipmentSlot.HEAD);
            if (helmet.getItem() instanceof SuperMarioHairItem hairItem) {
                if (entity instanceof PlayerEntity player) {
                    handleSuperJumpLanding(player, helmet, hairItem);
                }

                entity.fallDistance = 0;
                cir.setReturnValue(false);
                cir.cancel();
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void musicWorld$danceMob(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!(entity instanceof MobEntity) || entity instanceof PlayerEntity || entity.getWorld().isClient || !entity.isAlive()) {
            return;
        }
        if (!MusicWorldController.consumeMobBeat(entity)) {
            return;
        }

        double swayX = ((entity.getId() & 3) - 1.5D) * 0.08D;
        double swayZ = (((entity.getId() >> 2) & 3) - 1.5D) * 0.08D;
        double up = entity.isOnGround() ? 0.42D : 0.12D;

        entity.addVelocity(swayX, up, swayZ);
        entity.velocityModified = true;
        entity.setYaw(entity.getYaw() + 20.0F);
        entity.setBodyYaw(entity.getBodyYaw() + 25.0F);
        entity.setHeadYaw(entity.getHeadYaw() + 25.0F);
    }

    private void handleSuperJumpLanding(PlayerEntity player, ItemStack helmet, SuperMarioHairItem hairItem) {
        NbtCompound nbt = hairItem.getOrCreateNbt(helmet);

        if (nbt.getBoolean(SuperMarioHairItem.SUPER_JUMP_ACTIVE_KEY)) {
            if (!player.getWorld().isClient && player.getWorld() instanceof ServerWorld serverWorld) {
                killMobsOnLanding(serverWorld, player);
            }

            player.getWorld().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.ENTITY_GENERIC_EXPLODE,
                    SoundCategory.PLAYERS,
                    0.5F,
                    1.5F
            );

            if (player.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                        ParticleTypes.CLOUD,
                        player.getX(),
                        player.getY() + 0.1,
                        player.getZ(),
                        40,
                        1.0,
                        0.1,
                        1.0,
                        0.1
                );
            }

            // Bounce upward from the landing block after Mario super jump.
            player.setVelocity(player.getVelocity().x * 0.35D, 0.9D, player.getVelocity().z * 0.35D);
            player.velocityModified = true;
            player.fallDistance = 0;
            player.getWorld().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.ENTITY_SLIME_JUMP,
                    SoundCategory.PLAYERS,
                    0.8F,
                    1.2F
            );

            nbt.remove(SuperMarioHairItem.SUPER_JUMP_ACTIVE_KEY);
            hairItem.setNbt(helmet, nbt);
            player.sendMessage(Text.literal("В§aвњ“ РЎСѓРїРµСЂРїСЂС‹Р¶РѕРє Р·Р°РІРµСЂС€С‘РЅ"), true);
        }
    }

    private void killMobsOnLanding(ServerWorld world, PlayerEntity player) {
        Box box = player.getBoundingBox().expand(1.5, 0.5, 1.5).offset(0, -1.0, 0);
        List<MobEntity> mobs = world.getEntitiesByClass(MobEntity.class, box, LivingEntity::isAlive);

        int killedCount = 0;
        for (MobEntity mob : mobs) {
            mob.damage(mob.getDamageSources().playerAttack(player), Float.MAX_VALUE);
            killedCount++;

            world.spawnParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    mob.getX(),
                    mob.getY() + 1,
                    mob.getZ(),
                    15,
                    0.3,
                    0.3,
                    0.3,
                    0.1
            );
        }

        if (killedCount > 0) {
            world.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                    SoundCategory.PLAYERS,
                    1.0F,
                    0.8F
            );

            world.spawnParticles(
                    ParticleTypes.CLOUD,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    50,
                    2.0,
                    0.5,
                    2.0,
                    0.1
            );

            player.sendMessage(Text.literal("В§cрџ’Ґ Р РђР—Р”РђР’Р›Р•РќРћ РњРћР‘РћР’: В§e" + killedCount), true);
        }
    }
}
