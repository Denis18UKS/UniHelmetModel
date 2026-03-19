package com.z_mods.atm.story;

import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.entities.StorySteveNpcEntity;
import com.z_mods.atm.init.ModEntities;
import com.z_mods.atm.init.ModItems;
import com.z_mods.atm.network.BossFightStatePayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class BossFightRuntime {
    private static final int MAX_STAGES = 6;
    private static final double ARENA_X = 277.88;
    private static final double ARENA_Y = -40.00;
    private static final double ARENA_Z = 2996.45;
    private static final float ARENA_YAW = -452.70f;
    private static final float ARENA_PITCH = 90.00f;
    private static final double SALON_X = 167.41;
    private static final double SALON_Y = -39.00;
    private static final double SALON_Z = 140.62;
    private static final float SALON_YAW = 1062.91f;
    private static final float SALON_PITCH = -11.10f;

    private static ActiveFight active;
    private static boolean initialized = false;

    private BossFightRuntime() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(BossFightRuntime::onTick);
    }

    public static boolean isActive() {
        return active != null;
    }

    public static void start(ServerWorld world, ServerPlayerEntity source) {
        if (world == null || source == null) {
            return;
        }
        List<ServerPlayerEntity> participants = resolveParticipants(world, source);
        if (participants.isEmpty()) {
            return;
        }

        StorySteveNpcEntity fred = findFred(world);
        if (fred == null) {
            source.sendMessage(Text.literal("В§c[Boss] РЎРЅР°С‡Р°Р»Р° Р·Р°СЃРїР°РІРЅРё Fred (entity fred)."));
            return;
        }

        world.setTimeOfDay(18000);

        for (ServerPlayerEntity player : participants) {
            player.teleport(world, ARENA_X, ARENA_Y, ARENA_Z, ARENA_YAW, ARENA_PITCH);
        }

        fred.teleport(ARENA_X, ARENA_Y, ARENA_Z, true);
        fred.setYaw(ARENA_YAW);
        fred.setPitch(ARENA_PITCH);
        fred.setSkinOverride("fred_bruki_akuma");
        setScale(fred, 2.2f);
        var hpAttr = fred.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(320.0);
        }
        fred.setHealth(fred.getMaxHealth());
        fred.setAiDisabled(false);

        spawnSpectators(world);
        setupDialogIntro(world);

        active = new ActiveFight(world.getRegistryKey(), fred.getUuid());
        active.participants.addAll(participants.stream().map(ServerPlayerEntity::getUuid).toList());

        sendBossbar(world, participants, true, 1.0f, 1, MAX_STAGES);
        source.sendMessage(Text.literal("В§a[Boss] Р‘РёС‚РІР° РЅР°С‡Р°Р»Р°СЃСЊ."));
    }

    public static void stop(ServerWorld world, boolean victory) {
        if (active == null) {
            return;
        }
        ServerWorld target = world;
        if (target == null || !target.getRegistryKey().equals(active.worldKey)) {
            if (world != null && world.getServer() != null) {
                target = world.getServer().getWorld(active.worldKey);
            }
        }
        if (target != null) {
            List<ServerPlayerEntity> players = target.getPlayers();
            sendBossbar(target, players, false, 0.0f, 0, MAX_STAGES);
        }
        active = null;
    }

    public static void setBossbarVisible(ServerWorld world, boolean visible) {
        if (world == null) {
            return;
        }
        if (active == null) {
            sendBossbar(world, world.getPlayers(), visible, 0.0f, 0, MAX_STAGES);
            return;
        }
        active.bossbarVisible = visible;
        sendBossbar(world, world.getPlayers(), visible, active.lastProgress, active.stage, MAX_STAGES);
    }

    public static void testBossbar(ServerWorld world) {
        if (world == null) {
            return;
        }
        sendBossbar(world, world.getPlayers(), true, 1.0f, 1, MAX_STAGES);
    }

    private static void onTick(MinecraftServer server) {
        if (active == null) {
            return;
        }
        ServerWorld world = server.getWorld(active.worldKey);
        if (world == null) {
            active = null;
            return;
        }
        StorySteveNpcEntity fred = findFred(world, active.fredId);
        if (fred == null) {
            stop(world, false);
            return;
        }

        long tick = world.getTime();
        List<ServerPlayerEntity> participants = resolveActivePlayers(world, active.participants);
        if (participants.isEmpty()) {
            stop(world, false);
            return;
        }

        updateStage(world, fred, participants);
        if (active == null) {
            return;
        }
        processPendingChats(world, tick);

        if (tick >= active.nextMoveTick) {
            ServerPlayerEntity target = pickTarget(participants, fred.getPos());
            if (target != null) {
                double speed = 0.25 + 0.05 * active.stage;
                fred.getNavigation().startMovingTo(target, speed);
            }
            active.nextMoveTick = tick + 10;
        }

        if (!fred.isTempAnimationActive()) {
            double speedSq = fred.getVelocity().horizontalLengthSquared();
            if (speedSq > 0.06) {
                fred.playTempAnimation("run", 10);
            } else if (speedSq > 0.01) {
                fred.playTempAnimation("test_onlyformulas", 10);
            }
        }

        if (tick >= active.nextItemThrowTick) {
            ServerPlayerEntity target = pickTarget(participants, fred.getPos());
            if (target != null) {
                fred.playTempAnimation("pickup", 12);
                throwItemAt(world, fred, target);
            }
            active.nextItemThrowTick = tick + 40;
        }

        if (tick >= active.nextFireballTick && active.stage >= 3) {
            ServerPlayerEntity target = pickTarget(participants, fred.getPos());
            if (target != null) {
                fred.playTempAnimation("stab", 12);
                shootFireball(world, fred, target);
            }
            active.nextFireballTick = tick + 60;
        }

        if (tick >= active.nextWallTick && active.stage >= 2) {
            buildWall(world, fred.getBlockPos());
            active.nextWallTick = tick + 100;
        }

        if (tick >= active.nextDarknessTick && active.stage >= 4) {
            applyDarkness(world, fred);
            active.nextDarknessTick = tick + 120;
        }

        if (tick >= active.nextSonicTick && active.stage >= 5) {
            sonicBoom(world, fred);
            active.nextSonicTick = tick + 120;
        }
    }

    private static void updateStage(ServerWorld world, StorySteveNpcEntity fred, List<ServerPlayerEntity> participants) {
        float max = fred.getMaxHealth();
        float hp = Math.max(0.0f, fred.getHealth());
        float progress = max <= 0 ? 0.0f : hp / max;
        int stage = 1 + (int) Math.floor((1.0f - progress) * MAX_STAGES);
        stage = Math.min(MAX_STAGES, Math.max(1, stage));

        if (stage != active.stage) {
            active.stage = stage;
            if (stage == 2 && !active.phaseTwoSent) {
                queueChat(world, 0, "РўРёРєРєРё", 0xFFCC66, "Р®РЅРё, Сѓ РіРµСЂРѕРµРІ РІСЃРµРіРґР° РїРѕРґ СЂСѓРєРѕР№ С‚Рѕ, С‡С‚Рѕ РёРј РЅСѓР¶РЅРѕ!");
                queueChat(world, 40, "РџР»Р°РіРі", 0xBBAAFF, "Р¤РёРєСЃвЂ¦ РїСЂРёРіРѕС‚РѕРІСЊСЃСЏ РІР·СЏС‚СЊ С‡С‚Рѕ-С‚РѕвЂ¦ РїРѕС‚СЏР¶РµР»РµРµ.");
                active.phaseTwoSent = true;
            } else if (stage == 3 && !active.phaseThreeSent) {
                giveWeapons(participants);
                queueChat(world, 0, "РўРёРєРєРё", 0xFFCC66, "РћСЃС‚Р°РЅРѕРІРё Р·Р»Рѕ, РєРѕРіРґР° РѕРЅРѕ РІС‹С…РѕРґРёС‚ РёР·-РїРѕРґ РєРѕРЅС‚СЂРѕР»СЏ!");
                queueChat(world, 40, "Р®РЅРё", 0xFFFFFF, "РЎСѓРїРµСЂС€Р°РЅСЃ!");
                stunBoss(fred, 40);
                active.phaseThreeSent = true;
            } else if (stage == 4 && !active.phaseFourSent) {
                queueChat(world, 0, "РџР»Р°РіРі", 0xBBAAFF, "РњРѕР¶РµС€СЊ СЃРјРµР»Рѕ СЂР°Р·РЅРѕСЃРёС‚СЊ РµРіРѕ Р·Р°С‰РёС‚Сѓ. РўРѕР»СЊРєРѕ РЅРµ РїРµСЂРµСѓСЃРµСЂРґСЃС‚РІСѓР№, РєРѕС‚РёРє.");
                queueChat(world, 40, "Р¤РёРєСЃ", 0xFFFFFF, "РљР°С‚Р°РєР»РёР·Рј!");
                heavyStrike(fred);
                active.phaseFourSent = true;
            }
        }

        active.lastProgress = progress;
        if (active.bossbarVisible) {
            sendBossbar(world, participants, true, progress, stage, MAX_STAGES);
        }

        if (hp <= 1.0f && !active.victoryHandled) {
            active.victoryHandled = true;
            handleVictory(world, fred, participants);
        }
    }

    private static void handleVictory(ServerWorld world, StorySteveNpcEntity fred, List<ServerPlayerEntity> participants) {
        fred.setSkinOverride("fred_yizli");
        setScale(fred, 1.0f);
        fred.setAiDisabled(true);

        spawnAkuma(world, fred.getPos());
        sendChat(world, "Р®РЅРё", 0xFFFFFF, "Р›РµС‚Рё, РјР°Р»РµРЅСЊРєР°СЏ Р±Р°Р±РѕС‡РєР°! Р‘РѕР»СЊС€Рµ С‚С‹ РЅРµ Р±СѓРґРµС€СЊ С‚РІРѕСЂРёС‚СЊ Р·Р»Рѕ!");

        for (ServerPlayerEntity player : participants) {
            player.teleport(world, SALON_X, SALON_Y, SALON_Z, SALON_YAW, SALON_PITCH);
        }
        sendBossbar(world, participants, false, 0.0f, 0, MAX_STAGES);
        active = null;
    }

    private static void spawnAkuma(ServerWorld world, Vec3d pos) {
        if (world == null) {
            return;
        }
        Entity akuma = ModEntities.AKYMA.create(world);
        if (akuma == null) {
            return;
        }
        akuma.refreshPositionAndAngles(pos.x, pos.y + 1.0, pos.z, 0.0f, 0.0f);
        world.spawnEntity(akuma);
    }

    private static void setupDialogIntro(ServerWorld world) {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("РўРёРєРєРё", 0xFFCC66,
                "Р®РЅРё, РµСЃР»Рё Р¤СЂРµРґ СЂР°Р·СЂСѓС€РёС‚ С‡С‚Рѕ-С‚Рѕ РІР°Р¶РЅРѕРµ вЂ” СЏ РјРѕРіСѓ РІРµСЂРЅСѓС‚СЊ СЌС‚Рѕ РѕР±СЂР°С‚РЅРѕ.", 0);
        CutsceneDirector.addButton("РўРёРєРєРё", 0xFFCC66, "РќРµ РґР°РІР°Р№ РµРјСѓ РїСЂРµРёРјСѓС‰РµСЃС‚РІР°!");
        CutsceneDirector.addButton("РџР»Р°РіРі", 0xBBAAFF, "Р¤РёРєСЃ, Р»РѕРјР°Р№ РІСЃС‘, С‡С‚Рѕ РјРµС€Р°РµС‚.");
        CutsceneDirector.addButton("РџР»Р°РіРі", 0xBBAAFF, "РЎР»РѕРјР°Р№ РµРіРѕ РѕР±РѕСЂРѕРЅСѓ Рё РїРѕРєР°Р¶Рё, РєС‚Рѕ С‚СѓС‚ РЅР°СЃС‚РѕСЏС‰РёР№ РєРѕС‚!");
        CutsceneDirector.play(world);
    }

    private static void processPendingChats(ServerWorld world, long tick) {
        if (active == null) {
            return;
        }
        if (active.pendingChats.isEmpty()) {
            return;
        }
        List<PendingChat> toSend = new ArrayList<>();
        for (PendingChat pending : active.pendingChats) {
            if (tick >= pending.when) {
                toSend.add(pending);
            }
        }
        if (toSend.isEmpty()) {
            return;
        }
        active.pendingChats.removeAll(toSend);
        for (PendingChat pending : toSend) {
            sendChat(world, pending.speaker, pending.color, pending.message);
        }
    }

    private static void queueChat(ServerWorld world, int delayTicks, String speaker, int color, String message) {
        if (active == null || world == null) {
            return;
        }
        active.pendingChats.add(new PendingChat(world.getTime() + Math.max(0, delayTicks), speaker, color, message));
    }

    private static void sendChat(ServerWorld world, String speaker, int colorHex, String message) {
        Text text = Text.literal("<" + speaker + "> ")
                .styled(style -> style.withColor(colorHex))
                .append(Text.literal(message).formatted(Formatting.WHITE));
        world.getPlayers().forEach(p -> p.sendMessage(text, false));
    }

    private static void giveWeapons(List<ServerPlayerEntity> participants) {
        for (ServerPlayerEntity player : participants) {
            String role = RoleCommand.getPlayerRole(player);
            if (role == null) {
                continue;
            }
            if ("Unikrol".equalsIgnoreCase(role.trim())) {
                player.getInventory().insertStack(new ItemStack(ModItems.YOYO_LADYBAG_ITEM));
            }
            if ("F1xPlay".equalsIgnoreCase(role.trim())) {
                player.getInventory().insertStack(new ItemStack(ModItems.POLE_SUPER_CAT_ITEM));
            }
        }
    }

    private static void stunBoss(StorySteveNpcEntity fred, int ticks) {
        if (fred == null) {
            return;
        }
        fred.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, 10, false, false, true));
        fred.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, ticks, 0, false, false, true));
        fred.playTempAnimation("idle", ticks);
    }

    private static void heavyStrike(StorySteveNpcEntity fred) {
        if (fred == null) {
            return;
        }
        float hp = fred.getHealth();
        fred.setHealth(Math.max(1.0f, hp * 0.55f));
    }

    private static void throwItemAt(ServerWorld world, StorySteveNpcEntity fred, ServerPlayerEntity target) {
        if (world == null || fred == null || target == null) {
            return;
        }
        ItemStack stack = new ItemStack(Items.STONE);
        ItemEntity item = new ItemEntity(world, fred.getX(), fred.getY() + 1.2, fred.getZ(), stack);
        Vec3d dir = target.getPos().add(0, 1.0, 0).subtract(fred.getPos()).normalize();
        item.setVelocity(dir.multiply(0.6));
        world.spawnEntity(item);
    }

    private static void shootFireball(ServerWorld world, StorySteveNpcEntity fred, ServerPlayerEntity target) {
        Vec3d dir = target.getPos().add(0, 1.0, 0).subtract(fred.getPos()).normalize();
        SmallFireballEntity fireball = new SmallFireballEntity(world, fred, dir);
        fireball.refreshPositionAndAngles(fred.getX(), fred.getY() + 1.5, fred.getZ(), fred.getYaw(), fred.getPitch());
        world.spawnEntity(fireball);
    }

    private static void buildWall(ServerWorld world, BlockPos center) {
        if (world == null || center == null) {
            return;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos pos = center.add(dx, dy, 2);
                if (world.isAir(pos)) {
                    world.setBlockState(pos, net.minecraft.block.Blocks.COBBLESTONE.getDefaultState(), 3);
                }
            }
        }
    }

    private static void applyDarkness(ServerWorld world, StorySteveNpcEntity fred) {
        Box box = fred.getBoundingBox().expand(12.0, 6.0, 12.0);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (box.contains(player.getPos())) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 240, 0, false, false, false));
            }
        }
    }

    private static void sonicBoom(ServerWorld world, StorySteveNpcEntity fred) {
        Box box = fred.getBoundingBox().expand(15.0, 20.0, 15.0);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!box.contains(player.getPos())) {
                continue;
            }
            DamageSource source = fred.getDamageSources().sonicBoom(fred);
            player.damage(source, 6.0f);
            Vec3d dir = player.getPos().subtract(fred.getPos()).normalize();
            player.addVelocity(dir.x * 0.6, 0.2, dir.z * 0.6);
        }
    }

    private static void sendBossbar(ServerWorld world,
                                    List<ServerPlayerEntity> players,
                                    boolean visible,
                                    float progress,
                                    int stage,
                                    int stages) {
        BossFightStatePayload payload = new BossFightStatePayload(visible, progress, stage, stages);
        for (ServerPlayerEntity player : players) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static List<ServerPlayerEntity> resolveParticipants(ServerWorld world, ServerPlayerEntity source) {
        List<ServerPlayerEntity> participants = new ArrayList<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            String role = RoleCommand.getPlayerRole(player);
            if (role == null || role.isBlank()) {
                player.sendMessage(Text.literal("В§e[Boss] Р РѕР»СЊ РЅРµ СѓСЃС‚Р°РЅРѕРІР»РµРЅР°. РСЃРїРѕР»СЊР·СѓР№ /role set ..."), false);
                continue;
            }
            if ("Unikrol".equalsIgnoreCase(role.trim()) || "F1xPlay".equalsIgnoreCase(role.trim())) {
                participants.add(player);
            }
        }
        if (participants.isEmpty()) {
            source.sendMessage(Text.literal("В§c[Boss] РќРµС‚ РёРіСЂРѕРєРѕРІ СЃ СЂРѕР»СЏРјРё Unikrol/F1xPlay."));
            return List.of();
        }
        if (participants.size() > 2) {
            participants = participants.subList(0, 2);
        }
        return participants;
    }

    private static List<ServerPlayerEntity> resolveActivePlayers(ServerWorld world, Set<UUID> ids) {
        List<ServerPlayerEntity> result = new ArrayList<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (ids.contains(player.getUuid())) {
                result.add(player);
            }
        }
        if (result.isEmpty()) {
            result.addAll(world.getPlayers());
        }
        if (result.size() > 2) {
            return result.subList(0, 2);
        }
        return result;
    }

    private static ServerPlayerEntity pickTarget(List<ServerPlayerEntity> players, Vec3d pos) {
        ServerPlayerEntity target = null;
        double best = Double.MAX_VALUE;
        for (ServerPlayerEntity player : players) {
            double dist = player.getPos().squaredDistanceTo(pos);
            if (dist < best) {
                best = dist;
                target = player;
            }
        }
        return target;
    }

    private static StorySteveNpcEntity findFred(ServerWorld world) {
        for (Entity entity : world.getEntitiesByType(ModEntities.FRED, e -> true)) {
            if (entity instanceof StorySteveNpcEntity npc) {
                return npc;
            }
        }
        return null;
    }

    private static StorySteveNpcEntity findFred(ServerWorld world, UUID id) {
        if (id == null) {
            return findFred(world);
        }
        Entity entity = world.getEntity(id);
        if (entity instanceof StorySteveNpcEntity npc) {
            return npc;
        }
        return findFred(world);
    }

    private static void spawnSpectators(ServerWorld world) {
        if (world == null) {
            return;
        }
        VillagerEntity villager = EntityType.VILLAGER.create(world);
        if (villager != null) {
            villager.refreshPositionAndAngles(ARENA_X + 6, ARENA_Y, ARENA_Z + 6, 180.0f, 0.0f);
            villager.setAiDisabled(true);
            world.spawnEntity(villager);
        }
        StorySteveNpcEntity rekl = ModEntities.REKLAMSHIK_STEVE.create(world);
        if (rekl != null) {
            rekl.refreshPositionAndAngles(ARENA_X - 6, ARENA_Y, ARENA_Z + 6, 180.0f, 0.0f);
            rekl.setAiDisabled(true);
            rekl.playTempAnimation("reklamzhik_waves", 200000);
            world.spawnEntity(rekl);
        }
    }

    private static void setScale(StorySteveNpcEntity npc, float scale) {
        var attr = npc.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_SCALE);
        if (attr != null) {
            attr.setBaseValue(scale);
        }
    }

    private static final class ActiveFight {
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final UUID fredId;
        private final Set<UUID> participants = new HashSet<>();
        private final List<PendingChat> pendingChats = new ArrayList<>();
        private boolean bossbarVisible = true;
        private int stage = 1;
        private float lastProgress = 1.0f;
        private long nextItemThrowTick = 0L;
        private long nextFireballTick = 0L;
        private long nextWallTick = 0L;
        private long nextDarknessTick = 0L;
        private long nextSonicTick = 0L;
        private long nextMoveTick = 0L;
        private boolean phaseTwoSent = false;
        private boolean phaseThreeSent = false;
        private boolean phaseFourSent = false;
        private boolean victoryHandled = false;

        private ActiveFight(net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey, UUID fredId) {
            this.worldKey = worldKey;
            this.fredId = fredId;
        }
    }

    private record PendingChat(long when, String speaker, int color, String message) {}
}
