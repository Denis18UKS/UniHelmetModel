package com.dvsh_mods.uni_workwear_models;

import com.dvsh_mods.uni_workwear_models.init.ModArmors;
import com.dvsh_mods.uni_workwear_models.init.ModItemGroup;
import com.dvsh_mods.uni_workwear_models.init.ModSounds;
import com.dvsh_mods.uni_workwear_models.network.ScarePayload;
import com.dvsh_mods.uni_workwear_models.network.GlitchPayload;
import com.dvsh_mods.uni_workwear_models.command.ScreamerCommand;
import com.dvsh_mods.uni_workwear_models.armor.item.GertyAttackHandler;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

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
        
        CommandRegistrationCallback.EVENT.register(ScreamerCommand::register);
        GertyAttackHandler.register();
    }
}