package com.dvsh_mods.uni_workwear_models.entities;

import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import com.dvsh_mods.uni_workwear_models.init.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ScarabeyEntity extends MobEntity implements GeoEntity {

    /* ================= DATA TRACKER ================= */

    private static final TrackedData<Boolean> PETRIFIED =
            DataTracker.registerData(
                    ScarabeyEntity.class,
                    TrackedDataHandlerRegistry.BOOLEAN
            );

    private static final TrackedData<Boolean> ANGRY =
            DataTracker.registerData(
                    ScarabeyEntity.class,
                    TrackedDataHandlerRegistry.BOOLEAN
            );

    /* ================= GECKOLIB ================= */

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    public ScarabeyEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
    }

    /* ✅ НОВЫЙ API 1.21 */
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PETRIFIED, false);
        builder.add(ANGRY, false);
    }

    public boolean isPetrified() {
        return this.getDataTracker().get(PETRIFIED);
    }

    public void setPetrified(boolean petrified) {
        this.getDataTracker().set(PETRIFIED, petrified);
    }

    public boolean isAngry() {
        return this.getDataTracker().get(ANGRY);
    }

    public void setAngry(boolean angry) {
        this.getDataTracker().set(ANGRY, angry);
    }

    /* ================= AI ================= */

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(2, new LookAroundGoal(this));

        this.targetSelector.add(0, new ActiveTargetGoal<>(this, PlayerEntity.class, true, true));
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.6)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
    }

    @Override
    public void tick() {
        super.tick();

        if (!getWorld().isClient && !isPetrified() && getTarget() != null) {
            setAngry(true);
            
            // Движение к цели
            if (canSee(getTarget()) && getTarget().isAlive()) {
                double distance = squaredDistanceTo(getTarget());
                
                // Если цель далеко - идём к ней
                if (distance > 2.25) {
                    getNavigation().startMovingTo(getTarget(), 0.6);
                } else {
                    // Атака цели
                    float damage = (float) this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
                    getTarget().damage(this.getDamageSources().mobAttack(this), damage);
                }
            }
        } else {
            setAngry(false);
        }
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        if (!getWorld().isClient) {
            int count = 1 + this.random.nextInt(2);
            this.dropStack(new ItemStack(ModItems.GOLD_DUST, count));
        }
    }

    /* ================= GECKOLIB ANIMATION ================= */

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(this, "controller", 5, this::predicate)
        );
    }

    private <E extends ScarabeyEntity> PlayState predicate(AnimationState<E> state) {

        if (isPetrified()) {
            state.getController().setAnimationSpeed(0);
            return PlayState.CONTINUE;
        }

        if (isAngry()) {
            return state.setAndContinue(
                    RawAnimation.begin().thenLoop("animation.scarabey.attack")
            );
        }

        if (state.isMoving()) {
            return state.setAndContinue(
                    RawAnimation.begin().thenLoop("animation.scarabey.walk")
            );
        }

        return state.setAndContinue(
                RawAnimation.begin().thenLoop("animation.scarabey.idle")
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
