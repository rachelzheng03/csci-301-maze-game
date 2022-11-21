package edu.wm.cs.cs301.RachelZheng;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AMazeActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    SeekBar seekBar; //seekbar for choosing maze size
    TextView progressNum;
    int mazeSize;
    String mazeAlgorithm;
    Boolean rooms;
    Spinner algorithmSpinner;
    Spinner roomSpinner;
    String[] algorithmList = { "DFS", "Prims", "Boruvka" };
    String[] roomOptIn = {"Yes", "No"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mazeSize=0;
        mazeAlgorithm="DFS";
        rooms=true;

        seekBar=(SeekBar)findViewById(R.id.seekBar);
        progressNum=findViewById(R.id.showProgress);
        algorithmSpinner=findViewById(R.id.spinner);


        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
                //edit the displayed maze size when progress changes
                int num=seekBar.getProgress();
                progressNum.setText("Level: " + String.valueOf(num));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                //store maze size in variable to be used later in building maze
                mazeSize=seekBar.getProgress();
                Log.v("AMazeActivity", "Maze Size:" + seekBar.getProgress());
                Toast.makeText(getApplicationContext(), "Level: "+ mazeSize, Toast.LENGTH_LONG).show();
            }
        });

        algorithmSpinner = findViewById(R.id.spinner);
        algorithmSpinner.setOnItemSelectedListener(this);

        ArrayAdapter ad = new ArrayAdapter (this, android.R.layout.simple_spinner_item, algorithmList);

        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        algorithmSpinner.setAdapter(ad);

        roomSpinner = findViewById(R.id.spinner2);
        roomSpinner.setOnItemSelectedListener(this);

        ArrayAdapter ad2 = new ArrayAdapter (this, android.R.layout.simple_spinner_item, roomOptIn);

        ad2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        roomSpinner.setAdapter(ad2);
    }


    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        mazeAlgorithm=algorithmList[i];
        rooms= roomOptIn[i].equals("Yes");
        Toast.makeText(this,"MazeAlgorithm: " + mazeAlgorithm+ "\n"+" Rooms: "+rooms, Toast.LENGTH_LONG).show();
        Log.v("AMazeActivity", "MazeAlgorithm: " + mazeAlgorithm);
        Log.v("AMazeActivity", "Rooms: " + rooms);

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }
}
