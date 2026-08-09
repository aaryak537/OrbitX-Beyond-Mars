package com.example.beyondmars;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WorkersActivity extends AppCompatActivity {

    private TextView txtWorkersOwned, txtWorkerIncome, txtWorkerPrice;
    private Button btnHireWorker;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workers);
        GameData.init(this);

        txtWorkersOwned = findViewById(R.id.txtWorkersOwned);
        txtWorkerIncome = findViewById(R.id.txtWorkerIncome);
        txtWorkerPrice = findViewById(R.id.txtWorkerPrice);
        btnHireWorker = findViewById(R.id.btnHireWorker);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        btnHireWorker.setOnClickListener(v -> hireWorker());
        updateUI();
    }

    private void hireWorker() {
        if (GameData.hireWorkerWithEnergy(this)) {
            Toast.makeText(this, "Worker Hired!", Toast.LENGTH_SHORT).show();
            updateUI();
        } else {
            Toast.makeText(this, "Not enough Energy!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUI() {
        int workers = GameData.getWorkers(this);
        txtWorkersOwned.setText(String.valueOf(workers));
        txtWorkerIncome.setText("+" + GameData.getMineralRate(this) + " Minerals / sec");
        txtWorkerPrice.setText("Cost: " + GameData.getWorkerCost(this) + " Energy");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (txtWorkersOwned != null) updateUI();
    }
}
