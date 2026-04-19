package com.z_mods.atm;

import com.z_mods.atm.armor.event.ArmorEquipEventHandler;
import com.z_mods.atm.armor.event.SuperMarioEventHandler;
import com.z_mods.atm.armor.item.GertyAttackHandler;
import com.z_mods.atm.command.RoleCommand;
import com.z_mods.atm.command.GhostBotCommand;
import com.z_mods.atm.command.GhostTypeCommand;
import com.z_mods.atm.command.RingTrailCommand;
import com.z_mods.atm.command.ScreamerCommand;
import com.z_mods.atm.command.SgScanAreaCommand;
import com.z_mods.atm.command.FableDirectorCommand;
import com.z_mods.atm.command.FlightCommand;
import com.z_mods.atm.command.FredReplyCommand;
import com.z_mods.atm.command.NpcItemTransformCommand;
import com.z_mods.atm.command.NpcLookCommand;
import com.z_mods.atm.command.NpcSkinCommand;
import com.z_mods.atm.command.NpcRouteCommand;
import com.z_mods.atm.command.NpcDoorCommand;
import com.z_mods.atm.command.NpcHeadCommand;
import com.z_mods.atm.command.NpcIdCommand;
import com.z_mods.atm.command.NpcEggIdCommand;
import com.z_mods.atm.command.NpcSummonCommand;
import com.z_mods.atm.command.CutsceneCommand;
import com.z_mods.atm.command.CameraCommand;
import com.z_mods.atm.command.MarioPackCommand;
import com.z_mods.atm.command.SkinSetCommand;
import com.z_mods.atm.command.SonicRingsCommand;
import com.z_mods.atm.command.SgStoryCommand;
import com.z_mods.atm.command.SgStartCommand;
import com.z_mods.atm.command.TpFadeCommand;
import com.z_mods.atm.command.PlayerVisibilityCommand;
import com.z_mods.atm.network.SyncPlayerVisibilityPayload;
import com.z_mods.atm.command.DespawnCommand;
import com.z_mods.atm.collect.CollectibleAutoPickupManager;
import com.z_mods.atm.init.ModArmors;
import com.z_mods.atm.init.ModBlockEntities;
import com.z_mods.atm.init.ModBlocks;
import com.z_mods.atm.init.ModItemGroup;
import com.z_mods.atm.init.ModDevItemGroup;
import com.z_mods.atm.init.ModBlockGroup;
import com.z_mods.atm.init.ModSounds;
import com.z_mods.atm.init.ModEntities;
import com.z_mods.atm.init.ModItems;
import com.z_mods.atm.network.CameraViewModePayload;
import com.z_mods.atm.network.CameraMenuActionPayload;
import com.z_mods.atm.network.CameraListPayload;
import com.z_mods.atm.network.CutsceneListPayload;
import com.z_mods.atm.network.BossFightStatePayload;
import com.z_mods.atm.network.GlitchPayload;
import com.z_mods.atm.network.OpenStoryTriggerEditorPayload;
import com.z_mods.atm.network.OpenStoryDialogEditorPayload;
import com.z_mods.atm.network.OpenStoryAnimationEditorPayload;
import com.z_mods.atm.network.ScarePayload;
import com.z_mods.atm.network.GhostBlackoutPayload;
import com.z_mods.atm.network.PlayGhostSoundPayload;
import com.z_mods.atm.network.StoryNextPayload;
import com.z_mods.atm.network.SubmitStoryTriggerEditorPayload;
import com.z_mods.atm.network.SubmitStoryDialogEditorPayload;
import com.z_mods.atm.network.SubmitStoryDialogPreviewPayload;
import com.z_mods.atm.network.SubmitStoryAnimationEditorPayload;
import com.z_mods.atm.network.SubmitStoryAnimationTogglesPayload;
import com.z_mods.atm.network.OpenCameraAdjustPayload;
import com.z_mods.atm.network.SubmitCameraAdjustPayload;
import com.z_mods.atm.network.CapturePhotoPayload;
import com.z_mods.atm.network.PrintPhotoPayload;
import com.z_mods.atm.network.SuperJumpPayload;
import com.z_mods.atm.network.StartGamePressedPayload;
import com.z_mods.atm.network.StartOverlayChatPayload;
import com.z_mods.atm.network.ShowStartGameScreenPayload;
import com.z_mods.atm.network.StartTransitionPayload;
import com.z_mods.atm.network.SyncRolePayload;
import com.z_mods.atm.network.SyncGhostTypePayload;
import com.z_mods.atm.network.SyncGhostPhaseConfigPayload;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.network.SyncSonicRingsPayload;
import com.z_mods.atm.network.SyncLoopCurvePayload;
import com.z_mods.atm.network.SyncCurveDebugPayload;
import com.z_mods.atm.network.MarioPackPayload;
import com.z_mods.atm.network.RingCourseStatePayload;
import com.z_mods.atm.network.ActivateGhostAbilityPayload;
import com.z_mods.atm.network.ActivateGhostMaterializationPayload;
import com.z_mods.atm.network.GhostPossessionControlPayload;
import com.z_mods.atm.network.SyncGhostPossessionPayload;
import com.z_mods.atm.network.SyncGhostMaterializationPayload;
import com.z_mods.atm.item.PhotoGalleryStorage;
import com.z_mods.atm.skin.SkinManager;
import com.z_mods.atm.sonic.SonicRingProgressManager;
import com.z_mods.atm.ring.GertyRingCourseManager;
import com.z_mods.atm.ghost.GhostStateManager;
import com.z_mods.atm.ghost.GhostMaterializationManager;
import com.z_mods.atm.ghost.GhostPhaseState;
import com.z_mods.atm.story.CutsceneDirector;
import com.z_mods.atm.story.CameraRecordingManager;
import com.z_mods.atm.story.CameraMenuActionHandler;
import com.z_mods.atm.story.StartGameSequenceController;
import com.z_mods.atm.story.StoryAnimationRuntime;
import com.z_mods.atm.story.StoryTriggerPlacer;
import com.z_mods.atm.story.StoryTriggerRenderer;
import com.z_mods.atm.story.StoryTriggerRuntime;
import com.z_mods.atm.story.ScarabKillSequenceController;
import com.z_mods.atm.story.StoryDialogEditorManager;
import com.z_mods.atm.story.StoryAnimationEditorManager;
import com.z_mods.atm.story.StoryTeleportRuntime;
import com.z_mods.atm.story.StoryCutsceneRuntime;
import com.z_mods.atm.story.RecordedCutsceneRuntime;
import com.z_mods.atm.story.VillageSalonStoryController;
import com.z_mods.atm.story.BossFightRuntime;
import com.z_mods.atm.story.sg.SgDollStoryController;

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
import net.minecraft.item.ItemStack;

public class UniWorkwearModels implements ModInitializer {
    public static final String MOD_ID = "atm";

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
        ModBlockEntities.init();
        ModEntities.init();
        ModItems.init();
        ModBlockGroup.init();
        ModItemGroup.init();
        ModDevItemGroup.init();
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
        GhostStateManager.init();
        GhostMaterializationManager.init();

        // Р В Р’В Р В Р’ВµР В РЎвЂ“Р В РЎвЂР РЋР С“Р РЋРІР‚С™Р РЋР вЂљР В Р’В°Р РЋРІР‚В Р В РЎвЂР РЋР РЏ Р В РЎвЂ”Р В Р’В°Р В РЎвЂќР В Р’ВµР РЋРІР‚С™Р В РЎвЂўР В Р вЂ 
        PayloadTypeRegistry.playS2C().register(ScarePayload.ID, ScarePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GhostBlackoutPayload.ID, GhostBlackoutPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PlayGhostSoundPayload.ID, PlayGhostSoundPayload.CODEC);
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
        PayloadTypeRegistry.playC2S().register(PrintPhotoPayload.ID, PrintPhotoPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActivateGhostAbilityPayload.ID, ActivateGhostAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActivateGhostMaterializationPayload.ID, ActivateGhostMaterializationPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(GhostPossessionControlPayload.ID, GhostPossessionControlPayload.CODEC);

        // Р В Р’В Р В Р’ВµР В РЎвЂ“Р В РЎвЂР РЋР С“Р РЋРІР‚С™Р РЋР вЂљР В Р’В°Р РЋРІР‚В Р В РЎвЂР РЋР РЏ Р В РЎвЂ”Р В Р’В°Р В РЎвЂќР В Р’ВµР РЋРІР‚С™Р В РЎвЂўР В Р вЂ  Р В РўвЂР В Р’В»Р РЋР РЏ Р РЋР С“Р В РЎвЂР В Р вЂ¦Р РЋРІР‚В¦Р РЋР вЂљР В РЎвЂўР В Р вЂ¦Р В РЎвЂР В Р’В·Р В Р’В°Р РЋРІР‚В Р В РЎвЂР В РЎвЂ
        PayloadTypeRegistry.playS2C().register(SyncRolePayload.ID, SyncRolePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGhostTypePayload.ID, SyncGhostTypePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGhostPossessionPayload.ID, SyncGhostPossessionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGhostMaterializationPayload.ID, SyncGhostMaterializationPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGhostPhaseConfigPayload.ID, SyncGhostPhaseConfigPayload.CODEC);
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

        // Р В РЎвЂєР В Р’В±Р РЋР вЂљР В Р’В°Р В Р’В±Р В РЎвЂўР РЋРІР‚С™Р РЋРІР‚РЋР В РЎвЂР В РЎвЂќ Р В РЎвЂ”Р В Р’В°Р В РЎвЂќР В Р’ВµР РЋРІР‚С™Р В Р’В° Р РЋР С“Р РЋРЎвЂњР В РЎвЂ”Р В Р’ВµР РЋР вЂљР В РЎвЂ”Р РЋР вЂљР РЋРІР‚в„–Р В Р’В¶Р В РЎвЂќР В Р’В° Р В Р вЂ¦Р В Р’В° Р РЋР С“Р В Р’ВµР РЋР вЂљР В Р вЂ Р В Р’ВµР РЋР вЂљР В Р’Вµ
        ServerPlayNetworking.registerGlobalReceiver(SuperJumpPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                var helmet = player.getEquippedStack(EquipmentSlot.HEAD);

                if (helmet.getItem() instanceof com.z_mods.atm.armor.item.SuperMarioHairItem) {
                    com.z_mods.atm.armor.item.SuperMarioHairItem.performSuperJumpFromServer(player);
                } else if (helmet.getItem() instanceof com.z_mods.atm.armor.item.CatNoirHairItem) {
                    com.z_mods.atm.armor.item.CatNoirHairItem.activateAbilityFromServer(player);
                } else if (helmet.getItem() instanceof com.z_mods.atm.armor.item.TanosHairItem) {
                    com.z_mods.atm.armor.item.TanosHairItem.activateAbilityFromServer(player);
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
                    com.z_mods.atm.item.PhotoCameraItem.storePhoto(
                            stack,
                            payload.width(),
                            payload.height(),
                            payload.pngBytes());
                    player.sendMessage(Text.translatable("message.atm.camera.photo_saved"), true);
                }));

        ServerPlayNetworking.registerGlobalReceiver(PrintPhotoPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    var player = context.player();
                    Hand hand = payload.mainHand() ? Hand.MAIN_HAND : Hand.OFF_HAND;
                    var stack = player.getStackInHand(hand);
                    if (!stack.isOf(ModItems.CAMERA) || !PhotoGalleryStorage.hasPhotos(stack)) {
                        return;
                    }

                    int index = Math.max(0, Math.min(payload.photoIndex(), PhotoGalleryStorage.getPhotoCount(stack) - 1));
                    ItemStack printed = new ItemStack(ModItems.PRINTED_PHOTO);
                    PhotoGalleryStorage.setSinglePhoto(
                            printed,
                            PhotoGalleryStorage.getPhotoWidth(stack, index),
                            PhotoGalleryStorage.getPhotoHeight(stack, index),
                            PhotoGalleryStorage.getPhotoBytes(stack, index),
                            PhotoGalleryStorage.getPhotoTime(stack, index));

                    if (!player.getInventory().insertStack(printed)) {
                        player.dropItem(printed, false);
                    }
                    player.sendMessage(Text.translatable("message.atm.camera.photo_printed"), true);
                }));

        ServerPlayNetworking.registerGlobalReceiver(ActivateGhostAbilityPayload.ID, (payload, context) ->
                context.server().execute(() -> GhostStateManager.activateAbility(context.player(), payload.slot(), payload.soundId())));

        ServerPlayNetworking.registerGlobalReceiver(ActivateGhostMaterializationPayload.ID, (payload, context) ->
                context.server().execute(() -> GhostMaterializationManager.activate(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(GhostPossessionControlPayload.ID, (payload, context) ->
                context.server().execute(() -> GhostStateManager.updatePossessionInput(
                        context.player(), payload.forward(), payload.sideways(), payload.jumping(), payload.yaw())));

        // Р В Р Р‹Р В РЎвЂР В Р вЂ¦Р РЋРІР‚В¦Р РЋР вЂљР В РЎвЂўР В Р вЂ¦Р В РЎвЂР В Р’В·Р В Р’В°Р РЋРІР‚В Р В РЎвЂР РЋР РЏ Р В РўвЂР В Р’В°Р В Р вЂ¦Р В Р вЂ¦Р РЋРІР‚в„–Р РЋРІР‚В¦ Р В РЎвЂ”Р РЋР вЂљР В РЎвЂ Р В Р вЂ Р РЋРІР‚В¦Р В РЎвЂўР В РўвЂР В Р’Вµ Р В РЎвЂР В РЎвЂ“Р РЋР вЂљР В РЎвЂўР В РЎвЂќР В Р’В°
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            // Р В Р Р‹Р В РЎвЂР В Р вЂ¦Р РЋРІР‚В¦Р РЋР вЂљР В РЎвЂўР В Р вЂ¦Р В РЎвЂР В Р’В·Р В РЎвЂР РЋР вЂљР РЋРЎвЂњР В Р’ВµР В РЎВ Р РЋР вЂљР В РЎвЂўР В Р’В»Р РЋР Р‰
            String role = RoleCommand.getPlayerRole(player);
            if (role != null) {
                ServerPlayNetworking.send(player, new SyncRolePayload(player.getUuid(), role));
            }
            GhostStateManager.sync(player);
            GhostPhaseState.get(player.getServerWorld()).syncTo(player);

            // Р В Р Р‹Р В РЎвЂР В Р вЂ¦Р РЋРІР‚В¦Р РЋР вЂљР В РЎвЂўР В Р вЂ¦Р В РЎвЂР В Р’В·Р В РЎвЂР РЋР вЂљР РЋРЎвЂњР В Р’ВµР В РЎВ Р РЋР С“Р В РЎвЂќР В РЎвЂР В Р вЂ¦
            String skin = SkinManager.getPlayerSkin(player.getUuid());
            if (skin != null) {
                ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skin));
            }
            com.z_mods.atm.story.PlayerVisibilityService
                    .syncAllToPlayer(player.getServerWorld(), player);

            SonicRingProgressManager.syncPlayer(player);
        });

        // Р В Р’В Р В Р’ВµР В РЎвЂ“Р В РЎвЂР РЋР С“Р РЋРІР‚С™Р РЋР вЂљР В Р’В°Р РЋРІР‚В Р В РЎвЂР РЋР РЏ Р В РЎвЂќР В РЎвЂўР В РЎВР В Р’В°Р В Р вЂ¦Р В РўвЂ
        CommandRegistrationCallback.EVENT.register(ScreamerCommand::register);
        CommandRegistrationCallback.EVENT.register(RoleCommand::register);
        CommandRegistrationCallback.EVENT.register(GhostBotCommand::register);
        CommandRegistrationCallback.EVENT.register(GhostTypeCommand::register);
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
        CommandRegistrationCallback.EVENT.register(com.z_mods.atm.command.AbilityCommand::register);
        CommandRegistrationCallback.EVENT
                .register(com.z_mods.atm.command.SonicCurveCommand::register);
        CommandRegistrationCallback.EVENT.register(RingTrailCommand::register);
        CommandRegistrationCallback.EVENT.register(DespawnCommand::register);
        CommandRegistrationCallback.EVENT.register(com.z_mods.atm.command.NpcAnimAllCommand::register);
        CommandRegistrationCallback.EVENT.register(com.z_mods.atm.command.NpcScaleCommand::register);
        CommandRegistrationCallback.EVENT.register(com.z_mods.atm.command.BossFightCommand::register);

        // Р В Р’В Р В Р’ВµР В РЎвЂ“Р В РЎвЂР РЋР С“Р РЋРІР‚С™Р РЋР вЂљР В Р’В°Р РЋРІР‚В Р В РЎвЂР РЋР РЏ Р В РЎвЂўР В Р’В±Р РЋР вЂљР В Р’В°Р В Р’В±Р В РЎвЂўР РЋРІР‚С™Р РЋРІР‚РЋР В РЎвЂР В РЎвЂќР В РЎвЂўР В Р вЂ  Р РЋР С“Р В РЎвЂўР В Р’В±Р РЋРІР‚в„–Р РЋРІР‚С™Р В РЎвЂР В РІвЂћвЂ“
        GertyAttackHandler.register();
        SuperMarioEventHandler.register();
        ArmorEquipEventHandler.register();
    }
}

