package com.example.beyondmars;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BuildActivity extends AppCompatActivity {

    private TextView txtCoins;
    private TextView txtHQLevel, txtSolarLevel, txtMineLevel, txtGreenhouseLevel, txtOxygenLevel;
    private TextView txtHQCost, txtSolarCost, txtMineCost, txtGreenhouseCost, txtOxygenCost;
    private Button btnUpgradeHQ, btnUpgradeSolar, btnUpgradeMine, btnUpgradeGreenhouse, btnUpgradeOxygen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_build);
        GameData.init(this);
        initializeViews();
        setupButtons();
        updateUI();
    }

    private void initializeViews() {
        txtCoins = findViewById(R.id.txtCoins);
        txtHQLevel = findViewById(R.id.txtHQLevel);
        txtSolarLevel = findViewById(R.id.txtSolarLevel);
        txtMineLevel = findViewById(R.id.txtMineLevel);
        txtGreenhouseLevel = findViewById(R.id.txtGreenhouseLevel);
        txtOxygenLevel = findViewById(R.id.txtOxygenLevel);

        txtHQCost = findViewById(R.id.txtHQCost);
        txtSolarCost = findViewById(R.id.txtSolarCost);
        txtMineCost = findViewById(R.id.txtMineCost);
        txtGreenhouseCost = findViewById(R.id.txtGreenhouseCost);
        txtOxygenCost = findViewById(R.id.txtOxygenCost);

        btnUpgradeHQ = findViewById(R.id.btnUpgradeHQ);
        btnUpgradeSolar = findViewById(R.id.btnUpgradeSolar);
        btnUpgradeMine = findViewById(R.id.btnUpgradeMine);
        btnUpgradeGreenhouse = findViewById(R.id.btnUpgradeGreenhouse);
        btnUpgradeOxygen = findViewById(R.id.btnUpgradeOxygen);
    }

    private void setupButtons() {
        btnUpgradeHQ.setOnClickListener(v -> upgradeHQ());
        btnUpgradeSolar.setOnClickListener(v -> upgradeSolar());
        btnUpgradeMine.setOnClickListener(v -> upgradeMine());
        btnUpgradeGreenhouse.setOnClickListener(v -> upgradeGreenhouse());
        btnUpgradeOxygen.setOnClickListener(v -> upgradeOxygen());
    }

    private void upgradeHQ() {
        if (GameData.upgradeHQ(this)) {
            showMessage("🏠 HQ upgraded to Lv. " + GameData.getHqLevel(this));
            updateUI();
        } else showMessage("Not enough Coins");
    }

    private void upgradeSolar() {
        if (GameData.upgradeSolar(this)) {
            showMessage("☀️ Solar upgraded to Lv. " + GameData.getSolarLevel(this));
            updateUI();
        } else showMessage("Not enough Coins");
    }

    private void upgradeMine() {
        if (GameData.upgradeMine(this)) {
            showMessage("⛏ Mine upgraded to Lv. " + GameData.getMineLevel(this));
            updateUI();
        } else showMessage("Not enough Coins");
    }

    private void upgradeGreenhouse() {
        if (GameData.upgradeGreenhouse(this)) {
            showMessage("🌱 Greenhouse upgraded! +1 Worker");
            updateUI();
        } else showMessage("Not enough Coins");
    }

    private void upgradeOxygen() {
        if (GameData.upgradeOxygen(this)) {
            showMessage("🫁 Oxygen Plant upgraded!");
            updateUI();
        } else showMessage("Not enough Coins");
    }

    private void updateUI() {
        txtCoins.setText(String.format(Locale.getDefault(), "%,d", GameData.getCoins(this)));

        txtHQLevel.setText("Lv. " + GameData.getHqLevel(this));
        txtSolarLevel.setText("Lv. " + GameData.getSolarLevel(this));
        txtMineLevel.setText("Lv. " + GameData.getMineLevel(this));
        txtGreenhouseLevel.setText("Lv. " + GameData.getGreenhouseLevel(this));
        txtOxygenLevel.setText("Lv. " + GameData.getOxygenLevel(this));

        txtHQCost.setText("Cost: " + GameData.hqCost(this) + " Coins");
        txtSolarCost.setText("Cost: " + GameData.solarCost(this) + " Coins");
        txtMineCost.setText("Cost: " + GameData.mineCost(this) + " Coins");
        txtGreenhouseCost.setText("Cost: " + GameData.greenhouseCost(this) + " Coins");
        txtOxygenCost.setText("Cost: " + GameData.oxygenCost(this) + " Coins");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (txtCoins != null) updateUI();
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
