package com.dvsh_mods.uni_workwear_models.init;

// import com.dvsh_mods.uni_workwear_models.screen.*;
// import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
// import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class ModScreens {

    public static void registerScreens() {
        // Регистрация связи между ScreenHandler и Screen на клиенте
        // Раскомментируйте когда создадите классы экранов
        /*
        HandledScreens.register(ModGUIs.MARIO_COIN_SCREEN_HANDLER, MarioCoinScreen::new);
        HandledScreens.register(ModGUIs.SONIC_RING_SCREEN_HANDLER, SonicRingScreen::new);
        HandledScreens.register(ModGUIs.CUSTOM_CRAFTING_SCREEN_HANDLER, CustomCraftingScreen::new);
        */
        System.out.println("ModScreens инициализирован (экраны пока не зарегистрированы)");
    }
}