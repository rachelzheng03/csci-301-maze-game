package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.ENERGY_CONSUMPTION;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.SHORTEST_PATH_LENGTH;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.TOTAL_PATH_LENGTH;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import edu.wm.cs.cs301.RachelZheng.R;

public class LosingActivity extends AppCompatActivity {

    TextView totalPathLength;
    TextView shortestPathLength;
    TextView energyConsumption;
    ImageView imageView;
    String reasonForLoss;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_losing);
        // get total path length, shortest path length, and energy consumption from intent
        Intent intent=getIntent();
        String tpl=intent.getStringExtra(TOTAL_PATH_LENGTH);
        String spl=intent.getStringExtra(SHORTEST_PATH_LENGTH);
        String ec=intent.getStringExtra(ENERGY_CONSUMPTION);
        reasonForLoss="crash";

        //show total path length, shortest path length, and energy consumption on screen
        totalPathLength=findViewById(R.id.totalpathlength);
        totalPathLength.setText("Total Path Length: "+tpl);
        shortestPathLength=findViewById(R.id.shortestpathlength);
        shortestPathLength.setText("Shortest Path Length: "+spl);
        energyConsumption=findViewById(R.id.energyconsumed);
        energyConsumption.setText("Total Energy Consumption: "+ec);
        if (reasonForLoss.equals("crash")){
            imageView=findViewById(R.id.losingImage);
            imageView.setVisibility(View.VISIBLE);
        }
        else{
            imageView=findViewById(R.id.losingImage2);
            imageView.setVisibility(View.VISIBLE);
        }
    }
}