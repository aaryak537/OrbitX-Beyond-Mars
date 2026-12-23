package com.example.beyondmars;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Single source of truth for the Beyond Mars colony.
 * Every Activity reads/writes the same save file through this class.
 */
public final class GameData {

    private static final String PREFS = "BeyondMarsSave";
    private static SharedPreferences prefs;

    private GameData() { }

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }
    }

    private static void requireInit() {
        if (prefs == null) {
            throw new IllegalStateException("GameData.init(context) must be called first");
        }
    }

    public static SharedPreferences getPreferences(Context context) {
        init(context);
        return prefs;
    }

    // ---------- Save / reset ----------

    public static boolean hasSavedGame(Context context) {
        init(context);
        return prefs.getBoolean("SAVE_GAME", false);
    }

    public static void startNewGame(Context context) {
        init(context);
        // Give a new colony enough resources to try its first upgrades.
        prefs.edit()
                .clear()
                .putBoolean("SAVE_GAME", true)
                .putLong("coins", 500L)
                .putLong("minerals", 100L)
                .putLong("gems", 0L)
                .putInt("energy", 100)
                .putInt("maxEnergy", 100)
                .putInt("xp", 0)
                .putInt("level", 1)
                .putInt("workers", 1)
                .putInt("workerCost", 100)
                .putInt("hqLevel", 1)
                .putInt("solarLevel", 0)
                .putInt("mineLevel", 0)
                .putInt("greenhouseLevel", 0)
                .putInt("oxygenPlantLevel", 0)
                .putInt("drills", 0)
                .putInt("rovers", 0)
                .apply();
        MissionManager.resetAll(context);
    }

    public static void save(Context context) {
        init(context);
        prefs.edit().putBoolean("SAVE_GAME", true).apply();
    }

    public static void clear(Context context) {
        init(context);
        prefs.edit().clear().apply();
        MissionManager.resetAll(context);
    }

    // ---------- Resources ----------

    public static long getCoins(Context context) { init(context); return prefs.getLong("coins", 0L); }
    public static long getMinerals(Context context) { init(context); return prefs.getLong("minerals", 0L); }
    public static long getGems(Context context) { init(context); return prefs.getLong("gems", 0L); }

    public static void addCoins(Context context, long amount) {
        if (amount <= 0) return;
        init(context);
        prefs.edit().putLong("coins", getCoins(context) + amount).apply();
    }

    public static void addMinerals(Context context, long amount) {
        if (amount <= 0) return;
        init(context);
        prefs.edit().putLong("minerals", getMinerals(context) + amount).apply();
    }

    public static void addGems(Context context, long amount) {
        if (amount <= 0) return;
        init(context);
        prefs.edit().putLong("gems", getGems(context) + amount).apply();
    }

    public static boolean spendCoins(Context context, long amount) {
        if (amount < 0 || getCoins(context) < amount) return false;
        prefs.edit().putLong("coins", getCoins(context) - amount).apply();
        return true;
    }

    // ---------- Energy ----------

    public static int getEnergy(Context context) { init(context); return prefs.getInt("energy", 100); }
    public static int getMaxEnergy(Context context) { init(context); return prefs.getInt("maxEnergy", 100); }

    public static void setEnergy(Context context, int energy) {
        init(context);
        int safeEnergy = Math.max(0, Math.min(getMaxEnergy(context), energy));
        prefs.edit().putInt("energy", safeEnergy).apply();
    }

    public static void consumeEnergy(Context context, int amount) {
        setEnergy(context, Math.max(0, getEnergy(context) - Math.max(0, amount)));
    }

    public static void addEnergy(Context context, int amount) {
        init(context);
        if (amount <= 0) return;
        int updatedEnergy = (int) Math.min(
                (long) getMaxEnergy(context),
                (long) getEnergy(context) + amount
        );
        prefs.edit().putInt("energy", updatedEnergy).apply();
    }

    public static void increaseMaxEnergy(Context context, int amount) {
        init(context);
        int max = getMaxEnergy(context) + Math.max(0, amount);
        prefs.edit().putInt("maxEnergy", max).putInt("energy", max).apply();
    }

    // ---------- XP / level ----------

    public static int getXp(Context context) { init(context); return prefs.getInt("xp", 0); }
    public static int getLevel(Context context) { init(context); return prefs.getInt("level", 1); }

    public static void setXp(Context context, int xp) {
        init(context);
        prefs.edit().putInt("xp", Math.max(0, xp)).apply();
    }

    public static void setLevel(Context context, int level) {
        init(context);
        prefs.edit().putInt("level", Math.max(1, level)).apply();
    }

    public static int addXp(Context context, int amount) {
        if (amount <= 0) return 0;
        init(context);
        int xp = getXp(context) + amount;
        int level = getLevel(context);
        int levelsGained = 0;

        while (xp >= level * 100) {
            xp -= level * 100;
            level++;
            levelsGained++;
            increaseMaxEnergy(context, 10);

            if (level == 2 && getWorkers(context) == 0) {
                setWorkers(context, 1);
            }
            if (level > 2 && level % 3 == 0) {
                setWorkers(context, getWorkers(context) + 1);
            }
            if (level % 5 == 0) {
                setHqLevel(context, getHqLevel(context) + 1);
            }
        }

        prefs.edit().putInt("xp", xp).putInt("level", level).apply();
        return levelsGained;
    }

    // ---------- Workers ----------

    public static int getWorkers(Context context) { init(context); return prefs.getInt("workers", 0); }
    public static int getWorkerCost(Context context) { init(context); return prefs.getInt("workerCost", 100); }

    public static void setWorkers(Context context, int workers) {
        init(context);
        prefs.edit().putInt("workers", Math.max(0, workers)).apply();
    }

    public static boolean hireWorkerWithEnergy(Context context) {
        init(context);
        int cost = getWorkerCost(context);
        if (getEnergy(context) < cost) return false;
        prefs.edit()
                .putInt("energy", getEnergy(context) - cost)
                .putInt("workers", getWorkers(context) + 1)
                .putInt("workerCost", cost + 50)
                .apply();
        return true;
    }

    // ---------- Buildings ----------

    public static int getHqLevel(Context context) { init(context); return prefs.getInt("hqLevel", 1); }
    public static int getSolarLevel(Context context) { init(context); return prefs.getInt("solarLevel", 0); }
    public static int getMineLevel(Context context) { init(context); return prefs.getInt("mineLevel", 0); }
    public static int getGreenhouseLevel(Context context) { init(context); return prefs.getInt("greenhouseLevel", 0); }
    public static int getOxygenLevel(Context context) { init(context); return prefs.getInt("oxygenPlantLevel", 0); }

    public static void setHqLevel(Context context, int value) { init(context); prefs.edit().putInt("hqLevel", Math.max(1, value)).apply(); }
    public static void setSolarLevel(Context context, int value) { init(context); prefs.edit().putInt("solarLevel", Math.max(0, value)).apply(); }
    public static void setMineLevel(Context context, int value) { init(context); prefs.edit().putInt("mineLevel", Math.max(0, value)).apply(); }
    public static void setGreenhouseLevel(Context context, int value) { init(context); prefs.edit().putInt("greenhouseLevel", Math.max(0, value)).apply(); }
    public static void setOxygenLevel(Context context, int value) { init(context); prefs.edit().putInt("oxygenPlantLevel", Math.max(0, value)).apply(); }

    public static int hqCost(Context context) { return (getHqLevel(context) + 1) * 500; }
    public static int solarCost(Context context) { return (getSolarLevel(context) + 1) * 300; }
    public static int mineCost(Context context) { return (getMineLevel(context) + 1) * 400; }
    public static int greenhouseCost(Context context) { return (getGreenhouseLevel(context) + 1) * 600; }
    public static int oxygenCost(Context context) { return (getOxygenLevel(context) + 1) * 800; }

    public static boolean upgradeHQ(Context context) {
        int cost = hqCost(context);
        if (!spendCoins(context, cost)) return false;
        setHqLevel(context, getHqLevel(context) + 1);
        increaseMaxEnergy(context, 20);
        MissionManager.addProgress(context, 102, 1);
        save(context);
        return true;
    }

    public static boolean upgradeSolar(Context context) {
        int cost = solarCost(context);
        if (!spendCoins(context, cost)) return false;
        setSolarLevel(context, getSolarLevel(context) + 1);
        MissionManager.addProgress(context, 101, 1);
        save(context);
        return true;
    }

    public static boolean upgradeMine(Context context) {
        int cost = mineCost(context);
        if (!spendCoins(context, cost)) return false;
        setMineLevel(context, getMineLevel(context) + 1);
        save(context);
        return true;
    }

    public static boolean upgradeGreenhouse(Context context) {
        int cost = greenhouseCost(context);
        if (!spendCoins(context, cost)) return false;
        setGreenhouseLevel(context, getGreenhouseLevel(context) + 1);
        setWorkers(context, getWorkers(context) + 1);
        save(context);
        return true;
    }

    public static boolean upgradeOxygen(Context context) {
        int cost = oxygenCost(context);
        if (!spendCoins(context, cost)) return false;
        setOxygenLevel(context, getOxygenLevel(context) + 1);
        increaseMaxEnergy(context, 25);
        save(context);
        return true;
    }

    // ---------- Shop ----------

    public static int getDrills(Context context) { init(context); return prefs.getInt("drills", 0); }
    public static int getRovers(Context context) { init(context); return prefs.getInt("rovers", 0); }

    public static boolean buyWorker(Context context) {
        if (!spendCoins(context, 200)) return false;
        setWorkers(context, getWorkers(context) + 1);
        save(context);
        return true;
    }

    public static boolean buyDrill(Context context) {
        if (!spendCoins(context, 500)) return false;
        prefs.edit().putInt("drills", getDrills(context) + 1).apply();
        save(context);
        return true;
    }

    public static boolean buyRover(Context context) {
        if (!spendCoins(context, 1000)) return false;
        prefs.edit().putInt("rovers", getRovers(context) + 1).apply();
        save(context);
        return true;
    }

    // ---------- Production ----------

    public static int getEnergyRate(Context context) {
        return 1 + getSolarLevel(context);
    }

    public static long getMineralRate(Context context) {
        long workerRate = (long) getWorkers(context) * (3L + getMineLevel(context));
        long buildingBonus = getOxygenLevel(context) + Math.max(0, getHqLevel(context) - 1);
        long drillBonus = (long) getDrills(context) * 2L;
        long roverBonus = (long) getRovers(context) * 5L;
        return 1L + workerRate + buildingBonus + drillBonus + roverBonus;
    }

    public static long getCoinRate(Context context) {
        return 1L + (long) getWorkers(context) * 2L + (long) getRovers(context) * 3L;
    }

    public static void saveAll(Context context) {
        init(context);
        save(context);
    }
}
