package com.dvsh_mods.uni_workwear_models;

import com.dvsh_mods.uni_workwear_models.init.ModArmors;
import com.dvsh_mods.uni_workwear_models.init.ModItemGroup;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.armor.event.SuperMarioEventHandler;
import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.network.GlitchPayload;
import com.dvsh_mods.uni_workwear_models.network.SuperJumpPayload;
import com.dvsh_mods.uni_workwear_models.command.ScreamerCommand;
import com.dvsh_mods.uni_workwear_models.command.RoleCommand;
import com.dvsh_mods.uni_workwear_models.armor.item.GertyAttackHandler;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.text.Text;

public class UniWorkwearModels implements ModInitializer {
    public static final String MOD_ID = "uni_workwear_models";

    public UniWorkwearModels() { }

    @Override
    public void onInitialize() {
        
        ModArmors.init();
        ModItemGroup.init();
        ModSounds.init();
        
        // Регистрация пакетов
        PayloadTypeRegistry.playS2C().register(ScarePayload.ID, ScarePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GlitchPayload.ID, GlitchPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SuperJumpPayload.ID, SuperJumpPayload.CODEC);
        
        // Обработчик пакета суперпрыжка на сервере
        ServerPlayNetworking.registerGlobalReceiver(SuperJumpPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                var helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                
                if (helmet.getItem() instanceof com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem) {
                    // Вызываем метод суперпрыжка
                    com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem.performSuperJumpFromServer(player);
                } else {
                    player.sendMessage(Text.literal("§cПричёска не надета!"), true);
                }
            });
        });
        
        CommandRegistrationCallback.EVENT.register(ScreamerCommand::register);
        CommandRegistrationCallback.EVENT.register(RoleCommand::register);
        GertyAttackHandler.register();
        SuperMarioEventHandler.register();
    }
}