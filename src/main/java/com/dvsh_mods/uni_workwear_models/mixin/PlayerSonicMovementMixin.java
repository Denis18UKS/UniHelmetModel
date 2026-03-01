package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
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
    private static final EntityAttributeModifier SONIC_SPEED_MODIFIER =
            new EntityAttributeModifier(
                    Identifier.of("uni_workwear_models", "sonic_speed_boost"),
                    1.6D,
                    EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
    @Unique
    private static final Map<UUID, Integer> NEXT_RUN_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> NEXT_VOICE_SOUND_TICK = new HashMap<>();
    @Unique
    private static final Map<UUID, Boolean> PREV_ON_GROUND = new HashMap<>();
    @Unique
    private static final Map<UUID, Integer> SONIC_RUN_MODE = new HashMap<>();
    @Unique
    private static final int MODE_NONE = 0;
    @Unique
    private static final int MODE_WALL = 1;
    @Unique
    private static final int MODE_CEILING = 2;

    @Inject(method = "tick", at = @At("TAIL"))
    private void uni_workwear_models$sonicMovement(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        World world = player.getWorld();
        if (!isWearingSonicHair(player)) {
            setSonicSpeedBoost(player, false);
            clearState(player);
            return;
        }

        boolean sprinting = player.isSprinting();
        UUID id = player.getUuid();

        boolean wasOnGround = PREV_ON_GROUND.getOrDefault(id, player.isOnGround());
        boolean isOnGround = player.isOnGround();
        PREV_ON_GROUND.put(id, isOnGround);

        if (!sprinting) {
            setSonicSpeedBoost(player, false);
            SONIC_RUN_MODE.remove(id);
            player.setNoGravity(false);
            return;
        }

        // Strong speed boost while keeping full player control.
        setSonicSpeedBoost(player, true);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 10, 2, false, false, false));

        Vec3d velocity = player.getVelocity();
        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);

        if (horizontalSpeed > 0.30D && hasSolidCeiling(world, player)) {
            SONIC_RUN_MODE.put(id, MODE_CEILING);
        } else if (horizontalSpeed > 0.30D && player.horizontalCollision) {
            SONIC_RUN_MODE.put(id, MODE_WALL);
        } else {
            SONIC_RUN_MODE.put(id, MODE_NONE);
        }

        int mode = SONIC_RUN_MODE.getOrDefault(id, MODE_NONE);
        if (mode == MODE_WALL) {
            applyWallRun(player, horizontalSpeed);
        } else if (mode == MODE_CEILING) {
            applyCeilingRun(player, horizontalSpeed);
        } else {
            player.setNoGravity(false);
        }

        if (world.isClient) {
            return;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        int now = player.age;

        if (wasOnGround && !isOnGround && player.getVelocity().y > 0.22D) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SONIC_JUMP, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }

        int nextRunTick = NEXT_RUN_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextRunTick) {
            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SONIC_RUN_LOOP, SoundCategory.PLAYERS, 0.55F, 1.0F);
            NEXT_RUN_SOUND_TICK.put(id, now + 8);
        }

        int nextVoiceTick = NEXT_VOICE_SOUND_TICK.getOrDefault(id, 0);
        if (now >= nextVoiceTick) {
            switch (serverWorld.random.nextInt(3)) {
                case 0 -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_WO, SoundCategory.PLAYERS, 0.9F, 1.0F);
                case 1 -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_WOHOO, SoundCategory.PLAYERS, 0.9F, 1.0F);
                default -> serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SONIC_TOO_SLOW, SoundCategory.PLAYERS, 0.95F, 1.0F);
            }
            NEXT_VOICE_SOUND_TICK.put(id, now + 80 + serverWorld.random.nextInt(80));
        }
    }

    @Unique
    private static boolean isWearingSonicHair(PlayerEntity player) {
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        return helmet.getItem() instanceof SonicHairItem;
    }

    @Unique
    private static void clearState(PlayerEntity player) {
        UUID id = player.getUuid();
        NEXT_RUN_SOUND_TICK.remove(id);
        NEXT_VOICE_SOUND_TICK.remove(id);
        PREV_ON_GROUND.remove(id);
        SONIC_RUN_MODE.remove(id);
        player.setNoGravity(false);
    }

    @Unique
    private static void setSonicSpeedBoost(PlayerEntity player, boolean enabled) {
        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (enabled) {
            if (!speed.hasModifier(SONIC_SPEED_MODIFIER.id())) {
                speed.addPersistentModifier(SONIC_SPEED_MODIFIER);
            }
        } else {
            speed.removeModifier(SONIC_SPEED_MODIFIER.id());
        }
    }

    @Unique
    private static void applyWallRun(PlayerEntity player, double horizontalSpeed) {
        player.setNoGravity(true);
        player.fallDistance = 0.0F;

        // Vertical-only movement on wall: look up to run up, look down to run down.
        double direction = player.getPitch() < 0.0F ? 1.0D : -1.0D;
        double verticalSpeed = Math.max(0.55D, Math.min(1.20D, horizontalSpeed + 0.15D)) * direction;
        player.setVelocity(0.0D, verticalSpeed, 0.0D);
        player.velocityModified = true;
    }

    @Unique
    private static void applyCeilingRun(PlayerEntity player, double horizontalSpeed) {
        player.setNoGravity(true);
        player.fallDistance = 0.0F;

        Vec3d look = player.getRotationVec(1.0F);
        Vec3d flat = new Vec3d(look.x, 0.0D, look.z);
        if (flat.lengthSquared() < 0.0001D) {
            flat = new Vec3d(0.0D, 0.0D, 1.0D);
        } else {
            flat = flat.normalize();
        }

        double speed = Math.max(0.75D, Math.min(1.40D, horizontalSpeed + 0.10D));
        // Keep slight upward push so player remains "attached" to the ceiling.
        player.setVelocity(flat.x * speed, 0.06D, flat.z * speed);
        player.velocityModified = true;
    }

    @Unique
    private static boolean hasSolidCeiling(World world, PlayerEntity player) {
        BlockPos base = BlockPos.ofFloored(player.getX(), player.getBoundingBox().maxY + 0.15D, player.getZ());
        int[][] offsets = new int[][]{
                {0, 0},
                {1, 0},
                {-1, 0},
                {0, 1},
                {0, -1}
        };
        for (int[] offset : offsets) {
            BlockPos pos = base.add(offset[0], 0, offset[1]);
            if (world.getBlockState(pos).isSolidBlock(world, pos)) {
                return true;
            }
        }
        return false;
    }
}
