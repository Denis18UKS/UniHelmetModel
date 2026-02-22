package com.dvsh_mods.uni_workwear_models.entities;

import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ScarabeyEntity extends AnimalEntity implements GeoEntity {

    /* ================= DATA TRACKER ================= */

    private static final TrackedData<Boolean> PETRIFIED =
            DataTracker.registerData(
                    ScarabeyEntity.class,
                    TrackedDataHandlerRegistry.BOOLEAN
            );

    /* ================= GECKOLIB ================= */

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    public ScarabeyEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
    }

    /* ✅ НОВЫЙ API 1.21 */
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PETRIFIED, false);
    }

    public boolean isPetrified() {
        return this.dataTracker.get(PETRIFIED);
    }

    public void setPetrified(boolean petrified) {
        this.dataTracker.set(PETRIFIED, petrified);
    }

    /* ================= AI ================= */

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.add(2, new AnimalMateGoal(this, 1.0));
        this.goalSelector.add(3, new TemptGoal(this, 1.1, stack -> stack.isOf(Items.WHEAT), false));
        this.goalSelector.add(4, new FollowParentGoal(this, 1.0));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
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

    /* ================= BREEDING ================= */

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isOf(Items.WHEAT);
    }

    @Nullable
    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return ModEntities.SCARABEY.create(world);
    }
}