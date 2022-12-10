package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.AMazeActivity.MAZE_ALGORITHM;
import static edu.wm.cs.cs301.RachelZheng.gui.AMazeActivity.MAZE_ROOMS;
import static edu.wm.cs.cs301.RachelZheng.gui.AMazeActivity.MAZE_SIZE;
import static edu.wm.cs.cs301.RachelZheng.gui.AMazeActivity.SEED;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import edu.wm.cs.cs301.RachelZheng.R;
import edu.wm.cs.cs301.RachelZheng.generation.Factory;
import edu.wm.cs.cs301.RachelZheng.generation.Floorplan;
import edu.wm.cs.cs301.RachelZheng.generation.Maze;
import edu.wm.cs.cs301.RachelZheng.generation.MazeFactory;
import edu.wm.cs.cs301.RachelZheng.generation.Order;

public class GeneratingActivity extends AppCompatActivity implements Order{

    static final String MAZE_DRIVER="edu.wm.cs.cs301.RachelZheng.MAZE_DRIVER";
    static final String SENSOR_STATE="edu.wm.cs.cs301.RachelZheng.SENSOR_STATE";
    private static final String TAG = "GeneratingActivity:";
    RadioGroup radioGroupForDriver;
    RadioGroup radioGroupForRobotConfig;
    RadioButton radioButtonDriver;
    RadioButton radioButtonRobotConfig;
    ProgressBar progressBar;
    String driver;
    String robotConfiguration;
    TextView progressText;

    /**
     * The filename for a file that stores a maze.
     * If filename is null: generate a maze.
     * If filename is set to a name of an xml file with a maze: load maze from file
     */
    private String filename;


    // The factory is used to calculate a new maze configuration
    // The maze is computed in a separate thread which makes
    // communication with the factory slightly more complicated.
    // Check the factory interface for details.
    protected Factory factory;

    /**
     * Started is used to enforce ordering constraint on method calls.
     * start() must be called before handleUserInput()
     * to make sure the control variable has been set.
     * initial setting: false, start sets it to true.
     */
    boolean started;

    //maze configurations
    private int skillLevel;
    private Builder builder;
    private boolean perfect;
    private int seed;

    private int progress; //provide info about progress (completion of maze generation)
    private static Maze maze;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generating);

        progressBar = findViewById(R.id.progressBar);
        progressText=findViewById(R.id.progressNum);

        radioGroupForDriver=findViewById(R.id.radioGroupDriver);
        radioGroupForRobotConfig=findViewById(R.id.radioGroupRobot);

        started = false; // method start has not been called yet

        filename = null; // no information yet, provided by set method if at all

        factory = new MazeFactory();


        //Build the maze order:
        Intent intent=getIntent();
        skillLevel=intent.getIntExtra(MAZE_SIZE, 0);
        builder = convertStringToBuilder(intent.getStringExtra(MAZE_ALGORITHM));
        perfect=intent.getBooleanExtra(MAZE_ROOMS, true);
        seed = intent.getIntExtra(SEED, 13);

        //start maze generation
        start();

    }

    private Order.Builder convertStringToBuilder(String builder) {
        switch(builder) {
            case "DFS" :
                return Order.Builder.DFS;
            case "Boruvka" :
                return Order.Builder.Boruvka ;
            case "Prim" :
                return Order.Builder.Prim ;
            default:
                throw new RuntimeException("Builder not recognized") ;
        }
    }

//    /**
//     * Creates the order for the maze with the configurations that were chosen in StateTitle
//     * @param skillLevel user selected skill level, i.e. size of maze
//     * @param builder selected maze generation algorithm
//     * @param perfect selected type of maze, i.e.
//     *         // perfect == true: no loops, i.e. no rooms
//     *         // perfect == false: maze can support rooms
//     * @param seed the seed value used for the random number generator
//     */
//    private void buildOrder(int skillLevel, Order.Builder builder, boolean perfect, int seed) {
//        Log.v("GeneratingActivity", "building order for maze");
//        mazeOrder=new DefaultOrder(skillLevel, builder, perfect, seed);
//    }

    /**
     * switch to playManually activity and pass information about the driver and robot sensor state
     */
    private void switchToPlayAnimation() {
        Log.v(TAG, "switching to playAnimation");
        Intent intent=new Intent(this, PlayAnimationActivity.class);
        intent.putExtra(MAZE_DRIVER, driver);
        intent.putExtra(SENSOR_STATE, robotConfiguration );
        startActivity(intent);
    }

    /**
     * switch to playManually activity
     */
    private void switchToPlayManually() {
        Log.v(TAG, "switching to playManually");
        Intent intent=new Intent(this, PlayManuallyActivity.class);
        intent.putExtra(MAZE_DRIVER, driver);
        startActivity(intent);
    }

    /**
     * Set the driver to the selected radio button. Switch to next activity if background thread has finished running
     * @param view
     */
    public void clickDriverButton(View view) {
        int radioId=radioGroupForDriver.getCheckedRadioButtonId();
        radioButtonDriver=findViewById(radioId);
        driver= (String) radioButtonDriver.getText();
        Log.v(TAG, "Driver: "+driver);
        if(progressBar.getProgress()==100) {
            if (driver.equals("Manual"))
                switchToPlayManually();
            else if (robotConfiguration != null) {
                switchToPlayAnimation();
            }
        }
        //print message to screen if background thread is not done running
        else{
            Toast.makeText(getApplicationContext(), "Please wait for maze to finish building", Toast.LENGTH_LONG).show();
            }

    }

    /**
     * Set the robot configuration to the selected radio button. Switch to next activity if background thread has finished running
     * @param view
     */
    public void clickRobotConfigButton(View view) {
        //get id of the selected radio button
        int radioId = radioGroupForRobotConfig.getCheckedRadioButtonId();

        radioButtonRobotConfig = findViewById(radioId);
        //set robotConfiguration to value of the selected radio button
        robotConfiguration = (String) radioButtonRobotConfig.getText();

        Log.v(TAG, "Robot Sensor State: " + robotConfiguration);

        if (progressBar.getProgress() == 100) {
            if (driver.equals("Manual"))
                switchToPlayManually();
            else {
                switchToPlayAnimation();
            }
        }
        //print message to screen if background thread is not done running
        else {
            Toast.makeText(getApplicationContext(), "Please wait for maze to finish building", Toast.LENGTH_LONG).show();
        }
    }


    /**
     * Sets the filename.
     * Calling with null does not hurt
     * but is pointless as maze will be then
     * generated randomly, which is the default
     * behavior anyway.
     * The filename must be set before
     * starting GeneratingActivity or it will have no effect for this round
     * of the game.
     * @param filename provides the name of a file to
     * load a previously generated and stored maze from.
     * Can be null.
     */
    public void setFileName(String filename) {
        // fail if control flow is wrong
        // the filename must be set before start method is called
        assert !started: "filename handed too late to be effective.";

        this.filename = filename;
    }


    /**
     * Loads maze from file and returns a corresponding maze configuration.
     * @param filename, not null
     * @return the maze that has been loaded from the given file
     */
    private Maze loadMazeConfigurationFromFile(String filename) {
        // load maze from file
        MazeFileReader mfr = new MazeFileReader(filename) ;
        // obtain MazeConfiguration
        return mfr.getMazeConfiguration();
    }

    /**
     * Start the maze generation.
     */
    public void start() {
        Log.v(TAG, "starting maze generation");
        started = true;

        // reset percentage for progress
        //this.updateProgress(0);
        progress=0;
        // if given a filename, load maze from file
        // otherwise, show view and order maze from factory
        if (filename != null) {
            // load maze from file
            // TODO: add progress reporting to MazeFileReader
            // push results into controller, imitating maze factory delivery
            deliver(loadMazeConfigurationFromFile(filename));
            // reset filename, next round will be generated again
            filename = null;
        } else {
            // common case: generate maze with some algorithm
            assert null != factory : "StateGenerating.start: factory must be present";
            // draw the initial screen
            // make maze factory produce a maze
            // operates with background thread
            // method returns immediately,
            // maze will be delivered later by calling this.deliver method
            // this object implements Order, so it carries the spec for the maze
            // to be generated
            if (!factory.order(this)) {
                // This situation is not supposed to happen!
                // Factory is currently busy working on another maze order
                // current strategy: give up on this new order
                // and let background thread proceed with last one
                Log.v(TAG,"Factory refused order, apparently busy: mitigation strategy is to let last order proceed");
                // possible alternative strategy: cancel old order, order this one
            }
        }
    }


    @Override
    public int getSkillLevel() {
        return skillLevel;
    }

    @Override
    public Builder getBuilder() {
        return builder;
    }

    @Override
    public boolean isPerfect() {
        return perfect;
    }

    @Override
    public int getSeed() {
        return seed;
    }

    public static Maze getMaze(){return maze;}

    /**
     * The deliver method is the call back method for the background
     * thread operated in the maze factory to deliver the ordered
     * product, here the generated maze in its container,
     * the MazeConfiguration object.
     */
    public void deliver(Maze mazeConfig) {
        this.maze = mazeConfig;
        // WARNING: DO NOT REMOVE, USED FOR GRADING PROJECT ASSIGNMENT
        if (Floorplan.deepdebugWall)
        {   // for debugging: dump the sequence of all deleted walls to a log file
            // This reveals how the maze was generated
            mazeConfig.getFloorplan().saveLogFile(Floorplan.deepedebugWallFileName);
        }

        Log.v(TAG, "maze finished building");

        //switch to corresponding screen based on driver when maze is done building
        Handler threadHandler = new Handler(Looper.getMainLooper());
        threadHandler.post(new Runnable() {
            @Override
            public void run() {
                if (driver != null) {
                    if (driver.equals("Manual")) {
                        switchToPlayManually();
                    } else {
                        if (robotConfiguration != null)
                            switchToPlayAnimation();
                        else {
                            Toast.makeText(getApplicationContext(), "You must select a robot configuration option to continue!", Toast.LENGTH_LONG).show();
                        }
                    }
                } else {
                    Toast.makeText(getApplicationContext(), "You must select a driver and robot configuration option to continue!", Toast.LENGTH_LONG).show();
                }
            }
        });

    }

    /**
     * Allows external increase to percentage in generating mode.
     * Internal value is only updated if it exceeds the last value and is less or equal 100
     * @param percentage gives the new percentage on a range [0,100]
     */
    public void updateProgress(int percentage) {
        progressBar=(ProgressBar) findViewById(R.id.progressBar);
        int donesofar = getProgress();
        if (donesofar < percentage && percentage <= 100) {
            progress = percentage;
        }
        else if (progress>=0&&progress<=donesofar) {
            Log.v(TAG, "progress stayed the same or regressed: " + percentage);
        }
        else {
            progress = (percentage < 0) ? 0 : 100;
            Log.v(TAG,"range violation, " + percentage + " outside 0,1,...,100 range. Used closest legit value for mitigation.");
        }
        progressBar.setProgress(getProgress());
        setProgressOnScreen();
    }

    /**
     * set the progress text to match the progress of the progress bar
     */
    private void setProgressOnScreen() {
        Handler threadHandler = new Handler(Looper.getMainLooper());
        threadHandler.post(progressTextRunnable);
    }

    private Runnable progressTextRunnable=new Runnable() {
        @Override
        public void run() {
            progressText.setText(getProgress()+"%");
        }
    };


    /**
     * @return the current level of progress that has been made so far, {@literal 0 <= value <= 100}
     */
    private int getProgress() {
        Log.v(TAG, "current progress: "+progress);
        return progress;
    }

    static class Singleton {
        // Static variable reference of single_instance
        // of type Singleton
        private static Singleton single_instance = null;

        //maze built by the maze factory
        public Maze maze;

        // Constructor
        // Here we will be creating private constructor
        // restricted to this class itself
        private Singleton()
        {
            maze = getMaze();
        }

        // Static method
        // Static method to create instance of Singleton class
        public static Singleton getInstance()
        {
            //if (single_instance == null||needNewMaze)
                single_instance = new Singleton();
            return single_instance;
        }
    }

    @Override
    public void onBackPressed()
    {
        Log.v(TAG, "back pressed");
        factory.cancel();
        Intent intent=new Intent(this, AMazeActivity.class);
        startActivity(intent);
    }

}