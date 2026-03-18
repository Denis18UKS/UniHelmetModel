package com.dvsh_mods.uni_workwear_models.ring;

import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
import com.dvsh_mods.uni_workwear_models.network.RingCourseStatePayload;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportRuntime;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import net.minecraft.particle.DustParticleEffect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class GertyRingCourseManager {
    private static final int TOTAL_RINGS = 15;
    private static final int PARTICLE_TICK_STEP = 4;
    private static final int RING_PARTICLE_POINTS = 24;
    private static final double RESET_MAX_DIST = 8.0;
    private static final double RESET_HEIGHT = 6.0;
    private static final double TP_X = 167.41D;
    private static final double TP_Y = -39.00D;
    private static final double TP_Z = 140.62D;
    private static final float TP_YAW = 1062.91F;
    private static final float TP_PITCH = -11.10F;

    private static final List<RingPoint> RINGS = buildCourse();
    private static final List<String> HOSTILE_IDS = List.of(
            "bradsmobs:meatball",
            "bradsmobs:eyeball",
            "bradsmobs:eye_beast",
            "bradsmobs:eye_bat",
            "bradsmobs:imp"
    );

    private static boolean active = false;
    private static boolean initialized = false;
    private static int particleTicker = 0;
    private static final Map<UUID, Integer> progress = new HashMap<>();
    private static final Map<UUID, Vec3d> checkpoints = new HashMap<>();
    private static final Map<UUID, Integer> lastSent = new HashMap<>();
    private static final Set<String> spawnedAtMilestones = new HashSet<>();

    private GertyRingCourseManager() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(GertyRingCourseManager::onTick);
    }

    public static void setActive(MinecraftServer server, boolean enabled) {
        active = enabled;
        progress.clear();
        checkpoints.clear();
        lastSent.clear();
        spawnedAtMilestones.clear();
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (enabled) {
                ensureParticipant(player);
                syncState(player, 0);
            } else {
                player.removeCommandTag("uni_ring_course");
                player.removeCommandTag("uni_force_flight");
                if (!player.isCreative() && !player.isSpectator() && !player.getCommandTags().contains("uni_force_flight")) {
                    player.getAbilities().allowFlying = false;
                    player.getAbilities().flying = false;
                    player.sendAbilitiesUpdate();
                }
                syncState(player, -1);
            }
        }
    }

    public static boolean isActive() {
        return active;
    }

    private static void onTick(MinecraftServer server) {
        if (server == null) return;
        if (active) {
            particleTicker++;
            if (particleTicker >= PARTICLE_TICK_STEP) {
                particleTicker = 0;
                ServerWorld world = server.getOverworld();
                if (world != null) {
                    spawnParticles(world);
                }
            }
            ServerWorld world = server.getOverworld();
            if (world != null) {
                tickPlayers(world);
            }
        }
    }

    private static void tickPlayers(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!isRoleAllowed(player)) {
                continue;
            }
            ensureParticipant(player);
            int idx = progress.getOrDefault(player.getUuid(), 0);
            if (idx >= TOTAL_RINGS) {
                continue;
            }
            RingPoint ring = RINGS.get(idx);
            Vec3d pos = player.getPos();
            double dist = pos.distanceTo(ring.pos());
            if (dist <= ring.radius()) {
                idx++;
                progress.put(player.getUuid(), idx);
                checkpoints.put(player.getUuid(), ring.pos());
                syncState(player, idx);
                if (idx == TOTAL_RINGS) {
                    finishPlayer(player);
                    continue;
                }
                if (idx == 3 || idx == 6 || idx == 9 || idx == 12) {
                    spawnHostiles(world, ring.pos(), player.getUuid(), idx);
                }
                continue;
            }

            if (pos.getY() > ring.pos().y + RESET_HEIGHT || pos.getY() < ring.pos().y - RESET_HEIGHT || dist > RESET_MAX_DIST) {
                resetPlayer(player);
            }
        }
    }

    private static void ensureParticipant(ServerPlayerEntity player) {
        player.addCommandTag("uni_ring_course");
        player.addCommandTag("uni_force_flight");
        if (!player.getAbilities().allowFlying || !player.getAbilities().flying) {
            player.getAbilities().allowFlying = true;
            player.getAbilities().flying = true;
            player.sendAbilitiesUpdate();
            player.addVelocity(0, 0.6, 0);
        }
        progress.putIfAbsent(player.getUuid(), 0);
        checkpoints.putIfAbsent(player.getUuid(), RINGS.getFirst().pos());
    }

    private static void resetPlayer(ServerPlayerEntity player) {
        Vec3d checkpoint = checkpoints.getOrDefault(player.getUuid(), RINGS.getFirst().pos());
        player.teleport(player.getServerWorld(), checkpoint.x, checkpoint.y, checkpoint.z, player.getYaw(), player.getPitch());
        player.setVelocity(0, 0, 0);
        player.velocityModified = true;
    }

    private static void finishPlayer(ServerPlayerEntity player) {
        player.removeCommandTag("uni_ring_course");
        player.removeCommandTag("uni_force_flight");
        if (!player.isCreative() && !player.isSpectator() && !player.getCommandTags().contains("uni_force_flight")) {
            player.getAbilities().allowFlying = false;
            player.getAbilities().flying = false;
            player.sendAbilitiesUpdate();
        }
        StoryTeleportRuntime.startWithFadeForPlayer(player, TP_X, TP_Y, TP_Z, TP_YAW, TP_PITCH);
        syncState(player, -1);
    }

    private static void syncState(ServerPlayerEntity player, int current) {
        int value = current < 0 ? -1 : current;
        Integer last = lastSent.get(player.getUuid());
        if (last != null && last == value) {
            return;
        }
        lastSent.put(player.getUuid(), value);
        if (ServerPlayNetworking.canSend(player, RingCourseStatePayload.ID)) {
            ServerPlayNetworking.send(player, new RingCourseStatePayload(value >= 0, Math.max(0, value), TOTAL_RINGS));
        }
    }

    private static boolean isRoleAllowed(ServerPlayerEntity player) {
        String role = RoleCommand.getPlayerRole(player);
        if (role == null) {
            return false;
        }
        return "Unikrol".equalsIgnoreCase(role) || "F1xPlay".equalsIgnoreCase(role);
    }

    private static void spawnParticles(ServerWorld world) {
        DustParticleEffect ring = new DustParticleEffect(new Vector3f(1.0f, 0.15f, 0.15f), 1.6f);
        for (RingPoint point : RINGS) {
            for (int i = 0; i < RING_PARTICLE_POINTS; i++) {
                double angle = (Math.PI * 2.0 * i) / RING_PARTICLE_POINTS;
                double x = point.pos().x + Math.cos(angle) * point.radius();
                double y = point.pos().y;
                double z = point.pos().z + Math.sin(angle) * point.radius();
                world.spawnParticles(ring, x, y, z, 1, 0, 0, 0, 0);
            }
        }
    }

    private static void spawnHostiles(ServerWorld world, Vec3d origin, UUID playerId, int ringIndex) {
        String key = playerId + ":" + ringIndex;
        if (!spawnedAtMilestones.add(key)) {
            return;
        }
        for (String id : HOSTILE_IDS) {
            Identifier ident = Identifier.tryParse(id);
            if (ident == null) continue;
            var typeOpt = Registries.ENTITY_TYPE.getOrEmpty(ident);
            if (typeOpt.isEmpty()) continue;
            EntityType<?> type = typeOpt.get();
            if (!(type.create(world) instanceof MobEntity mob)) {
                continue;
            }
            mob.refreshPositionAndAngles(origin.x, origin.y + 1.5, origin.z, world.getRandom().nextFloat() * 360f, 0f);
            world.spawnEntity(mob);
        }
    }

    private static List<RingPoint> buildCourse() {
        List<RingPoint> points = new ArrayList<>();
        double x = 167.41;
        double z = 140.62;
        double y = 5.0;
        for (int i = 0; i < TOTAL_RINGS; i++) {
            double dx = (i % 2 == 0) ? 6.0 : -4.0;
            double dz = (i % 3 == 0) ? 8.0 : 5.0;
            double dy = (i % 4 == 0) ? 3.0 : (i % 2 == 0 ? -2.0 : 2.5);
            x += dx;
            z += dz;
            y = Math.max(2.0, y + dy);
            double radius = (i % 2 == 0) ? 2.6 : 1.6;
            points.add(new RingPoint(new Vec3d(x, y, z), radius));
        }
        return points;
    }

    private record RingPoint(Vec3d pos, double radius) {}
}
