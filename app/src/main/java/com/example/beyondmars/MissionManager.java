package com.example.beyondmars;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/** Persistent daily and story mission state shared by every Activity. */
public final class MissionManager {

    private static final String PREFS = "BeyondMarsMissions";
    private static final String KEY_DAILY_DATE = "daily_date";
    private static final ArrayList<Mission> dailyMissions = new ArrayList<>();
    private static final ArrayList<Mission> storyMissions = new ArrayList<>();
    private static final Random random = new Random();
    private static boolean initialized = false;

    private MissionManager() { }

    public static synchronized void initializeMissions(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        if (!initialized) {
            generateDefinitions();
            if (prefs.getBoolean("initialized", false)) {
                load(context);
            } else {
                save(context);
            }
            initialized = true;
        }

        // Check the date even when the Activity remains alive across midnight.
        String today = getTodayKey();
        String savedDate = prefs.getString(KEY_DAILY_DATE, "");
        if (!today.equals(savedDate)) {
            resetDailyDefinitions();
            save(context);
            prefs.edit().putString(KEY_DAILY_DATE, today).apply();
        }
    }

    /** Compatibility method for older calls without a Context. */
    public static void initializeMissions() {
        if (!initialized) {
            generateDefinitions();
            initialized = true;
        }
    }

    private static String getTodayKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    private static void generateDefinitions() {
        dailyMissions.clear();
        storyMissions.clear();
        resetDailyDefinitions();

        storyMissions.add(new Mission(101, "First Colony", "Build Solar Panel", 1, 1000, 50, 150));
        storyMissions.add(new Mission(102, "Expand Base", "Upgrade HQ", 1, 1500, 80, 200));
        storyMissions.add(new Mission(103, "Reach Level 10", "Become Level 10", 10, 3000, 150, 500));
    }

    private static void resetDailyDefinitions() {
        dailyMissions.clear();
        dailyMissions.add(new Mission(1, "Collect Minerals", "Collect 500 Minerals", 500, 300, 20, 50));
        dailyMissions.add(new Mission(2, "Earn Coins", "Earn 1000 Coins", 1000, 500, 30, 80));
        dailyMissions.add(new Mission(3, "Tap Mars", "Tap Mars 100 Times", 100, 250, 15, 40));
    }

    public static ArrayList<Mission> getDailyMissions() { return dailyMissions; }
    public static ArrayList<Mission> getStoryMissions() { return storyMissions; }

    public static Mission getMissionById(int id) {
        for (Mission mission : dailyMissions) if (mission.getId() == id) return mission;
        for (Mission mission : storyMissions) if (mission.getId() == id) return mission;
        return null;
    }

    public static void addProgress(Context context, int missionId, int amount) {
        initializeMissions(context);
        if (amount <= 0) return;
        Mission mission = getMissionById(missionId);
        if (mission != null && !mission.isClaimed()) {
            mission.addProgress(amount);
            save(context);
        }
    }

    public static void setProgress(Context context, int missionId, int progress) {
        initializeMissions(context);
        Mission mission = getMissionById(missionId);
        if (mission != null && !mission.isClaimed()) {
            mission.setProgress(progress);
            save(context);
        }
    }

    public static void claimMission(Context context, int missionId) {
        initializeMissions(context);
        Mission mission = getMissionById(missionId);
        if (mission != null && mission.isCompleted() && !mission.isClaimed()) {
            mission.claimReward();
            save(context);
        }
    }

    public static int getCompletedMissionCount(Context context) {
        initializeMissions(context);
        int count = 0;
        for (Mission mission : dailyMissions) if (mission.isClaimed()) count++;
        for (Mission mission : storyMissions) if (mission.isClaimed()) count++;
        return count;
    }

    /** Resets daily missions only; story progress and rewards remain untouched. */
    public static void resetDailyMissions(Context context) {
        initializeMissions(context);
        resetDailyDefinitions();
        save(context);
        context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_DAILY_DATE, getTodayKey()).apply();
    }

    public static Mission getRandomDailyMission(Context context) {
        initializeMissions(context);
        return dailyMissions.isEmpty() ? null : dailyMissions.get(random.nextInt(dailyMissions.size()));
    }

    public static void resetAll(Context context) {
        dailyMissions.clear();
        storyMissions.clear();
        initialized = false;
        context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().clear().apply();
        initializeMissions(context);
    }

    private static void save(Context context) {
        SharedPreferences.Editor editor = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("initialized", true);

        for (Mission mission : dailyMissions) saveMission(editor, mission);
        for (Mission mission : storyMissions) saveMission(editor, mission);
        editor.apply();
    }

    private static void saveMission(SharedPreferences.Editor editor, Mission mission) {
        String key = "m_" + mission.getId() + "_";
        editor.putInt(key + "progress", mission.getProgress());
        editor.putBoolean(key + "completed", mission.isCompleted());
        editor.putBoolean(key + "claimed", mission.isClaimed());
    }

    private static void load(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (Mission mission : dailyMissions) loadMission(prefs, mission);
        for (Mission mission : storyMissions) loadMission(prefs, mission);
    }

    private static void loadMission(SharedPreferences prefs, Mission mission) {
        String key = "m_" + mission.getId() + "_";
        mission.setProgress(prefs.getInt(key + "progress", 0));
        mission.setClaimed(prefs.getBoolean(key + "claimed", false));
    }
}
