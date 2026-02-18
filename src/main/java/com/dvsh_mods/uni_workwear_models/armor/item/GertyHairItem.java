package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.GertyHairModel;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public final class GertyHairItem extends ArmorItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // NBT ключи
    private static final String ATTACK_ACTIVE_KEY = "AttackActive";
    private static final String ATTACK_TIMER_KEY = "AttackTimer";
    private static final int ATTACK_DURATION = 20;
    private static final String WAS_FLYING_KEY = "WasFlying";
    private static final String SOUND_COOLDOWN_KEY = "SoundCooldown";
    private static final int SOUND_COOLDOWN_MAX = 40;
    private static final String WAS_ON_GROUND_KEY = "WasOnGround";

    public float animationPosition = 0f;
    public float animationSpeed = 0f;
    public float currentMoveFactor = 0f;
    public float currentTurnFactor = 0f;

    public GertyHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
        registerServerTick();
    }

    private static boolean isWearing(LivingEntity entity) {
        ItemStack stack = entity.getEquippedStack(EquipmentSlot.HEAD);
        return stack.getItem() instanceof GertyHairItem;
    }

    private NbtCompound getOrCreateNbt(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) {
            component = NbtComponent.of(new NbtCompound());
            stack.set(DataComponentTypes.CUSTOM_DATA, component);
        }
        return component.copyNbt();
    }

    private void setNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    private NbtCompound getNbt(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component != null ? component.copyNbt() : null;
    }

    public boolean isAttacking() {
        ItemStack stack = getDefaultStack();
        NbtCompound nbt = getNbt(stack);
        return nbt != null && nbt.getBoolean(ATTACK_ACTIVE_KEY);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (entity instanceof LivingEntity livingEntity && slot == EquipmentSlot.HEAD.getEntitySlotId()) {
            NbtCompound nbt = getOrCreateNbt(stack);

            if (nbt.contains(ATTACK_TIMER_KEY)) {
                int timer = nbt.getInt(ATTACK_TIMER_KEY) - 1;
                if (timer <= 0) {
                    nbt.remove(ATTACK_TIMER_KEY);
                    nbt.putBoolean(ATTACK_ACTIVE_KEY, false);
                } else {
                    nbt.putInt(ATTACK_TIMER_KEY, timer);
                }
                setNbt(stack, nbt);
            }

            if (nbt.contains(SOUND_COOLDOWN_KEY)) {
                int cooldown = nbt.getInt(SOUND_COOLDOWN_KEY) - 1;
                if (cooldown <= 0) {
                    nbt.remove(SOUND_COOLDOWN_KEY);
                } else {
                    nbt.putInt(SOUND_COOLDOWN_KEY, cooldown);
                }
                setNbt(stack, nbt);
            }

            if (world.isClient) {
                calculateAnimationPhysics(livingEntity);
            }
        }
    }

    private void calculateAnimationPhysics(LivingEntity entity) {
        double velocitySq = entity.getVelocity().horizontalLengthSquared();
        float targetMoveFactor = (float) Math.min(velocitySq * 100, 1.0);
        float deltaYaw = Math.abs(MathHelper.wrapDegrees(entity.bodyYaw - entity.prevBodyYaw));
        float targetTurnFactor = Math.min(deltaYaw / 3.0f, 1.0f);

        this.currentMoveFactor = MathHelper.lerp(0.15f, this.currentMoveFactor, targetMoveFactor);
        this.currentTurnFactor = MathHelper.lerp(0.15f, this.currentTurnFactor, targetTurnFactor);

        float targetAnimSpeed = Math.max(this.currentMoveFactor, this.currentTurnFactor);
        this.animationSpeed = MathHelper.lerp(0.15f, this.animationSpeed, targetAnimSpeed);

        if (this.animationSpeed > 0.05f) {
            this.animationPosition += (0.2f + (this.animationSpeed * 1.0f));
        }
    }

    public static void onPlayerAttack(ServerPlayerEntity player) {
        if (!isWearing(player)) return;

        ItemStack stack = player.getEquippedStack(EquipmentSlot.HEAD);
        if (stack.isEmpty()) return;

        if (stack.getItem() instanceof GertyHairItem item) {
            NbtCompound nbt = item.getOrCreateNbt(stack);
            nbt.putBoolean(ATTACK_ACTIVE_KEY, true);
            nbt.putInt(ATTACK_TIMER_KEY, ATTACK_DURATION);
            item.setNbt(stack, nbt);
        }

        performVortexAttack(player);
    }

    private static void performVortexAttack(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d center = player.getPos();
        double radius = 5.0;

        world.playSound(null, center.x, center.y, center.z,
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2.0f, 0.7f);

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER,
                center.x, center.y + 1, center.z, 1, 0, 0, 0, 0);

        for (int i = 0; i < 360; i += 8) {
            double angle = Math.toRadians(i);
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);

            world.spawnParticles(new DustParticleEffect(new Vector3f(1.0f, 0.8f, 0.2f), 2.0f),
                    x, center.y + 0.5, z, 3, 0.1, 0.3, 0.1, 0.05);
            world.spawnParticles(ParticleTypes.CLOUD,
                    x, center.y + 1.0, z, 2, 0.1, 0.2, 0.1, 0.02);
            world.spawnParticles(ParticleTypes.FLAME,
                    x, center.y + 0.3, z, 1, 0.1, 0.1, 0.1, 0.01);
        }

        for (int i = 0; i < 30; i++) {
            double angle1 = Math.random() * 2 * Math.PI;
            double angle2 = Math.random() * 2 * Math.PI;
            double x = center.x + radius * Math.cos(angle1) * Math.sin(angle2);
            double y = center.y + 1.0 + radius * Math.sin(angle1) * Math.cos(angle2);
            double z = center.z + radius * Math.cos(angle2);

            world.spawnParticles(ParticleTypes.EXPLOSION,
                    x, y, z, 1, 0, 0, 0, 0);
        }

        Box box = new Box(center.add(-radius, -2, -radius), center.add(radius, 3, radius));
        List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, box,
                e -> e != player && e.isAlive());

        int targetCount = targets.size();

        for (LivingEntity target : targets) {
            if (!(target instanceof PlayerEntity)) {
                target.damage(player.getDamageSources().playerAttack(player), Float.MAX_VALUE);
            }

            Vec3d dir = target.getPos().subtract(center).normalize();
            double distance = target.getPos().distanceTo(center);
            double pushStrength = 8.0 * (1.0 - distance / radius);

            target.addVelocity(dir.x * pushStrength, 1.5 + pushStrength * 0.2, dir.z * pushStrength);
            target.velocityModified = true;

            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 3));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 3));
        }

        player.sendMessage(net.minecraft.text.Text.literal("§6✧ ВИХРЕВАЯ АТАКА §e✧"), false);
        player.sendMessage(net.minecraft.text.Text.literal("§7Отброшено целей: §f" + targetCount), false);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(
                    @Nullable T livingEntity,
                    ItemStack itemStack,
                    @Nullable EquipmentSlot equipmentSlot,
                    @Nullable BipedEntityModel<T> original) {

                if (renderer == null)
                    renderer = new GeoArmorRenderer<>(new GertyHairModel());

                return renderer;
            }
        });
    }

    private static void registerServerTick() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ItemStack helmetStack = player.getEquippedStack(EquipmentSlot.HEAD);

                if (helmetStack.getItem() instanceof GertyHairItem item) {
                    NbtCompound nbt = item.getOrCreateNbt(helmetStack);

                    boolean wasFlying = nbt.contains(WAS_FLYING_KEY) && nbt.getBoolean(WAS_FLYING_KEY);
                    boolean isNowFlying = player.getAbilities().flying;
                    boolean wasOnGround = nbt.contains(WAS_ON_GROUND_KEY) && nbt.getBoolean(WAS_ON_GROUND_KEY);
                    boolean isNowOnGround = player.isOnGround();
                    int soundCooldown = nbt.contains(SOUND_COOLDOWN_KEY) ? nbt.getInt(SOUND_COOLDOWN_KEY) : 0;

                    if (!player.getAbilities().allowFlying) {
                        player.getAbilities().allowFlying = true;
                        player.sendAbilitiesUpdate();
                    }

                    if (!wasFlying && isNowFlying && soundCooldown <= 0 && ModSounds.FLIGHT_UP != null) {
                        player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                                ModSounds.FLIGHT_UP, SoundCategory.PLAYERS, 1.0f, 1.0f);
                        nbt.putInt(SOUND_COOLDOWN_KEY, SOUND_COOLDOWN_MAX);
                    }

                    if (!wasOnGround && isNowOnGround && !isNowFlying && soundCooldown <= 0 && ModSounds.FALL != null) {
                        player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                                ModSounds.FALL, SoundCategory.PLAYERS, 1.0f, 1.0f);
                        nbt.putInt(SOUND_COOLDOWN_KEY, SOUND_COOLDOWN_MAX);
                    }

                    nbt.putBoolean(WAS_FLYING_KEY, isNowFlying);
                    nbt.putBoolean(WAS_ON_GROUND_KEY, isNowOnGround);
                    item.setNbt(helmetStack, nbt);
                } else {
                    if (!player.isCreative() && !player.isSpectator()) {
                        player.getAbilities().allowFlying = false;
                        player.getAbilities().flying = false;
                        player.sendAbilitiesUpdate();
                    }
                }
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 5, this::animationPredicate));
    }

    private PlayState animationPredicate(AnimationState<GertyHairItem> state) {
        LivingEntity entity = null;
        if (state.getExtraData().get("entity") instanceof LivingEntity livingEntity) {
            entity = livingEntity;
        }

        if (entity != null) {
            ItemStack stack = entity.getEquippedStack(EquipmentSlot.HEAD);
            if (stack.getItem() instanceof GertyHairItem item) {
                NbtCompound nbt = item.getNbt(stack);
                boolean isAttacking = nbt != null && nbt.getBoolean(ATTACK_ACTIVE_KEY);

                if (isAttacking) {
                    return state.setAndContinue(RawAnimation.begin().thenPlay("gerty_fight"));
                }
            }
        }

        return state.setAndContinue(RawAnimation.begin().thenLoop("gerty_around"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}