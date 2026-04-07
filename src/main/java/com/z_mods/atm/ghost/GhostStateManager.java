package com.z_mods.atm.ghost;

import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.network.GhostBlackoutPayload;
import com.z_mods.atm.network.PlayGhostSoundPayload;
import com.z_mods.atm.network.ScarePayload;
import com.z_mods.atm.network.ScareType;
import com.z_mods.atm.network.SyncGhostPossessionPayload;
import com.z_mods.atm.network.SyncGhostTypePayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class GhostStateManager {
    private static final Map<UUID, GhostProfile> GHOSTS = new HashMap<>();
    private static final Map<UUID, PossessionState> POSSESSIONS = new HashMap<>();
    private static final long[] COOLDOWN_MS = {7000L, 14000L, 6000L, 18000L, 22000L};
    private static final int POSSESSION_TICKS = 200;

    private static final String[] FEMALE_FIRST_NAMES = {
            "Анна", "Марина", "Ева", "София", "Лилия", "Мира", "Вера", "Кира", "Вика", "Алина"
    };
    private static final String[] FEMALE_LAST_NAMES = {
            "Воронова", "Соколова", "Миронова", "Лебедева", "Белова", "Орлова", "Руднева", "Северова", "Туманова", "Зимина", "Глухова", "Карпова"
    };
    private static final String[] MALE_FIRST_NAMES = {
            "Илья", "Никита", "Артем", "Олег", "Денис", "Роман", "Егор", "Марк", "Алексей", "Максим"
    };
    private static final String[] MALE_LAST_NAMES = {
            "Громов", "Лисицын", "Молчанов", "Седов", "Воронов", "Соколов", "Миронов", "Лебедев", "Белов", "Орлов", "Карпов", "Руднев"
    };

    private GhostStateManager() {
    }

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(GhostStateManager::onDeath);
        ServerTickEvents.END_SERVER_TICK.register(GhostStateManager::tickPossessions);
    }

    private static void onDeath(LivingEntity entity, DamageSource damageSource) {
        if (!(entity instanceof ServerPlayerEntity player)) {
            return;
        }
        String role = RoleCommand.getPlayerRole(player);
        if (!"ghost".equalsIgnoreCase(role)) {
            return;
        }
        assignGhostProfile(player, GhostType.fromDamageSource(damageSource), damageSource, false);
    }

    public static GhostType getGhostType(UUID playerUuid) {
        GhostProfile profile = GHOSTS.get(playerUuid);
        return profile == null ? null : profile.type();
    }

    public static GhostType getGhostType(ServerPlayerEntity player) {
        return player == null ? null : getGhostType(player.getUuid());
    }

    public static GhostProfile getProfile(ServerPlayerEntity player) {
        return player == null ? null : GHOSTS.get(player.getUuid());
    }

    public static void setGhostType(ServerPlayerEntity player, GhostType type) {
        assignGhostProfile(player, type, null, true);
    }

    public static void sync(ServerPlayerEntity player) {
        GhostProfile profile = getProfile(player);
        if (profile == null || profile.type() == null) {
            ServerPlayNetworking.send(player, new SyncGhostTypePayload("", "", "", 0L, 0L, 0L, 0L, 0L));
            return;
        }
        long now = System.currentTimeMillis();
        long[] ends = profile.cooldownEnds();
        ServerPlayNetworking.send(player, new SyncGhostTypePayload(
                profile.type().id(),
                profile.formerName(),
                profile.deathStory(),
                remaining(ends, 0, now),
                remaining(ends, 1, now),
                remaining(ends, 2, now),
                remaining(ends, 3, now),
                remaining(ends, 4, now)
        ));
    }

    public static boolean activateAbility(ServerPlayerEntity player, int slot, String soundId) {
        if (player == null || slot < 0 || slot > 4) {
            return false;
        }
        String role = RoleCommand.getPlayerRole(player);
        if (!"ghost".equalsIgnoreCase(role)) {
            return false;
        }

        GhostProfile profile = getOrCreateProfile(player);
        if (profile.type() == null) {
            player.sendMessage(Text.translatable("message.atm.ghost_type.missing"), true);
            return false;
        }
        if (isOnCooldown(profile, slot)) {
            player.sendMessage(Text.translatable("message.atm.ghost_ability.cooldown"), true);
            sync(player);
            return false;
        }

        boolean used = switch (slot) {
            case 0 -> useDisableAbility(player, profile.type());
            case 1 -> useBlackoutAbility(player);
            case 2 -> useSoundAbility(player, soundId);
            case 3 -> useScreamerAbility(player, profile.type());
            case 4 -> useInterferenceAbility(player, profile.type());
            default -> false;
        };

        if (used) {
            markCooldown(profile, slot);
            sync(player);
        }
        return used;
    }

    public static void updatePossessionInput(ServerPlayerEntity ghost, float forward, float sideways, boolean jumping, float yaw) {
        PossessionState state = POSSESSIONS.get(ghost.getUuid());
        if (state == null) {
            return;
        }
        state.forward = MathHelper.clamp(forward, -1.0F, 1.0F);
        state.sideways = MathHelper.clamp(sideways, -1.0F, 1.0F);
        state.jumping = jumping;
        state.yaw = yaw;
    }

    private static GhostProfile getOrCreateProfile(ServerPlayerEntity player) {
        GhostProfile existing = GHOSTS.get(player.getUuid());
        if (existing != null) {
            return existing;
        }
        GhostProfile created = new GhostProfile(GhostType.WANDERING, randomName(), defaultStory(GhostType.WANDERING), new long[5]);
        GHOSTS.put(player.getUuid(), created);
        return created;
    }

    private static void assignGhostProfile(ServerPlayerEntity player, GhostType type, DamageSource source, boolean randomized) {
        if (player == null || type == null) {
            return;
        }
        GhostProfile profile = getOrCreateProfile(player).withType(
                type,
                randomName(),
                source == null ? defaultStory(type) : storyFromDamage(type, source)
        );
        GHOSTS.put(player.getUuid(), profile);
        sync(player);
        player.sendMessage(Text.translatable(
                randomized ? "message.atm.ghost_type.randomized" : "message.atm.ghost_type.assigned",
                Text.translatable(type.translationKey())), false);
    }

    private static boolean useDisableAbility(ServerPlayerEntity ghost, GhostType type) {
        List<LivingEntity> targets = getNearbyLivingTargets(ghost, 9.0);
        if (targets.isEmpty()) {
            return false;
        }

        for (LivingEntity target : targets) {
            switch (type) {
                case DROWNED -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 2, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1, false, true, true));
                }
                case ELECTRIC -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1, false, true, true));
                    target.damage(ghost.getDamageSources().magic(), 2.0F);
                }
                case BURNED -> {
                    target.setOnFireFor(4);
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0, false, true, true));
                }
                case FALLEN -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3, false, true, true));
                    target.addVelocity(0.0, 0.45, 0.0);
                    target.velocityModified = true;
                }
                case POISONED -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 0, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1, false, true, true));
                }
                case FROZEN -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 4, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 140, 1, false, true, true));
                }
                case SUFFOCATED -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1, false, true, true));
                }
                case STARVED -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 2, false, true, true));
                    if (target instanceof PlayerEntity playerTarget) {
                        playerTarget.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 160, 1, false, true, true));
                    }
                }
                case WANDERING -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0, false, true, true));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 2, false, true, true));
                }
            }
        }

        spawnBurst(ghost, switch (type) {
            case DROWNED -> ParticleTypes.BUBBLE;
            case ELECTRIC -> ParticleTypes.ELECTRIC_SPARK;
            case BURNED -> ParticleTypes.SMOKE;
            case FALLEN -> ParticleTypes.CLOUD;
            case POISONED -> ParticleTypes.WITCH;
            case FROZEN -> ParticleTypes.SNOWFLAKE;
            case SUFFOCATED -> ParticleTypes.ASH;
            case STARVED -> ParticleTypes.SMALL_GUST;
            case WANDERING -> ParticleTypes.SOUL;
        });
        return true;
    }

    private static boolean useBlackoutAbility(ServerPlayerEntity ghost) {
        List<LivingEntity> targets = getNearbyLivingTargets(ghost, 12.0);
        if (targets.isEmpty()) {
            return false;
        }

        for (LivingEntity target : targets) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0, false, true, true));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0, false, true, true));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1, false, true, true));
            if (target instanceof ServerPlayerEntity serverPlayer) {
                ServerPlayNetworking.send(serverPlayer, new GhostBlackoutPayload(50));
            }
        }

        ghost.getServerWorld().playSound(null, ghost.getBlockPos(), SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT,
                SoundCategory.HOSTILE, 1.1F, 0.6F);
        spawnBurst(ghost, ParticleTypes.SMOKE);
        return true;
    }

    private static boolean useSoundAbility(ServerPlayerEntity ghost, String soundId) {
        SoundEvent sound = getVanillaGhostSound(GhostSoundLibrary.isAllowed(soundId) ? soundId : null);
        if (sound == null) {
            sound = SoundEvents.AMBIENT_CAVE.value();
        }
        ghost.getServerWorld().playSound(null, ghost.getBlockPos(), sound, SoundCategory.HOSTILE, 1.35F, 1.0F);
        String resolvedId = Registries.SOUND_EVENT.getId(sound).toString();
        for (ServerPlayerEntity player : ghost.getServerWorld().getPlayers()) {
            if (player.squaredDistanceTo(ghost) <= 24.0D * 24.0D || player == ghost) {
                ServerPlayNetworking.send(player, new PlayGhostSoundPayload(resolvedId, 1.35F, 1.0F));
            }
        }
        spawnBurst(ghost, ParticleTypes.SOUL);
        return true;
    }

    private static boolean useScreamerAbility(ServerPlayerEntity ghost, GhostType type) {
        ServerPlayerEntity target = getNearestPlayerTarget(ghost, 16.0);
        if (target == null) {
            return false;
        }
        ServerPlayNetworking.send(target, new ScarePayload(ScareType.random()));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0, false, true, true));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0, false, true, true));
        if (type == GhostType.ELECTRIC) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, true, true));
        }
        return true;
    }

    private static boolean useInterferenceAbility(ServerPlayerEntity ghost, GhostType type) {
        ServerPlayerEntity target = getNearestPlayerTarget(ghost, 12.0);
        if (target == null) {
            return false;
        }

        if (type == GhostType.WANDERING) {
            beginPossession(ghost, target);
            return true;
        }

        target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0, false, true, true));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 200, 2, false, true, true));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1, false, true, true));
        if (type == GhostType.SUFFOCATED) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0, false, true, true));
        }
        if (type == GhostType.POISONED) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0, false, true, true));
        }
        return true;
    }

    private static void beginPossession(ServerPlayerEntity ghost, ServerPlayerEntity target) {
        stopPossession(ghost.getServer(), ghost.getUuid());
        PossessionState state = new PossessionState(ghost.getUuid(), target.getUuid(), System.currentTimeMillis() + POSSESSION_TICKS * 50L);
        POSSESSIONS.put(ghost.getUuid(), state);

        ServerPlayNetworking.send(ghost, new SyncGhostPossessionPayload(true, true, target.getUuid(), target.getName().getString(), POSSESSION_TICKS));
        ServerPlayNetworking.send(target, new SyncGhostPossessionPayload(true, false, ghost.getUuid(), ghost.getName().getString(), POSSESSION_TICKS));
    }

    private static void tickPossessions(MinecraftServer server) {
        if (POSSESSIONS.isEmpty()) {
            return;
        }

        for (UUID ghostId : List.copyOf(POSSESSIONS.keySet())) {
            PossessionState state = POSSESSIONS.get(ghostId);
            if (state == null) {
                continue;
            }

            ServerPlayerEntity ghost = server.getPlayerManager().getPlayer(state.ghostUuid);
            ServerPlayerEntity target = server.getPlayerManager().getPlayer(state.targetUuid);
            if (ghost == null || target == null || System.currentTimeMillis() >= state.endAtMs) {
                stopPossession(server, ghostId);
                continue;
            }

            target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 10, 0, false, false, false));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 10, 0, false, false, false));
            target.setYaw(state.yaw);
            target.setHeadYaw(state.yaw);
            target.setBodyYaw(state.yaw);

            float speed = 0.28F;
            float sin = MathHelper.sin((float) Math.toRadians(state.yaw));
            float cos = MathHelper.cos((float) Math.toRadians(state.yaw));
            double moveX = (double) (state.forward * -sin + state.sideways * cos) * speed;
            double moveZ = (double) (state.forward * cos + state.sideways * sin) * speed;
            double moveY = target.getVelocity().y;
            if (state.jumping && target.isOnGround()) {
                moveY = 0.42D;
            }
            target.setVelocity(moveX, moveY, moveZ);
            target.velocityModified = true;
        }
    }

    private static void stopPossession(MinecraftServer server, UUID ghostId) {
        PossessionState removed = POSSESSIONS.remove(ghostId);
        if (removed == null) {
            return;
        }
        ServerPlayerEntity ghost = server.getPlayerManager().getPlayer(removed.ghostUuid);
        ServerPlayerEntity target = server.getPlayerManager().getPlayer(removed.targetUuid);
        if (ghost != null) {
            ServerPlayNetworking.send(ghost, new SyncGhostPossessionPayload(false, true, removed.targetUuid, "", 0));
        }
        if (target != null) {
            ServerPlayNetworking.send(target, new SyncGhostPossessionPayload(false, false, removed.ghostUuid, "", 0));
        }
    }

    private static List<LivingEntity> getNearbyLivingTargets(ServerPlayerEntity source, double radius) {
        Box box = source.getBoundingBox().expand(radius);
        return source.getServerWorld().getEntitiesByClass(LivingEntity.class, box,
                entity -> entity.isAlive() && entity != source);
    }

    private static ServerPlayerEntity getNearestPlayerTarget(ServerPlayerEntity source, double radius) {
        Box box = source.getBoundingBox().expand(radius);
        ServerPlayerEntity nearest = null;
        double bestDistance = Double.MAX_VALUE;
        for (ServerPlayerEntity player : source.getServerWorld().getEntitiesByClass(ServerPlayerEntity.class, box,
                entity -> entity != source && entity.isAlive())) {
            double distance = source.squaredDistanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = player;
            }
        }
        return nearest;
    }

    private static SoundEvent getVanillaGhostSound(String soundId) {
        if (soundId == null || soundId.isBlank()) {
            return null;
        }
        Identifier id = Identifier.tryParse(soundId);
        if (id == null || !Registries.SOUND_EVENT.containsId(id)) {
            return null;
        }
        return Registries.SOUND_EVENT.get(id);
    }

    private static long remaining(long[] ends, int slot, long now) {
        if (slot < 0 || slot >= ends.length) {
            return 0L;
        }
        return Math.max(0L, ends[slot] - now);
    }

    private static String randomName() {
        boolean female = ThreadLocalRandom.current().nextBoolean();
        if (female) {
            return FEMALE_FIRST_NAMES[ThreadLocalRandom.current().nextInt(FEMALE_FIRST_NAMES.length)] + " "
                    + FEMALE_LAST_NAMES[ThreadLocalRandom.current().nextInt(FEMALE_LAST_NAMES.length)];
        }
        return MALE_FIRST_NAMES[ThreadLocalRandom.current().nextInt(MALE_FIRST_NAMES.length)] + " "
                + MALE_LAST_NAMES[ThreadLocalRandom.current().nextInt(MALE_LAST_NAMES.length)];
    }

    private static String storyFromDamage(GhostType type, DamageSource source) {
        String cause = source.getName();
        return switch (type) {
            case DROWNED -> "Утонул(а), когда вода уже не отпустила. Причина смерти: " + cause + ".";
            case ELECTRIC -> "Погиб(ла) от мощного разряда. Причина смерти: " + cause + ".";
            case BURNED -> "Сгорел(а) в огне, оставив после себя только пепел. Причина смерти: " + cause + ".";
            case FALLEN -> "Разбился(лась) после сильного падения. Причина смерти: " + cause + ".";
            case POISONED -> "Умер(ла) от отравы, медленно теряя силы. Причина смерти: " + cause + ".";
            case FROZEN -> "Замерз(ла) насмерть в холоде и одиночестве. Причина смерти: " + cause + ".";
            case SUFFOCATED -> "Задохнулся(лась), оказавшись без воздуха. Причина смерти: " + cause + ".";
            case STARVED -> "Умер(ла) от голода после долгого истощения. Причина смерти: " + cause + ".";
            case WANDERING -> "Смерть была странной и неясной. Причина смерти: " + cause + ".";
        };
    }

    private static String defaultStory(GhostType type) {
        return switch (type) {
            case DROWNED -> "Утонул(а) при невыясненных обстоятельствах. Вода забрала его(её) слишком быстро.";
            case ELECTRIC -> "Погиб(ла) от электричества. После смерти остался только запах озона.";
            case BURNED -> "Сгорел(а) в огне. Никто так и не успел помочь.";
            case FALLEN -> "Разбился(лась) после падения с высоты. Всё закончилось одним ударом.";
            case POISONED -> "Умер(ла) от отравы. Силы уходили медленно и мучительно.";
            case FROZEN -> "Замерз(ла) в одиночестве. Холод оказался сильнее.";
            case SUFFOCATED -> "Задохнулся(лась) без воздуха. Паника была последним ощущением.";
            case STARVED -> "Умер(ла) от голода. Долгое истощение не оставило шансов.";
            case WANDERING -> "Причина смерти скрыта во тьме. Остались только обрывки воспоминаний.";
        };
    }

    private static void spawnBurst(ServerPlayerEntity player, ParticleEffect particle) {
        player.getServerWorld().spawnParticles(particle, player.getX(), player.getBodyY(0.5), player.getZ(), 24, 0.5, 0.5, 0.5, 0.02);
    }

    private static boolean isOnCooldown(GhostProfile profile, int slot) {
        return System.currentTimeMillis() < profile.cooldownEnds()[slot];
    }

    private static void markCooldown(GhostProfile profile, int slot) {
        profile.cooldownEnds()[slot] = System.currentTimeMillis() + COOLDOWN_MS[slot];
    }

    private static final class PossessionState {
        private final UUID ghostUuid;
        private final UUID targetUuid;
        private final long endAtMs;
        private float forward;
        private float sideways;
        private boolean jumping;
        private float yaw;

        private PossessionState(UUID ghostUuid, UUID targetUuid, long endAtMs) {
            this.ghostUuid = ghostUuid;
            this.targetUuid = targetUuid;
            this.endAtMs = endAtMs;
        }
    }
}
