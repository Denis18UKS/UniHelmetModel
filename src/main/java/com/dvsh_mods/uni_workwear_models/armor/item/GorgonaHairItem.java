package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.GargonaHairArmorRenderer;
import com.dvsh_mods.uni_workwear_models.entities.ScarabeyEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;
import java.util.function.Consumer;

public final class GorgonaHairItem extends ArmorItem implements GeoItem {

    /* ==================== GECKOLIB ==================== */

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(this, "controller", 0,
                        state -> PlayState.CONTINUE)
        );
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
                    @Nullable BipedEntityModel<T> original
            ) {
                if (renderer == null) {
                    renderer = new GargonaHairArmorRenderer();
                }
                return renderer;
            }
        });
    }

    /* ==================== CONSTANTS ==================== */

    private static final double RANGE = 20.0;
    private static final double PLAYER_LOOK_THRESHOLD = 0.8;
    private static final double MOB_LOOK_THRESHOLD = 0.5;
    private static final int PETRIFY_DURATION = 100;

    private static final int HISS_SOUND_INTERVAL = 200;

    /* ==================== STATE ==================== */

    private static boolean eventsRegistered = false;
    private static int hissSoundTimer = 0;

    private static final Random random = new Random();

    /** UUID -> time (ms) when petrification ends */
    private static final Map<UUID, Long> petrifiedMobs = new HashMap<>();

    /* ==================== CONSTRUCTOR ==================== */

    public GorgonaHairItem(
            RegistryEntry<ArmorMaterial> armorMaterial,
            Type type,
            Settings settings
    ) {
        super(armorMaterial, type, settings);

        if (!eventsRegistered) {
            registerEvents();
            eventsRegistered = true;
        }
    }

    /* ==================== LOOK EVENT ==================== */

    public interface EntityLookCallback {
        Event<EntityLookCallback> EVENT =
                EventFactory.createArrayBacked(
                        EntityLookCallback.class,
                        listeners -> (player, target) -> {
                            for (EntityLookCallback listener : listeners) {
                                ActionResult result =
                                        listener.onLook(player, target);
                                if (result != ActionResult.PASS) {
                                    return result;
                                }
                            }
                            return ActionResult.PASS;
                        });

        ActionResult onLook(PlayerEntity player, LivingEntity target);
    }

    /* ==================== EVENT REGISTRATION ==================== */

    private static void registerEvents() {

        ServerTickEvents.START_SERVER_TICK.register(server -> {
            hissSoundTimer++;

            for (ServerWorld world : server.getWorlds()) {
                tickWorld(world);
            }

            if (hissSoundTimer >= HISS_SOUND_INTERVAL) {
                hissSoundTimer = 0;
            }
        });

        EntityLookCallback.EVENT.register((player, target) -> {
            onEntityLook(player, target);
            return ActionResult.SUCCESS;
        });
    }

    /* ==================== WORLD TICK ==================== */

    private static void tickWorld(ServerWorld world) {
        long now = System.currentTimeMillis();

        petrifiedMobs.entrySet().removeIf(entry -> {
            if (now >= entry.getValue()) {
                LivingEntity entity =
                        findEntityByUuid(world, entry.getKey());

                if (entity instanceof MobEntity mob) {
                    mob.setAiDisabled(false);
                }

                if (entity instanceof ScarabeyEntity scarabey) {
                    scarabey.setPetrified(false);
                }

                return true;
            }
            return false;
        });

        for (PlayerEntity player : world.getPlayers()) {
            if (hasGorgonaHair(player)) {
                checkMutualLooks(player);

                if (hissSoundTimer == 0) {
                    playHissSound(world, player);
                }
            }
        }
    }

    /* ==================== SOUND ==================== */

    private static void playHissSound(ServerWorld world, PlayerEntity player) {
        SoundEvent sound =
                SoundEvent.of(
                        Identifier.of("uni_workwear_models", "gorgona_hiss")
                );

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                sound,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f
        );
    }

    /* ==================== LOOK CHECK ==================== */

    private static void checkMutualLooks(PlayerEntity player) {

        Vec3d eyePos = player.getEyePos();

        Box box = new Box(
                eyePos.x - RANGE, eyePos.y - RANGE, eyePos.z - RANGE,
                eyePos.x + RANGE, eyePos.y + RANGE, eyePos.z + RANGE
        );

        List<MobEntity> mobs =
                player.getWorld().getEntitiesByClass(
                        MobEntity.class,
                        box,
                        mob -> isValidMobForCheck(mob, player)
                );

        for (MobEntity mob : mobs) {
            if (isMutualLook(player, mob)) {
                EntityLookCallback.EVENT.invoker()
                        .onLook(player, mob);
            }
        }
    }

    private static void onEntityLook(
            PlayerEntity player,
            LivingEntity target
    ) {
        if (!hasGorgonaHair(player)) return;
        if (!isValidTarget(target, player)) return;

        applyPetrifyEffect(target);
    }

    /* ==================== VALIDATION ==================== */

    private static boolean hasGorgonaHair(PlayerEntity player) {
        ItemStack helmet = player.getInventory().getArmorStack(3);
        return helmet.getItem() instanceof GorgonaHairItem;
    }

    private static boolean isValidMobForCheck(
            MobEntity mob,
            PlayerEntity player
    ) {
        return mob.isAlive()
                && !mob.isInvisibleTo(player)
                && !petrifiedMobs.containsKey(mob.getUuid());
    }

    private static boolean isValidTarget(
            LivingEntity entity,
            PlayerEntity player
    ) {
        return entity instanceof MobEntity
                && entity.isAlive()
                && !petrifiedMobs.containsKey(entity.getUuid());
    }

    /* ==================== MUTUAL LOOK ==================== */

    private static boolean isMutualLook(
            PlayerEntity player,
            MobEntity mob
    ) {
        Vec3d playerEye = player.getEyePos();
        Vec3d mobEye = mob.getEyePos();

        if (playerEye.distanceTo(mobEye) > RANGE) return false;

        Vec3d toMob = mobEye.subtract(playerEye).normalize();
        Vec3d playerLook =
                player.getRotationVec(1.0F).normalize();

        boolean playerLooking =
                toMob.dotProduct(playerLook) > PLAYER_LOOK_THRESHOLD
                        && player.canSee(mob);

        Vec3d toPlayer =
                playerEye.subtract(mobEye).normalize();

        float yaw = mob.getHeadYaw();
        double rad = Math.toRadians(yaw);

        Vec3d mobLook =
                new Vec3d(-Math.sin(rad), 0, Math.cos(rad)).normalize();

        boolean mobLooking =
                mobLook.dotProduct(
                        new Vec3d(toPlayer.x, 0, toPlayer.z).normalize()
                ) > MOB_LOOK_THRESHOLD
                        && mob.canSee(player);

        return playerLooking && mobLooking;
    }

    /* ==================== PETRIFICATION ==================== */

    private static void applyPetrifyEffect(LivingEntity entity) {

        entity.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.SLOWNESS,
                        PETRIFY_DURATION,
                        127,
                        false, false, true
                )
        );

        entity.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.MINING_FATIGUE,
                        PETRIFY_DURATION,
                        127,
                        false, false, true
                )
        );

        entity.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.RESISTANCE,
                        PETRIFY_DURATION,
                        4,
                        false, false, true
                )
        );

        entity.setVelocity(0, entity.getVelocity().y, 0);
        entity.velocityModified = true;

        if (entity instanceof MobEntity mob) {
            mob.setAiDisabled(true);
            petrifiedMobs.put(
                    mob.getUuid(),
                    System.currentTimeMillis()
                            + PETRIFY_DURATION * 50L
            );
        }

        if (entity instanceof ScarabeyEntity scarabey) {
            scarabey.setPetrified(true);
        }
    }

    /* ==================== UTIL ==================== */

    private static LivingEntity findEntityByUuid(
            ServerWorld world,
            UUID uuid
    ) {
        for (var entity : world.iterateEntities()) {
            if (entity instanceof LivingEntity living
                    && living.getUuid().equals(uuid)) {
                return living;
            }
        }
        return null;
    }
}