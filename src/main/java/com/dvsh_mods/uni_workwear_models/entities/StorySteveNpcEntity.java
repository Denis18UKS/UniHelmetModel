package com.dvsh_mods.uni_workwear_models.entities;

import com.dvsh_mods.uni_workwear_models.story.StoryEntityAnimationResolver;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class StorySteveNpcEntity extends MobEntity implements GeoEntity {
    private static final TrackedData<String> FORCED_ANIMATION =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> ANIMATION_SOURCE =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> SKIN_OVERRIDE =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Float> ITEM_POS_X =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_POS_Y =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_POS_Z =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_ROT_X =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_ROT_Y =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_ROT_Z =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_SCALE_X =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_SCALE_Y =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ITEM_SCALE_Z =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Boolean> ITEM_MIRROR_X =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> ITEM_MIRROR_Y =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> ITEM_MIRROR_Z =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public StorySteveNpcEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(2, new LookAroundGoal(this));
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(FORCED_ANIMATION, "");
        builder.add(ANIMATION_SOURCE, "linked");
        builder.add(SKIN_OVERRIDE, "");
        builder.add(ITEM_POS_X, 0.0F);
        builder.add(ITEM_POS_Y, 0.0F);
        builder.add(ITEM_POS_Z, 0.0F);
        builder.add(ITEM_ROT_X, 0.0F);
        builder.add(ITEM_ROT_Y, 0.0F);
        builder.add(ITEM_ROT_Z, 0.0F);
        builder.add(ITEM_SCALE_X, 1.0F);
        builder.add(ITEM_SCALE_Y, 1.0F);
        builder.add(ITEM_SCALE_Z, 1.0F);
        builder.add(ITEM_MIRROR_X, false);
        builder.add(ITEM_MIRROR_Y, false);
        builder.add(ITEM_MIRROR_Z, false);
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
    }

    private <E extends StorySteveNpcEntity> PlayState predicate(AnimationState<E> state) {
        String forcedAnimation = this.getDataTracker().get(FORCED_ANIMATION);
        if (!forcedAnimation.isBlank()) {
            return state.setAndContinue(RawAnimation.begin().thenLoop(forcedAnimation));
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
            String typePath = Registries.ENTITY_TYPE.getId(getType()).getPath();
            StoryEntityAnimationResolver.ResolvedAnimation resolved = StoryEntityAnimationResolver.resolve(serverWorld, typePath);
            if (!resolved.animation().equals(this.getDataTracker().get(FORCED_ANIMATION))) {
                this.getDataTracker().set(FORCED_ANIMATION, resolved.animation());
            }
            if (!resolved.source().equals(this.getDataTracker().get(ANIMATION_SOURCE))) {
                this.getDataTracker().set(ANIMATION_SOURCE, resolved.source());
            }
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!player.getAbilities().creativeMode) {
            return super.interactMob(player, hand);
        }

        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }

        ItemStack playerStack = player.getStackInHand(hand);
        ItemStack npcStack = this.getMainHandStack();

        if (playerStack.isEmpty()) {
            if (npcStack.isEmpty()) {
                return ActionResult.PASS;
            }
            player.setStackInHand(hand, npcStack.copy());
            this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return ActionResult.SUCCESS;
        }

        ItemStack give = playerStack.copy();
        give.setCount(1);
        this.equipStack(EquipmentSlot.MAINHAND, give);
        if (!npcStack.isEmpty()) {
            player.getInventory().offerOrDrop(npcStack.copy());
        }
        return ActionResult.SUCCESS;
    }

    public String animationSource() {
        return this.getDataTracker().get(ANIMATION_SOURCE);
    }

    public String forcedAnimation() {
        return this.getDataTracker().get(FORCED_ANIMATION);
    }

    public String skinOverride() {
        return this.getDataTracker().get(SKIN_OVERRIDE);
    }

    public void setSkinOverride(String skinOverride) {
        String normalized = skinOverride == null ? "" : skinOverride.trim().toLowerCase(java.util.Locale.ROOT);
        this.getDataTracker().set(SKIN_OVERRIDE, normalized);
    }

    public float itemPosX() { return this.getDataTracker().get(ITEM_POS_X); }
    public float itemPosY() { return this.getDataTracker().get(ITEM_POS_Y); }
    public float itemPosZ() { return this.getDataTracker().get(ITEM_POS_Z); }
    public float itemRotX() { return this.getDataTracker().get(ITEM_ROT_X); }
    public float itemRotY() { return this.getDataTracker().get(ITEM_ROT_Y); }
    public float itemRotZ() { return this.getDataTracker().get(ITEM_ROT_Z); }
    public float itemScaleX() { return this.getDataTracker().get(ITEM_SCALE_X); }
    public float itemScaleY() { return this.getDataTracker().get(ITEM_SCALE_Y); }
    public float itemScaleZ() { return this.getDataTracker().get(ITEM_SCALE_Z); }
    public boolean itemMirrorX() { return this.getDataTracker().get(ITEM_MIRROR_X); }
    public boolean itemMirrorY() { return this.getDataTracker().get(ITEM_MIRROR_Y); }
    public boolean itemMirrorZ() { return this.getDataTracker().get(ITEM_MIRROR_Z); }

    public void setItemPos(float x, float y, float z) {
        this.getDataTracker().set(ITEM_POS_X, x);
        this.getDataTracker().set(ITEM_POS_Y, y);
        this.getDataTracker().set(ITEM_POS_Z, z);
    }

    public void setItemRot(float x, float y, float z) {
        this.getDataTracker().set(ITEM_ROT_X, x);
        this.getDataTracker().set(ITEM_ROT_Y, y);
        this.getDataTracker().set(ITEM_ROT_Z, z);
    }

    public void setItemScale(float x, float y, float z) {
        this.getDataTracker().set(ITEM_SCALE_X, x);
        this.getDataTracker().set(ITEM_SCALE_Y, y);
        this.getDataTracker().set(ITEM_SCALE_Z, z);
    }

    public void setItemMirror(boolean x, boolean y, boolean z) {
        this.getDataTracker().set(ITEM_MIRROR_X, x);
        this.getDataTracker().set(ITEM_MIRROR_Y, y);
        this.getDataTracker().set(ITEM_MIRROR_Z, z);
    }

    public void resetItemTransform() {
        setItemPos(0.0F, 0.0F, 0.0F);
        setItemRot(0.0F, 0.0F, 0.0F);
        setItemScale(1.0F, 1.0F, 1.0F);
        setItemMirror(false, false, false);
    }

    @Override
    public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("NpcSkinOverride", skinOverride());
        nbt.putFloat("NpcItemPosX", itemPosX());
        nbt.putFloat("NpcItemPosY", itemPosY());
        nbt.putFloat("NpcItemPosZ", itemPosZ());
        nbt.putFloat("NpcItemRotX", itemRotX());
        nbt.putFloat("NpcItemRotY", itemRotY());
        nbt.putFloat("NpcItemRotZ", itemRotZ());
        nbt.putFloat("NpcItemScaleX", itemScaleX());
        nbt.putFloat("NpcItemScaleY", itemScaleY());
        nbt.putFloat("NpcItemScaleZ", itemScaleZ());
        nbt.putBoolean("NpcItemMirrorX", itemMirrorX());
        nbt.putBoolean("NpcItemMirrorY", itemMirrorY());
        nbt.putBoolean("NpcItemMirrorZ", itemMirrorZ());
    }

    @Override
    public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("NpcSkinOverride")) {
            setSkinOverride(nbt.getString("NpcSkinOverride"));
        }
        if (nbt.contains("NpcItemPosX")) {
            setItemPos(nbt.getFloat("NpcItemPosX"),
                    nbt.getFloat("NpcItemPosY"),
                    nbt.getFloat("NpcItemPosZ"));
        }
        if (nbt.contains("NpcItemRotX")) {
            setItemRot(nbt.getFloat("NpcItemRotX"),
                    nbt.getFloat("NpcItemRotY"),
                    nbt.getFloat("NpcItemRotZ"));
        }
        if (nbt.contains("NpcItemScaleX")) {
            setItemScale(nbt.getFloat("NpcItemScaleX"),
                    nbt.getFloat("NpcItemScaleY"),
                    nbt.getFloat("NpcItemScaleZ"));
        }
        if (nbt.contains("NpcItemMirrorX")) {
            setItemMirror(nbt.getBoolean("NpcItemMirrorX"),
                    nbt.getBoolean("NpcItemMirrorY"),
                    nbt.getBoolean("NpcItemMirrorZ"));
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
