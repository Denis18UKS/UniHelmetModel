package com.dvsh_mods.uni_workwear_models.init;

// import com.dvsh_mods.uni_workwear_models.screen.*;
// import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
// import net.minecraft.registry.Registries;
// import net.minecraft.registry.Registry;
// import net.minecraft.screen.ScreenHandlerType;
// import net.minecraft.util.Identifier;

import static com.dvsh_mods.uni_workwear_models.UniWorkwearModels.MOD_ID;

public class ModGUIs {

    // Типы ScreenHandler для GUI (закомментировано до создания классов)
    // public static ScreenHandlerType<MarioCoinScreenHandler> MARIO_COIN_SCREEN_HANDLER;
    // public static ScreenHandlerType<SonicRingScreenHandler> SONIC_RING_SCREEN_HANDLER;
    // public static ScreenHandlerType<CustomCraftingScreenHandler> CUSTOM_CRAFTING_SCREEN_HANDLER;

    public static void init() {
        // initScreenHandlers();
        System.out.println("ModGUIs инициализирован (GUI пока не зарегистрированы)");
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