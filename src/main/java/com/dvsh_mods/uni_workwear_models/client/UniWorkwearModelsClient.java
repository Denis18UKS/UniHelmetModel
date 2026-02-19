package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.armor.keybind.KeyBindings;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class UniWorkwearModelsClient implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        System.out.println("UniWorkwearModelsClient инициализирован");
        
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
    }
}