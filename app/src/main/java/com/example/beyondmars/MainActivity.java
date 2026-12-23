package com.example.beyondmars;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnPlay, btnContinue, btnHow;
    private ImageButton btnSettings, btnExit;
    private TextView txtCoins;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        hideSystemUI();
        GameData.init(this);

        btnPlay = findViewById(R.id.btnPlay);
        btnContinue = findViewById(R.id.btnContinue);
        btnHow = findViewById(R.id.btnHow);
        btnSettings = findViewById(R.id.btnSettings);
        btnExit = findViewById(R.id.btnExit);
        txtCoins = findViewById(R.id.txtCoins);

        btnPlay.setOnClickListener(v -> {
            if (GameData.hasSavedGame(this)) {
                new AlertDialog.Builder(this)
                        .setTitle("Start a New Colony?")
                        .setMessage("Starting a new colony will permanently replace your current save. Continue?")
                        .setPositiveButton("Start New", (dialog, which) -> startNewColony())
                        .setNegativeButton("Cancel", null)
                        .show();
            } else {
                startNewColony();
            }
        });

        btnContinue.setOnClickListener(v -> {
            if (GameData.hasSavedGame(this)) {
                startActivity(new Intent(this, GameActivity.class));
            } else {
                showMessage("No saved colony found.");
            }
        });

        btnHow.setOnClickListener(v -> showMessage(
                "Tap Mars to mine Minerals. Earn Coins automatically, upgrade your colony, hire Workers, complete Missions and grow your Mars base."
        ));

        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        btnExit.setOnClickListener(v -> showExitDialog());
    }

    private void startNewColony() {
        GameData.startNewGame(this);
        startActivity(new Intent(this, PlanetsActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        GameData.init(this);
        if (txtCoins != null) txtCoins.setText(String.valueOf(GameData.getCoins(this)));
        if (btnContinue != null) {
            boolean hasSave = GameData.hasSavedGame(this);
            btnContinue.setEnabled(hasSave);
            btnContinue.setAlpha(hasSave ? 1f : 0.55f);
        }
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK", null).show();
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Leaving Mars?")
                .setMessage("Mission Control is waiting. Are you sure you want to leave your colony?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                .setNegativeButton("No", null)
                .show();
    }

    private void hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
    }
}
