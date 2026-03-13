package com.dvsh_mods.uni_workwear_models.entities;

import com.dvsh_mods.uni_workwear_models.story.StoryEntityAnimationResolver;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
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

import java.util.ArrayList;
import java.util.List;

import com.dvsh_mods.uni_workwear_models.init.ModArmors;

public class StorySteveNpcEntity extends MobEntity implements GeoEntity {
    private static final TrackedData<String> FORCED_ANIMATION =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> FORCED_ANIMATION_2 =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> FORCED_ANIMATION_3 =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> ANIMATION_SOURCE =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> SKIN_OVERRIDE =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> CUSTOM_ID =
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
    private static final TrackedData<Boolean> LOOK_ENABLED =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Float> LOOK_RANGE =
            DataTracker.registerData(StorySteveNpcEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final List<BlockPos> customRoutePoints = new ArrayList<>();
    private String routeName = "";
    private boolean routeEnabled = false;
    private String routeMode = "loop";
    private int routeIndex = 0;
    private boolean routeForward = true;
    private boolean useCustomRoute = false;
    private boolean doorEnabled = false;
    private boolean stopAnimEnabled = false;
    private BlockPos stopAnimPoint = null;
    private BlockPos lastDoorPos = null;
    private long lastDoorTick = 0L;
    private String tempAnimation = "";
    private int tempAnimationTicks = 0;

    public StorySteveNpcEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(FORCED_ANIMATION, "");
        builder.add(FORCED_ANIMATION_2, "");
        builder.add(FORCED_ANIMATION_3, "");
        builder.add(ANIMATION_SOURCE, "linked");
        builder.add(SKIN_OVERRIDE, "");
        builder.add(CUSTOM_ID, "");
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
        builder.add(LOOK_ENABLED, false);
        builder.add(LOOK_RANGE, 8.0F);
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D)
                .add(EntityAttributes.GENERIC_SCALE, 1.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
        controllers.add(new AnimationController<>(this, "controller_2", 5, this::predicate2));
        controllers.add(new AnimationController<>(this, "controller_3", 5, this::predicate3));
    }

    private <E extends StorySteveNpcEntity> PlayState predicate(AnimationState<E> state) {
        String forcedAnimation = this.getDataTracker().get(FORCED_ANIMATION);
        if (!forcedAnimation.isBlank()) {
            return state.setAndContinue(RawAnimation.begin().thenLoop(forcedAnimation));
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
    }

    private <E extends StorySteveNpcEntity> PlayState predicate2(AnimationState<E> state) {
        String forcedAnimation = this.getDataTracker().get(FORCED_ANIMATION_2);
        if (forcedAnimation.isBlank()) {
            return PlayState.STOP;
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop(forcedAnimation));
    }

    private <E extends StorySteveNpcEntity> PlayState predicate3(AnimationState<E> state) {
        String forcedAnimation = this.getDataTracker().get(FORCED_ANIMATION_3);
        if (forcedAnimation.isBlank()) {
            return PlayState.STOP;
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop(forcedAnimation));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
            ensureDefaultHeadItem();
            if (tempAnimationTicks > 0 && !tempAnimation.isBlank()) {
                tempAnimationTicks = Math.max(0, tempAnimationTicks - 1);
                this.getDataTracker().set(FORCED_ANIMATION, tempAnimation);
                this.getDataTracker().set(FORCED_ANIMATION_2, "");
                this.getDataTracker().set(FORCED_ANIMATION_3, "");
            } else {
                tempAnimation = "";
                String typePath = Registries.ENTITY_TYPE.getId(getType()).getPath();
                var resolvedList = StoryEntityAnimationResolver.resolveAll(serverWorld, typePath);
                String primary = resolvedList.isEmpty() ? "" : resolvedList.get(0).animation();
                String secondary = resolvedList.size() > 1 ? resolvedList.get(1).animation() : "";
                String tertiary = resolvedList.size() > 2 ? resolvedList.get(2).animation() : "";
                String source = resolvedList.isEmpty() ? "linked" : resolvedList.get(0).source();

                if (!primary.equals(this.getDataTracker().get(FORCED_ANIMATION))) {
                    this.getDataTracker().set(FORCED_ANIMATION, primary);
                }
                if (!secondary.equals(this.getDataTracker().get(FORCED_ANIMATION_2))) {
                    this.getDataTracker().set(FORCED_ANIMATION_2, secondary);
                }
                if (!tertiary.equals(this.getDataTracker().get(FORCED_ANIMATION_3))) {
                    this.getDataTracker().set(FORCED_ANIMATION_3, tertiary);
                }
                if (!source.equals(this.getDataTracker().get(ANIMATION_SOURCE))) {
                    this.getDataTracker().set(ANIMATION_SOURCE, source);
                }
            }
            tickRoute(serverWorld);
            tickLookAt(serverWorld);
            tickDoorInteraction(serverWorld);
        }
    }

    private void ensureDefaultHeadItem() {
        String typePath = Registries.ENTITY_TYPE.getId(getType()).getPath();
        if (!"uni_igrok_steve".equals(typePath) && !"fixplay_igrok_steve".equals(typePath)) {
            return;
        }
        ItemStack current = getEquippedStack(EquipmentSlot.HEAD);
        if (!current.isEmpty() && current.getItem() == ModArmors.TANOS_HAIR) {
            return;
        }
        equipStack(EquipmentSlot.HEAD, new ItemStack(ModArmors.TANOS_HAIR));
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

    public String customId() {
        return this.getDataTracker().get(CUSTOM_ID);
    }

    public void setCustomId(String id) {
        String normalized = normalizeCustomId(id);
        this.getDataTracker().set(CUSTOM_ID, normalized);
    }

    public void playTempAnimation(String animationName, int ticks) {
        String normalized = StoryTrigger.normalize(animationName);
        if (normalized.isBlank() || "-".equals(normalized)) {
            return;
        }
        this.tempAnimation = normalized;
        this.tempAnimationTicks = Math.max(1, ticks);
        this.getDataTracker().set(FORCED_ANIMATION, normalized);
        this.getDataTracker().set(FORCED_ANIMATION_2, "");
        this.getDataTracker().set(FORCED_ANIMATION_3, "");
    }

    public boolean isTempAnimationActive() {
        return tempAnimationTicks > 0 && !tempAnimation.isBlank();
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
    public boolean isLookEnabled() { return this.getDataTracker().get(LOOK_ENABLED); }
    public float lookRange() { return this.getDataTracker().get(LOOK_RANGE); }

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

    public void setLookEnabled(boolean enabled) {
        this.getDataTracker().set(LOOK_ENABLED, enabled);
    }

    public void setLookRange(float range) {
        this.getDataTracker().set(LOOK_RANGE, Math.max(1.0F, range));
    }

    @Override
    public void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("NpcSkinOverride", skinOverride());
        nbt.putString("NpcCustomId", customId());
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
        nbt.putBoolean("NpcLookEnabled", isLookEnabled());
        nbt.putFloat("NpcLookRange", lookRange());
        nbt.putString("NpcRouteName", routeName);
        nbt.putBoolean("NpcRouteEnabled", routeEnabled);
        nbt.putString("NpcRouteMode", routeMode);
        nbt.putInt("NpcRouteIndex", routeIndex);
        nbt.putBoolean("NpcRouteForward", routeForward);
        nbt.putBoolean("NpcRouteCustom", useCustomRoute);
        nbt.putBoolean("NpcDoorEnabled", doorEnabled);
        nbt.putBoolean("NpcStopAnimEnabled", stopAnimEnabled);
        if (stopAnimPoint != null) {
            nbt.putInt("NpcStopAnimX", stopAnimPoint.getX());
            nbt.putInt("NpcStopAnimY", stopAnimPoint.getY());
            nbt.putInt("NpcStopAnimZ", stopAnimPoint.getZ());
        }
        net.minecraft.nbt.NbtList routeList = new net.minecraft.nbt.NbtList();
        for (BlockPos point : customRoutePoints) {
            net.minecraft.nbt.NbtCompound pointNbt = new net.minecraft.nbt.NbtCompound();
            pointNbt.putInt("x", point.getX());
            pointNbt.putInt("y", point.getY());
            pointNbt.putInt("z", point.getZ());
            routeList.add(pointNbt);
        }
        nbt.put("NpcRoutePoints", routeList);
    }

    @Override
    public void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("NpcSkinOverride")) {
            setSkinOverride(nbt.getString("NpcSkinOverride"));
        }
        if (nbt.contains("NpcCustomId")) {
            setCustomId(nbt.getString("NpcCustomId"));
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
        if (nbt.contains("NpcLookEnabled")) {
            setLookEnabled(nbt.getBoolean("NpcLookEnabled"));
        }
        if (nbt.contains("NpcLookRange")) {
            setLookRange(nbt.getFloat("NpcLookRange"));
        }
        if (nbt.contains("NpcRouteName")) {
            routeName = normalizeRouteName(nbt.getString("NpcRouteName"));
        }
        if (nbt.contains("NpcRouteEnabled")) {
            routeEnabled = nbt.getBoolean("NpcRouteEnabled");
        }
        if (nbt.contains("NpcRouteMode")) {
            routeMode = normalizeRouteMode(nbt.getString("NpcRouteMode"));
        }
        if (nbt.contains("NpcRouteIndex")) {
            routeIndex = Math.max(0, nbt.getInt("NpcRouteIndex"));
        }
        if (nbt.contains("NpcRouteForward")) {
            routeForward = nbt.getBoolean("NpcRouteForward");
        }
        if (nbt.contains("NpcRouteCustom")) {
            useCustomRoute = nbt.getBoolean("NpcRouteCustom");
        }
        if (nbt.contains("NpcDoorEnabled")) {
            doorEnabled = nbt.getBoolean("NpcDoorEnabled");
        }
        if (nbt.contains("NpcStopAnimEnabled")) {
            stopAnimEnabled = nbt.getBoolean("NpcStopAnimEnabled");
        }
        if (nbt.contains("NpcStopAnimX") && nbt.contains("NpcStopAnimY") && nbt.contains("NpcStopAnimZ")) {
            stopAnimPoint = new BlockPos(nbt.getInt("NpcStopAnimX"), nbt.getInt("NpcStopAnimY"), nbt.getInt("NpcStopAnimZ"));
        } else {
            stopAnimPoint = null;
        }
        customRoutePoints.clear();
        if (nbt.contains("NpcRoutePoints")) {
            net.minecraft.nbt.NbtList list = nbt.getList("NpcRoutePoints", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                net.minecraft.nbt.NbtCompound pointNbt = list.getCompound(i);
                customRoutePoints.add(new BlockPos(pointNbt.getInt("x"), pointNbt.getInt("y"), pointNbt.getInt("z")));
            }
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public void setRouteName(String name) {
        this.routeName = normalizeRouteName(name);
        this.useCustomRoute = false;
        this.routeIndex = 0;
        this.routeForward = true;
    }

    public void setCustomRoute(List<BlockPos> points) {
        this.customRoutePoints.clear();
        if (points != null) {
            for (BlockPos point : points) {
                if (point != null) {
                    this.customRoutePoints.add(point.toImmutable());
                }
            }
        }
        this.useCustomRoute = !this.customRoutePoints.isEmpty();
        this.routeIndex = 0;
        this.routeForward = true;
    }

    public void clearRoute() {
        this.routeName = "";
        this.customRoutePoints.clear();
        this.useCustomRoute = false;
        this.routeIndex = 0;
        this.routeForward = true;
        setRouteEnabled(false);
    }

    public void setRouteEnabled(boolean enabled) {
        this.routeEnabled = enabled;
        if (!enabled && this.getNavigation() != null) {
            this.getNavigation().stop();
        }
    }

    public boolean isRouteEnabled() {
        return routeEnabled;
    }

    public String routeName() {
        return routeName;
    }

    public void setRouteMode(String mode) {
        this.routeMode = normalizeRouteMode(mode);
    }

    public String routeMode() {
        return routeMode;
    }

    public boolean isDoorEnabled() {
        return doorEnabled;
    }

    public void setDoorEnabled(boolean enabled) {
        this.doorEnabled = enabled;
    }

    public boolean isStopAnimEnabled() {
        return stopAnimEnabled;
    }

    public BlockPos stopAnimPoint() {
        return stopAnimPoint;
    }

    public void setStopAnimPoint(BlockPos point) {
        this.stopAnimPoint = point == null ? null : point.toImmutable();
        this.stopAnimEnabled = this.stopAnimPoint != null;
    }

    public void clearStopAnimPoint() {
        this.stopAnimPoint = null;
        this.stopAnimEnabled = false;
    }

    private void tickRoute(ServerWorld world) {
        if (!routeEnabled) {
            return;
        }
        List<BlockPos> points = resolveRoutePoints(world);
        if (points.isEmpty()) {
            return;
        }
        if (routeIndex < 0 || routeIndex >= points.size()) {
            routeIndex = 0;
            routeForward = true;
        }
        BlockPos target = points.get(routeIndex);
        Vec3d targetPos = Vec3d.ofCenter(target);
        double distSq = this.getPos().squaredDistanceTo(targetPos);
        if (distSq <= 1.0D) {
            maybeStopAnimation(world, target);
            advanceRouteIndex(points.size());
            target = points.get(routeIndex);
            targetPos = Vec3d.ofCenter(target);
        }
        if (this.getNavigation() != null && this.getNavigation().isIdle()) {
            this.getNavigation().startMovingTo(targetPos.x, targetPos.y, targetPos.z, 1.0D);
        }
    }

    private void tickLookAt(ServerWorld world) {
        if (!isLookEnabled()) {
            return;
        }
        float range = lookRange();
        PlayerEntity player = world.getClosestPlayer(this, range);
        if (player != null) {
            this.getLookControl().lookAt(player, 30.0F, 30.0F);
        }
    }

    private void advanceRouteIndex(int size) {
        if (size <= 1) {
            routeIndex = 0;
            routeForward = true;
            return;
        }
        if (isPingPong()) {
            if (routeForward) {
                if (routeIndex >= size - 1) {
                    routeForward = false;
                    routeIndex = size - 2;
                } else {
                    routeIndex++;
                }
            } else {
                if (routeIndex <= 0) {
                    routeForward = true;
                    routeIndex = 1;
                } else {
                    routeIndex--;
                }
            }
            return;
        }
        routeIndex++;
        if (routeIndex >= size) {
            routeIndex = 0;
        }
    }

    private boolean isPingPong() {
        return "pingpong".equalsIgnoreCase(routeMode) || "ping-pong".equalsIgnoreCase(routeMode);
    }

    private List<BlockPos> resolveRoutePoints(ServerWorld world) {
        if (useCustomRoute && !customRoutePoints.isEmpty()) {
            return customRoutePoints;
        }
        if (routeName == null || routeName.isBlank()) {
            return List.of();
        }
        var trigger = com.dvsh_mods.uni_workwear_models.story.StoryTriggerState.get(world).get(routeName);
        if (trigger == null || trigger.mode() != com.dvsh_mods.uni_workwear_models.story.StoryTriggerMode.ROUTE) {
            return List.of();
        }
        return trigger.routePoints();
    }

    private void maybeStopAnimation(ServerWorld world, BlockPos target) {
        if (!stopAnimEnabled || stopAnimPoint == null) {
            return;
        }
        if (!target.equals(stopAnimPoint)) {
            return;
        }
        String typePath = Registries.ENTITY_TYPE.getId(getType()).getPath();
        com.dvsh_mods.uni_workwear_models.story.StoryAppliedAnimationState.get(world)
                .replaceForEntity(typePath, java.util.List.of());
        this.getDataTracker().set(FORCED_ANIMATION, "");
        this.getDataTracker().set(FORCED_ANIMATION_2, "");
        this.getDataTracker().set(FORCED_ANIMATION_3, "");
    }

    private void tickDoorInteraction(ServerWorld world) {
        if (!doorEnabled) {
            return;
        }
        Vec3d velocity = this.getVelocity();
        Vec3d dir = velocity.lengthSquared() > 0.0025D ? velocity.normalize() : this.getRotationVec(1.0F);
        BlockPos frontPos = BlockPos.ofFloored(this.getPos().add(dir.multiply(0.8D)));
        BlockState state = world.getBlockState(frontPos);
        if (state.getBlock() instanceof DoorBlock) {
            BlockPos doorPos = state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? frontPos.down() : frontPos;
            BlockState doorState = world.getBlockState(doorPos);
            if (doorState.getBlock() instanceof DoorBlock) {
                boolean open = doorState.get(DoorBlock.OPEN);
                if (!open) {
                    ((DoorBlock) doorState.getBlock()).setOpen(this, world, doorState, doorPos, true);
                    lastDoorPos = doorPos.toImmutable();
                    lastDoorTick = world.getTime();
                } else if (lastDoorPos != null && doorPos.equals(lastDoorPos)) {
                    lastDoorTick = world.getTime();
                }
            }
        }

        if (lastDoorPos != null && world.getTime() - lastDoorTick > 40L) {
            BlockState doorState = world.getBlockState(lastDoorPos);
            if (doorState.getBlock() instanceof DoorBlock && doorState.get(DoorBlock.OPEN)) {
                ((DoorBlock) doorState.getBlock()).setOpen(this, world, doorState, lastDoorPos, false);
            }
            lastDoorPos = null;
        }
    }

    private static String normalizeRouteName(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static String normalizeCustomId(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static String normalizeRouteMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return "loop";
        }
        String normalized = raw.trim().toLowerCase(java.util.Locale.ROOT);
        if ("pingpong".equals(normalized) || "ping-pong".equals(normalized)) {
            return "pingpong";
        }
        return "loop";
    }
}
