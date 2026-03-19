package com.z_mods.atm.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class StoryManager {

    private static StoryStage currentStage = StoryStage.NONE;
    private static int stageTimer = 0;
    private static boolean stageInitialized = false;

    private static final Map<UUID, Integer> questItemCounter = new HashMap<>();

    private static final double[] SALON_POS = { 167.41, -39.00, 140.62, 1062.91, -11.10 };
    private static final double[] VILLAGE_POS = { 8.63, -40.06, 122.77, 270.15, 6.75 };
    private static final double[] SONIC_POS = { 0, 0, 0, 0, 0 };
    private static final double[] GORGON_POS = { -2253.38, -39.00, -300.50, -821.25, -6.15 };
    private static final double[] MARIO_POS = { -177.61, -60.00, 43.51, -359.25, 0.90 };
    private static final double[] RICK_POS = { 0, 0, 0, 0, 0 }; // TODO: Р›Р°Р±РѕСЂР°С‚РѕСЂРёСЏ (Р‘РµР·СѓРјРЅС‹Р№ Р РёРє)
    private static final double[] THANOS_POS = { 0, 0, 0, 0, 0 }; // TODO: РўР°РЅРѕСЃ
    private static final double[] ARENA_POS = { 277.88, -40.00, 2996.45, -452.70, 90.00 };

    private static final Box SALON_ENTRANCE_TRIGGER = new Box(160, -42, 135, 175, -38, 145);

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(StoryManager::tick);
        setStage(StoryStage.START_GAME);
    }

    private static void tick(MinecraftServer server) {
        if (currentStage == StoryStage.NONE || server.getPlayerManager().getPlayerList().isEmpty())
            return;

        ServerWorld world = server.getOverworld();
        if (world == null)
            return;

        stageTimer++;

        switch (currentStage) {
            case START_GAME:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, 102.26, -63.00, -107.50, 87.75f, -0.45f);
                    stageTimer = -100;
                    stageInitialized = true;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.VILLAGE_INTRO);
                }
                break;

            case VILLAGE_INTRO:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, 8.63, -40.06, 122.77, 270.15f, 6.75f);
                    world.setTimeOfDay(6000);
                    stageTimer = 0;
                    stageInitialized = true;
                }

                if (stageTimer == 40)
                    StoryUtils.broadcast(world, "Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "Р’РЅРёРјР°РЅРёРµ-РІРЅРёРјР°РЅРёРµ!");
                if (stageTimer == 80)
                    StoryUtils.broadcast(world, "Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN, "РЎР°РјС‹Р№ РєСЂСѓС‚РѕР№ СЃР°Р»РѕРЅ РєСЂР°СЃРѕС‚С‹...");
                if (stageTimer == 120)
                    StoryUtils.broadcast(world, "Р РµРєР»Р°РјС‰РёРє", StoryUtils.COLOR_ADMAN,
                            "РџСЂРёС‡С‘СЃРєРё, РєРѕС‚РѕСЂС‹Рµ РјРµРЅСЏСЋС‚ РЅРµ С‚РѕР»СЊРєРѕ РІРЅРµС€РЅРѕСЃС‚СЊ, РЅРѕ Рё СЃСѓРґСЊР±Сѓ!");

                if (isAnyPlayerInBox(world, SALON_ENTRANCE_TRIGGER)) {
                    setStage(StoryStage.MEET_FRED_INTRO);
                }
                break;

            case MEET_FRED_INTRO:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, 167.41, -40.00, 140.62, -177.09f, -11.10f);
                    stageTimer = 0;
                    stageInitialized = true;
                }
                if (stageTimer == 20)
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Рћ, Р° РІРѕС‚ Рё РЅРѕРІС‹Рµ РєР»РёРµРЅС‚С‹!");
                if (stageTimer == 80)
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED,
                            "РЇ вЂ” Р¤СЂРµРґ. РЎС‚РёР»РёСЃС‚, РјР°Рі РёвЂ¦ РќРµРјРЅРѕРіРѕ РјР°РЅРёРїСѓР»СЏС‚РѕСЂ.");
                if (stageTimer > 300) {
                    setStage(StoryStage.SONIC_QUEST_START);
                }
                break;

            case SONIC_QUEST_START:
                if (!stageInitialized) {
                    world.setTimeOfDay(1000);
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED,
                            "Р’Р°С€Р° Р·Р°РґР°С‡Р° вЂ” РЅР°Р№С‚Рё Рё РїСЂРёРЅРµСЃС‚Рё РјРЅРµ 30 РєРѕР»РµС†.");
                    StoryUtils.teleportAll(world, SONIC_POS[0], SONIC_POS[1], SONIC_POS[2], (float) SONIC_POS[3],
                            (float) SONIC_POS[4]);
                    // TODO: Р РµР°Р»РёР·РѕРІР°С‚СЊ СЃРїР°РІРЅ 30 РєРѕР»РµС† (РєР°Рє СЃСѓС‰РЅРѕСЃС‚РµР№ РёР»Рё РїСЂРµРґРјРµС‚РѕРІ)
                    setStage(StoryStage.SONIC_QUEST_IN_PROGRESS);
                }
                break;

            case SONIC_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 30) {
                    setStage(StoryStage.SONIC_QUEST_COMPLETE);
                }
                break;

            case SONIC_QUEST_COMPLETE:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, 167.41, -40.00, 140.62, -177.09f, -11.10f);
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED,
                            "РџСЂРµРєСЂР°СЃРЅРѕ! РњРѕРё Р»СЋР±РёРјС‹Рµ РєРѕР»РµС‡РєРё СЃРЅРѕРІР° РїСЂРё РјРЅРµ.");
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.GORGON_QUEST_START);
                }
                break;

            case GORGON_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, GORGON_POS[0], GORGON_POS[1], GORGON_POS[2], (float) GORGON_POS[3],
                            (float) GORGON_POS[4]);
                    world.setTimeOfDay(1000);
                    setStage(StoryStage.GORGON_QUEST_IN_PROGRESS);
                }
                break;
            case GORGON_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 20) {
                    setStage(StoryStage.GORGON_QUEST_COMPLETE);
                }
                break;
            case GORGON_QUEST_COMPLETE:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.SAMANTA_QUEST_START);
                }
                break;

            case SAMANTA_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED,
                            "РќР°Р№РґРёС‚Рµ 4 РѕСЃРєРѕР»РєР° Р·РµСЂРєР°Р»Р° Рё СЃС‚Р°СЂСѓСЋ РєР°СЃСЃРµС‚Сѓ.");
                    setStage(StoryStage.SAMANTA_QUEST_IN_PROGRESS);
                }
                break;
            case SAMANTA_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 5) {
                    setStage(StoryStage.SAMANTA_QUEST_COMPLETE);
                }
                break;
            case SAMANTA_QUEST_COMPLETE:
                if (!stageInitialized) {
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.MARIO_QUEST_START);
                }
                break;

            case MARIO_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, MARIO_POS[0], MARIO_POS[1], MARIO_POS[2], (float) MARIO_POS[3],
                            (float) MARIO_POS[4]);
                    setStage(StoryStage.MARIO_QUEST_IN_PROGRESS);
                }
                break;
            case MARIO_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 30) {
                    setStage(StoryStage.MARIO_QUEST_COMPLETE);
                }
                break;
            case MARIO_QUEST_COMPLETE:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.RICK_QUEST_START);
                }
                break;

            case RICK_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, RICK_POS[0], RICK_POS[1], RICK_POS[2], (float) RICK_POS[3],
                            (float) RICK_POS[4]);
                    setStage(StoryStage.RICK_QUEST_IN_PROGRESS);
                }
                break;
            case RICK_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 15) {
                    setStage(StoryStage.RICK_QUEST_COMPLETE);
                }
                break;
            case RICK_QUEST_COMPLETE:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.THANOS_QUEST_START);
                }
                break;

            case THANOS_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, THANOS_POS[0], THANOS_POS[1], THANOS_POS[2], (float) THANOS_POS[3],
                            (float) THANOS_POS[4]);
                    setStage(StoryStage.THANOS_QUEST_IN_PROGRESS);
                }
                break;
            case THANOS_QUEST_IN_PROGRESS:
                break;
            case THANOS_QUEST_COMPLETE:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    world.setTimeOfDay(world.getTimeOfDay() + 2000);
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.GERTY_QUEST_START);
                }
                break;

            case GERTY_QUEST_START:
                if (!stageInitialized) {
                    StoryUtils.broadcast(world, "Р¤СЂРµРґ", StoryUtils.COLOR_FRED, "Р’ РЅРµР±Рµ 15 РєРѕР»РµС†. Р›РµС‚РёС‚Рµ РЅР° СѓР»РёС†Сѓ!");
                    setStage(StoryStage.GERTY_QUEST_IN_PROGRESS);
                }
                break;
            case GERTY_QUEST_IN_PROGRESS:
                if (getQuestItemCount() >= 15) {
                    setStage(StoryStage.GERTY_QUEST_COMPLETE);
                }
                break;
            case GERTY_QUEST_COMPLETE:
                if (!stageInitialized) {
                    clearQuestItems();
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.MIRACULOUS_INTRO);
                }
                break;

            case MIRACULOUS_INTRO:
                if (!stageInitialized) {
                    stageTimer = -100;
                    stageInitialized = true;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.FINAL_BOSS_ARENA_TP);
                }
                break;

            case FINAL_BOSS_ARENA_TP:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, ARENA_POS[0], ARENA_POS[1], ARENA_POS[2], (float) ARENA_POS[3],
                            (float) ARENA_POS[4]);
                    world.setTimeOfDay(18000);
                    setStage(StoryStage.FINAL_BOSS_FIGHT);
                }
                break;

            case FINAL_BOSS_FIGHT:
                // TODO: Р‘РѕСЃСЃ-С„Р°Р№С‚ Р»РѕРіРёРєР°
                // РџСЂРё СЃРјРµСЂС‚Рё Р±РѕСЃСЃР° Stage РїРµСЂРµС…РѕРґРёС‚ РІ FINAL_BOSS_DEFEATED
                break;

            case FINAL_BOSS_DEFEATED:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    StoryUtils.broadcast(world, "Р®РЅРё", 0, "Р›РµС‚Рё, РјР°Р»РµРЅСЊРєР°СЏ Р±Р°Р±РѕС‡РєР°! Р‘РѕР»СЊС€Рµ С‚С‹ РЅРµ Р±СѓРґРµС€СЊ С‚РІРѕСЂРёС‚СЊ Р·Р»Рѕ!");
                    stageTimer = -60;
                }
                if (stageTimer > 0) {
                    setStage(StoryStage.GAME_ENDING);
                }
                break;

            case GAME_ENDING:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, VILLAGE_POS[0], VILLAGE_POS[1], VILLAGE_POS[2],
                            (float) VILLAGE_POS[3], (float) VILLAGE_POS[4]);
                    world.setTimeOfDay(6000);
                    StoryUtils.broadcast(world, "Р–РёС‚РµР»СЊ", StoryUtils.COLOR_RESIDENT,
                            "РЎРїР°СЃРёР±Рѕ, С‡С‚Рѕ РѕСЃРІРѕР±РѕРґРёР»Рё РЅР°С€Сѓ РґРµСЂРµРІРЅСЋ.");
                    // TODO: Р—Р°РїСѓСЃС‚РёС‚СЊ С„РёРЅР°Р»СЊРЅСѓСЋ РєР°С‚-СЃС†РµРЅСѓ (РєР°РјРµСЂР° РІРІРµСЂС…, Р±Р°Р±РѕС‡РєР° СѓР»РµС‚Р°РµС‚)
                    stageTimer = -200;
                }
                if (stageTimer > 0) {
                    StoryUtils.broadcast(world, "", 0, "РЎРїР°СЃРёР±Рѕ, С‡С‚Рѕ СЃС‹РіСЂР°Р»Рё РІ РЅР°С€Сѓ РёРіСЂСѓ!");
                    setStage(StoryStage.CREDITS);
                }
                break;

            case CREDITS:
                break;
        }
    }

    public static StoryStage getCurrentStage() {
        return currentStage;
    }

    public static void collectQuestItem(PlayerEntity player, Item itemType, int requiredAmount) {
        int count = questItemCounter.getOrDefault(player.getUuid(), 0) + 1;
        questItemCounter.put(player.getUuid(), count);
        player.sendMessage(Text.literal("РЎРѕР±СЂР°РЅРѕ: " + getQuestItemCount() + "/" + requiredAmount), true);
    }

    private static void setStage(StoryStage newStage) {
        if (currentStage == newStage)
            return;
        currentStage = newStage;
        stageTimer = 0;
        stageInitialized = false;
        System.out.println("РЎСЋР¶РµС‚ РїРµСЂРµС€РµР» РІ СЃС‚Р°РґРёСЋ: " + newStage.name());
    }

    private static boolean isAnyPlayerInBox(ServerWorld world, Box box) {
        for (PlayerEntity player : world.getPlayers()) {
            if (box.contains(player.getPos())) {
                return true;
            }
        }
        return false;
    }

    private static int getQuestItemCount() {
        AtomicInteger total = new AtomicInteger();
        questItemCounter.values().forEach(total::addAndGet);
        return total.get();
    }

    private static void clearQuestItems() {
        questItemCounter.clear();
    }
}
