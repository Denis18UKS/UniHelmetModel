package com.dvsh_mods.uni_workwear_models.story;

public enum StoryTriggerMode {
    POINT,
    AREA,
    ROUTE;

    public String displayName() {
        return switch (this) {
            case POINT -> "Точка";
            case AREA -> "Область";
            case ROUTE -> "Маршрут";
        };
    }

    public StoryTriggerMode next() {
        StoryTriggerMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
