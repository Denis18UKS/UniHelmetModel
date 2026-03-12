package com.dvsh_mods.uni_workwear_models.story;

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
    private static final double[] RICK_POS = { 0, 0, 0, 0, 0 }; // TODO: Лаборатория (Безумный Рик)
    private static final double[] THANOS_POS = { 0, 0, 0, 0, 0 }; // TODO: Танос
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
                    StoryUtils.broadcast(world, "Рекламщик", StoryUtils.COLOR_ADMAN, "Внимание-внимание!");
                if (stageTimer == 80)
                    StoryUtils.broadcast(world, "Рекламщик", StoryUtils.COLOR_ADMAN, "Самый крутой салон красоты...");
                if (stageTimer == 120)
                    StoryUtils.broadcast(world, "Рекламщик", StoryUtils.COLOR_ADMAN,
                            "Причёски, которые меняют не только внешность, но и судьбу!");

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
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED, "О, а вот и новые клиенты!");
                if (stageTimer == 80)
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED,
                            "Я — Фред. Стилист, маг и… Немного манипулятор.");
                if (stageTimer > 300) {
                    setStage(StoryStage.SONIC_QUEST_START);
                }
                break;

            case SONIC_QUEST_START:
                if (!stageInitialized) {
                    world.setTimeOfDay(1000);
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED,
                            "Ваша задача — найти и принести мне 30 колец.");
                    StoryUtils.teleportAll(world, SONIC_POS[0], SONIC_POS[1], SONIC_POS[2], (float) SONIC_POS[3],
                            (float) SONIC_POS[4]);
                    // TODO: Реализовать спавн 30 колец (как сущностей или предметов)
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
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED,
                            "Прекрасно! Мои любимые колечки снова при мне.");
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
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED,
                            "Найдите 4 осколка зеркала и старую кассету.");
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
                    StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED, "В небе 15 колец. Летите на улицу!");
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
                // TODO: Босс-файт логика
                // При смерти босса Stage переходит в FINAL_BOSS_DEFEATED
                break;

            case FINAL_BOSS_DEFEATED:
                if (!stageInitialized) {
                    StoryUtils.teleportAll(world, SALON_POS[0], SALON_POS[1], SALON_POS[2], (float) SALON_POS[3],
                            (float) SALON_POS[4]);
                    StoryUtils.broadcast(world, "Юни", 0, "Лети, маленькая бабочка! Больше ты не будешь творить зло!");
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
                    StoryUtils.broadcast(world, "Житель", StoryUtils.COLOR_RESIDENT,
                            "Спасибо, что освободили нашу деревню.");
                    // TODO: Запустить финальную кат-сцену (камера вверх, бабочка улетает)
                    stageTimer = -200;
                }
                if (stageTimer > 0) {
                    StoryUtils.broadcast(world, "", 0, "Спасибо, что сыграли в нашу игру!");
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
        player.sendMessage(Text.literal("Собрано: " + getQuestItemCount() + "/" + requiredAmount), true);
    }

    private static void setStage(StoryStage newStage) {
        if (currentStage == newStage)
            return;
        currentStage = newStage;
        stageTimer = 0;
        stageInitialized = false;
        System.out.println("Сюжет перешел в стадию: " + newStage.name());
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
