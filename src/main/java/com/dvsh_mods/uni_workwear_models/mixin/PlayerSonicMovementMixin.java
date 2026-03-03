package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.network.SyncLoopCurvePayload;
import com.dvsh_mods.uni_workwear_models.sonic.SonicGravityLogic;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurve;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveManager;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveRider;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurveRiderManager;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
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
    private static final EntityAttributeModifier SONIC_SPEED_MODIFIER = new EntityAttributeModifier(
            Identifier.of("uni_workwear_models", "sonic_speed_boost"),
            1.6D,
            EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    @Unique
    private static final EntityAttributeModifier SONIC_STEP_MODIFIER = new EntityAttributeModifier(
            Identifier.of("uni_workwear_models", "sonic_step_boost"),
            1.2D,
            EntityAttributeModifier.Operation.ADD_VALUE
    );

    @Unique
    private static final Map<UUID, Integer> NEXT_RUN_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> NEXT_VOICE_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Direction> CURRENT_GRAVITY = new HashMap<>();
    @Unique
    private static final Map<UUID, Direction> PENDING_GRAVITY = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> PENDING_GRAVITY_TICKS = new HashMap<>();

    @Unique
    private static final int SWITCH_CONFIRM_TICKS = 3;

    @Inject(method = "tick", at = @At("TAIL"))
    private void uni_workwear_models$sonicMovement(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        World world = player.getEntityWorld();
        UUID id = player.getUuid();

        boolean hasSonicHair = SonicGravityLogic.hasSonicHair(player);
        boolean sonicActive = hasSonicHair && player.isSprinting();

        if (!hasSonicHair) {
            resetSonicAttributes(player);
            if (LoopCurveRiderManager.isRiding(player)) {
                LoopCurveRiderManager.stopRiding(player);
                syncCurveState(player, null, 0);
            }
        }

        // Priority: explicit movement along pre-built loop curves.
        if (hasSonicHair && LoopCurveRiderManager.isRiding(player)) {
            LoopCurveRiderManager.tick(player);
            LoopCurveRider rider = LoopCurveRiderManager.getRider(player);
            if (rider != null && rider.isActive()) {
                syncCurveState(player, rider.getCurve().getName(), rider.getProgress());
                return;
            }

            syncCurveState(player, null, 0);
            resetSonicAttributes(player);
        } else if (sonicActive && !world.isClient) {
            LoopCurve curve = LoopCurveManager.get((ServerWorld) world).findCurveAt(player.getPos());
            if (curve != null) {
                LoopCurveRiderManager.startRiding(player, curve);
                return;
            }
        }

        if (sonicActive) {
            applySonicAttributes(player);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 2, false, false, false));
        } else {
            resetSonicAttributes(player);
        }

        Direction resolvedGravity = SonicGravityLogic.resolveGravityDirection(player);
        Direction stableGravity = resolveStableGravity(id, resolvedGravity);

        if (stableGravity != Direction.DOWN) {
            applySurfaceGravityMotion(player, stableGravity, sonicActive);
        } else {
            player.setNoGravity(false);
        }

        handleSounds(player, world, id, stableGravity != Direction.DOWN);
    }

    @Unique
    private Direction resolveStableGravity(UUID playerId, Direction resolvedGravity) {
        Direction current = CURRENT_GRAVITY.getOrDefault(playerId, Direction.DOWN);
        if (resolvedGravity == current) {
            PENDING_GRAVITY.remove(playerId);
            PENDING_GRAVITY_TICKS.remove(playerId);
            return current;
        }

        Direction pending = PENDING_GRAVITY.get(playerId);
        if (pending != resolvedGravity) {
            PENDING_GRAVITY.put(playerId, resolvedGravity);
            PENDING_GRAVITY_TICKS.put(playerId, 1);
            return current;
        }

        int ticks = PENDING_GRAVITY_TICKS.getOrDefault(playerId, 1) + 1;
        if (ticks >= SWITCH_CONFIRM_TICKS) {
            CURRENT_GRAVITY.put(playerId, resolvedGravity);
            PENDING_GRAVITY.remove(playerId);
            PENDING_GRAVITY_TICKS.remove(playerId);
            return resolvedGravity;
        }

        PENDING_GRAVITY_TICKS.put(playerId, ticks);
        return current;
    }

    @Unique
    private void applySurfaceGravityMotion(PlayerEntity player, Direction gravityDirection, boolean sonicActive) {
        player.setNoGravity(true);
        player.fallDistance = 0.0F;

        Vec3d gravityUnit = Vec3d.of(gravityDirection.getVector()).normalize();
        Vec3d velocity = player.getVelocity();
        Vec3d nextVelocity = velocity.add(gravityUnit.multiply(0.08D));

        double normal = MathHelper.clamp(nextVelocity.dotProduct(gravityUnit), -0.95D, 0.95D);
        Vec3d tangential = nextVelocity.subtract(gravityUnit.multiply(normal));

        if (sonicActive) {
            Vec3d look = player.getRotationVector();
            Vec3d projectedForward = look.subtract(gravityUnit.multiply(look.dotProduct(gravityUnit)));
            if (projectedForward.lengthSquared() > 1.0E-4D) {
                projectedForward = projectedForward.normalize();
                double targetTangentialSpeed = 0.85D;
                double tangentialSpeed = tangential.length();
                if (tangentialSpeed < targetTangentialSpeed) {
                    tangential = tangential.add(projectedForward.multiply((targetTangentialSpeed - tangentialSpeed) * 0.35D));
                }
            }
        }

        player.setVelocity(tangential.add(gravityUnit.multiply(normal)));
        player.velocityModified = true;
    }

    @Unique
    private void syncCurveState(PlayerEntity player, String name, double progress) {
        if (player.getWorld().isClient) return;

        for (net.minecraft.server.network.ServerPlayerEntity observer : PlayerLookup.tracking(player)) {
            ServerPlayNetworking.send(observer,
                    new SyncLoopCurvePayload(player.getUuid(), name != null ? name : "", (float) progress));
        }

        if (player instanceof net.minecraft.server.network.ServerPlayerEntity self) {
            ServerPlayNetworking.send(self,
                    new SyncLoopCurvePayload(player.getUuid(), name != null ? name : "", (float) progress));
        }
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
    private void resetSonicAttributes(PlayerEntity player) {
        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        EntityAttributeInstance step = player.getAttributeInstance(EntityAttributes.GENERIC_STEP_HEIGHT);

        if (speed != null) speed.removeModifier(SONIC_SPEED_MODIFIER.id());
        if (step != null) step.removeModifier(SONIC_STEP_MODIFIER.id());
    }

    @Unique
    private void handleSounds(PlayerEntity player, World world, UUID id, boolean isOnWall) {
        if (world.isClient) return;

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
