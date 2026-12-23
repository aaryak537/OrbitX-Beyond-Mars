package com.example.beyondmars;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

/**
 * Main Beyond Mars gameplay screen.
 * Step 2 polish: responsive feedback, building visibility, day/night ambience,
 * haptics, level-up feedback and reliable pause/resume saving.
 */
public class GameActivity extends AppCompatActivity {

    private ImageView imgBackground, imgAstronaut, imgStars;
    private ImageView imgHQ, imgSolar, imgMine, imgGreenhouse, imgOxygen;
    private FrameLayout floatingResourceContainer, particleContainer;
    private LinearLayout missionPanel, colonyInfo;

    private TextView txtCoins, txtMinerals, txtEnergy, txtLevel, txtWorkers;
    private TextView txtMission, txtMissionProgress, txtFloatingReward, txtFloatingXP, txtMineralRate;
    private ProgressBar progressMission;

    private ImageButton btnShop, btnBuild, btnWorkers, btnRocket, btnSettings;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private boolean running = false;

    private static final int TAP_ENERGY_COST = 1;
    private static final int TAP_MINERAL_GAIN = 5;
    private static final int TAP_XP_GAIN = 1;
    private static final int CRITICAL_CHANCE = 10;
    private static final int CRITICAL_MULTIPLIER = 3;
    private static final long COMBO_RESET_TIME = 1800L;
    private static final long DAY_NIGHT_CYCLE_MS = 90000L;

    private int combo = 0;
    private long lastTapTime = 0L;
    private long ambienceStart;
    private int lastKnownLevel = 1;
    private Mission currentMission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        hideSystemUI();
        GameData.init(this);
        MissionManager.initializeMissions(this);
        lastKnownLevel = GameData.getLevel(this);
        ambienceStart = System.currentTimeMillis();

        initializeViews();
        setupClickListeners();
        refreshAll();
    }

    private void initializeViews() {
        imgBackground = findViewById(R.id.imgBackground);
        imgAstronaut = findViewById(R.id.imgAstronaut);
        imgStars = findViewById(R.id.imgStars);
        floatingResourceContainer = findViewById(R.id.floatingResourceContainer);
        particleContainer = findViewById(R.id.particleContainer);

        imgHQ = findViewById(R.id.imgHQ);
        imgSolar = findViewById(R.id.imgSolar);
        imgMine = findViewById(R.id.imgMine);
        imgGreenhouse = findViewById(R.id.imgGreenhouse);
        imgOxygen = findViewById(R.id.imgOxygen);

        txtCoins = findViewById(R.id.txtCoins);
        txtMinerals = findViewById(R.id.txtMinerals);
        txtEnergy = findViewById(R.id.txtEnergy);
        txtLevel = findViewById(R.id.txtLevel);
        txtWorkers = findViewById(R.id.txtWorkers);
        txtMineralRate = findViewById(R.id.txtMineralRate);

        missionPanel = findViewById(R.id.missionPanel);
        colonyInfo = findViewById(R.id.colonyInfo);
        txtMission = findViewById(R.id.txtMission);
        txtMissionProgress = findViewById(R.id.txtMissionProgress);
        progressMission = findViewById(R.id.progressMission);

        txtFloatingReward = findViewById(R.id.txtFloatingReward);
        txtFloatingXP = findViewById(R.id.txtFloatingXP);

        btnShop = findViewById(R.id.btnShop);
        btnBuild = findViewById(R.id.btnBuild);
        btnWorkers = findViewById(R.id.btnWorkers);
        btnRocket = findViewById(R.id.btnRocket);
        btnSettings = findViewById(R.id.btnSettings);
    }

    private void setupClickListeners() {
        imgBackground.setOnClickListener(v -> tapMars());
        imgAstronaut.setOnClickListener(v -> tapMars());

        missionPanel.setOnClickListener(v -> startActivity(new Intent(this, MissionActivity.class)));
        if (colonyInfo != null) {
            colonyInfo.setOnClickListener(v -> startActivity(new Intent(this, StatsActivity.class)));
        }

        btnShop.setOnClickListener(v -> openScreen(ShopActivity.class));
        btnBuild.setOnClickListener(v -> openScreen(BuildActivity.class));
        btnWorkers.setOnClickListener(v -> openScreen(WorkersActivity.class));
        btnRocket.setOnClickListener(v -> openScreen(PlanetsActivity.class));
        btnSettings.setOnClickListener(v -> openScreen(SettingsActivity.class));
    }

    private void openScreen(Class<?> activity) {
        GameData.save(this);
        startActivity(new Intent(this, activity));
    }

    private void tapMars() {
        if (!running) return;

        if (GameData.getEnergy(this) < TAP_ENERGY_COST) {
            showFloatingReward("⚡ NO ENERGY");
            vibrate(30);
            return;
        }

        long now = System.currentTimeMillis();
        combo = (now - lastTapTime <= COMBO_RESET_TIME) ? combo + 1 : 1;
        lastTapTime = now;

        int mineralGain = TAP_MINERAL_GAIN;
        int xpGain = TAP_XP_GAIN;
        boolean critical = random.nextInt(100) < CRITICAL_CHANCE;

        if (critical) {
            mineralGain *= CRITICAL_MULTIPLIER;
            xpGain *= CRITICAL_MULTIPLIER;
        }
        if (combo >= 10) mineralGain += 2;
        if (combo >= 25) mineralGain += 3;
        if (combo >= 50) mineralGain += 4;

        int oldLevel = GameData.getLevel(this);
        GameData.consumeEnergy(this, TAP_ENERGY_COST);
        GameData.addMinerals(this, mineralGain);
        GameData.addXp(this, xpGain);

        MissionManager.addProgress(this, 1, mineralGain);
        MissionManager.addProgress(this, 3, 1);
        MissionManager.setProgress(this, 103, GameData.getLevel(this));

        SoundManager.playClick(this);
        animateAstronaut(critical);
        spawnTapParticle(critical);
        vibrate(critical ? 28 : 12);

        showFloatingReward(critical
                ? "CRITICAL ×3   +" + mineralGain + " Minerals"
                : "+" + mineralGain + " Minerals" + (combo >= 10 ? "  • COMBO " + combo : ""));
        showFloatingXP("+" + xpGain + " XP");

        if (GameData.getLevel(this) > oldLevel) {
            showLevelUp(GameData.getLevel(this));
            vibrate(70);
        }

        GameData.save(this);
        refreshAll();
    }

    private void runColonyTick() {
        if (!running) return;

        int energyRate = GameData.getEnergyRate(this);
        long mineralRate = GameData.getMineralRate(this);
        long coinRate = GameData.getCoinRate(this);

        GameData.addEnergy(this, energyRate);
        GameData.addMinerals(this, mineralRate);
        GameData.addCoins(this, coinRate);

        MissionManager.addProgress(this, 1, (int) Math.min(Integer.MAX_VALUE, mineralRate));
        MissionManager.addProgress(this, 2, (int) Math.min(Integer.MAX_VALUE, coinRate));
        MissionManager.setProgress(this, 103, GameData.getLevel(this));

        refreshAll();
        GameData.save(this);
    }

    private void refreshAll() {
        updateHUD();
        updateMissionUI();
        updateBuildings();
        updateAmbience();
    }

    private void updateHUD() {
        if (txtCoins != null) txtCoins.setText(format(GameData.getCoins(this)));
        if (txtMinerals != null) txtMinerals.setText(format(GameData.getMinerals(this)));
        if (txtEnergy != null) txtEnergy.setText(format(GameData.getEnergy(this)));
        if (txtLevel != null) txtLevel.setText("Lv. " + GameData.getLevel(this));
        if (txtWorkers != null) txtWorkers.setText("Workers : " + GameData.getWorkers(this));
        if (txtMineralRate != null) {
            txtMineralRate.setText("⛏ +" + GameData.getMineralRate(this) + " Minerals/sec  •  tap for stats");
        }
    }

    private void updateBuildings() {
        setBuildingState(imgSolar, GameData.getSolarLevel(this));
        setBuildingState(imgMine, GameData.getMineLevel(this));
        setBuildingState(imgGreenhouse, GameData.getGreenhouseLevel(this));
        setBuildingState(imgOxygen, GameData.getOxygenLevel(this));

        if (imgHQ != null) {
            float scale = Math.min(1.10f, 1f + (GameData.getHqLevel(this) - 1) * 0.025f);
            imgHQ.setScaleX(scale);
            imgHQ.setScaleY(scale);
        }
    }

    private void setBuildingState(ImageView view, int level) {
        if (view == null) return;
        boolean visible = level > 0;
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (visible) {
            float scale = Math.min(1.12f, 1f + (level - 1) * 0.04f);
            view.setScaleX(scale);
            view.setScaleY(scale);
        }
    }

    private void updateMissionUI() {
        MissionManager.initializeMissions(this);
        ArrayList<Mission> missions = MissionManager.getDailyMissions();
        if (missions == null || missions.isEmpty()) return;

        currentMission = missions.get(0);
        int progress = currentMission.getProgress();
        int goal = Math.max(1, currentMission.getGoal());

        if (txtMission != null) txtMission.setText(currentMission.getTitle());
        if (progressMission != null) {
            progressMission.setMax(goal);
            progressMission.setProgress(Math.min(progress, goal));
        }
        if (txtMissionProgress != null) {
            txtMissionProgress.setText(progress + " / " + goal + (currentMission.isCompleted() ? "  ✓" : ""));
        }
    }

    private void animateAstronaut(boolean critical) {
        if (imgAstronaut == null) return;
        imgAstronaut.animate().cancel();
        float scale = critical ? 1.16f : 1.08f;
        imgAstronaut.animate().scaleX(scale).scaleY(scale)
                .rotation(critical ? 3f : -2f).setDuration(70)
                .withEndAction(() -> imgAstronaut.animate().scaleX(1f).scaleY(1f)
                        .rotation(0f).setDuration(110).start()).start();
    }

    private void spawnTapParticle(boolean critical) {
        if (particleContainer == null) return;
        TextView particle = new TextView(this);
        particle.setText(critical ? "✦" : "•");
        particle.setTextSize(critical ? 26 : 18);
        particle.setAlpha(0.9f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
        lp.leftMargin = 40 + random.nextInt(Math.max(1, getResources().getDisplayMetrics().widthPixels - 80));
        lp.topMargin = 180 + random.nextInt(Math.max(1, getResources().getDisplayMetrics().heightPixels / 2));
        particleContainer.addView(particle, lp);
        particle.animate().translationY(-80 - random.nextInt(70)).translationX(random.nextInt(80) - 40)
                .alpha(0f).setDuration(650).withEndAction(() -> particleContainer.removeView(particle)).start();
    }

    private void showFloatingReward(String text) {
        if (txtFloatingReward == null) return;
        txtFloatingReward.animate().cancel();
        txtFloatingReward.setText(text);
        txtFloatingReward.setAlpha(1f);
        txtFloatingReward.setTranslationY(0);
        txtFloatingReward.setVisibility(View.VISIBLE);
        txtFloatingReward.animate().translationY(-150).alpha(0f).setDuration(900)
                .withEndAction(() -> txtFloatingReward.setVisibility(View.GONE)).start();
    }

    private void showFloatingXP(String text) {
        if (txtFloatingXP == null) return;
        txtFloatingXP.animate().cancel();
        txtFloatingXP.setText(text);
        txtFloatingXP.setAlpha(1f);
        txtFloatingXP.setTranslationY(0);
        txtFloatingXP.setVisibility(View.VISIBLE);
        txtFloatingXP.animate().translationY(-110).alpha(0f).setDuration(800)
                .withEndAction(() -> txtFloatingXP.setVisibility(View.GONE)).start();
    }

    private void showLevelUp(int level) {
        showFloatingXP("LEVEL UP!  Lv. " + level);
    }

    private void updateAmbience() {
        if (imgStars == null) return;
        long elapsed = (System.currentTimeMillis() - ambienceStart) % DAY_NIGHT_CYCLE_MS;
        double angle = (elapsed / (double) DAY_NIGHT_CYCLE_MS) * Math.PI * 2.0;
        float night = (float) ((1.0 - Math.sin(angle)) / 2.0);
        imgStars.setAlpha(0.03f + night * 0.45f);
    }

    private void vibrate(long duration) {
        SharedPreferences p = getSharedPreferences(SettingsActivity.PREF_NAME, MODE_PRIVATE);
        if (!p.getBoolean("vibration", true)) return;

        try {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                VibratorManager manager = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
                if (manager != null) manager.getDefaultVibrator().vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (vibrator != null) vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception ignored) { }
    }

    private String format(long value) {
        return String.format(Locale.getDefault(), "%,d", value);
    }

    private final Runnable colonyLoop = new Runnable() {
        @Override public void run() {
            if (!running) return;
            runColonyTick();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        GameData.init(this);
        MissionManager.initializeMissions(this);
        refreshAll();
        running = true;
        handler.removeCallbacks(colonyLoop);
        handler.postDelayed(colonyLoop, 1000);
    }

    @Override
    protected void onPause() {
        running = false;
        handler.removeCallbacks(colonyLoop);
        GameData.save(this);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        running = false;
        handler.removeCallbacks(colonyLoop);
        SoundManager.release();
        super.onDestroy();
    }

    private void hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            if (getWindow().getInsetsController() != null) {
                getWindow().getInsetsController().hide(
                        android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }
}
