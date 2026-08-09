package com.example.beyondmars;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MissionActivity extends AppCompatActivity {

    private RecyclerView rvDaily, rvStory;
    private MissionAdapter dailyAdapter, storyAdapter;
    private ArrayList<Mission> dailyMissions, storyMissions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission);

        GameData.init(this);
        MissionManager.initializeMissions(this);

        rvDaily = findViewById(R.id.rvDailyMissions);
        rvStory = findViewById(R.id.rvStoryMissions);

        rvDaily.setLayoutManager(new LinearLayoutManager(this));
        rvStory.setLayoutManager(new LinearLayoutManager(this));

        setupAdapters();
    }

    private void setupAdapters() {
        dailyMissions = MissionManager.getDailyMissions();
        storyMissions = MissionManager.getStoryMissions();

        dailyAdapter = new MissionAdapter(this, dailyMissions, (mission, position) -> {
            claimMission(mission);
            dailyAdapter.notifyItemChanged(position);
        });

        storyAdapter = new MissionAdapter(this, storyMissions, (mission, position) -> {
            claimMission(mission);
            storyAdapter.notifyItemChanged(position);
        });

        rvDaily.setAdapter(dailyAdapter);
        rvStory.setAdapter(storyAdapter);
    }

    private void claimMission(Mission mission) {
        if (!mission.isCompleted()) {
            Toast.makeText(this, "Mission not completed yet!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (mission.isClaimed()) {
            Toast.makeText(this, "Reward already claimed!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Give the actual rewards to the same colony save used by GameActivity.
        GameData.addCoins(this, mission.getCoinReward());
        GameData.addGems(this, mission.getGemReward());
        GameData.addXp(this, mission.getRewardXP());
        MissionManager.claimMission(this, mission.getId());
        MissionManager.setProgress(this, 103, GameData.getLevel(this));
        GameData.save(this);

        Toast.makeText(this,
                "+" + mission.getCoinReward() + " Coins  •  +" + mission.getGemReward() + " Gems  •  +" + mission.getRewardXP() + " XP",
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dailyAdapter != null) {
            MissionManager.initializeMissions(this);
            dailyAdapter.notifyDataSetChanged();
            storyAdapter.notifyDataSetChanged();
        }
    }
}
