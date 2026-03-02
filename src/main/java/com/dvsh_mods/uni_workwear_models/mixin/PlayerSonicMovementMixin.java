package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.sonic.SonicGravityLogic;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurve;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveManager;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveRider;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveRiderManager;
import com.dvsh_mods.uni_workwear_models.network.SyncLoopCurvePayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.mojang.logging.LogUtils;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(PlayerEntity.class)
public class PlayerSonicMovementMixin {

    @Unique
    private static final Logger LOGGER = LogUtils.getLogger();

    @Unique
    private static final EntityAttributeModifier SONIC_SPEED_MODIFIER = new EntityAttributeModifier(
            Identifier.of("uni_workwear_models", "sonic_speed_boost"),
            1.6D,
            EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @Unique
    private static final EntityAttributeModifier SONIC_STEP_MODIFIER = new EntityAttributeModifier(
            Identifier.of("uni_workwear_models", "sonic_step_boost"),
            1.2D,
            EntityAttributeModifier.Operation.ADD_VALUE);

    @Unique
    private static final Map<UUID, Integer> NEXT_RUN_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> NEXT_VOICE_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Direction> CURRENT_GRAVITY = new HashMap<>();

    @Inject(method = "tick", at = @At("TAIL"))
    private void uni_workwear_models$sonicMovement(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        World world = player.getEntityWorld();
        UUID id = player.getUuid();

        if (!SonicGravityLogic.hasSonicHair(player)) {
            if (CURRENT_GRAVITY.containsKey(id) || LoopCurveRiderManager.isRiding(player)) {
                resetPhysics(player);
                LoopCurveRiderManager.stopRiding(player);
                syncCurveState(player, null, 0);
            }
            return;
        }

        // 1. ПРИОРИТЕТ: Движение по кривой
        if (LoopCurveRiderManager.isRiding(player)) {
            LoopCurveRiderManager.tick(player);
            LoopCurveRider rider = LoopCurveRiderManager.getRider(player);
            if (rider != null && rider.isActive()) {
                syncCurveState(player, rider.getCurve().getName(), rider.getProgress());
                return;
            } else {
                syncCurveState(player, null, 0);
                resetPhysics(player);
            }
        } else if (player.isSprinting() && !world.isClient) {
            LoopCurve curve = LoopCurveManager.get((ServerWorld) world).findCurveAt(player.getPos());
            if (curve != null) {
                LoopCurveRiderManager.startRiding(player, curve);
                return;
            }
        }

        if (player.isSprinting()) {
            applySonicAttributes(player);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 2, false, false, false));
        }

        Direction newGravity = SonicGravityLogic.resolveGravityDirection(player);
        Direction oldGravity = CURRENT_GRAVITY.getOrDefault(id, Direction.DOWN);

        if (newGravity != oldGravity) {
            CURRENT_GRAVITY.put(id, newGravity);
            if (newGravity != Direction.DOWN) {
                player.fallDistance = 0;
            }
        }

        if (newGravity != Direction.DOWN) {
            player.setNoGravity(true);
            Vec3d gravityVector = Vec3d.of(newGravity.getVector()).multiply(0.25);
            Vec3d look = player.getRotationVector();
            Vec3d moveDir = new Vec3d(look.x, 0, look.z).normalize().multiply(0.65);

            player.setVelocity(moveDir.add(gravityVector));
            player.velocityModified = true;
            player.fallDistance = 0;
        } else {
            player.setNoGravity(false);
        }

        handleSounds(player, world, id, newGravity != Direction.DOWN);
    }

    @Unique
    private void syncCurveState(PlayerEntity player, String name, double progress) {
        if (player.getWorld().isClient)
            return;
        for (net.minecraft.server.network.ServerPlayerEntity observer : PlayerLookup.tracking(player)) {
            ServerPlayNetworking.send(observer,
                    new SyncLoopCurvePayload(player.getUuid(), name != null ? name : "", (float) progress));
        }
        if (player instanceof net.minecraft.server.network.ServerPlayerEntity spe) {
            ServerPlayNetworking.send(spe,
                    new SyncLoopCurvePayload(player.getUuid(), name != null ? name : "", (float) progress));
        }
    }


    @Unique
    private Vec3d getUpVectorForGravity(Direction gravity) {
        return switch (gravity) {
            case DOWN -> new Vec3d(0, 1, 0);
            case UP -> new Vec3d(0, -1, 0);
            default -> new Vec3d(0, 1, 0);
        };
    }

    @Unique
    private void applySonicAttributes(PlayerEntity player) {
        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        EntityAttributeInstance step = player.getAttributeInstance(EntityAttributes.GENERIC_STEP_HEIGHT);

        if (speed != null && !speed.hasModifier(SONIC_SPEED_MODIFIER.id())) {
            speed.addPersistentModifier(SONIC_SPEED_MODIFIER);
        }
        if (step != null && !step.hasModifier(SONIC_STEP_MODIFIER.id())) {
            step.addPersistentModifier(SONIC_STEP_MODIFIER);
        }
    }

    @Unique
    private void resetPhysics(PlayerEntity player) {
        UUID id = player.getUuid();
        CURRENT_GRAVITY.remove(id);
        player.setNoGravity(false);

        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        EntityAttributeInstance step = player.getAttributeInstance(EntityAttributes.GENERIC_STEP_HEIGHT);

        if (speed != null)
            speed.removeModifier(SONIC_SPEED_MODIFIER.id());
        if (step != null)
            step.removeModifier(SONIC_STEP_MODIFIER.id());
    }

    @Unique
    private void handleSounds(PlayerEntity player, World world, UUID id, boolean isOnWall) {
        if (world.isClient)
            return;
        ServerWorld serverWorld = (ServerWorld) world;
        int now = player.age;

        int nextRunTick = NEXT_RUN_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextRunTick && (player.isOnGround() || isOnWall)) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SONIC_RUN_LOOP, SoundCategory.PLAYERS, 0.55F, 1.0F);
            NEXT_RUN_SOUND_TICK.put(id, now + 8);
        }

        int nextVoiceTick = NEXT_VOICE_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextVoiceTick) {
            if (world.random.nextFloat() < 0.3f) {
                serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_WO, SoundCategory.PLAYERS, 0.9F, 1.0F);
            }
            NEXT_VOICE_SOUND_TICK.put(id, now + 80 + world.random.nextInt(80));
        }
    }
}