package com.dvsh_mods.uni_workwear_models.network;

public enum ScareType {
    FACE1,
    FACE2,
    FACE3,
    FACE4,
    FACE5,
    FACE6,
    FACE7,
    FACE8;

    public static ScareType random() {
        ScareType[] values = values();
        return values[(int)(Math.random() * values.length)];
    }
}
