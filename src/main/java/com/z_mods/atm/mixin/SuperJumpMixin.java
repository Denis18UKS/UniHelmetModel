package com.z_mods.atm.mixin;

import com.z_mods.atm.armor.item.SuperMarioHairItem;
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
        
        // РџСЂРѕРІРµСЂСЏРµРј, С‡С‚Рѕ СЌС‚Рѕ РёРіСЂРѕРє
        if (!(entity instanceof PlayerEntity player)) return;
        
        World world = player.getEntityWorld();
        if (world.isClient) return;
        
        // РџСЂРѕРІРµСЂСЏРµРј, РЅР°РґРµС‚Р° Р»Рё РїСЂРёС‡РµСЃРєР°
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof SuperMarioHairItem)) return;
        
        // РџРѕР»СѓС‡Р°РµРј NBT
        NbtComponent component = helmet.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) return;
        
        NbtCompound nbt = component.copyNbt();
        
        // РџСЂРѕРІРµСЂСЏРµРј, Р°РєС‚РёРІРµРЅ Р»Рё СЃСѓРїРµСЂРїСЂС‹Р¶РѕРє
        if (!nbt.getBoolean(SUPER_JUMP_ACTIVE_KEY)) return;
        
        // Р—Р°С‰РёС‚Р° РѕС‚ СѓСЂРѕРЅР° РїСЂРё РїР°РґРµРЅРёРё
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
        
        // РџСЂРѕРІРµСЂСЏРµРј РїСЂРёР·РµРјР»РµРЅРёРµ
        if (player.isOnGround()) {
            // РС‰РµРј РјРѕР±РѕРІ РїРѕРґ РёРіСЂРѕРєРѕРј
            Box box = player.getBoundingBox().expand(0.5).offset(0, -0.5, 0);
            List<MobEntity> mobs = world.getEntitiesByClass(
                MobEntity.class,
                box,
                mob -> mob.isAlive() && mob.getY() <= player.getY()
            );
            
            // Р•СЃР»Рё РµСЃС‚СЊ РјРѕР±С‹ Рё РїР°РґРµРЅРёРµ Р±С‹Р»Рѕ Р·РЅР°С‡РёС‚РµР»СЊРЅС‹Рј
            if (!mobs.isEmpty() && player.fallDistance > 0.5) {
                for (MobEntity mob : mobs) {
                    // РЈР±РёРІР°РµРј РјРѕР±Р°
                    mob.kill();
                    
                    // Р­С„С„РµРєС‚С‹
                    world.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                            SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    
                    if (world instanceof ServerWorld serverWorld) {
                        serverWorld.spawnParticles(
                            ParticleTypes.SWEEP_ATTACK,
                            mob.getX(), mob.getY() + 1.0, mob.getZ(),
                            20, 0.5, 0.5, 0.5, 0.5
                        );
                    }
                    
                    player.sendMessage(Text.literal("В§aрџ’Ґ РЎРЈРџР•Р РџР Р«Р–РћРљ РЈР‘РР› РњРћР‘Рђ!"), true);
                }
            }
            
            // РЎРЅРёРјР°РµРј С„Р»Р°Рі СЃСѓРїРµСЂРїСЂС‹Р¶РєР°
            nbt.remove(SUPER_JUMP_ACTIVE_KEY);
            helmet.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        }
    }
}
