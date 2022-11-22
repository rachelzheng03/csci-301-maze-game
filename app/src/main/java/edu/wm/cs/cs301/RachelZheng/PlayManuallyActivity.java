package edu.wm.cs.cs301.RachelZheng;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

public class PlayManuallyActivity extends AppCompatActivity {

    static final String TOTAL_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.TOTAL_PATH_LENGTH";
    static final String SHORTEST_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.SHORTEST_PATH_LENGTH" ;
    static final String ENERGY_CONSUMPTION = "edu.wm.cs.cs301.RachelZheng.ENERGY_CONSUMPTION";
    int totalPathLength;
    int shortestPathLength;
    int energyConsumption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_manually);
    }

    /**
     * switch to winning state when shortcut button is pressed
     * @param view
     */
    public void clickShortcut(View view) {
        switchToWinning();
    }

    /**
     * switch to winning state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToWinning() {
        Intent intent=new Intent(this, WinningActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        startActivity(intent);
    }

    /**
     * switch to losing state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToLosing(){
        Intent intent=new Intent(this, LosingActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        startActivity(intent);
    }

    /**
     * Jump when jump button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickJump(View view) {
        Log.v("PlayManually", "jump was clicked");
    }

    /**
     * rotate right when right button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickRight(View view) {
        Log.v("PlayManually", "right was clicked");
    }

    /**
     * move forward one when up button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickUp(View view) {
        Log.v("PlayManually", "up was clicked");
    }

    /**
     * rotate left when left button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickLeft(View view) {
        Log.v("PlayManually", "left was clicked");
    }

    /**
     * move backward when down button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickDown(View view) {
        Log.v("PlayManually", "down was clicked");
    }
}