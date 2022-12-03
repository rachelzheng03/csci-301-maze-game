package edu.wm.cs.cs301.RachelZheng.gui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import edu.wm.cs.cs301.RachelZheng.R;

public class PlayAnimationActivity extends AppCompatActivity {
    static final String TOTAL_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.TOTAL_PATH_LENGTH";
    static final String SHORTEST_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.SHORTEST_PATH_LENGTH" ;
    static final String ENERGY_CONSUMPTION = "edu.wm.cs.cs301.RachelZheng.ENERGY_CONSUMPTION";
    int totalPathLength;
    int shortestPathLength;
    int energyConsumption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_animation);
    }
    private void switchToWinning() {
        Intent intent=new Intent(this, WinningActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        startActivity(intent);
    }

    private void switchToLosing() {
        Intent intent = new Intent(this, LosingActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        startActivity(intent);
    }

    public void clickToLosing(View view) {
        switchToLosing();
    }
}