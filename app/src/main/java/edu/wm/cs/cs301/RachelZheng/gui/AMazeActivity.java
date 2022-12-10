package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.PlayAnimationActivity.BACK_TO_TITLE;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Random;

import edu.wm.cs.cs301.RachelZheng.R;

public class AMazeActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    //variables names for passing with intent
    static final String MAZE_SIZE="edu.wm.cs.cs301.RachelZheng.MAZE_SIZE";
    static final String MAZE_ALGORITHM="edu.wm.cs.cs301.RachelZheng.MAZE_ALGORITHM";
    static final String MAZE_ROOMS="edu.wm.cs.cs301.RachelZheng.MAZE_ROOMS";
    static final String SEED = "edu.wm.cs.cs301.RachelZheng.SEED" ;
    static final String SHARED_PREFS="sharedPrefs";

    SeekBar seekBar; //seekbar for choosing maze size
    TextView progressNum; //text displaying the chosen maze size

    int mazeSize; //selected maze size
    String mazeAlgorithm; //selected maze algorithm
    Boolean rooms; //selected room option
    int seed; //generated int

    Spinner algorithmSpinner;
    Spinner roomSpinner;
    final String[] algorithmList = { "DFS", "Prims", "Boruvka" };
    final String[] roomOptIn = {"Yes", "No"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ColorTheme.setColorTheme(ColorTheme.ColorThemeSelection.ADVANCED);

        //default values
        mazeSize=0;
        mazeAlgorithm="DFS";
        rooms=true;

        seekBar=(SeekBar)findViewById(R.id.seekBar);
        progressNum=findViewById(R.id.showProgress);
        algorithmSpinner=findViewById(R.id.spinner);

        //do something when seekbar value is changed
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
            //when user stops dragging thumb, set value of mazeSize to the value the seekbar is currently at
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                //store maze size in variable to be used later in building maze
                mazeSize=seekBar.getProgress();
                Log.v("AMazeActivity", "Maze Size:" + seekBar.getProgress());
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

        Random random = new Random();
        seed=random.nextInt();

        Button revisit = (Button) findViewById(R.id.button3);
        revisit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadOldMazeConfig();
                Log.v("AMazeActivity","Revisit Configurations: "+"maze size: "+mazeSize+" maze algorithm: "+mazeAlgorithm+" rooms: "+rooms+" seed: "+seed);
                openGeneratingActivity();
            }
        });

        Button explore = (Button) findViewById(R.id.button4);
        explore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveMazeConfigs();
                Log.v("AMazeActivity","Explore Configurations: "+"maze size: "+mazeSize+" maze algorithm: "+mazeAlgorithm+" rooms: "+rooms+" seed: "+seed);
                openGeneratingActivity();
            }
        });
    }

    /**
     * set maze size, maze algorithm, rooms, and seed to the corresponding values of the previous maze
     */
    private void loadOldMazeConfig() {
        SharedPreferences sp = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        mazeSize=sp.getInt("oldMazeSize", 0);
        mazeAlgorithm=sp.getString("oldMazeAlgorithm", "");
        rooms=sp.getBoolean("oldRooms", true);
        seed=sp.getInt("oldSeed", 0);
    }

    /**
     * store maze size, maze algorithm, rooms, and seed so that a user can access it later if needed
     */
    private void saveMazeConfigs() {
        SharedPreferences sp = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putInt("oldMazeSize", mazeSize);
        editor.putString("oldMazeAlgorithm", mazeAlgorithm);
        editor.putBoolean("oldRooms", rooms);
        editor.putInt("oldSeed", seed);
        editor.apply();
    }

    /**
     * switch to generating activity and pass along maze configurations so that generating activity can build the maze
     */
    private void openGeneratingActivity() {
        Intent intent=new Intent(this, GeneratingActivity.class);
        intent.putExtra(MAZE_SIZE, mazeSize);
        intent.putExtra(MAZE_ALGORITHM, mazeAlgorithm);
        intent.putExtra(MAZE_ROOMS, rooms);
        intent.putExtra(SEED, seed);
        //for testing:
        //intent.putExtra(SEED, 86422);
        startActivity(intent);
    }

    /**
     * set the selected item to the corresponding field variable (maze algorithm or rooms)
     * @param adapterView
     * @param view
     * @param i - index of selected item
     * @param l
     */
    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        algorithmSpinner = (Spinner)findViewById(R.id.spinner);
        roomSpinner = (Spinner) findViewById(R.id.spinner2);

        mazeAlgorithm= (String) algorithmSpinner.getSelectedItem();
        rooms = roomSpinner.getSelectedItem().equals("No");
        Log.v("AMazeActivity", "MazeAlgorithm: " + mazeAlgorithm);
        Log.v("AMazeActivity", "Rooms: " + rooms);

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }
}
