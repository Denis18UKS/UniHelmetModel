package com.dvsh_mods.uni_workwear_models.story;

import java.util.List;

public final class StoryTeleportCatalog {
    private static final List<TeleportPoint> POINTS = List.of(
            new TeleportPoint("-", "TP: OFF", 0.0, 0.0, 0.0, 0.0f, 0.0f),
            new TeleportPoint("sonic", "Sonic", 8.63, -40.06, 122.77, 270.15f, 6.75f),
            new TeleportPoint("gorgona_egypt", "Gorgona (Egypt)", -2253.38, -39.00, -300.50, -821.25f, -6.15f),
            new TeleportPoint("abandoned_house", "Abandoned House", 29.50, -40.00, 196.70, 356.54f, 90.00f),
            new TeleportPoint("village_well", "Village Well", 113.56, -63.00, 131.59, -630.76f, -10.35f),
            new TeleportPoint("burned_house", "Burned House", 28.89, -39.00, 195.08, -21.61f, 44.10f),
            new TeleportPoint("mario", "Mario", -177.61, -60.00, 43.51, -359.25f, 0.90f),
            new TeleportPoint("rick_lab", "Rick Lab", 102.26, -63.00, -107.50, 87.75f, -0.45f),
            new TeleportPoint("thanos_rlgl", "Thanos", 277.88, -40.00, 2996.45, -452.70f, 90.00f),
            new TeleportPoint("boss_arena", "Boss Arena", 277.88, -40.00, 2996.45, -452.70f, 90.00f)
    );

    private StoryTeleportCatalog() {
    }

    public static List<String> keys() {
        return POINTS.stream().map(TeleportPoint::key).toList();
    }

    public static List<String> labels() {
        return POINTS.stream().map(TeleportPoint::label).toList();
    }

    public static TeleportPoint byKey(String key) {
        String normalized = StoryTrigger.normalize(key);
        return POINTS.stream()
                .filter(point -> point.key().equals(normalized))
                .findFirst()
                .orElse(POINTS.getFirst());
    }

    public static int findIndex(String key) {
        String normalized = StoryTrigger.normalize(key);
        for (int i = 0; i < POINTS.size(); i++) {
            if (POINTS.get(i).key().equals(normalized)) {
                return i;
            }
        }
        return 0;
    }

    public record TeleportPoint(String key, String label, double x, double y, double z, float yaw, float pitch) {
        public TeleportPoint {
            key = StoryTrigger.normalize(key);
        }

        public boolean enabled() {
            return !key.isBlank() && !"-".equals(key);
        }
    }
}
