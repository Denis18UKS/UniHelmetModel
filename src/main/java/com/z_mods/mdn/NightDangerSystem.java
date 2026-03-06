package com.z_mods.mdn;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class NightDangerSystem {
    private static final Map<UUID, Integer> SLEEP_DEBT = new HashMap<>();
    private static final Map<UUID, Integer> FORCED_NIGHTS = new HashMap<>();
    private static final Map<UUID, Long> LAST_FOOTSTEP_TICK = new HashMap<>();
    private static final Map<UUID, BreakProgress> BREAK_PROGRESS = new HashMap<>();
    private static final Map<UUID, SleepTracker> SLEEP_TRACKERS = new HashMap<>();
    private static final Identifier HEALTH_MOD_ID = Identifier.of(MDNMod.MOD_ID, "night_health");
    private static final Identifier DAMAGE_MOD_ID = Identifier.of(MDNMod.MOD_ID, "night_damage");
    private static final Identifier SPEED_MOD_ID = Identifier.of(MDNMod.MOD_ID, "night_speed");
    private static final Identifier RANGE_MOD_ID = Identifier.of(MDNMod.MOD_ID, "night_range");

    private NightDangerSystem() {
    }

    private record BreakProgress(BlockPos pos, float progress) {
    }

    private static final class SleepTracker {
        long dayIndex;
        boolean sleptSinceDayStart;
        boolean wasSleeping;

        SleepTracker(long dayIndex, boolean sleptSinceDayStart, boolean wasSleeping) {
            this.dayIndex = dayIndex;
            this.sleptSinceDayStart = sleptSinceDayStart;
            this.wasSleeping = wasSleeping;
        }
    }

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(NightDangerSystem::onWorldTick);
    }

    public static int getSleepDebtNights(ServerPlayerEntity player) {
        Integer forced = FORCED_NIGHTS.get(player.getUuid());
        if (forced != null) {
            return Math.max(0, forced);
        }

        Integer tracked = SLEEP_DEBT.get(player.getUuid());
        if (tracked != null) {
            return Math.max(0, tracked);
        }

        int initial = player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST)) / 24000;
        return Math.max(0, initial);
    }

    public static void setForcedNights(ServerPlayerEntity player, int nights) {
        FORCED_NIGHTS.put(player.getUuid(), Math.max(0, nights));
    }

    public static void clearForcedNights(ServerPlayerEntity player) {
        FORCED_NIGHTS.remove(player.getUuid());
    }

    public static boolean hasForcedNights(ServerPlayerEntity player) {
        return FORCED_NIGHTS.containsKey(player.getUuid());
    }

    public static void playFootstepBehind(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d pos = behindPosition(player, 2.5D);
        world.playSound(
                null,
                pos.x,
                pos.y,
                pos.z,
                SoundEvents.ENTITY_ZOMBIE_STEP,
                SoundCategory.HOSTILE,
                0.8F,
                0.8F + world.random.nextFloat() * 0.35F
        );
    }

    public static MobEntity debugSpawn(ServerPlayerEntity player, String type) {
        ServerWorld world = player.getServerWorld();
        EntityType<? extends MobEntity> mobType = switch (type) {
            case "stalker" -> EntityType.ENDERMAN;
            case "hunter" -> EntityType.STRAY;
            case "brute" -> EntityType.WITHER_SKELETON;
            default -> null;
        };

        if (mobType == null) {
            return null;
        }

        MobEntity mob = spawnBehindPlayer(world, player, mobType);
        if (mob instanceof HostileEntity hostile) {
            int nights = Math.max(5, getSleepDebtNights(player));
            applyNightBuff(hostile, world, nights);
        }
        return mob;
    }

    public static int debugRefreshAround(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        int nights = getSleepDebtNights(player);
        int count = 0;
        var box = player.getBoundingBox().expand(48.0D, 24.0D, 48.0D);
        for (HostileEntity hostile : world.getEntitiesByClass(HostileEntity.class, box, HostileEntity::isAlive)) {
            applyNightBuff(hostile, world, nights);
            if (nights >= 30) {
                enableAdvancedHunterBehavior(hostile, world, nights);
            }
            count++;
        }
        return count;
    }

    private static void onWorldTick(ServerWorld world) {
        long time = world.getTime();
        if (time % 5 != 0) {
            return;
        }

        if (world.getRegistryKey() == World.OVERWORLD) {
            updateSleepDebt(world);
        }

        if (!world.isNight()) {
            return;
        }

        if (time % 40 == 0) {
            buffExistingHostiles(world);
        }
        if (time % 10 == 0) {
            forceRelentlessAggro(world);
        }

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }

            int nights = getSleepDebtNights(player);
            float moon = getMoonFactor(world);

            if (time % 20 == 0 && nights >= 5 && world.random.nextFloat() < 0.015F + moon * 0.03F) {
                spawnSpecialEnemy(world, player, nights);
            }

            if (time % 20 == 0 && nights >= 2 && shouldPlayFootstep(player, world, nights, moon)) {
                playFootstepBehind(player);
                LAST_FOOTSTEP_TICK.put(player.getUuid(), world.getTime());
            }
        }
    }

    private static boolean shouldPlayFootstep(ServerPlayerEntity player, ServerWorld world, int nights, float moon) {
        long now = world.getTime();
        long last = LAST_FOOTSTEP_TICK.getOrDefault(player.getUuid(), -10_000L);
        if (now - last < 120) {
            return false;
        }
        float chance = Math.min(0.18F, 0.01F + nights * 0.008F + moon * 0.03F);
        return world.random.nextFloat() < chance;
    }

    private static void updateSleepDebt(ServerWorld world) {
        Set<UUID> online = new HashSet<>();
        long currentDay = world.getTimeOfDay() / 24000L;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }

            UUID id = player.getUuid();
            online.add(id);
            SLEEP_DEBT.putIfAbsent(id, Math.max(0, player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST)) / 24000));

            SleepTracker tracker = SLEEP_TRACKERS.computeIfAbsent(
                    id,
                    k -> new SleepTracker(currentDay, false, player.isSleeping())
            );

            boolean isSleeping = player.isSleeping();
            if (tracker.wasSleeping && !isSleeping) {
                SLEEP_DEBT.put(id, Math.max(0, SLEEP_DEBT.getOrDefault(id, 0) - 1));
                tracker.sleptSinceDayStart = true;
            }
            tracker.wasSleeping = isSleeping;

            if (currentDay > tracker.dayIndex) {
                long dayDiff = currentDay - tracker.dayIndex;
                int debt = SLEEP_DEBT.getOrDefault(id, 0);
                if (!tracker.sleptSinceDayStart) {
                    debt += 1;
                }
                if (dayDiff > 1L) {
                    debt += (int) (dayDiff - 1L);
                }
                SLEEP_DEBT.put(id, Math.max(0, debt));
                tracker.dayIndex = currentDay;
                tracker.sleptSinceDayStart = false;
            }
        }

        SLEEP_DEBT.keySet().removeIf(uuid -> !online.contains(uuid));
        SLEEP_TRACKERS.keySet().removeIf(uuid -> !online.contains(uuid));
        FORCED_NIGHTS.keySet().removeIf(uuid -> !online.contains(uuid));
        LAST_FOOTSTEP_TICK.keySet().removeIf(uuid -> !online.contains(uuid));
    }

    private static void spawnSpecialEnemy(ServerWorld world, ServerPlayerEntity player, int nights) {
        EntityType<? extends MobEntity> type;
        float roll = world.random.nextFloat();
        if (nights >= 10 && roll < 0.25F) {
            type = EntityType.WITHER_SKELETON;
        } else if (nights >= 8 && roll < 0.55F) {
            type = EntityType.ENDERMAN;
        } else if (roll < 0.78F) {
            type = EntityType.STRAY;
        } else {
            type = EntityType.HUSK;
        }

        MobEntity mob = spawnBehindPlayer(world, player, type);
        if (mob instanceof HostileEntity hostile) {
            applyNightBuff(hostile, world, nights);
            player.sendMessage(Text.literal("[MDN] You feel something watching you..."), true);
        }
    }

    private static MobEntity spawnBehindPlayer(ServerWorld world, ServerPlayerEntity player, EntityType<? extends MobEntity> type) {
        Vec3d behind = behindPosition(player, 8.0D + world.random.nextBetween(0, 6));
        int x = (int) Math.floor(behind.x);
        int z = (int) Math.floor(behind.z);
        int y = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos spawnPos = new BlockPos(x, y, z);

        MobEntity mob = type.create(world);
        if (mob == null) {
            return null;
        }

        mob.refreshPositionAndAngles(
                spawnPos.getX() + 0.5D,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F,
                0.0F
        );

        if (!world.isSpaceEmpty(mob)) {
            return null;
        }

        world.spawnEntity(mob);
        return mob;
    }

    private static Vec3d behindPosition(ServerPlayerEntity player, double distance) {
        Vec3d forward = player.getRotationVec(1.0F).normalize();
        Vec3d sideways = new Vec3d(-forward.z, 0.0D, forward.x);
        double sideOffset = (player.getRandom().nextDouble() - 0.5D) * 3.0D;
        return player.getPos()
                .subtract(forward.multiply(distance))
                .add(sideways.multiply(sideOffset))
                .add(0.0D, 0.1D, 0.0D);
    }

    private static int getClosestPlayerNights(ServerWorld world, Entity entity) {
        var closest = world.getClosestPlayer(entity.getX(), entity.getY(), entity.getZ(), 48.0D, p -> !p.isSpectator());
        if (closest instanceof ServerPlayerEntity serverPlayer) {
            return getSleepDebtNights(serverPlayer);
        }
        return 0;
    }

    private static void buffExistingHostiles(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }
            int nights = getSleepDebtNights(player);
            var box = player.getBoundingBox().expand(48.0D, 24.0D, 48.0D);
            for (HostileEntity hostile : world.getEntitiesByClass(HostileEntity.class, box, HostileEntity::isAlive)) {
                applyNightBuff(hostile, world, nights);
                if (nights >= 30) {
                    enableAdvancedHunterBehavior(hostile, world, nights);
                }
            }
        }
    }

    private static void forceRelentlessAggro(ServerWorld world) {
        var insomniacs = world.getPlayers(p -> !p.isSpectator() && getSleepDebtNights(p) >= 30);
        if (insomniacs.isEmpty()) {
            return;
        }

        for (ServerPlayerEntity player : insomniacs) {
            var box = player.getBoundingBox().expand(96.0D, 32.0D, 96.0D);
            for (HostileEntity hostile : world.getEntitiesByClass(HostileEntity.class, box, HostileEntity::isAlive)) {
                hostile.setTarget(player);
            }
        }
    }

    private static void applyNightBuff(HostileEntity hostile, ServerWorld world, int nights) {
        float moon = getMoonFactor(world);
        double healthBonus = Math.min(1.40D, nights * 0.035D + moon * 0.25D);
        double damageBonus = Math.min(1.10D, nights * 0.03D + moon * 0.20D);
        double speedBonus = Math.min(0.38D, nights * 0.009D + moon * 0.06D);
        double rangeBonus = Math.min(0.70D, nights * 0.015D + moon * 0.12D);

        replaceModifier(hostile.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), HEALTH_MOD_ID, healthBonus);
        replaceModifier(hostile.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE), DAMAGE_MOD_ID, damageBonus);
        replaceModifier(hostile.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED), SPEED_MOD_ID, speedBonus);
        replaceModifier(hostile.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE), RANGE_MOD_ID, rangeBonus);
    }

    private static float getMoonFactor(ServerWorld world) {
        return Math.max(0.0F, Math.min(1.0F, world.getMoonSize()));
    }

    private static void replaceModifier(EntityAttributeInstance attribute, Identifier id, double value) {
        if (attribute == null) {
            return;
        }
        attribute.removeModifier(id);
        if (value > 0.001D) {
            attribute.addPersistentModifier(new EntityAttributeModifier(id, value, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void enableAdvancedHunterBehavior(HostileEntity hostile, ServerWorld world, int nights) {
        if (hostile instanceof ZombieEntity zombie) {
            zombie.setCanBreakDoors(true);
        }

        if (!(hostile.getTarget() instanceof PlayerEntity)) {
            clearBreakProgress(hostile, world);
            return;
        }
        progressBreakObstacleTowardsTarget(hostile, world, nights);
    }

    private static void progressBreakObstacleTowardsTarget(HostileEntity hostile, ServerWorld world, int nights) {
        Entity target = hostile.getTarget();
        if (!(target instanceof PlayerEntity player)) {
            clearBreakProgress(hostile, world);
            return;
        }

        Vec3d direction = player.getPos().subtract(hostile.getPos());
        if (direction.lengthSquared() < 1.0E-4) {
            clearBreakProgress(hostile, world);
            return;
        }
        Vec3d normalized = direction.normalize();
        BlockPos targetPos = pickObstacleBlock(hostile, world, normalized);
        if (targetPos == null) {
            clearBreakProgress(hostile, world);
            return;
        }

        BreakProgress state = BREAK_PROGRESS.get(hostile.getUuid());
        if (state == null || !state.pos().equals(targetPos)) {
            if (state != null) {
                world.setBlockBreakingInfo(hostile.getId(), state.pos(), -1);
            }
            state = new BreakProgress(targetPos, 0.0F);
        }

        BlockState blockState = world.getBlockState(targetPos);
        float hardness = blockState.getHardness(world, targetPos);
        if (!isBreakableObstacle(blockState, hardness)) {
            clearBreakProgress(hostile, world);
            return;
        }

        float speed = 0.06F + Math.min(0.20F, nights * 0.004F);
        float delta = speed / Math.max(0.2F, hardness);
        float nextProgress = Math.min(1.2F, state.progress() + delta);
        int stage = Math.min(9, (int) (nextProgress * 10.0F));
        world.setBlockBreakingInfo(hostile.getId(), targetPos, stage);

        if (nextProgress >= 1.0F) {
            world.setBlockBreakingInfo(hostile.getId(), targetPos, -1);
            world.breakBlock(targetPos, false, hostile);
            world.playSound(null, targetPos, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.HOSTILE, 0.6F, 0.9F + world.random.nextFloat() * 0.25F);
            BREAK_PROGRESS.remove(hostile.getUuid());
            return;
        }

        BREAK_PROGRESS.put(hostile.getUuid(), new BreakProgress(targetPos, nextProgress));
    }

    private static BlockPos pickObstacleBlock(HostileEntity hostile, ServerWorld world, Vec3d normalizedDirection) {
        double x = hostile.getX() + normalizedDirection.x * 1.2D;
        double z = hostile.getZ() + normalizedDirection.z * 1.2D;
        BlockPos chest = BlockPos.ofFloored(x, hostile.getY() + 1.1D, z);
        BlockPos head = BlockPos.ofFloored(x, hostile.getY() + 1.8D, z);
        BlockPos feet = BlockPos.ofFloored(x, hostile.getY() + 0.2D, z);

        if (isBreakableObstacle(world.getBlockState(chest), world.getBlockState(chest).getHardness(world, chest))) {
            return chest;
        }
        if (isBreakableObstacle(world.getBlockState(head), world.getBlockState(head).getHardness(world, head))) {
            return head;
        }
        if (isBreakableObstacle(world.getBlockState(feet), world.getBlockState(feet).getHardness(world, feet))) {
            return feet;
        }
        return null;
    }

    private static boolean isBreakableObstacle(BlockState state, float hardness) {
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        return hardness >= 0.0F && hardness <= 2.2F && !state.hasBlockEntity();
    }

    private static void clearBreakProgress(HostileEntity hostile, ServerWorld world) {
        BreakProgress old = BREAK_PROGRESS.remove(hostile.getUuid());
        if (old != null) {
            world.setBlockBreakingInfo(hostile.getId(), old.pos(), -1);
        }
    }
}
