package com.example.beyondmars;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ShopActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnBuyWorker, btnBuyDrill, btnBuyRover;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);
        GameData.init(this);

        btnBack = findViewById(R.id.btnBack);
        btnBuyWorker = findViewById(R.id.btnBuyWorker);
        btnBuyDrill = findViewById(R.id.btnBuyDrill);
        btnBuyRover = findViewById(R.id.btnBuyRover);

        btnBack.setOnClickListener(v -> finish());
        btnBuyWorker.setOnClickListener(v -> buyWorker());
        btnBuyDrill.setOnClickListener(v -> buyDrill());
        btnBuyRover.setOnClickListener(v -> buyRover());
    }

    private void buyWorker() {
        if (GameData.buyWorker(this)) {
            Toast.makeText(this, "Worker Purchased! +1 Worker", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Not enough Coins! Need 200", Toast.LENGTH_SHORT).show();
        }
    }

    private void buyDrill() {
        if (GameData.buyDrill(this)) {
            Toast.makeText(this, "Mining Drill Purchased! +2 Minerals/sec", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Not enough Coins! Need 500", Toast.LENGTH_SHORT).show();
        }
    }

    private void buyRover() {
        if (GameData.buyRover(this)) {
            Toast.makeText(this, "Mars Rover Purchased! +5 Minerals/sec", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Not enough Coins! Need 1000", Toast.LENGTH_SHORT).show();
        }
    }
}
