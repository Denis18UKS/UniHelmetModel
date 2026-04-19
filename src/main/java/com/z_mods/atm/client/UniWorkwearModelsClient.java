package com.z_mods.atm.client;

import com.z_mods.atm.client.render.AkumaRenderer;
import com.z_mods.atm.client.render.EgyptNpcRenderer;
import com.z_mods.atm.client.render.HorrorRenderer;
import com.z_mods.atm.client.render.PhotoWallBlockEntityRenderer;
import com.z_mods.atm.client.render.PrintedPhotoRenderer;
import com.z_mods.atm.client.render.StorySteveNpcRenderer;
import com.z_mods.atm.armor.item.SuperMarioHairItem;
import com.z_mods.atm.armor.item.TanosHairItem;
import com.z_mods.atm.armor.keybind.KeyBindings;
import com.z_mods.atm.client.render.ScarabeyRenderer;
import com.z_mods.atm.client.render.SgDollRenderer;
import com.z_mods.atm.client.sonic.SonicHudRenderer;
import com.z_mods.atm.client.sonic.SonicHudState;
import com.z_mods.atm.client.sonic.SonicSurfaceClientState;
import com.z_mods.atm.client.ring.RingCourseClientState;
import com.z_mods.atm.client.ring.RingCourseHudRenderer;
import com.z_mods.atm.client.PlayerVisibilityClientState;
import com.z_mods.atm.client.BossFightHudState;
import com.z_mods.atm.client.BossFightHudRenderer;
import com.z_mods.atm.init.ModEntities;
import com.z_mods.atm.init.ModBlockEntities;
import com.z_mods.atm.init.ModItems;
import com.z_mods.atm.network.CameraViewModePayload;
import com.z_mods.atm.network.StoryNextPayload;
import com.z_mods.atm.network.ActivateGhostAbilityPayload;
import com.z_mods.atm.network.ActivateGhostMaterializationPayload;
import com.z_mods.atm.network.GhostPossessionControlPayload;
import com.z_mods.atm.network.SyncGhostPossessionPayload;
import com.z_mods.atm.network.SyncGhostMaterializationPayload;
import com.z_mods.atm.network.SyncGhostPhaseConfigPayload;
import com.z_mods.atm.network.OpenStoryTriggerEditorPayload;
import com.z_mods.atm.network.OpenStoryDialogEditorPayload;
import com.z_mods.atm.network.OpenStoryAnimationEditorPayload;
import com.z_mods.atm.network.OpenCameraAdjustPayload;
import com.z_mods.atm.network.SuperJumpPayload;
import com.z_mods.atm.network.SyncRolePayload;
import com.z_mods.atm.network.SyncGhostTypePayload;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.network.SyncSonicRingsPayload;
import com.z_mods.atm.network.SyncPlayerVisibilityPayload;
import com.z_mods.atm.network.SyncLoopCurvePayload;
import com.z_mods.atm.network.SyncCurveDebugPayload;
import com.z_mods.atm.network.ShowStartGameScreenPayload;
import com.z_mods.atm.network.StartOverlayChatPayload;
import com.z_mods.atm.network.StartTransitionPayload;
import com.z_mods.atm.network.RingCourseStatePayload;
import com.z_mods.atm.network.BossFightStatePayload;
import com.z_mods.atm.network.CameraListPayload;
import com.z_mods.atm.network.CutsceneListPayload;
import com.z_mods.atm.skin.SkinManager;
import com.z_mods.atm.util.RoleStorage;
import com.z_mods.atm.init.ModScreens;
import com.z_mods.atm.network.MarioPackPayload;
import com.z_mods.atm.UniWorkwearModels;
import com.z_mods.atm.client.CameraListClientState;
import com.z_mods.atm.client.CutsceneListClientState;
import com.z_mods.atm.ghost.GhostPhaseRules;
import com.z_mods.atm.ghost.GhostType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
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
        System.out.println("UniWorkwearModelsClient Р С‘Р Р…Р С‘РЎвЂ Р С‘Р В°Р В»Р С‘Р В·Р С‘РЎР‚Р С•Р Р†Р В°Р Р…");

        EntityRendererRegistry.register(ModEntities.SCARABEY, ScarabeyRenderer::new);
        EntityRendererRegistry.register(ModEntities.SG_DOLL, SgDollRenderer::new);
        EntityRendererRegistry.register(ModEntities.AKYMA, AkumaRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_ANUBIS, EgyptNpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_BASTET, EgyptNpcRenderer::new);
        EntityRendererRegistry.register(ModEntities.EGYPTH_HORUS, EgyptNpcRenderer::new);
        BuiltinItemRendererRegistry.INSTANCE.register(
                ModItems.PRINTED_PHOTO,
                (stack, mode, matrices, vertexConsumers, light, overlay) ->
                        PrintedPhotoRenderer.INSTANCE.renderForMode(stack, mode, matrices, vertexConsumers, light, overlay));
        BlockEntityRendererFactories.register(ModBlockEntities.PHOTO_WALL, PhotoWallBlockEntityRenderer::new);
        for (var entry : ModEntities.HORROR_TYPES.entrySet()) {
            EntityRendererRegistry.register(entry.getValue(), HorrorRenderer::new);
        }
        for (var entry : ModEntities.getStoryNpcEntries()) {
            EntityRendererRegistry.register(entry.getValue(), StorySteveNpcRenderer::new);
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncRolePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                String previousRole = RoleStorage.getPlayerRole(payload.playerUuid());
                if (payload.role() == null || payload.role().isEmpty()) {
                    RoleStorage.removePlayer(payload.playerUuid());
                } else {
                    RoleStorage.setPlayerRole(payload.playerUuid(), payload.role());
                }
                if (context.client().player != null && payload.playerUuid().equals(context.client().player.getUuid())) {
                    boolean wasGhost = "ghost".equalsIgnoreCase(previousRole);
                    boolean isGhost = "ghost".equalsIgnoreCase(payload.role());
                    if (wasGhost != isGhost) {
                        if (isGhost) {
                            GhostSkinTransitionState.start(payload.playerUuid());
                        } else {
                            GhostSkinTransitionState.startReset(payload.playerUuid());
                            GhostMaterializationClientState.set(payload.playerUuid(), 0);
                        }
                    }
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncSkinPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.skinName() == null || payload.skinName().isEmpty()) {
                    if ("ghost_women".equals(SkinManager.getPlayerSkin(payload.playerUuid()))
                            || "ghost".equalsIgnoreCase(RoleStorage.getPlayerRole(payload.playerUuid()))) {
                        GhostSkinTransitionState.startReset(payload.playerUuid());
                    }
                    SkinManager.resetPlayerSkin(payload.playerUuid());
                } else {
                    SkinManager.setPlayerSkin(payload.playerUuid(), payload.skinName());
                    if ("ghost_women".equals(payload.skinName())
                            && "ghost".equalsIgnoreCase(RoleStorage.getPlayerRole(payload.playerUuid()))) {
                        GhostSkinTransitionState.start(payload.playerUuid());
                    }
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
            context.client().execute(() -> com.z_mods.atm.client.sonic.LoopCurveDebugRenderer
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

        ClientPlayNetworking.registerGlobalReceiver(SyncGhostTypePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                GhostType type = GhostType.byId(payload.ghostTypeId());
                GhostTypeClientState.setState(
                        type,
                        payload.formerName(),
                        payload.deathStory(),
                        payload.cooldownOneMs(),
                        payload.cooldownTwoMs(),
                        payload.cooldownThreeMs(),
                        payload.cooldownFourMs(),
                        payload.cooldownFiveMs());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncGhostPossessionPayload.ID, (payload, context) -> {
            context.client().execute(() -> GhostPossessionClientState.set(
                    payload.active(),
                    payload.controller(),
                    payload.counterpartUuid(),
                    payload.counterpartName(),
                    payload.ticksLeft()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncGhostMaterializationPayload.ID, (payload, context) -> {
            context.client().execute(() ->
                    GhostMaterializationClientState.set(payload.playerUuid(), payload.ticksLeft()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncGhostPhaseConfigPayload.ID, (payload, context) -> {
            context.client().execute(() -> GhostPhaseRules.replaceAll(
                    payload.data().isBlank() ? java.util.Set.of() : java.util.Set.of(payload.data().split("\\n"))));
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

        // Р С›Р В±РЎР‚Р В°Р В±Р С•РЎвЂљРЎвЂЎР С‘Р С” Р Р…Р В°Р В¶Р В°РЎвЂљР С‘РЎРЏ РЎС“Р Р…Р С‘Р Р†Р ВµРЎР‚РЎРѓР В°Р В»РЎРЉР Р…Р С•Р в„– Р С”Р В»Р В°Р Р†Р С‘РЎв‚¬Р С‘ РЎРѓР С—Р С•РЎРѓР С•Р В±Р Р…Р С•РЎРѓРЎвЂљР С‘ (G)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SonicSurfaceClientState.tick(client);
            StartTransitionClientState.tick();
            if (client.player == null)
                return;

            while (KeyBindings.openGhostMenuKey.wasPressed()) {
                if (client.currentScreen == null && isGhostPlayer(client.player)) {
                    client.setScreen(new GhostTypeScreen());
                }
            }

            while (KeyBindings.ghostAbilityOneKey.wasPressed()) {
                triggerGhostAbility(0);
            }
            while (KeyBindings.ghostAbilityTwoKey.wasPressed()) {
                triggerGhostAbility(1);
            }
            while (KeyBindings.ghostAbilityThreeKey.wasPressed()) {
                triggerGhostAbility(2);
            }
            while (KeyBindings.ghostAbilityFourKey.wasPressed()) {
                triggerGhostAbility(3);
            }
            while (KeyBindings.ghostAbilityFiveKey.wasPressed()) {
                triggerGhostAbility(4);
            }

            while (KeyBindings.ghostMaterializeKey.wasPressed()) {
                if (client.currentScreen == null && isGhostPlayer(client.player)
                        && ClientPlayNetworking.canSend(ActivateGhostMaterializationPayload.ID)) {
                    ClientPlayNetworking.send(new ActivateGhostMaterializationPayload());
                }
            }

            if (GhostPossessionClientState.isController() && ClientPlayNetworking.canSend(GhostPossessionControlPayload.ID)) {
                float forward = 0.0F;
                float sideways = 0.0F;
                if (client.options.forwardKey.isPressed()) {
                    forward += 1.0F;
                }
                if (client.options.backKey.isPressed()) {
                    forward -= 1.0F;
                }
                if (client.options.leftKey.isPressed()) {
                    sideways += 1.0F;
                }
                if (client.options.rightKey.isPressed()) {
                    sideways -= 1.0F;
                }
                ClientPlayNetworking.send(new GhostPossessionControlPayload(
                        forward,
                        sideways,
                        client.options.jumpKey.isPressed(),
                        client.player.getYaw()));
            }

            while (KeyBindings.superJumpKey.wasPressed()) {
                if (PhotoCameraCapture.captureHeldCamera(client)) {
                    continue;
                }
                PlayerEntity player = client.player;
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);

                // Р СџРЎР‚Р С•Р Р†Р ВµРЎР‚РЎРЏР ВµР С, Р Р…Р В°Р Т‘Р ВµРЎвЂљР В° Р В»Р С‘ Р Р…РЎС“Р В¶Р Р…Р В°РЎРЏ Р С—РЎР‚Р С‘РЎвЂЎР ВµРЎРѓР С”Р В°
                boolean isMario = helmet.getItem() instanceof SuperMarioHairItem;
                boolean isThanos = helmet.getItem() instanceof TanosHairItem;

                if (isMario || isThanos) {
                    // Р С›РЎвЂљР С—РЎР‚Р В°Р Р†Р В»РЎРЏР ВµР С Р С—Р В°Р С”Р ВµРЎвЂљ Р Р…Р В° РЎРѓР ВµРЎР‚Р Р†Р ВµРЎР‚ (SuperJumpPayload РЎвЂљР ВµР С—Р ВµРЎР‚РЎРЉ РЎР‚Р В°Р В±Р С•РЎвЂљР В°Р ВµРЎвЂљ Р С”Р В°Р С” Р С•Р В±РЎвЂ°Р С‘Р в„– Р С—Р В°Р С”Р ВµРЎвЂљ
                    // РЎРѓР С—Р С•РЎРѓР С•Р В±Р Р…Р С•РЎРѓРЎвЂљР ВµР в„–)
                    if (ClientPlayNetworking.canSend(SuperJumpPayload.ID)) {
                        ClientPlayNetworking.send(new SuperJumpPayload());
                    }
                } else {
                    player.sendMessage(
                            Text.literal("Р’В§cР СњР В°Р Т‘Р ВµР Р…РЎРЉРЎвЂљР Вµ Р С—РЎР‚Р С‘РЎвЂЎРЎвЂРЎРѓР С”РЎС“ Р СљР В°РЎР‚Р С‘Р С• Р С‘Р В»Р С‘ Р СћР В°Р Р…Р С•РЎРѓР В° Р Т‘Р В»РЎРЏ Р С‘РЎРѓР С—Р С•Р В»РЎРЉР В·Р С•Р Р†Р В°Р Р…Р С‘РЎРЏ РЎРѓР С—Р С•РЎРѓР С•Р В±Р Р…Р С•РЎРѓРЎвЂљР С‘!"), true);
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
        GhostHudRenderer.register();
        com.z_mods.atm.client.sonic.LoopCurveDebugRenderer.register();
    }

    private static boolean isGhostPlayer(PlayerEntity player) {
        String role = RoleStorage.getPlayerRole(player.getUuid());
        return role != null && "ghost".equalsIgnoreCase(role.trim());
    }

    private static void triggerGhostAbility(int slot) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null || !isGhostPlayer(client.player)) {
            return;
        }
        if (GhostTypeClientState.getCurrentType() == null) {
            client.player.sendMessage(Text.translatable("message.atm.ghost_type.missing"), true);
            return;
        }
        ClientPlayNetworking.send(new ActivateGhostAbilityPayload(slot, GhostTypeClientState.getSelectedSoundId()));
    }
}
