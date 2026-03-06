package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem;
import com.dvsh_mods.uni_workwear_models.armor.keybind.KeyBindings;
import com.dvsh_mods.uni_workwear_models.client.musicworld.MusicWorldClientCommand;
import com.dvsh_mods.uni_workwear_models.client.musicworld.MusicWorldController;
import com.dvsh_mods.uni_workwear_models.client.render.ScarabeyRenderer;
import com.dvsh_mods.uni_workwear_models.client.render.SgDollRenderer;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicHudRenderer;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicHudState;
import com.dvsh_mods.uni_workwear_models.client.sonic.SonicSurfaceClientState;
import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import com.dvsh_mods.uni_workwear_models.network.StoryNextPayload;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncRolePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSonicRingsPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncLoopCurvePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncCurveDebugPayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import com.dvsh_mods.uni_workwear_models.init.ModScreens;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class UniWorkwearModelsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("UniWorkwearModelsClient инициализирован");

        EntityRendererRegistry.register(ModEntities.SCARABEY, ScarabeyRenderer::new);
        EntityRendererRegistry.register(ModEntities.SG_DOLL, SgDollRenderer::new);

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

        ClientPlayNetworking.registerGlobalReceiver(SyncSonicRingsPayload.ID, (payload, context) -> {
            context.client().execute(() -> SonicHudState.update(payload.personalRings(), payload.totalRings(),
                    payload.personalGoal(), payload.totalGoal()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncLoopCurvePayload.ID, (payload, context) -> {
            context.client().execute(() -> SonicSurfaceClientState.updateCurve(payload.playerId(), payload.curveName(),
                    payload.progress()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncCurveDebugPayload.ID, (payload, context) -> {
            context.client().execute(() -> com.dvsh_mods.uni_workwear_models.client.sonic.LoopCurveDebugRenderer
                    .updateData(payload.data()));
        });

        KeyBindings.register();
        ClientCommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess) -> MusicWorldClientCommand.register(dispatcher));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(MusicWorldController::render);

        // Обработчик нажатия универсальной клавиши способности (G)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SonicSurfaceClientState.tick(client);
            MusicWorldController.tick(client);
            if (client.player == null)
                return;

            while (KeyBindings.superJumpKey.wasPressed()) {
                PlayerEntity player = client.player;
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);

                // Проверяем, надета ли нужная прическа
                boolean isMario = helmet.getItem() instanceof SuperMarioHairItem;
                boolean isThanos = helmet.getItem() instanceof TanosHairItem;

                if (isMario || isThanos) {
                    // Отправляем пакет на сервер (SuperJumpPayload теперь работает как общий пакет
                    // способностей)
                    if (ClientPlayNetworking.canSend(SuperJumpPayload.ID)) {
                        ClientPlayNetworking.send(new SuperJumpPayload());
                    }
                } else {
                    player.sendMessage(
                            Text.literal("§cНаденьте причёску Марио или Таноса для использования способности!"), true);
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
        com.dvsh_mods.uni_workwear_models.client.sonic.LoopCurveDebugRenderer.register();
    }
}
