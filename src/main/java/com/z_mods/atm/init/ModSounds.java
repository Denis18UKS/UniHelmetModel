package com.dvsh_mods.uni_workwear_models.init;

import com.dvsh_mods.uni_workwear_models.UniWorkwearModels;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ModSounds {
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

    private static final Map<String, SoundEvent> ALL = new HashMap<>();

    public static void init() {
        // Known sounds used directly in code.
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

        // Any future key added to sounds.json gets registered automatically.
        registerAllFromSoundsJson();
    }

    private static SoundEvent registerSound(String name) {
        SoundEvent cached = ALL.get(name);
        if (cached != null) {
            return cached;
        }

        Identifier id = Identifier.of(UniWorkwearModels.MOD_ID, name);
        SoundEvent existing = Registries.SOUND_EVENT.get(id);
        if (existing != null) {
            ALL.put(name, existing);
            return existing;
        }

        SoundEvent soundEvent = Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
        ALL.put(name, soundEvent);
        return soundEvent;
    }

    private static void registerAllFromSoundsJson() {
        try (InputStream in = ModSounds.class.getClassLoader()
                .getResourceAsStream("assets/" + UniWorkwearModels.MOD_ID + "/sounds.json")) {
            if (in == null) {
                return;
            }

            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            for (String key : root.keySet()) {
                registerSound(key);
            }
        } catch (Exception ignored) {
            // Keep startup resilient if sounds.json is malformed/missing.
        }
    }

    public static SoundEvent get(String name) {
        return ALL.get(name);
    }
}
