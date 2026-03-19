package com.z_mods.atm.story;

public enum StoryTriggerMode {
    POINT,
    AREA,
    ROUTE;

    public String displayName() {
        return switch (this) {
            case POINT -> "РўРѕС‡РєР°";
            case AREA -> "РћР±Р»Р°СЃС‚СЊ";
            case ROUTE -> "РњР°СЂС€СЂСѓС‚";
        };
    }

    public StoryTriggerMode next() {
        StoryTriggerMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
