package com.dvsh_mods.uni_workwear_models.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EgyptNpcEntity extends PathAwareEntity implements GeoEntity {

    private static final TrackedData<Boolean> IN_COMBAT =
            DataTracker.registerData(EgyptNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final double VIEW_RANGE = 6.0D;
    public static final double VIEW_HALF_ANGLE_DEG = 34.0D;
    private static final int COMBAT_TIMEOUT_TICKS = 120;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int combatTimeout = 0;

    public EgyptNpcEntity(EntityType<? extends EgyptNpcEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.08D, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.95D));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(IN_COMBAT, false);
    }

    public boolean isInCombat() {
        return this.getDataTracker().get(IN_COMBAT);
    }

    public void setInCombat(boolean combat) {
        this.getDataTracker().set(IN_COMBAT, combat);
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }

        if (!isInCombat()) {
            PlayerEntity detected = detectPlayerInCone((ServerWorld) getWorld());
            if (detected != null) {
                startCombat(detected);
            }
        }

        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            combatTimeout = COMBAT_TIMEOUT_TICKS;
            setInCombat(true);
            this.getNavigation().startMovingTo(target, 1.12D);
        } else if (combatTimeout > 0) {
            combatTimeout--;
            if (combatTimeout <= 0) {
                setInCombat(false);
            }
        } else {
            setInCombat(false);
        }
    }

    private void startCombat(PlayerEntity player) {
        this.setTarget(player);
        this.combatTimeout = COMBAT_TIMEOUT_TICKS;
        this.setInCombat(true);
    }

    private PlayerEntity detectPlayerInCone(ServerWorld world) {
        Box box = new Box(
                getX() - VIEW_RANGE, getY() - 2.0D, getZ() - VIEW_RANGE,
                getX() + VIEW_RANGE, getY() + 2.5D, getZ() + VIEW_RANGE
        );

        for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class, box,
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
            if (isInsideVisionCone(player.getPos())) {
                return player;
            }
        }
        return null;
    }

    public boolean isInsideVisionCone(Vec3d targetPos) {
        Vec3d toTarget = targetPos.subtract(getPos());
        double xzLenSq = toTarget.x * toTarget.x + toTarget.z * toTarget.z;
        if (xzLenSq < 1.0E-6 || xzLenSq > VIEW_RANGE * VIEW_RANGE) {
            return false;
        }

        double yawRad = Math.toRadians(this.getYaw());
        Vec3d forward = new Vec3d(-Math.sin(yawRad), 0.0D, Math.cos(yawRad));
        Vec3d flatTarget = new Vec3d(toTarget.x, 0.0D, toTarget.z).normalize();
        double dot = forward.dotProduct(flatTarget);
        double minDot = Math.cos(Math.toRadians(VIEW_HALF_ANGLE_DEG));
        return dot >= minDot;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private <E extends EgyptNpcEntity> PlayState predicate(AnimationState<E> state) {
        if (isInCombat() || getTarget() != null || this.handSwinging) {
            state.getController().setAnimationSpeed(0.95D);
            return state.setAndContinue(RawAnimation.begin().thenLoop("egypth_combat_2"));
        }
        double horizontalSpeedSq = this.getVelocity().horizontalLengthSquared();
        if (this.getNavigation().isFollowingPath() || horizontalSpeedSq > 0.0009D) {
            state.getController().setAnimationSpeed(1.0D);
            return state.setAndContinue(RawAnimation.begin().thenLoop("egypth_walk"));
        }
        state.getController().setAnimationSpeed(1.0D);
        return state.setAndContinue(RawAnimation.begin().thenLoop("egypth_idle"));
    }

    public boolean shouldRenderVisionCone() {
        return !isInCombat();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
