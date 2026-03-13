package com.dvsh_mods.uni_workwear_models.client;

import com.dvsh_mods.uni_workwear_models.network.CameraListPayload;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CameraListClientState {
    private static List<CameraListPayload.CameraInfo> cameras = Collections.emptyList();

    private CameraListClientState() {}

    public static void update(List<CameraListPayload.CameraInfo> list) {
        if (list == null) {
            cameras = Collections.emptyList();
            return;
        }
        cameras = new ArrayList<>(list);
    }

    public static List<CameraListPayload.CameraInfo> get() {
        return cameras;
    }
}
