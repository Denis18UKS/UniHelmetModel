package com.z_mods.atm.init;

// import com.z_mods.atm.screen.*;
// import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
// import net.minecraft.registry.Registries;
// import net.minecraft.registry.Registry;
// import net.minecraft.screen.ScreenHandlerType;
// import net.minecraft.util.Identifier;

import static com.z_mods.atm.UniWorkwearModels.MOD_ID;

public class ModGUIs {

    // РўРёРїС‹ ScreenHandler РґР»СЏ GUI (Р·Р°РєРѕРјРјРµРЅС‚РёСЂРѕРІР°РЅРѕ РґРѕ СЃРѕР·РґР°РЅРёСЏ РєР»Р°СЃСЃРѕРІ)
    // public static ScreenHandlerType<MarioCoinScreenHandler> MARIO_COIN_SCREEN_HANDLER;
    // public static ScreenHandlerType<SonicRingScreenHandler> SONIC_RING_SCREEN_HANDLER;
    // public static ScreenHandlerType<CustomCraftingScreenHandler> CUSTOM_CRAFTING_SCREEN_HANDLER;

    public static void init() {
        // initScreenHandlers();
        System.out.println("ModGUIs РёРЅРёС†РёР°Р»РёР·РёСЂРѕРІР°РЅ (GUI РїРѕРєР° РЅРµ Р·Р°СЂРµРіРёСЃС‚СЂРёСЂРѕРІР°РЅС‹)");
    }

    /*
    public static <T extends ScreenHandler> ScreenHandlerType<T> registerScreenHandler(String name, ScreenHandlerType<T> type) {
        return Registry.register(
                Registries.SCREEN_HANDLER,
                Identifier.of(MOD_ID, name),
                type
        );
    }

    private static void initScreenHandlers() {
        MARIO_COIN_SCREEN_HANDLER = registerScreenHandler("mario_coin",
                new ScreenHandlerType<>(MarioCoinScreenHandler::new));

        SONIC_RING_SCREEN_HANDLER = registerScreenHandler("sonic_ring",
                new ScreenHandlerType<>(SonicRingScreenHandler::new));

        CUSTOM_CRAFTING_SCREEN_HANDLER = registerScreenHandler("custom_crafting",
                new ExtendedScreenHandlerType<>(CustomCraftingScreenHandler::new));
    }
    */
}