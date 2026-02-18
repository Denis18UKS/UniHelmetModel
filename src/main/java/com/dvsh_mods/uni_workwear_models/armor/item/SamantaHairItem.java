package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.SamantaHairArmorRenderer;
import com.dvsh_mods.uni_workwear_models.config.ScreamerConfig;
import com.dvsh_mods.uni_workwear_models.network.ScareType;
import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.network.GlitchPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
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

public final class SamantaHairItem extends ArmorItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // ========== НАСТРОЙКИ СКРИМЕРОВ ==========
    private static final int SCARE_MIN_INTERVAL = 20 * 10; // 10 секунд
    private static final int SCARE_MAX_INTERVAL = 20 * 30; // 30 секунд
    // ========================================

    // ========== НАСТРОЙКИ ГЛИТЧА ==========
    private static final int GLITCH_MIN_INTERVAL = 20 * 5;  // 5 секунд
    private static final int GLITCH_MAX_INTERVAL = 20 * 15; // 15 секунд
    private static final int GLITCH_DURATION = 20 * 3;      // 3 секунды
    // =======================================

    private static final int REQUIRED_TICKS = 20 * 30; // 30 секунд
    private static final double RADIUS = 10.0;
    private static final double DOT_THRESHOLD = 0.98; // Почти прямой взгляд

    private static final Set<UUID> MARKED_FOR_DEATH = new HashSet<>();
    
    // playerUUID -> (mobUUID -> ticksLooking)
    private static final Map<UUID, Map<UUID, Integer>> LOOK_TIMERS = new HashMap<>();
    private static final Map<UUID, Integer> SCARE_TIMER = new HashMap<>();
    
    // таймеры для глитча
    private static final Map<UUID, Integer> GLITCH_TIMER = new HashMap<>();
    private static final Map<UUID, Integer> GLITCH_ACTIVE_TIMER = new HashMap<>();
    
    // НОВОЕ: отслеживаем, был ли уже активирован первый глитч
    private static final Set<UUID> FIRST_GLITCH_DONE = new HashSet<>();

    private static boolean registered = false;

    public SamantaHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
        registerServerTick();
    }

    private static void registerServerTick() {
        if (registered) return;
        registered = true;

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                if (!isWearing(player)) {
                    LOOK_TIMERS.remove(player.getUuid());
                    SCARE_TIMER.remove(player.getUuid());
                    GLITCH_TIMER.remove(player.getUuid());
                    GLITCH_ACTIVE_TIMER.remove(player.getUuid());
                    FIRST_GLITCH_DONE.remove(player.getUuid()); // Очищаем флаг
                    
                    // Отправляем сигнал на клиент, чтобы выключить глитч
                    if (player.networkHandler != null) {
                        ServerPlayNetworking.send(player, new GlitchPayload(false));
                    }
                    continue;
                }

                ServerWorld world = player.getServerWorld();

                // 🌑 Принудительная ночь
                world.setTimeOfDay(18000);

                // 👁 Таймер скримера
                int scareTick = SCARE_TIMER.getOrDefault(player.getUuid(), 0) + 1;
                if (scareTick > randomBetween(SCARE_MIN_INTERVAL, SCARE_MAX_INTERVAL)) {
                    triggerScare(player);
                    scareTick = 0;
                }
                SCARE_TIMER.put(player.getUuid(), scareTick);

                // ===== Автоматический глитч =====
                int glitchActive = GLITCH_ACTIVE_TIMER.getOrDefault(player.getUuid(), 0);
                
                // НОВОЕ: если игрок только что надел прическу и первый глитч еще не был активирован
                if (!FIRST_GLITCH_DONE.contains(player.getUuid())) {
                    // Активируем глитч мгновенно
                    GLITCH_ACTIVE_TIMER.put(player.getUuid(), GLITCH_DURATION);
                    FIRST_GLITCH_DONE.add(player.getUuid());
                    
                    // Отправляем сигнал на клиент
                    if (player.networkHandler != null) {
                        ServerPlayNetworking.send(player, new GlitchPayload(true));
                    }
                }
                
                if (glitchActive > 0) {
                    // Глитч активен
                    GLITCH_ACTIVE_TIMER.put(player.getUuid(), glitchActive - 1);
                    
                    // Отправляем сигнал на клиент, если глитч только начался (но не для первого, который уже отправили)
                    if (glitchActive == GLITCH_DURATION && player.networkHandler != null && FIRST_GLITCH_DONE.contains(player.getUuid())) {
                        ServerPlayNetworking.send(player, new GlitchPayload(true));
                    }
                } else {
                    // Глитч не активен - обновляем таймер до следующего глитча
                    int glitchTimer = GLITCH_TIMER.getOrDefault(player.getUuid(), 0) + 1;
                    
                    if (glitchTimer > randomBetween(GLITCH_MIN_INTERVAL, GLITCH_MAX_INTERVAL)) {
                        // Активируем глитч
                        GLITCH_ACTIVE_TIMER.put(player.getUuid(), GLITCH_DURATION);
                        glitchTimer = 0;
                    }
                    GLITCH_TIMER.put(player.getUuid(), glitchTimer);
                }
                // ======================================

                // ===== Механика взгляда =====
                updateLookMechanic(player, world);
            }
            
            // Очищаем маркеры смерти для удаленных мобов
            MARKED_FOR_DEATH.removeIf(uuid -> {
                for (var world : server.getWorlds()) {
                    if (world.getEntity(uuid) == null) {
                        return true;
                    }
                }
                return false;
            });
        });
    }
    
    private static void updateLookMechanic(ServerPlayerEntity player, ServerWorld world) {
        Vec3d lookVec = player.getRotationVec(1.0F);
        Vec3d eyePos = player.getEyePos();

        List<MobEntity> mobs = world.getEntitiesByClass(
                MobEntity.class,
                new Box(player.getBlockPos()).expand(RADIUS),
                mob -> mob.isAlive() && !MARKED_FOR_DEATH.contains(mob.getUuid())
        );

        Map<UUID, Integer> playerTimers =
                LOOK_TIMERS.computeIfAbsent(player.getUuid(), k -> new HashMap<>());

        Set<UUID> stillLooking = new HashSet<>();

        for (MobEntity mob : mobs) {
            Vec3d toMob = mob.getBoundingBox().getCenter().subtract(eyePos).normalize();
            double dot = lookVec.dotProduct(toMob);

            if (dot > DOT_THRESHOLD && player.canSee(mob)) {
                stillLooking.add(mob.getUuid());

                int ticks = playerTimers.getOrDefault(mob.getUuid(), 0) + 1;
                playerTimers.put(mob.getUuid(), ticks);

                if (ticks % 10 == 0) {
                    spawnProgressParticles(world, mob, ticks / (float) REQUIRED_TICKS);
                }

                if (ticks >= REQUIRED_TICKS) {
                    MARKED_FOR_DEATH.add(mob.getUuid());
                    playerTimers.remove(mob.getUuid());
                    killMob(world, mob);
                }
            }
        }

        playerTimers.keySet().removeIf(uuid -> !stillLooking.contains(uuid));
    }

    private static void spawnProgressParticles(ServerWorld world, MobEntity mob, float progress) {
        Vec3d pos = mob.getPos();
        int count = (int) (5 + 15 * progress);
        
        DustParticleEffect red = new DustParticleEffect(new Vector3f(1f, 0f, 0f), 1.2f);
        
        for (int i = 0; i < count; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double radius = 1.2;
            double x = pos.x + Math.cos(angle) * radius;
            double z = pos.z + Math.sin(angle) * radius;
            
            world.spawnParticles(
                red,
                x,
                pos.y + 0.5 + world.random.nextDouble(),
                z,
                1,
                0,
                0.1,
                0,
                0.01
            );
        }
    }

    private static void triggerScare(ServerPlayerEntity player) {
        if (!ScreamerConfig.ENABLED) return;

        player.playSound(ModSounds.SCREAMER, 1.0f, 1.0f);
        
        ScareType randomType = ScareType.random();
        ServerPlayNetworking.send(player, new ScarePayload(randomType));
    }

    private static void killMob(ServerWorld world, MobEntity mob) {
        Vec3d pos = mob.getPos();

        mob.setVelocity(Vec3d.ZERO);
        mob.velocityModified = true;
        mob.setAiDisabled(true);

        DustParticleEffect red = new DustParticleEffect(new Vector3f(1f, 0f, 0f), 2.5f);

        for (int i = 0; i < 120; i++) {
            double offsetX = (world.random.nextDouble() - 0.5) * 2.0;
            double offsetY = world.random.nextDouble() * 2.0;
            double offsetZ = (world.random.nextDouble() - 0.5) * 2.0;
            
            world.spawnParticles(
                red,
                pos.x + offsetX,
                pos.y + 0.5 + offsetY,
                pos.z + offsetZ,
                1,
                0,
                0,
                0,
                0.1
            );
        }

        for (int i = 0; i < 60; i++) {
            world.spawnParticles(
                red,
                pos.x,
                pos.y + 1,
                pos.z,
                1,
                0.8,
                1.2,
                0.8,
                0.05
            );
        }

        mob.discard();
        MARKED_FOR_DEATH.remove(mob.getUuid());
    }

    private static boolean isWearing(ServerPlayerEntity player) {
        ItemStack stack = player.getEquippedStack(EquipmentSlot.HEAD);
        return stack.getItem() instanceof SamantaHairItem;
    }

    private static int randomBetween(int min, int max) {
        return min + new Random().nextInt(max - min);
    }

    // ===== GECKOLIB =====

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
                    renderer = new SamantaHairArmorRenderer();

                return renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0,
                state -> PlayState.CONTINUE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}