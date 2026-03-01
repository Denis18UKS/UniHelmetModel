package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    // Объявляем SoundEvent для шипения горгоны
    public static SoundEvent GORGONA_HISS;
    public static SoundEvent SUPERMARIO_JUMP;
    public static SoundEvent SUPERMARIO_JUMP_KILL;
    public static SoundEvent FLIGHT_UP;
    public static SoundEvent FALL;
    public static SoundEvent SCREAMER;
    public static SoundEvent SG_DOLL_SONG;
    public static SoundEvent SONAR_REACTIVE;
    public static SoundEvent SONIC_RUN_LOOP;
    public static SoundEvent SONIC_JUMP;
    public static SoundEvent SONIC_WO;
    public static SoundEvent SONIC_WOHOO;
    public static SoundEvent SONIC_TOO_SLOW;

    public static void init() {
        // Регистрируем звук шипения горгоны
        GORGONA_HISS = registerSound("gorgona_hiss");
        
        SUPERMARIO_JUMP = registerSound("super_mario_jump");
        SUPERMARIO_JUMP_KILL = registerSound("super_mario_bros_mushroom");
        
        FLIGHT_UP = registerSound("flight_up");
        FALL = registerSound("fall");
        SCREAMER = registerSound("screamer");
        SG_DOLL_SONG = registerSound("sg_doll_song");
        SONAR_REACTIVE = registerSound("sonar_reactive");
        SONIC_RUN_LOOP = registerSound("sonic_run_loop");
        SONIC_JUMP = registerSound("sonic_jump");
        SONIC_WO = registerSound("sonic_wo");
        SONIC_WOHOO = registerSound("sonic_wohoo");
        SONIC_TOO_SLOW = registerSound("sonic_too_slow");
        
    }

    // Метод для регистрации звуков
    private static SoundEvent registerSound(String name) {
        Identifier id = Identifier.of(UniWorkwearModels.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }
}
