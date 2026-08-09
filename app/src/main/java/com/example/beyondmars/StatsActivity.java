package com.example.beyondmars;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class StatsActivity extends AppCompatActivity {
    private TextView tvLevel, tvCoins, tvMinerals, tvGems, tvEnergy, tvWorkers, tvMineralRate,
            tvCoinRate, tvHQ, tvSolar, tvMine, tvGreenhouse, tvOxygen, tvDrills, tvRovers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        hideSystemUI();

        tvLevel = findViewById(R.id.tvStatLevel);
        tvCoins = findViewById(R.id.tvStatCoins);
        tvMinerals = findViewById(R.id.tvStatMinerals);
        tvGems = findViewById(R.id.tvStatGems);
        tvEnergy = findViewById(R.id.tvStatEnergy);
        tvWorkers = findViewById(R.id.tvStatWorkers);
        tvMineralRate = findViewById(R.id.tvStatMineralRate);
        tvCoinRate = findViewById(R.id.tvStatCoinRate);
        tvHQ = findViewById(R.id.tvStatHQ);
        tvSolar = findViewById(R.id.tvStatSolar);
        tvMine = findViewById(R.id.tvStatMine);
        tvGreenhouse = findViewById(R.id.tvStatGreenhouse);
        tvOxygen = findViewById(R.id.tvStatOxygen);
        tvDrills = findViewById(R.id.tvStatDrills);
        tvRovers = findViewById(R.id.tvStatRovers);

        ImageButton back = findViewById(R.id.btnStatsBack);
        back.setOnClickListener(v -> finish());
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        GameData.init(this);
        refresh();
    }

    private void refresh() {
        tvLevel.setText("LEVEL " + GameData.getLevel(this));
        tvCoins.setText(format(GameData.getCoins(this)));
        tvMinerals.setText(format(GameData.getMinerals(this)));
        tvGems.setText(format(GameData.getGems(this)));
        tvEnergy.setText(format(GameData.getEnergy(this)) + " / " + format(GameData.getMaxEnergy(this)));
        tvWorkers.setText(String.valueOf(GameData.getWorkers(this)));
        tvMineralRate.setText("+" + GameData.getMineralRate(this) + "/sec");
        tvCoinRate.setText("+" + GameData.getCoinRate(this) + "/sec");
        tvHQ.setText("Lv. " + GameData.getHqLevel(this));
        tvSolar.setText("Lv. " + GameData.getSolarLevel(this));
        tvMine.setText("Lv. " + GameData.getMineLevel(this));
        tvGreenhouse.setText("Lv. " + GameData.getGreenhouseLevel(this));
        tvOxygen.setText("Lv. " + GameData.getOxygenLevel(this));
        tvDrills.setText(String.valueOf(GameData.getDrills(this)));
        tvRovers.setText(String.valueOf(GameData.getRovers(this)));
    }

    private String format(long value) {
        return String.format(Locale.getDefault(), "%,d", value);
    }

    private void hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            if (getWindow().getInsetsController() != null) {
                getWindow().getInsetsController().hide(
                        android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
            }
        }
    }
}
