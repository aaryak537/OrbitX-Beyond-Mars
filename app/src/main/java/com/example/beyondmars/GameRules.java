package com.example.beyondmars;

/** Small deterministic game rules that can be verified with local unit tests. */
public final class GameRules {

    private GameRules() { }

    public static int clampEnergy(long value, int maximum) {
        int safeMaximum = Math.max(0, maximum);
        return (int) Math.max(0L, Math.min((long) safeMaximum, value));
    }

    public static long saturatedAdd(long current, long amount) {
        if (amount <= 0) return current;
        if (current > Long.MAX_VALUE - amount) return Long.MAX_VALUE;
        return current + amount;
    }

    /** Daily missions reset when the stored local calendar day differs from today. */
    public static boolean shouldResetDailyMissions(String previousDay, String currentDay) {
        return currentDay != null && !currentDay.isEmpty()
                && (previousDay == null || !currentDay.equals(previousDay));
    }
}
