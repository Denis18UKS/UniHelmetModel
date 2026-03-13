package com.dvsh_mods.uni_workwear_models.client;

public final class CameraCutsceneSelection {
    private static String cameraId = "";
    private static String cameraName = "";
    private static String cutsceneName = "";

    private CameraCutsceneSelection() {
    }

    public static void setCamera(String id, String name) {
        cameraId = id == null ? "" : id;
        cameraName = name == null ? "" : name;
    }

    public static String cameraId() {
        return cameraId;
    }

    public static String cameraName() {
        return cameraName;
    }

    public static void setCutscene(String name) {
        cutsceneName = name == null ? "" : name;
    }

    public static String cutsceneName() {
        return cutsceneName;
    }
}
