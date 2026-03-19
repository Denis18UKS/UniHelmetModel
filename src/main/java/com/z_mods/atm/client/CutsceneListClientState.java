package com.z_mods.atm.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CutsceneListClientState {
    private static List<String> names = Collections.emptyList();

    private CutsceneListClientState() {}

    public static void update(List<String> list) {
        if (list == null) {
            names = Collections.emptyList();
            return;
        }
        names = new ArrayList<>(list);
    }

    public static List<String> get() {
        return names;
    }
}
