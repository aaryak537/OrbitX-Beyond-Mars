package com.example.beyondmars;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    Switch switchMusic, switchSound, switchVibration;
    TextView resetProgress, privacyPolicy, credits;
    SharedPreferences preferences;
    ImageButton back;
    public static final String PREF_NAME = "BeyondMarsSettings";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        hideSystemUI();
        // Initialize Views
        switchMusic = findViewById(R.id.switchMusic);
        switchSound = findViewById(R.id.switchSound);
        switchVibration = findViewById(R.id.switchVibration);

        resetProgress = findViewById(R.id.resetProgress);
        privacyPolicy = findViewById(R.id.privacyPolicy);
        credits = findViewById(R.id.credits);
        back=findViewById(R.id.btnBack);
        // Shared Preferences
        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        GameData.init(this);

        // Load Saved Values
        // No licensed looping soundtrack is bundled yet. Keep this control visibly unavailable\n        // rather than presenting a toggle that cannot change playback.\n        switchMusic.setChecked(false);\n        switchMusic.setEnabled(false);
        switchSound.setChecked(preferences.getBoolean("sound", true));
        switchVibration.setChecked(preferences.getBoolean("vibration", true));

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        MusicManager.stop();
        // A dedicated looping soundtrack is not bundled yet; the toggle is retained for future music support.

        //  if (musicEnabled) {
        // Play background music
        //  MusicManager.start(this);
        //  }
        //  boolean soundEnabled = preferences.getBoolean("sound", true);

        //  if (soundEnabled) {
        // Play button click sound
        //  }
        // boolean vibrationEnabled = preferences.getBoolean("vibration", true);

        // if (vibrationEnabled) {
        // Vibrate device
        //  }

        // Save Music
        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("music", isChecked).apply();
            if (!isChecked) MusicManager.stop();
            Toast.makeText(this,
                    isChecked ? "Music Enabled" : "Music Disabled",
                    Toast.LENGTH_SHORT).show();
        });

        // Save Sound
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("sound", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Sound Enabled" : "Sound Disabled",
                    Toast.LENGTH_SHORT).show();
        });

        // Save Vibration
        switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("vibration", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Vibration Enabled" : "Vibration Disabled",
                    Toast.LENGTH_SHORT).show();
        });

        // Reset Progress
        resetProgress.setOnClickListener(v -> showResetDialog());

        // Privacy Policy
        privacyPolicy.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://docs.google.com/document/d/1YfYAve3_awNVdgtA5rWdlx71--rrXFW5ITHcmBDoaj4/edit?usp=sharing"));
            try {\n                startActivity(intent);\n            } catch (android.content.ActivityNotFoundException exception) {\n                Toast.makeText(this, "No browser available to open the privacy policy.", Toast.LENGTH_LONG).show();\n            }
        });

        // Credits
        credits.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Beyond Mars")
                    .setMessage(
                            "Game: Beyond Mars\n\n" +
                                    "Developed by Team OrbitX\n\n" +
                                    "Powered by Java + Android Studio\n\n" +
                                    "© 2026 Team OrbitX"
                    )
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    // Reset Game Progress
    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Colony Wipe")
                .setMessage("Warning! All buildings, resources, upgrades, and achievements will be permanently lost.")
                .setPositiveButton("Erase Colony", (dialog, which) -> {

                    GameData.clear(this);
                    preferences.edit().clear().apply();

                    Toast.makeText(this,
                            "Progress Reset Successfully!",
                            Toast.LENGTH_LONG).show();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void hideSystemUI(){

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller =
                    getWindow().getInsetsController();

            if(controller != null){
                controller.hide(WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars());

                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
    }
}