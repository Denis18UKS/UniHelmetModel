package com.z_mods.atm.story;

import com.z_mods.atm.command.RoleCommand;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VillageSalonStoryController {
    private static boolean initialized = false;

    private static Stage stage = Stage.IDLE;
    private static long scheduledTick = -1L;
    private static final Set<UUID> chairPlayers = new HashSet<>();
    private static boolean noReplyDetectionEnabled = true;
    private static UUID fredApprovedPlayer = null;

    private static final String TRIGGER_ADMAN_APPROACH = "chapter1_adman_approach";
    private static final String TRIGGER_RESIDENT_APPROACH = "chapter1_resident_approach";
    private static final String TRIGGER_FRED_APPROACH = "chapter1_fred_approach";
    private static final String TRIGGER_CHAIR_ONE = "chair_uni";
    private static final String TRIGGER_CHAIR_TWO = "chair_fix";

    private VillageSalonStoryController() {
    }

    public enum Stage {
        IDLE,
        WAITING_ADMAN_AUTO,
        WAITING_ADMAN_APPROACH,
        WAITING_RESIDENT,
        WAITING_FRED,
        WAITING_FRED_REPLY,
        WAITING_CHAIRS,
        COMPLETE
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(VillageSalonStoryController::tick);
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (stage == Stage.WAITING_FRED_REPLY && "РґР°".equalsIgnoreCase(message.getContent().getString().trim())) {
                sender.getServer().execute(() -> onFredAccepted(sender.getServerWorld()));
            }
            return true;
        });
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (stage != Stage.WAITING_FRED_REPLY) {
                return true;
            }
            String text = message.getContent().getString().trim().toLowerCase();
            sender.getServer().execute(() -> handleFredReply(sender, text));
            return true;
        });
    }

    public static void onStartPressed(ServerWorld world) {
        stage = Stage.WAITING_ADMAN_AUTO;
        scheduledTick = world.getTime() + 400L;
        chairPlayers.clear();
        fredApprovedPlayer = null;
        StoryUtils.setTime(world, 12000L);
    }

    public static void setNoReplyDetectionEnabled(boolean enabled) {
        noReplyDetectionEnabled = enabled;
    }

    public static boolean isNoReplyDetectionEnabled() {
        return noReplyDetectionEnabled;
    }

    public static boolean isTriggerAllowed(String triggerName) {
        String normalized = StoryTrigger.normalize(triggerName);
        return switch (normalized) {
            case TRIGGER_ADMAN_APPROACH -> stage == Stage.WAITING_ADMAN_APPROACH;
            case TRIGGER_RESIDENT_APPROACH -> stage == Stage.WAITING_RESIDENT;
            case TRIGGER_FRED_APPROACH -> stage == Stage.WAITING_FRED;
            case TRIGGER_CHAIR_ONE, TRIGGER_CHAIR_TWO -> stage == Stage.WAITING_CHAIRS;
            default -> true;
        };
    }

    private static void handleFredReply(ServerPlayerEntity sender, String text) {
        if (stage != Stage.WAITING_FRED_REPLY || text == null || text.isBlank()) {
            return;
        }
        String normalized = text.trim().toLowerCase();
        if (isNo(normalized) || "\u043d\u0435\u0442".equals(normalized)) {
            if (noReplyDetectionEnabled) {
                StoryUtils.broadcast(sender.getServerWorld(), "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўРµР±СЏ Рё РЅРµ СЃРїСЂР°С€РёРІР°Р»Рё");
            }
            return;
        }
        if (!(isYes(normalized) || "\u0434\u0430".equals(normalized))) {
            return;
        }
        String role = RoleCommand.getPlayerRole(sender);
        if (!isUnikrolRole(role)) {
            StoryUtils.broadcast(sender.getServerWorld(), "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РћС‚РІРµС‚ \"РґР°\" РјРѕР¶РµС‚ РґР°С‚СЊ С‚РѕР»СЊРєРѕ Р®РЅРё");
            return;
        }
        fredApprovedPlayer = sender.getUuid();
        onFredAccepted(sender.getServerWorld());
    }

    private static boolean isYes(String text) {
        return "РґР°".equals(text) || "yes".equals(text);
    }

    private static boolean isNo(String text) {
        return "РЅРµС‚".equals(text) || "no".equals(text);
    }

    private static boolean isUnikrolRole(String role) {
        if (role == null) {
            return false;
        }
        String normalized = role.trim();
        return "Unikrol".equalsIgnoreCase(normalized) || "unikrol".equalsIgnoreCase(normalized);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null || stage == Stage.IDLE || CutsceneDirector.isPlaying()) {
            return;
        }

        if (world.getTime() % 100L == 0L && stage != Stage.COMPLETE) {
            playVillageAmbience(world);
        }

        switch (stage) {
            case WAITING_ADMAN_AUTO -> {
                if (world.getTime() >= scheduledTick) {
                    loadAdmanShout();
                    CutsceneDirector.play(world);
                    stage = Stage.WAITING_ADMAN_APPROACH;
                }
            }
            case WAITING_ADMAN_APPROACH -> {
                if (anyPlayerInside(world, TRIGGER_ADMAN_APPROACH)) {
                    loadAdmanApproach();
                    CutsceneDirector.play(world);
                    stage = Stage.WAITING_RESIDENT;
                }
            }
            case WAITING_RESIDENT -> {
                if (anyPlayerInside(world, TRIGGER_RESIDENT_APPROACH)) {
                    loadResidentTalk();
                    CutsceneDirector.play(world);
                    stage = Stage.WAITING_FRED;
                }
            }
            case WAITING_FRED -> {
                if (anyPlayerInside(world, TRIGGER_FRED_APPROACH)) {
                    loadFredTalk();
                    CutsceneDirector.play(world);
                    stage = Stage.WAITING_FRED_REPLY;
                }
            }
            case WAITING_CHAIRS -> tickChairs(world);
            default -> {
            }
        }
    }

    private static void onFredAccepted(ServerWorld world) {
        if (stage != Stage.WAITING_FRED_REPLY) {
            return;
        }
        if (fredApprovedPlayer == null) {
            return;
        }
        fredApprovedPlayer = null;
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўРѕРіРґР°, РїСЂРѕС€Сѓ вЂ” РїСЂРёСЃР°Р¶РёРІР°Р№С‚РµСЃСЊ РІ РєСЂРµСЃР»Р°.", 0);
        CutsceneDirector.addAuto("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўР°Рє СѓР¶ Рё Р±С‹С‚СЊвЂ¦", 40);
        CutsceneDirector.addAuto("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РџРµСЂРІР°СЏ РїСЂРёС‡С‘СЃРєР° вЂ” РІ РїРѕРґР°СЂРѕРє.", 40);
        CutsceneDirector.play(world);
        stage = Stage.WAITING_CHAIRS;
    }

    private static void tickChairs(ServerWorld world) {
        StoryTrigger chairOne = StoryTriggerState.get(world).get(TRIGGER_CHAIR_ONE);
        StoryTrigger chairTwo = StoryTriggerState.get(world).get(TRIGGER_CHAIR_TWO);
        if (chairOne == null && chairTwo == null) {
            return;
        }

        int seated = 0;
        for (ServerPlayerEntity player : world.getPlayers()) {
            boolean inChairOne = chairOne != null && chairOne.contains(player.getPos());
            boolean inChairTwo = chairTwo != null && chairTwo.contains(player.getPos());
            if (!inChairOne && !inChairTwo) {
                continue;
            }
            seated++;
            if (chairPlayers.add(player.getUuid())) {
                world.spawnParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.2, player.getZ(), 32, 0.35, 0.6, 0.35, 0.02);
                player.giveItemStack(new ItemStack(Items.SHEARS));
            }
        }

        if (seated > 0 && world.getTime() % 40L == 0L) {
            StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РќР°С‡РёРЅР°РµРј РјР°РіРёС‡РµСЃРєСѓСЋ СѓРєР»Р°РґРєСѓ...");
            BlockPos soundPos = world.getPlayers().isEmpty() ? BlockPos.ORIGIN : world.getPlayers().get(0).getBlockPos();
            world.playSound(null, soundPos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.7F, 1.2F);
        }

        if (chairOne != null) {
            spawnChairParticles(world, chairOne);
        }
        if (chairTwo != null) {
            spawnChairParticles(world, chairTwo);
        }

        int requiredSeats = Math.min(2, world.getPlayers().size());
        if (requiredSeats > 0 && seated >= requiredSeats) {
            stage = Stage.COMPLETE;
        }
    }

    private static void spawnChairParticles(ServerWorld world, StoryTrigger chair) {
        Box box = chair.box();
        world.spawnParticles(ParticleTypes.PORTAL, box.getCenter().x, box.maxY - 0.2, box.getCenter().z, 6, 0.25, 0.45, 0.25, 0.01);
    }

    private static boolean anyPlayerInside(ServerWorld world, String triggerName) {
        StoryTrigger trigger = StoryTriggerState.get(world).get(triggerName);
        if (trigger == null) {
            return false;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (trigger.contains(player.getPos())) {
                return true;
            }
        }
        return false;
    }

    private static void playVillageAmbience(ServerWorld world) {
        for (PlayerEntity player : world.getPlayers()) {
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundCategory.AMBIENT, 0.45F, 1.0F);
        }
    }

    private static void loadAdmanShout() {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "Р’РЅРёРјР°РЅРёРµ-РІРЅРёРјР°РЅРёРµ!", 0);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РЎР°РјС‹Р№ РєСЂСѓС‚РѕР№ СЃР°Р»РѕРЅ РєСЂР°СЃРѕС‚С‹ РІ СЌС‚РѕР№ РґРµСЂРµРІРЅРµ РїСЂРёРіР»Р°С€Р°РµС‚ РЅРѕРІС‹С… РєР»РёРµРЅС‚РѕРІ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РџСЂРёС‡С‘СЃРєРё, РєРѕС‚РѕСЂС‹Рµ РјРµРЅСЏСЋС‚ РЅРµ С‚РѕР»СЊРєРѕ РІРЅРµС€РЅРѕСЃС‚СЊ, РЅРѕ Рё СЃСѓРґСЊР±Сѓ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РўРѕР»СЊРєРѕ СЃРµРіРѕРґРЅСЏ, С‚РѕР»СЊРєРѕ СЃРµР№С‡Р°СЃ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РСЃРїС‹С‚Р°Р№С‚Рµ РЅР° СЃРµР±Рµ РјР°РіРёС‡РµСЃРєСѓСЋ СѓРєР»Р°РґРєСѓ РѕС‚ РјР°СЃС‚РµСЂР° Р¤СЂРµРґР°!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РџРµСЂРІС‹Рµ РјРѕРґРµР»Рё вЂ” Р±РµСЃРїР»Р°С‚РЅРѕ!", 50);
        CutsceneDirector.addAuto("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РР·РјРµРЅРёС‚Рµ СЃРІРѕСЋ Р¶РёР·РЅСЊвЂ¦ СЃ РіРѕР»РѕРІС‹!", 50);
    }

    private static void loadAdmanApproach() {
        CutsceneDirector.clear();
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "Р”РѕР±СЂС‹Р№ РґРµРЅСЊ!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РџСЂРёРіР»Р°С€Р°РµРј РІР°СЃ РїРѕСЃРµС‚РёС‚СЊ СЃР°Р»РѕРЅ РєСЂР°СЃРѕС‚С‹ \"РЁС‚СЂРёС…\"!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РњР°РіРёСЏ, СЃС‚РёР»СЊ Рё РёР·РјРµРЅРµРЅРёСЏ вЂ” РІСЃС‘ РІ РѕРґРЅРѕРј С„Р»Р°РєРѕРЅРµ!");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "Р’РѕС‚, РґРµСЂР¶РёС‚Рµ вЂ” С„Р»Р°РµСЂ СЃ РјР°СЂС€СЂСѓС‚РѕРј.");
        CutsceneDirector.addButton("Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РўРѕР»СЊРєРѕ РЅРµ Р·Р°Р±Р»СѓРґРёС‚РµСЃСЊ!");
    }

    private static void loadResidentTalk() {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "Р”РѕР±СЂС‹Р№ РґРµРЅСЊ. Р’С‹ С‚СѓС‚ РЅРѕРІРµРЅСЊРєРёРµ?", 0);
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РќРµ РІРёРґРµР» РІР°СЃ СЂР°РЅСЊС€РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РќРѕ РІС‹ РІС‹РіР»СЏРґРёС‚Рµ РєР°Рє Р»СЋРґРё, РєРѕС‚РѕСЂС‹Рј РјРѕР¶РЅРѕ РґРѕРІРµСЂРёС‚СЊСЃСЏ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РўР°Рє РІРѕС‚, СЃР»СѓС€Р°Р№С‚РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РЎ С‚РµС… РїРѕСЂ РєР°Рє РІ РЅР°С€РµР№ РґРµСЂРµРІРЅРµ РїРѕСЏРІРёР»СЃСЏ Р¤СЂРµРґ СЃРѕ СЃРІРѕРёРј СЃР°Р»РѕРЅРѕРј вЂ” РІСЃРµ РјС‹ СЃС‚Р°Р»Рё РІС‹РіР»СЏРґРµС‚СЊ С€РёРєР°СЂРЅРѕ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РљР°Рє Р±СѓРґС‚Рѕ СЃРѕС€Р»Рё СЃ РѕР±Р»РѕР¶РєРё РјРѕРґРЅС‹С… Р¶СѓСЂРЅР°Р»РѕРІ!");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РќРѕ РїРѕС‚РѕРј РЅР°С‡Р°Р»РѕСЃСЊ СЃС‚СЂР°РЅРЅРѕРµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РљР°Р¶РґС‹Р№ РґРµРЅСЊ СЃС‚Р°Р» РєР°Рє РїРѕРґ РєРѕРїРёСЂРєСѓ. Р’СЃС‘ РїРѕРІС‚РѕСЂСЏРµС‚СЃСЏ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РЇ РЅРµ РїРѕРјРЅСЋ, С‡С‚Рѕ РґРµР»Р°Р» РІС‡РµСЂР°.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "Р Р±С‹Р»Рѕ Р»Рё \"РІС‡РµСЂР°\" РІРѕРѕР±С‰РµвЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РњС‹ СЃР»РѕРІРЅРѕ Р·Р°РїРµСЂС‚С‹ РІ Р»РѕРІСѓС€РєРµ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "Р•СЃР»Рё РІС‹ РґРµР№СЃС‚РІРёС‚РµР»СЊРЅРѕ РЅРµ РѕС‚СЃСЋРґР° вЂ” РјРѕР¶РµС‚, РІС‹ СЃРјРѕР¶РµС‚Рµ РЅР°Рј РїРѕРјРѕС‡СЊ.");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РџРѕР¶Р°Р»СѓР№СЃС‚Р°вЂ¦");
        CutsceneDirector.addButton("Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT, "РџСЂРѕСЃС‚Рѕ СЃС…РѕРґРёС‚Рµ С‚СѓРґР°. РџРѕСЃРјРѕС‚СЂРёС‚Рµ, С‡С‚Рѕ СЌС‚Рѕ Р·Р° Р¤СЂРµРґ С‚Р°РєРѕР№.");
    }

    private static void loadFredTalk() {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Рћ, Р° РІРѕС‚ Рё РЅРѕРІС‹Рµ РєР»РёРµРЅС‚С‹!", 0);
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РљР°РєРёРµвЂ¦ РёРЅС‚РµСЂРµСЃРЅС‹Рµ РіРѕР»РѕРІС‹ РїРѕР¶Р°Р»РѕРІР°Р»Рё РІ РјРѕР№ РѕР±РёС‚РµР»СЊ СЃС‚РёР»СЏ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РќРµСѓР¶РµР»Рё РїРѕ РѕР±СЉСЏРІР»РµРЅРёСЋ?");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р’С‹ Р¶Рµ РїРѕРЅРёРјР°РµС‚Рµ, Рє РєРѕРјСѓ РїСЂРёС€Р»Рё?");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЇ вЂ” Р¤СЂРµРґ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЎС‚РёР»РёСЃС‚, РјР°Рі РёвЂ¦");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РќРµРјРЅРѕРіРѕ РјР°РЅРёРїСѓР»СЏС‚РѕСЂ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЇ С‚РѕС‚ СЃР°РјС‹Р№ С‡РµР»РѕРІРµРє, РєРѕС‚РѕСЂС‹Р№ РјРѕР¶РµС‚ РїСЂРµРІСЂР°С‚РёС‚СЊ Р»СЋР±РѕР№ РїСѓС‡РѕРє РЅР° РІР°С€РµР№ РіРѕР»РѕРІРµвЂ¦");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р’ РЅР°СЃС‚РѕСЏС‰СѓСЋ Р»РµРіРµРЅРґСѓ!");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РћС…, Р±Р°С‚СЋС€РєРё!");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўРѕ, С‡С‚Рѕ Сѓ РІР°СЃ СЃРµР№С‡Р°СЃ РЅР° РіРѕР»РѕРІРµ вЂ” СЌС‚Рѕ РїСЂРµСЃС‚СѓРїР»РµРЅРёРµ РїСЂРѕС‚РёРІ РјРѕРґС‹!");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РќРѕ РЅРµ РїРµСЂРµР¶РёРІР°Р№С‚Рµ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р—РґРµСЃСЊ РЅРёРєС‚Рѕ РЅРµ РѕСЃС‚Р°С‘С‚СЃСЏ РїСЂРµР¶РЅРёРј.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р¤СЂРµРґ РµС‰С‘ РЅРёРєРѕРіРѕ РЅРµ РѕС‚РїСѓСЃРєР°Р»вЂ¦ РЅРµРґРѕРІРѕР»СЊРЅС‹Рј.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЎРµРіРѕРґРЅСЏ РІР°Рј РїРѕРІРµР·Р»Рѕ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЎС‡РёС‚Р°Р№С‚Рµ, С‡С‚Рѕ СЌС‚Рѕ РІР°С€ СЃР°РјС‹Р№ СЃС‡Р°СЃС‚Р»РёРІС‹Р№ РґРµРЅСЊ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЇ РґР°СЋ РІР°Рј РїСЂРёС‡С‘СЃРєРё.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РЎ РЅРµР±РѕР»СЊС€РёРјРёвЂ¦ РѕСЃРѕР±РµРЅРЅРѕСЃС‚СЏРјРё.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РќРѕ СЃ РѕРґРЅРёРј СѓСЃР»РѕРІРёРµРј, РІРµРґСЊ РЅРёС‡РµРіРѕ РЅРµ РІРѕР·РЅРёРєР°РµС‚ РїСЂРѕСЃС‚Рѕ С‚Р°Рє.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р’Р°Рј РїСЂРёРґС‘С‚СЃСЏ РІС‹РїРѕР»РЅРёС‚СЊ РїР°СЂРѕС‡РєСѓ РјР°Р»РµРЅСЊРєРёС… РїРѕСЂСѓС‡РµРЅРёР№вЂ¦");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р’ С‚РµС… РјРµСЃС‚Р°С…, РіРґРµ РІСЃС‘ РїСЂРѕРёСЃС…РѕРґРёС‚ РїРѕ РјРѕРёРј РїСЂР°РІРёР»Р°Рј.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р РґРѕР±С‹С‚СЊ РґР»СЏ РјРµРЅСЏ РєРѕРµ-РєР°РєРёРµ СЂРµРґРєРёРµ РјР°С‚РµСЂРёР°Р»С‹.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўРѕР»СЊРєРѕ РЅРµ Р·Р°РґР°РІР°Р№С‚Рµ Р»РёС€РЅРёС… РІРѕРїСЂРѕСЃРѕРІ.");
        CutsceneDirector.addButton("Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "РўР°Рє С‡С‚Рѕ, РІС‹ СЃРѕРіР»Р°СЃРЅС‹?");
    }
}
