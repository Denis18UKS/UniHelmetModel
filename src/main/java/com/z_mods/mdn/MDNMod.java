package com.z_mods.mdn;

import com.z_mods.mdn.command.MDNCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public final class MDNMod implements ModInitializer {
    public static final String MOD_ID = "mdn";

    @Override
    public void onInitialize() {
        NightDangerSystem.init();
        CommandRegistrationCallback.EVENT.register(MDNCommand::register);
    }
}
