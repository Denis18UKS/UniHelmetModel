package com.dvsh_mods.uni_workwear_models.story;

import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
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
            if (stage == Stage.WAITING_FRED_REPLY && "да".equalsIgnoreCase(message.getContent().getString().trim())) {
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
                StoryUtils.broadcast(sender.getServerWorld(), "Фред", StoryUtils.COLOR_FRED, "Тебя и не спрашивали");
            }
            return;
        }
        if (!(isYes(normalized) || "\u0434\u0430".equals(normalized))) {
            return;
        }
        String role = RoleCommand.getPlayerRole(sender);
        if (!isUnikrolRole(role)) {
            StoryUtils.broadcast(sender.getServerWorld(), "Фред", StoryUtils.COLOR_FRED, "Ответ \"да\" может дать только Юни");
            return;
        }
        fredApprovedPlayer = sender.getUuid();
        onFredAccepted(sender.getServerWorld());
    }

    private static boolean isYes(String text) {
        return "да".equals(text) || "yes".equals(text);
    }

    private static boolean isNo(String text) {
        return "нет".equals(text) || "no".equals(text);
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
        CutsceneDirector.addAuto("Фред", StoryUtils.COLOR_FRED, "Тогда, прошу — присаживайтесь в кресла.", 0);
        CutsceneDirector.addAuto("Фред", StoryUtils.COLOR_FRED, "Так уж и быть…", 40);
        CutsceneDirector.addAuto("Фред", StoryUtils.COLOR_FRED, "Первая причёска — в подарок.", 40);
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
            StoryUtils.broadcast(world, "Фред", StoryUtils.COLOR_FRED, "Начинаем магическую укладку...");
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
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Внимание-внимание!", 0);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Самый крутой салон красоты в этой деревне приглашает новых клиентов!", 50);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Причёски, которые меняют не только внешность, но и судьбу!", 50);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Только сегодня, только сейчас!", 50);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Испытайте на себе магическую укладку от мастера Фреда!", 50);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Первые модели — бесплатно!", 50);
        CutsceneDirector.addAuto("Рекламщик", StoryUtils.COLOR_ADMAN, "Измените свою жизнь… с головы!", 50);
    }

    private static void loadAdmanApproach() {
        CutsceneDirector.clear();
        CutsceneDirector.addButton("Рекламщик", StoryUtils.COLOR_ADMAN, "Добрый день!");
        CutsceneDirector.addButton("Рекламщик", StoryUtils.COLOR_ADMAN, "Приглашаем вас посетить салон красоты \"Штрих\"!");
        CutsceneDirector.addButton("Рекламщик", StoryUtils.COLOR_ADMAN, "Магия, стиль и изменения — всё в одном флаконе!");
        CutsceneDirector.addButton("Рекламщик", StoryUtils.COLOR_ADMAN, "Вот, держите — флаер с маршрутом.");
        CutsceneDirector.addButton("Рекламщик", StoryUtils.COLOR_ADMAN, "Только не заблудитесь!");
    }

    private static void loadResidentTalk() {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Житель", StoryUtils.COLOR_RESIDENT, "Добрый день. Вы тут новенькие?", 0);
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Не видел вас раньше…");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Но вы выглядите как люди, которым можно довериться.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Так вот, слушайте…");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "С тех пор как в нашей деревне появился Фред со своим салоном — все мы стали выглядеть шикарно.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Как будто сошли с обложки модных журналов!");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Но потом началось странное…");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Каждый день стал как под копирку. Всё повторяется.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Я не помню, что делал вчера.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "И было ли \"вчера\" вообще…");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Мы словно заперты в ловушке.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Если вы действительно не отсюда — может, вы сможете нам помочь.");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Пожалуйста…");
        CutsceneDirector.addButton("Житель", StoryUtils.COLOR_RESIDENT, "Просто сходите туда. Посмотрите, что это за Фред такой.");
    }

    private static void loadFredTalk() {
        CutsceneDirector.clear();
        CutsceneDirector.addAuto("Фред", StoryUtils.COLOR_FRED, "О, а вот и новые клиенты!", 0);
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Какие… интересные головы пожаловали в мой обитель стиля.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Неужели по объявлению?");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Вы же понимаете, к кому пришли?");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Я — Фред.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Стилист, маг и…");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Немного манипулятор.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Я тот самый человек, который может превратить любой пучок на вашей голове…");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "В настоящую легенду!");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Ох, батюшки!");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "То, что у вас сейчас на голове — это преступление против моды!");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Но не переживайте.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Здесь никто не остаётся прежним.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Фред ещё никого не отпускал… недовольным.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Сегодня вам повезло.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Считайте, что это ваш самый счастливый день.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Я даю вам причёски.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "С небольшими… особенностями.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Но с одним условием, ведь ничего не возникает просто так.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Вам придётся выполнить парочку маленьких поручений…");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "В тех местах, где всё происходит по моим правилам.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "И добыть для меня кое-какие редкие материалы.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Только не задавайте лишних вопросов.");
        CutsceneDirector.addButton("Фред", StoryUtils.COLOR_FRED, "Так что, вы согласны?");
    }
}
