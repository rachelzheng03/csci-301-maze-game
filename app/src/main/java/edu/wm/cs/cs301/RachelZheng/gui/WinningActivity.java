package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.PlayAnimationActivity.ENERGY_CONSUMPTION;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.SHORTEST_PATH_LENGTH;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.TOTAL_PATH_LENGTH;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import edu.wm.cs.cs301.RachelZheng.R;

public class WinningActivity extends AppCompatActivity {

    private static final String TAG = "WinningActivity:";
    TextView totalPathLength;
    TextView shortestPathLength;
    TextView energyConsumption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // get total path length, shortest path length, and energy consumption from intent
        Intent intent=getIntent();
        System.out.println(intent.getComponent().getClassName());
        int tpl=intent.getIntExtra(TOTAL_PATH_LENGTH,0);
        int spl=intent.getIntExtra(SHORTEST_PATH_LENGTH, 0);
        float ec= intent.getFloatExtra(ENERGY_CONSUMPTION, 0);

        //show total path length, shortest path length, and energy consumption on screen
        setContentView(R.layout.activity_winning);
        totalPathLength=findViewById(R.id.totalpathlength);
        totalPathLength.setText("Total Path Length: "+tpl);
        shortestPathLength=findViewById(R.id.shortestpathlength);
        shortestPathLength.setText("Shortest Path Length: "+spl);
        energyConsumption=findViewById(R.id.energyconsumed);
        energyConsumption.setText("Total Energy Consumption: "+ec);
    }

    @Override
    public void onBackPressed()
    {
        Log.v(TAG, "back pressed");
        Intent intent=new Intent(this, AMazeActivity.class);
        startActivity(intent);
    }
}