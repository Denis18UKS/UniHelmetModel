package com.dvsh_mods.uni_workwear_models.client.sonic;

public final class SonicHudState {
    private static int personalRings = 0;
    private static int totalRings = 0;
    private static int personalGoal = 15;
    private static int totalGoal = 30;

    private SonicHudState() {
    }

    public static void update(int personal, int total, int pGoal, int tGoal) {
        personalRings = Math.max(0, personal);
        totalRings = Math.max(0, total);
        personalGoal = Math.max(1, pGoal);
        totalGoal = Math.max(1, tGoal);
    }

    public static int personalRings() {
        return personalRings;
    }

    public static int totalRings() {
        return totalRings;
    }

    public static int personalGoal() {
        return personalGoal;
    }

    public static int totalGoal() {
        return totalGoal;
    }
}
