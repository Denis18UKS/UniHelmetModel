package com.dvsh_mods.uni_workwear_models.entities;

import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.story.sg.SgDollStoryController;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SgDollEntity extends PassiveEntity implements GeoEntity {

    // Gameplay tuning (can be changed from code without touching logic)
    public static int GREEN_LIGHT_TICKS = 80;
    public static int RED_LIGHT_TICKS = 60;
    public static double VIEW_RANGE = 24.0D;
    public static double MOVE_EPSILON_SQ = 0.0004D;
    public static double FOV_DOT_THRESHOLD = 0.35D;
    public static float GREEN_LIGHT_YAW = 0.0F;
    public static float RED_LIGHT_YAW = 180.0F;
    public static boolean SCAN_AREA_ENABLED = true;
    public static int SCAN_AREA_X1 = 279;
    public static int SCAN_AREA_Z1 = -189;
    public static int SCAN_AREA_X2 = 211;
    public static int SCAN_AREA_Z2 = -119;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Map<UUID, Vec3d> lastPositions = new HashMap<>();
    private final Set<UUID> frozenPlayers = new HashSet<>();

    private boolean scanning;
    private int phaseTicks = GREEN_LIGHT_TICKS;

    public SgDollEntity(EntityType<? extends PassiveEntity> entityType, World world) {
        super(entityType, world);
        this.scanning = false;
    }

    @Override
    protected void initGoals() {
        // Statue mode: intentionally no goals.
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0D);
    }

    @Nullable
    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    public boolean isScanning() {
        return scanning;
    }

    public static void setScanAreaEnabled(boolean enabled) {
        SCAN_AREA_ENABLED = enabled;
    }

    public static boolean isScanAreaEnabled() {
        return SCAN_AREA_ENABLED;
    }

    @Override
    public void tick() {
        super.tick();

        if (getWorld().isClient) {
            return;
        }

        ServerWorld world = (ServerWorld) getWorld();
        freezeInPlace();

        phaseTicks--;
        if (phaseTicks <= 0) {
            scanning = !scanning;
            phaseTicks = scanning ? RED_LIGHT_TICKS : GREEN_LIGHT_TICKS;
            applyPhaseRotation();
            announcePhase(world);

            if (scanning) {
                chooseFrozenPlayers(world);
                SgDollStoryController.onRedLight(world);
            } else {
                frozenPlayers.clear();
                SgDollStoryController.onGreenLight(world);
                world.playSound(null, getX(), getY(), getZ(), ModSounds.SG_DOLL_SONG, SoundCategory.HOSTILE, 1.0F, 1.0F);
            }
        }

        if (scanning) {
            scanEntities(world);
        } else {
            lastPositions.clear();
        }
    }

    private void freezeInPlace() {
        setVelocity(Vec3d.ZERO);
        velocityModified = true;
        getNavigation().stop();
    }

    private void announcePhase(ServerWorld world) {
        Text msg = scanning
                ? Text.literal("<Кукла> Красный свет").styled(s -> s.withColor(0xFF3B30))
                : Text.literal("<Кукла> Зелёный свет").styled(s -> s.withColor(0x34C759));

        for (PlayerEntity player : world.getPlayers()) {
            player.sendMessage(msg, false);
        }
    }

    private void chooseFrozenPlayers(ServerWorld world) {
        frozenPlayers.clear();
        for (PlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            if (!isInsideScanArea(player)) {
                continue;
            }
            if (squaredDistanceTo(player) <= VIEW_RANGE * VIEW_RANGE && world.getRandom().nextBoolean()) {
                frozenPlayers.add(player.getUuid());
            }
        }
    }

    private void scanEntities(ServerWorld world) {
        for (LivingEntity target : world.getEntitiesByClass(
                LivingEntity.class,
                getBoundingBox().expand(VIEW_RANGE),
                entity -> entity.isAlive() && entity != this)) {

            if (target instanceof PlayerEntity player && (player.isSpectator() || player.isCreative())) {
                continue;
            }
            if (!isInsideScanArea(target)) {
                lastPositions.remove(target.getUuid());
                continue;
            }

            if (squaredDistanceTo(target) > VIEW_RANGE * VIEW_RANGE) {
                lastPositions.remove(target.getUuid());
                continue;
            }

            Vec3d currentPos = target.getPos();
            Vec3d previousPos = lastPositions.put(target.getUuid(), currentPos);
            if (previousPos == null) {
                continue;
            }

            if (target instanceof PlayerEntity player
                    && frozenPlayers.contains(player.getUuid())
                    && !target.getCommandTags().contains("thanos_immune")) {
                player.setVelocity(Vec3d.ZERO);
                player.velocityModified = true;
                continue;
            }

            if (!isInFieldOfView(target)) {
                continue;
            }

            if (target.getCommandTags().contains("thanos_immune")) {
                if (currentPos.squaredDistanceTo(previousPos) > MOVE_EPSILON_SQ && target instanceof PlayerEntity) {
                    SgDollStoryController.onFirstImmuneMove(world);
                }
                continue;
            }

            if (currentPos.squaredDistanceTo(previousPos) > MOVE_EPSILON_SQ) {
                shootTarget(world, target);
            }
        }
    }

    private boolean isInFieldOfView(LivingEntity target) {
        Vec3d toTarget = target.getEyePos().subtract(getEyePos()).normalize();
        Vec3d look = getRotationVec(1.0F).normalize();
        return look.dotProduct(toTarget) > FOV_DOT_THRESHOLD && canSee(target);
    }

    private void shootTarget(ServerWorld world, LivingEntity target) {
        Vec3d start = getEyePos();
        Vec3d end = target.getEyePos();
        Vec3d step = end.subtract(start).multiply(1.0 / 10.0);

        for (int i = 0; i < 10; i++) {
            Vec3d p = start.add(step.multiply(i));
            world.spawnParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 2, 0.02, 0.02, 0.02, 0.0);
        }

        world.spawnParticles(ParticleTypes.DAMAGE_INDICATOR,
                target.getX(), target.getBodyY(0.5D), target.getZ(),
                20, 0.3, 0.5, 0.3, 0.0);

        world.playSound(null, getX(), getY(), getZ(),
                SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.HOSTILE, 1.0F, 0.9F);
        world.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.HOSTILE, 1.0F, 0.8F);

        DamageSource source = getDamageSources().mobAttack(this);
        target.damage(source, Float.MAX_VALUE);
    }

    private void applyPhaseRotation() {
        float newYaw = scanning ? RED_LIGHT_YAW : GREEN_LIGHT_YAW;
        setYaw(newYaw);
        setHeadYaw(newYaw);
        setBodyYaw(newYaw);
        prevYaw = newYaw;
        prevBodyYaw = newYaw;
    }

    private boolean isInsideScanArea(LivingEntity entity) {
        if (!SCAN_AREA_ENABLED) {
            return true;
        }
        int minX = Math.min(SCAN_AREA_X1, SCAN_AREA_X2);
        int maxX = Math.max(SCAN_AREA_X1, SCAN_AREA_X2);
        int minZ = Math.min(SCAN_AREA_Z1, SCAN_AREA_Z2);
        int maxZ = Math.max(SCAN_AREA_Z1, SCAN_AREA_Z2);
        Box scanBox = new Box(minX, getWorld().getBottomY(), minZ, maxX + 1, getWorld().getTopY(), maxZ + 1);
        return scanBox.contains(entity.getPos());
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canImmediatelyDespawn(double distSq) {
        return false;
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
    }

    private <E extends SgDollEntity> PlayState predicate(AnimationState<E> state) {
        if (isScanning()) {
            return state.setAndContinue(RawAnimation.begin().thenLoop("eyes_scan"));
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop("back_doll"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
