package com.dvsh_mods.uni_workwear_models.client.sonic;

public final class SonicHudState {
    private static int personalRings = 0;
    private static int totalRings = 0;
    private static int personalGoal = 15;
    private static int totalGoal = 30;
    private static int marioCoins = 0;
    private static int reactiveBalance = 0;
    private static int gorgonaDust = 0;

    private SonicHudState() {
    }

    public static void update(
            int personal,
            int total,
            int pGoal,
            int tGoal,
            int mario,
            int reactive,
            int gorgona
    ) {
        personalRings = Math.max(0, personal);
        totalRings = Math.max(0, total);
        personalGoal = Math.max(1, pGoal);
        totalGoal = Math.max(1, tGoal);
        marioCoins = Math.max(0, mario);
        reactiveBalance = Math.max(0, reactive);
        gorgonaDust = Math.max(0, gorgona);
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

    public static int marioCoins() {
        return marioCoins;
    }

    public static int reactiveBalance() {
        return reactiveBalance;
    }

    public static int gorgonaDust() {
        return gorgonaDust;
    }
}
