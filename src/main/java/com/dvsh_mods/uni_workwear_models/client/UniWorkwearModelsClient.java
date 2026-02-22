package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.armor.keybind.KeyBindings;
import com.dvsh_mods.uni_workwear_models.armor.render.HairRenderManager;
import com.dvsh_mods.uni_workwear_models.client.render.ScarabeyRenderer;
import com.dvsh_mods.uni_workwear_models.init.ModEntities;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import com.dvsh_mods.uni_workwear_models.network.SyncRolePayload;
import com.dvsh_mods.uni_workwear_models.network.SyncSkinPayload;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import com.dvsh_mods.uni_workwear_models.init.ModScreens;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class UniWorkwearModelsClient implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        System.out.println("UniWorkwearModelsClient инициализирован");

        // Регистрируем рендерер для скарабея
        EntityRendererRegistry.register(ModEntities.SCARABEY, ScarabeyRenderer::new);
        
        // Регистрируем接收 пакетов для синхронизации ролей
        ClientPlayNetworking.registerGlobalReceiver(SyncRolePayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.role() == null || payload.role().isEmpty()) {
                    RoleStorage.removePlayer(payload.playerUuid());
                    System.out.println("Роль сброшена для UUID: " + payload.playerUuid());
                } else {
                    RoleStorage.setPlayerRole(payload.playerUuid(), payload.role());
                    System.out.println("Роль установлена: " + payload.role() + " для UUID: " + payload.playerUuid());
                }
            });
        });
        
        // Регистрируем接收 пакетов для синхронизации скинов
        ClientPlayNetworking.registerGlobalReceiver(SyncSkinPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.skinName() == null || payload.skinName().isEmpty()) {
                    SkinManager.resetPlayerSkin(payload.playerUuid());
                    System.out.println("Скин сброшен для UUID: " + payload.playerUuid());
                } else {
                    SkinManager.setPlayerSkin(payload.playerUuid(), payload.skinName());
                    System.out.println("Скин установлен: " + payload.skinName() + " для UUID: " + payload.playerUuid());
                }
            });
        });
        
        // Регистрируем клавиши
        KeyBindings.register();
        
        // Обработчик нажатия клавиши
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            
            // Проверяем нажатие клавиши суперпрыжка
            while (KeyBindings.superJumpKey.wasPressed()) {
                PlayerEntity player = client.player;
                
                // Проверяем, надет ли предмет
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem) {
                    // Отправляем пакет на сервер
                    if (ClientPlayNetworking.canSend(SuperJumpPayload.ID)) {
                        ClientPlayNetworking.send(new SuperJumpPayload());
                        player.sendMessage(Text.literal("§aЗапрос на суперпрыжок отправлен"), true);
                    }
                } else {
                    player.sendMessage(Text.literal("§cНаденьте причёску Супер Марио для суперпрыжка!"), true);
                }
            }
        });

        ModScreens.registerScreens();
    }
}