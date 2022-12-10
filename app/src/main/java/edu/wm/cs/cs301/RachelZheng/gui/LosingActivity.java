package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.PlayAnimationActivity.ENERGY_CONSUMPTION;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.REASON_FOR_LOSS;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.SHORTEST_PATH_LENGTH;
import static edu.wm.cs.cs301.RachelZheng.gui.PlayManuallyActivity.TOTAL_PATH_LENGTH;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import edu.wm.cs.cs301.RachelZheng.R;

public class LosingActivity extends AppCompatActivity {

    private static final String TAG = "LosingActivity:";
    TextView totalPathLength;
    TextView shortestPathLength;
    TextView energyConsumption;
    ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_losing);
        // get total path length, shortest path length, and energy consumption from intent
        Intent intent=getIntent();
        int tpl=intent.getIntExtra(TOTAL_PATH_LENGTH,0);
        int spl=intent.getIntExtra(SHORTEST_PATH_LENGTH, 0);
        float ec= intent.getFloatExtra(ENERGY_CONSUMPTION, 0);
        String reasonForLoss = intent.getStringExtra(REASON_FOR_LOSS);

        //show total path length, shortest path length, and energy consumption on screen
        totalPathLength=findViewById(R.id.totalpathlength);
        totalPathLength.setText("Total Path Length: "+tpl);
        shortestPathLength=findViewById(R.id.shortestpathlength);
        shortestPathLength.setText("Shortest Path Length: "+spl);
        energyConsumption=findViewById(R.id.energyconsumed);
        energyConsumption.setText("Total Energy Consumption: "+ec);
//        if (reasonForLoss.equals("crash")){
//            imageView=findViewById(R.id.losingImage);
//            imageView.setVisibility(View.VISIBLE);
//        }
//        else{
//            imageView=findViewById(R.id.losingImage2);
//            imageView.setVisibility(View.VISIBLE);
//        }
    }

    @Override
    public void onBackPressed()
    {
        Log.v(TAG, "back pressed");
        Intent intent=new Intent(this, AMazeActivity.class);
        startActivity(intent);
    }
}