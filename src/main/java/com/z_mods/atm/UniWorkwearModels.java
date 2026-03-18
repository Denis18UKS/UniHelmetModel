package com.dvsh_mods.uni_workwear_models;

import com.dvsh_mods.uni_workwear_models.armor.event.ArmorEquipEventHandler;
import com.dvsh_mods.uni_workwear_models.armor.event.SuperMarioEventHandler;
import com.dvsh_mods.uni_workwear_models.armor.item.GertyAttackHandler;
import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
import com.dvsh_mods.uni_workwear_models.command.RingTrailCommand;
import com.dvsh_mods.uni_workwear_models.command.ScreamerCommand;
import com.dvsh_mods.uni_workwear_models.command.SgScanAreaCommand;
import com.dvsh_mods.uni_workwear_models.command.FableDirectorCommand;
import com.dvsh_mods.uni_workwear_models.command.FlightCommand;
import com.dvsh_mods.uni_workwear_models.command.FredReplyCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcItemTransformCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcLookCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcSkinCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcRouteCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcDoorCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcHeadCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcIdCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcEggIdCommand;
import com.dvsh_mods.uni_workwear_models.command.NpcSummonCommand;
import com.dvsh_mods.uni_workwear_models.command.CutsceneCommand;
import com.dvsh_mods.uni_workwear_models.command.CameraCommand;
import com.dvsh_mods.uni_workwear_models.command.MarioPackCommand;
import com.dvsh_mods.uni_workwear_models.command.SkinSetCommand;
import com.dvsh_mods.uni_workwear_models.command.SonicRingsCommand;
import com.dvsh_mods.uni_workwear_models.command.SgStoryCommand;
import com.dvsh_mods.uni_workwear_models.command.SgStartCommand;
import com.dvsh_mods.uni_workwear_models.command.TpFadeCommand;
import com.dvsh_mods.uni_workwear_models.command.PlayerVisibilityCommand;
import com.dvsh_mods.uni_workwear_models.network.SyncPlayerVisibilityPayload;
import com.dvsh_mods.uni_workwear_models.command.DespawnCommand;
import com.dvsh_mods.uni_workwear_models.collect.CollectibleAutoPickupManager;
import com.dvsh_mods.uni_workwear_models.init.ModArmors;
import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import com.dvsh_mods.uni_workwear_models.init.ModItemGroup;
import com.dvsh_mods.uni_workwear_models.init.ModBlockGroup;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import com.dvsh_mods.uni_workwear_models.init.ModItems;
import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.network.CameraMenuActionPayload;
import com.dvsh_mods.uni_workwear_models.network.CameraListPayload;
import com.dvsh_mods.uni_workwear_models.network.CutsceneListPayload;
import com.dvsh_mods.uni_workwear_models.network.BossFightStatePayload;
import com.dvsh_mods.uni_workwear_models.network.GlitchPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryTriggerEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryDialogEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryAnimationEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.network.StoryNextPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryTriggerEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryDialogPreviewPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryAnimationEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitStoryAnimationTogglesPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.network.SubmitCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.network.CapturePhotoPayload;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import com.dvsh_mods.uni_workwear_models.network.StartGamePressedPayload;
import com.dvsh_mods.uni_workwear_models.network.StartOverlayChatPayload;
import com.dvsh_mods.uni_workwear_models.network.ShowStartGameScreenPayload;
import com.dvsh_mods.uni_workwear_models.network.StartTransitionPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncRolePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSonicRingsPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncLoopCurvePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncCurveDebugPayload;
import com.dvsh_mods.uni_workwear_models.network.MarioPackPayload;
import com.dvsh_mods.uni_workwear_models.network.RingCourseStatePayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.sonic.SonicRingProgressManager;
import com.dvsh_mods.uni_workwear_models.ring.GertyRingCourseManager;
import com.dvsh_mods.uni_workwear_models.story.CutsceneDirector;
import com.dvsh_mods.uni_workwear_models.story.CameraRecordingManager;
import com.dvsh_mods.uni_workwear_models.story.CameraMenuActionHandler;
import com.dvsh_mods.uni_workwear_models.story.StartGameSequenceController;
import com.dvsh_mods.uni_workwear_models.story.StoryAnimationRuntime;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerPlacer;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerRenderer;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerRuntime;
import com.dvsh_mods.uni_workwear_models.story.ScarabKillSequenceController;
import com.dvsh_mods.uni_workwear_models.story.StoryDialogEditorManager;
import com.dvsh_mods.uni_workwear_models.story.StoryAnimationEditorManager;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportRuntime;
import com.dvsh_mods.uni_workwear_models.story.StoryCutsceneRuntime;
import com.dvsh_mods.uni_workwear_models.story.RecordedCutsceneRuntime;
import com.dvsh_mods.uni_workwear_models.story.VillageSalonStoryController;
import com.dvsh_mods.uni_workwear_models.story.BossFightRuntime;
import com.dvsh_mods.uni_workwear_models.story.sg.SgDollStoryController;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Hand;
import net.minecraft.text.Text;
import net.minecraft.server.network.ServerPlayerEntity;

public class UniWorkwearModels implements ModInitializer {
    public static final String MOD_ID = "uni_workwear_models";

    public UniWorkwearModels() {
    }

    @Override
    public void onInitialize() {

        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> {
            ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.of(MOD_ID, "mario_pack"),
                    container,
                    Text.literal("Mario Pack"),
                    ResourcePackActivationType.NORMAL);
        });

        ModArmors.init();
        ModBlocks.init();
        ModEntities.init();
        ModItems.init();
        ModBlockGroup.init();
        ModItemGroup.init();
        ModSounds.init();
        SgDollStoryController.init();
        CutsceneDirector.init();
        StartGameSequenceController.init();
        StoryTriggerRenderer.init();
        StoryTriggerRuntime.init();
        StoryAnimationRuntime.init();
        StoryTeleportRuntime.init();
        StoryCutsceneRuntime.init();
        RecordedCutsceneRuntime.init();
        CameraRecordingManager.init();
        VillageSalonStoryController.init();
        ScarabKillSequenceController.init();
        BossFightRuntime.init();
        CollectibleAutoPickupManager.init();
        SonicRingProgressManager.init();
        GertyRingCourseManager.init();

        // Р РµРіРёСЃС‚СЂР°С†РёСЏ РїР°РєРµС‚РѕРІ
        PayloadTypeRegistry.playS2C().register(ScarePayload.ID, ScarePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GlitchPayload.ID, GlitchPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SuperJumpPayload.ID, SuperJumpPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(StoryNextPayload.ID, StoryNextPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(StartGamePressedPayload.ID, StartGamePressedPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitStoryTriggerEditorPayload.ID, SubmitStoryTriggerEditorPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitStoryDialogEditorPayload.ID, SubmitStoryDialogEditorPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitStoryDialogPreviewPayload.ID, SubmitStoryDialogPreviewPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitStoryAnimationEditorPayload.ID, SubmitStoryAnimationEditorPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitStoryAnimationTogglesPayload.ID, SubmitStoryAnimationTogglesPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubmitCameraAdjustPayload.ID, SubmitCameraAdjustPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CameraMenuActionPayload.ID, CameraMenuActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CapturePhotoPayload.ID, CapturePhotoPayload.CODEC);

        // Р РµРіРёСЃС‚СЂР°С†РёСЏ РїР°РєРµС‚РѕРІ РґР»СЏ СЃРёРЅС…СЂРѕРЅРёР·Р°С†РёРё
        PayloadTypeRegistry.playS2C().register(SyncRolePayload.ID, SyncRolePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSkinPayload.ID, SyncSkinPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPlayerVisibilityPayload.ID, SyncPlayerVisibilityPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSonicRingsPayload.ID, SyncSonicRingsPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncLoopCurvePayload.ID, SyncLoopCurvePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncCurveDebugPayload.ID, SyncCurveDebugPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ShowStartGameScreenPayload.ID, ShowStartGameScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StartTransitionPayload.ID, StartTransitionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StartOverlayChatPayload.ID, StartOverlayChatPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenStoryTriggerEditorPayload.ID, OpenStoryTriggerEditorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenStoryDialogEditorPayload.ID, OpenStoryDialogEditorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenStoryAnimationEditorPayload.ID, OpenStoryAnimationEditorPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenCameraAdjustPayload.ID, OpenCameraAdjustPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CameraViewModePayload.ID, CameraViewModePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CameraListPayload.ID, CameraListPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CutsceneListPayload.ID, CutsceneListPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BossFightStatePayload.ID, BossFightStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(MarioPackPayload.ID, MarioPackPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RingCourseStatePayload.ID, RingCourseStatePayload.CODEC);

        // РћР±СЂР°Р±РѕС‚С‡РёРє РїР°РєРµС‚Р° СЃСѓРїРµСЂРїСЂС‹Р¶РєР° РЅР° СЃРµСЂРІРµСЂРµ
        ServerPlayNetworking.registerGlobalReceiver(SuperJumpPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                var helmet = player.getEquippedStack(EquipmentSlot.HEAD);

                if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem) {
                    com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem.performSuperJumpFromServer(player);
                } else if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.CatNoirHairItem) {
                    com.dvsh_mods.uni_workwear_models.armor.item.CatNoirHairItem.activateAbilityFromServer(player);
                } else if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem) {
                    com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem.activateAbilityFromServer(player);
                } else {
                    player.sendMessage(Text.literal("\u00A7c\u041F\u0440\u0438\u0447\u0451\u0441\u043A\u0430 \u043D\u0435 \u043D\u0430\u0434\u0435\u0442\u0430!"), true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(StoryNextPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                if (SgDollStoryController.isActive()) {
                    SgDollStoryController.next(player.getServerWorld());
                }
                CutsceneDirector.next(player.getServerWorld());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(StartGamePressedPayload.ID, (payload, context) ->
                context.server().execute(() -> StartGameSequenceController.onStartButtonPressed(context.server())));

        ServerPlayNetworking.registerGlobalReceiver(SubmitStoryTriggerEditorPayload.ID, (payload, context) ->
                context.server().execute(() -> StoryTriggerPlacer.saveEditor(
                        context.player(),
                        payload.originalName(),
                        payload.name(),
                        payload.visible(),
                        payload.enabled(),
                        payload.oneShot(),
                        payload.commands(),
                        payload.anchorName(),
                        payload.deleteRequested())));

        ServerPlayNetworking.registerGlobalReceiver(SubmitStoryDialogEditorPayload.ID, (payload, context) ->
                context.server().execute(() -> StoryDialogEditorManager.save(
                        context.player(),
                        payload.triggerName(),
                        payload.dialogName(),
                        payload.serializedLines(),
                        payload.deleteRequested())));

        ServerPlayNetworking.registerGlobalReceiver(SubmitStoryDialogPreviewPayload.ID, (payload, context) ->
                context.server().execute(() -> StoryAnimationRuntime.previewEntityAnimation(
                        context.player().getServerWorld(),
                        payload.entityName(),
                        payload.animationName())));

        ServerPlayNetworking.registerGlobalReceiver(SubmitStoryAnimationEditorPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    boolean saved = StoryAnimationEditorManager.save(context.player(), payload.groupName(), payload.serializedRows());
                    if (saved && payload.applyAfterSave()) {
                        StoryAnimationEditorManager.applySavedGroup(context.player(), payload.groupName());
                    }
                }));

        ServerPlayNetworking.registerGlobalReceiver(SubmitStoryAnimationTogglesPayload.ID, (payload, context) ->
                context.server().execute(() ->
                        StoryAnimationEditorManager.saveAnimationToggles(context.player(), payload.serializedToggles())));

        ServerPlayNetworking.registerGlobalReceiver(SubmitCameraAdjustPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    var player = context.player();
                    var entity = player.getWorld().getEntityById(payload.entityId());
                    if (!(entity instanceof net.minecraft.entity.decoration.ArmorStandEntity stand)) {
                        return;
                    }
                    if (!stand.getCommandTags().contains("uni_cutscene_camera")) {
                        return;
                    }
                    float newYaw = stand.getYaw() + payload.dyaw();
                    float newPitch = stand.getPitch() + payload.dpitch();
                    stand.refreshPositionAndAngles(
                            stand.getX() + payload.dx(),
                            stand.getY() + payload.dy(),
                            stand.getZ() + payload.dz(),
                            newYaw,
                            newPitch);
                    stand.setYaw(newYaw);
                    stand.setPitch(newPitch);
                    stand.setHeadYaw(newYaw);
                    stand.setBodyYaw(newYaw);
                }));

        ServerPlayNetworking.registerGlobalReceiver(CameraMenuActionPayload.ID, (payload, context) ->
                context.server().execute(() -> CameraMenuActionHandler.handle(context.player(), payload)));

        ServerPlayNetworking.registerGlobalReceiver(CapturePhotoPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    var player = context.player();
                    Hand hand = payload.mainHand() ? Hand.MAIN_HAND : Hand.OFF_HAND;
                    var stack = player.getStackInHand(hand);
                    if (!stack.isOf(ModItems.CAMERA)) {
                        return;
                    }
                    com.dvsh_mods.uni_workwear_models.item.PhotoCameraItem.storePhoto(
                            stack,
                            payload.width(),
                            payload.height(),
                            payload.pngBytes());
                    player.sendMessage(Text.literal("§a[Camera] Фото сохранено."), true);
                }));

        // РЎРёРЅС…СЂРѕРЅРёР·Р°С†РёСЏ РґР°РЅРЅС‹С… РїСЂРё РІС…РѕРґРµ РёРіСЂРѕРєР°
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            // РЎРёРЅС…СЂРѕРЅРёР·РёСЂСѓРµРј СЂРѕР»СЊ
            String role = RoleCommand.getPlayerRole(player);
            if (role != null) {
                ServerPlayNetworking.send(player, new SyncRolePayload(player.getUuid(), role));
            }

            // РЎРёРЅС…СЂРѕРЅРёР·РёСЂСѓРµРј СЃРєРёРЅ
            String skin = SkinManager.getPlayerSkin(player.getUuid());
            if (skin != null) {
                ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skin));
            }
            com.dvsh_mods.uni_workwear_models.story.PlayerVisibilityService
                    .syncAllToPlayer(player.getServerWorld(), player);

            SonicRingProgressManager.syncPlayer(player);
        });

        // Р РµРіРёСЃС‚СЂР°С†РёСЏ РєРѕРјР°РЅРґ
        CommandRegistrationCallback.EVENT.register(ScreamerCommand::register);
        CommandRegistrationCallback.EVENT.register(RoleCommand::register);
        CommandRegistrationCallback.EVENT.register(SkinSetCommand::register);
        CommandRegistrationCallback.EVENT.register(SgStoryCommand::register);
        CommandRegistrationCallback.EVENT.register(SgStartCommand::register);
        CommandRegistrationCallback.EVENT.register(SgScanAreaCommand::register);
        CommandRegistrationCallback.EVENT.register(SonicRingsCommand::register);
        CommandRegistrationCallback.EVENT.register(FableDirectorCommand::register);
        CommandRegistrationCallback.EVENT.register(FredReplyCommand::register);
        CommandRegistrationCallback.EVENT.register(FlightCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcSkinCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcHeadCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcItemTransformCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcRouteCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcLookCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcDoorCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcIdCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcEggIdCommand::register);
        CommandRegistrationCallback.EVENT.register(NpcSummonCommand::register);
        CommandRegistrationCallback.EVENT.register(CutsceneCommand::register);
        CommandRegistrationCallback.EVENT.register(CameraCommand::register);
        CommandRegistrationCallback.EVENT.register(MarioPackCommand::register);
        CommandRegistrationCallback.EVENT.register(TpFadeCommand::register);
        CommandRegistrationCallback.EVENT.register(PlayerVisibilityCommand::register);
        CommandRegistrationCallback.EVENT.register(com.dvsh_mods.uni_workwear_models.command.AbilityCommand::register);
        CommandRegistrationCallback.EVENT
                .register(com.dvsh_mods.uni_workwear_models.command.SonicCurveCommand::register);
        CommandRegistrationCallback.EVENT.register(RingTrailCommand::register);
        CommandRegistrationCallback.EVENT.register(DespawnCommand::register);
        CommandRegistrationCallback.EVENT.register(com.dvsh_mods.uni_workwear_models.command.NpcAnimAllCommand::register);
        CommandRegistrationCallback.EVENT.register(com.dvsh_mods.uni_workwear_models.command.NpcScaleCommand::register);
        CommandRegistrationCallback.EVENT.register(com.dvsh_mods.uni_workwear_models.command.BossFightCommand::register);

        // Р РµРіРёСЃС‚СЂР°С†РёСЏ РѕР±СЂР°Р±РѕС‚С‡РёРєРѕРІ СЃРѕР±С‹С‚РёР№
        GertyAttackHandler.register();
        SuperMarioEventHandler.register();
        ArmorEquipEventHandler.register();
    }
}
