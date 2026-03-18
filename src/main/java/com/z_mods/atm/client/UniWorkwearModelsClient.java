package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.client.render.AkumaRenderer;
import com.dvsh_mods.uni_workwear_models.client.render.EgyptNpcRenderer;
import com.dvsh_mods.uni_workwear_models.client.render.HorrorRenderer;
import com.dvsh_mods.uni_workwear_models.client.render.StorySteveNpcRenderer;
import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem;
import com.dvsh_mods.uni_workwear_models.armor.keybind.KeyBindings;
import com.dvsh_mods.uni_workwear_models.client.render.ScarabeyRenderer;
import com.dvsh_mods.uni_workwear_models.client.render.SgDollRenderer;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicHudRenderer;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicHudState;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicSurfaceClientState;
import com.dvsh_mods.uni_workwear_models.client.ring.RingCourseClientState;
import com.dvsh_mods.uni_workwear_models.client.ring.RingCourseHudRenderer;
import com.dvsh_mods.uni_workwear_models.client.PlayerVisibilityClientState;
import com.dvsh_mods.uni_workwear_models.client.BossFightHudState;
import com.dvsh_mods.uni_workwear_models.client.BossFightHudRenderer;
import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.network.StoryNextPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryTriggerEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryDialogEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenStoryAnimationEditorPayload;
import com.dvsh_mods.uni_workwear_models.network.OpenCameraAdjustPayload;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncRolePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSonicRingsPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncPlayerVisibilityPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncLoopCurvePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncCurveDebugPayload;
import com.dvsh_mods.uni_workwear_models.network.ShowStartGameScreenPayload;
import com.dvsh_mods.uni_workwear_models.network.StartOverlayChatPayload;
import com.dvsh_mods.uni_workwear_models.network.StartTransitionPayload;
import com.dvsh_mods.uni_workwear_models.network.RingCourseStatePayload;
import com.dvsh_mods.uni_workwear_models.network.BossFightStatePayload;
import com.dvsh_mods.uni_workwear_models.network.CameraListPayload;
import com.dvsh_mods.uni_workwear_models.network.CutsceneListPayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import com.dvsh_mods.uni_workwear_models.init.ModScreens;
import com.dvsh_mods.uni_workwear_models.network.MarioPackPayload;
import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.dvsh_mods.uni_workwear_models.client.CameraListClientState;
import com.dvsh_mods.uni_workwear_models.client.CutsceneListClientState;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class UniWorkwearModelsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("UniWorkwearModelsClient РёРЅРёС†РёР°Р»РёР·РёСЂРѕРІР°РЅ");

        EntityRendererRegistry.register(ModEntities.SCARABEY, ScarabeyRenderer::new);
        EntityRendererRegistry.register(ModEntities.SG_DOLL, SgDollRenderer::new);
        EntityRendererRegistry.register(ModEntities.AKYMA, AkumaRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_ANUBIS, EgyptNpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_BASTET, EgyptNpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_HORUS, EgyptNpcRenderer::new);
        for (var entry : ModEntities.HORROR_TYPES.entrySet()) {
            EntityRendererRegistry.register(entry.getValue(), HorrorRenderer::new);
        }
        for (var entry : ModEntities.getStoryNpcEntries()) {
            EntityRendererRegistry.register(entry.getValue(), StorySteveNpcRenderer::new);
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncRolePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.role() == null || payload.role().isEmpty()) {
                    RoleStorage.removePlayer(payload.playerUuid());
                } else {
                    RoleStorage.setPlayerRole(payload.playerUuid(), payload.role());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncSkinPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.skinName() == null || payload.skinName().isEmpty()) {
                    SkinManager.resetPlayerSkin(payload.playerUuid());
                } else {
                    SkinManager.setPlayerSkin(payload.playerUuid(), payload.skinName());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncPlayerVisibilityPayload.ID, (payload, context) -> {
            context.client().execute(() ->
                    PlayerVisibilityClientState.setVisible(payload.playerId(), payload.visible()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncSonicRingsPayload.ID, (payload, context) -> {
            context.client().execute(() -> SonicHudState.update(
                    payload.personalRings(),
                    payload.totalRings(),
                    payload.personalGoal(),
                    payload.totalGoal(),
                    payload.marioCoins(),
                    payload.reactiveBalance(),
                    payload.gorgonaDust()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncLoopCurvePayload.ID, (payload, context) -> {
            context.client().execute(() -> SonicSurfaceClientState.updateCurve(payload.playerId(), payload.curveName(),
                    payload.progress()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncCurveDebugPayload.ID, (payload, context) -> {
            context.client().execute(() -> com.dvsh_mods.uni_workwear_models.client.sonic.LoopCurveDebugRenderer
                    .updateData(payload.data()));
        });

        ClientPlayNetworking.registerGlobalReceiver(ShowStartGameScreenPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().currentScreen == null
                        || !(context.client().currentScreen instanceof StartGameScreen)) {
                    context.client().setScreen(new StartGameScreen(payload.buttonText(), payload.subtitle()));
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(StartTransitionPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.clearChat() && context.client().inGameHud != null) {
                    context.client().inGameHud.getChatHud().clear(false);
                }
                if (payload.blackTicks() > 0) {
                    StartTransitionClientState.start(payload.blackTicks(), payload.forceHudHidden());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(MarioPackPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                MinecraftClient client = context.client();
                ResourcePackManager manager = client.getResourcePackManager();
                String packId = UniWorkwearModels.MOD_ID + ":mario_pack";
                if (payload.enable()) {
                    manager.enable(packId);
                } else {
                    manager.disable(packId);
                }
                client.reloadResources();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(RingCourseStatePayload.ID, (payload, context) -> {
            context.client().execute(() -> RingCourseClientState.update(
                    payload.active(), payload.current(), payload.total()));
        });

        ClientPlayNetworking.registerGlobalReceiver(BossFightStatePayload.ID, (payload, context) -> {
            context.client().execute(() -> BossFightHudState.update(
                    payload.visible(), payload.progress(), payload.stage(), payload.stages()));
        });

        ClientPlayNetworking.registerGlobalReceiver(CameraListPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                CameraListClientState.update(payload.cameras());
                if (context.client().currentScreen instanceof CameraListScreen screen) {
                    screen.refreshFromState();
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(CutsceneListPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                CutsceneListClientState.update(payload.names());
                if (context.client().currentScreen instanceof CutsceneListScreen screen) {
                    screen.refreshFromState();
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(StartOverlayChatPayload.ID, (payload, context) -> {
            context.client().execute(() ->
                    StartTransitionClientState.addOverlayMessage(payload.message(), payload.color(), payload.ttlTicks()));
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenStoryTriggerEditorPayload.ID, (payload, context) -> {
            context.client().execute(() -> context.client().setScreen(
                    new StoryTriggerEditorScreen(
                            payload.originalName(),
                            payload.name(),
                            payload.modeKey(),
                            payload.modeName(),
                            payload.positionSummary(),
                            payload.visible(),
                            payload.enabled(),
                            payload.oneShot(),
                            payload.pointGroup(),
                            payload.areaGroup(),
                            payload.routeGroup())));
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenStoryDialogEditorPayload.ID, (payload, context) -> {
            context.client().execute(() -> context.client().setScreen(
                    new StoryDialogEditorScreen(
                            payload.triggerName(),
                            payload.dialogName(),
                            payload.serializedLines(),
                            payload.animationOptions(),
                            payload.dialogEntries(),
                            payload.triggerOptions(),
                            payload.triggerCatalog(),
                            payload.phaseOptions(),
                            payload.activePhase())));
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenStoryAnimationEditorPayload.ID, (payload, context) -> {
            context.client().execute(() -> context.client().setScreen(
                    new StoryAnimationEditorScreen(
                            payload.groupName(),
                            payload.serializedRows(),
                            payload.triggerOptions(),
                            payload.groupEntries(),
                            payload.animationToggleEntries(),
                            payload.entityOptions(),
                            payload.animationOptions())));
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenCameraAdjustPayload.ID, (payload, context) -> {
            context.client().execute(() -> context.client().setScreen(
                    new StoryCameraAdjustScreen(payload.entityId())));
        });

        ClientPlayNetworking.registerGlobalReceiver(CameraViewModePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.active()) {
                    CameraHudClientState.enterCameraView(payload.hideHud());
                } else {
                    CameraHudClientState.exitCameraView();
                }
            });
        });

        KeyBindings.register();

        // РћР±СЂР°Р±РѕС‚С‡РёРє РЅР°Р¶Р°С‚РёСЏ СѓРЅРёРІРµСЂСЃР°Р»СЊРЅРѕР№ РєР»Р°РІРёС€Рё СЃРїРѕСЃРѕР±РЅРѕСЃС‚Рё (G)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SonicSurfaceClientState.tick(client);
            StartTransitionClientState.tick();
            if (client.player == null)
                return;

            while (KeyBindings.superJumpKey.wasPressed()) {
                if (PhotoCameraCapture.captureHeldCamera(client)) {
                    continue;
                }
                PlayerEntity player = client.player;
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);

                // РџСЂРѕРІРµСЂСЏРµРј, РЅР°РґРµС‚Р° Р»Рё РЅСѓР¶РЅР°СЏ РїСЂРёС‡РµСЃРєР°
                boolean isMario = helmet.getItem() instanceof SuperMarioHairItem;
                boolean isThanos = helmet.getItem() instanceof TanosHairItem;

                if (isMario || isThanos) {
                    // РћС‚РїСЂР°РІР»СЏРµРј РїР°РєРµС‚ РЅР° СЃРµСЂРІРµСЂ (SuperJumpPayload С‚РµРїРµСЂСЊ СЂР°Р±РѕС‚Р°РµС‚ РєР°Рє РѕР±С‰РёР№ РїР°РєРµС‚
                    // СЃРїРѕСЃРѕР±РЅРѕСЃС‚РµР№)
                    if (ClientPlayNetworking.canSend(SuperJumpPayload.ID)) {
                        ClientPlayNetworking.send(new SuperJumpPayload());
                    }
                } else {
                    player.sendMessage(
                            Text.literal("В§cРќР°РґРµРЅСЊС‚Рµ РїСЂРёС‡С‘СЃРєСѓ РњР°СЂРёРѕ РёР»Рё РўР°РЅРѕСЃР° РґР»СЏ РёСЃРїРѕР»СЊР·РѕРІР°РЅРёСЏ СЃРїРѕСЃРѕР±РЅРѕСЃС‚Рё!"), true);
                }
            }

            while (KeyBindings.storyNextKey.wasPressed()) {
                if (ClientPlayNetworking.canSend(StoryNextPayload.ID)) {
                    ClientPlayNetworking.send(new StoryNextPayload());
                }
            }
        });

        SamantaLookTracker.register();
        ModScreens.registerScreens();
        SonicHudRenderer.register();
        RingCourseHudRenderer.register();
        BossFightHudRenderer.register();
        com.dvsh_mods.uni_workwear_models.client.sonic.LoopCurveDebugRenderer.register();
    }
}
