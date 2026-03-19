package com.z_mods.atm.client;

import com.z_mods.atm.network.CameraListPayload;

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
