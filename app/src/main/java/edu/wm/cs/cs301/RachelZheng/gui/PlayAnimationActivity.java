package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.GeneratingActivity.MAZE_DRIVER;
import static edu.wm.cs.cs301.RachelZheng.gui.GeneratingActivity.SENSOR_STATE;
import static edu.wm.cs.cs301.RachelZheng.gui.Robot.Direction.BACKWARD;
import static edu.wm.cs.cs301.RachelZheng.gui.Robot.Direction.FORWARD;
import static edu.wm.cs.cs301.RachelZheng.gui.Robot.Direction.LEFT;
import static edu.wm.cs.cs301.RachelZheng.gui.Robot.Direction.RIGHT;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;


import edu.wm.cs.cs301.RachelZheng.R;
import edu.wm.cs.cs301.RachelZheng.generation.CardinalDirection;
import edu.wm.cs.cs301.RachelZheng.generation.Floorplan;
import edu.wm.cs.cs301.RachelZheng.generation.Maze;

public class PlayAnimationActivity extends AppCompatActivity {
    static final String TOTAL_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.TOTAL_PATH_LENGTH";
    static final String SHORTEST_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.SHORTEST_PATH_LENGTH" ;
    static final String ENERGY_CONSUMPTION = "edu.wm.cs.cs301.RachelZheng.ENERGY_CONSUMPTION";
    static final String REASON_FOR_LOSS="edu.wm.cs.cs301.RachelZheng.REASON_FOR_LOSS";
    static final String BACK_TO_TITLE = "edu.wm.cs.cs301.RachelZheng.BACK_TO_TITLE";
    private static final String TAG="PlayAnimation: ";
    int shortestPathLength;


    private ImageView playButton;
    private Boolean isPaused; //true if animation is paused, false otherwise
    private ProgressBar energyBar;
    private RadioGroup speedRadioGroup;
    private int speedMS; //speed in milliseconds - Fast: 250, Normal:500, Slow:1000 (1sec)
    private ImageView forwardSensorLight;
    private ImageView leftSensorLight;
    private ImageView rightSensorLight;
    private ImageView backwardSensorLight;
    private Thread forwardThread; //thread responsible for the visualization of the forward sensor's operational state
    private Thread leftThread; //thread responsible for the visualization of the left sensor's operational state
    private Thread rightThread; //thread responsible for the visualization of the right sensor's operational state
    private Thread backwardThread; //thread responsible for the visualization of the backward sensor's operational state


    private ReliableRobot reliableRobot;
    private UnreliableRobot unreliableRobot;
    private Robot robot;
    private RobotDriver robotDriver;
    private String sensorState; //determines which sensors are reliable/unreliable
    private Handler threadHandler;

    /**
     * The first person view determines what is seen on the screen with a first person perspective.
     * This includes the background of two rectangles that cover the whole area.
     * Drawing polygons for walls is the main contribution.
     */
    private static FirstPersonView firstPersonView;

    /**
     * The view determines what is seen on the screen for a top view.
     * Drawing the maze from above as a lines for walls, the current position and direction,
     * and the solution as a yellow line is the man contribution.
     * The map is drawn on top of the first person view.
     */
    private static Map mapView;

    /**
     * The compass rose provides additional guidance on the current direction
     * and visualizes it with a compass rose. It draws on top of the
     * first person view. As map and compass rose compete for space on the
     * screen, one can show at most one of the two at any point in time.
     */
    private CompassRose cr;

    /**
     * The panel is the capability to draw on the screen.
     */
    private static MazePanel panel;

    /**
     * Maze holds the main information on where walls are.
     */
    private static Maze maze ;

    private static boolean showMaze;           // toggle switch to show overall maze on screen
    private static boolean mapMode; // true: display map of maze, false: do not display map of maze
    // mapMode is toggled by user keyboard input, causes a call to drawMap during play mode

    // current position and direction with regard to MazeConfiguration
    static int px;
    static int py ; // current position on maze grid (x,y)
    static CardinalDirection cd;


    Floorplan seenCells; // a matrix with cells to memorize which cells are visible from the current point of view
    // the FirstPersonView obtains this information and the Map uses it for highlighting currently visible walls on the map

    // debug stuff
    //private boolean deepdebug = false;
    //private boolean allVisible = false;
    //private boolean newGame = false;

    /**
     * Started is used to enforce ordering constraint on method calls.
     * start() must be called before keyDown()
     * to make sure control variable has been set.
     * initial setting: false, start sets it to true.
     */
    static boolean started;
    private boolean backIsPressed;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_animation);

        GeneratingActivity.Singleton mazeSingleton= GeneratingActivity.Singleton.getInstance();
        setMaze(mazeSingleton.maze);
        energyBar=findViewById(R.id.energyBar);
        playButton=findViewById(R.id.playButton);
        speedRadioGroup=findViewById(R.id.speedRadioGroup);
        threadHandler = new Handler(Looper.getMainLooper());
        forwardSensorLight=findViewById(R.id.forwardSensorLight);
        leftSensorLight=findViewById(R.id.leftSensorLight);
        rightSensorLight=findViewById(R.id.rightSensorLight);
        backwardSensorLight=findViewById(R.id.backwardSensorLight);
        shortestPathLength=maze.getDistanceToExit(maze.getStartingPosition()[0], maze.getStartingPosition()[1]);
        backIsPressed=false;


        //robot and driver configurations
        Intent intent=getIntent();
        sensorState=intent.getStringExtra(SENSOR_STATE);
        setRobot(sensorState);
        setRobotDriver(intent.getStringExtra(MAZE_DRIVER));
        robotDriver.setRobot(robot);
        robotDriver.setMaze(maze);

        start((MazePanel) findViewById(R.id.mapView));

    }

    /**
     * Set up robot, robot maze, and robot sensors
     * @param robotState
     * @throws IllegalArgumentException
     */
    private void setRobot(String robotState){
        switch(robotState) {
            case "Premium" :
                this.reliableRobot=new ReliableRobot();
                break;
            case "Mediocre" :
                this.unreliableRobot=new UnreliableRobot("1001");
                break;
            case "SoSo" :
                this.unreliableRobot=new UnreliableRobot("0110");
                break;
            case "Shaky":
                this.unreliableRobot=new UnreliableRobot("0000");
                break;
            default:
                Log.w(TAG+"setRobot()", "sensor state received is invalid");
        }

        if(robotState.equals("Premium")) {
            reliableRobot.addDistanceSensor(reliableRobot.forwardSensor, FORWARD);
            reliableRobot.addDistanceSensor(reliableRobot.backwardSensor, Robot.Direction.BACKWARD);
            reliableRobot.addDistanceSensor(reliableRobot.leftSensor, Robot.Direction.LEFT);
            reliableRobot.addDistanceSensor(reliableRobot.rightSensor, Robot.Direction.RIGHT);
            robot=reliableRobot;
        }
        else {
            unreliableRobot.addDistanceSensor(unreliableRobot.forwardSensor, FORWARD);
            unreliableRobot.addDistanceSensor(unreliableRobot.backwardSensor, Robot.Direction.BACKWARD);
            unreliableRobot.addDistanceSensor(unreliableRobot.leftSensor, Robot.Direction.LEFT);
            unreliableRobot.addDistanceSensor(unreliableRobot.rightSensor, Robot.Direction.RIGHT);
            robot=unreliableRobot;
        }
    }

    private void setRobotDriver(String mazeDriver) {
        switch(mazeDriver) {
            case "Wizard" :
                this.robotDriver=new Wizard();
                break;
            case "Wallfollower" :
                this.robotDriver=new WallFollower();
                break;
            default:
                Log.w(TAG+"setRobotDriver()", "robot driver received is invalid");
                throw new IllegalArgumentException();
        }
    }

    /**
     * Provides the maze to play.
     * @param maze a fully operational complete maze ready to play
     */
    private void setMaze(Maze maze) {
        this.maze = maze;
    }

    /**
     * switch to winning state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToWinning() {
        stopRobotDriver();
        stopFailureAndRepairProcess(sensorState);
        Intent intent=new Intent(this, WinningActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, robotDriver.getPathLength());
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        //Log.v(TAG, "energy consumption "+robotDriver.getEnergyConsumption());
        intent.putExtra(ENERGY_CONSUMPTION, robotDriver.getEnergyConsumption());
        startActivity(intent);
    }

    /**
     * switch to losing state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToLosing(String reasonForLoss){
        stopRobotDriver();
        stopFailureAndRepairProcess(sensorState);
        Intent intent=new Intent(this, LosingActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, robotDriver.getPathLength());
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, robotDriver.getEnergyConsumption());
        intent.putExtra(REASON_FOR_LOSS, reasonForLoss);
        startActivity(intent);
    }

    /**
     * show the entire maze from above when "Show Full Maze" is toggled on
     * @param view
     */
    public void clickShowMap(View view){
        handleUserInput(Constants.UserInput.TOGGLELOCALMAP);
        handleUserInput(Constants.UserInput.TOGGLEFULLMAP);
    }

    /**
     * zoom in on the maze map when zoom in button is clicked
     * @param view
     */
    public void clickZoomIn(View view){
        handleUserInput(Constants.UserInput.ZOOMIN);
    }

    /**
     * zoom out on the maze map when zoom out button is clicked
     * @param view
     */
    public void clickZoomOut(View view){
        handleUserInput(Constants.UserInput.ZOOMOUT);
    }

    /**
     * Pause/resume the animation
     * @param view
     */
    public void clickPlay(View view) {
        isPaused=!isPaused;
        if (isPaused) {
            playButton.setImageDrawable(getDrawable(R.drawable.go_button));
            stopRobotDriver();
        }
        else {
            playButton.setImageDrawable(getDrawable(R.drawable.pause_button));
            startRobotDriver();
        }

    }

    /**
     * Set the speed of the animation based on the speed selected
     * @param view
     */
    public void clickSpeed(View view) {
        int radioId = speedRadioGroup.getCheckedRadioButtonId();

        RadioButton speedRadioButton = findViewById(radioId);
        //set robotConfiguration to value of the selected radio button
        String speed = (String) speedRadioButton.getText();
        switch (speed){
            case "Fast":
                speedMS=250;
                break;
            case "Normal":
                speedMS=500;
                break;
            case "Slow":
                speedMS=1000;
                break;
        }
    }

    /**
     * Start the actual game play by showing the playing screen.
     * If the panel is null, all drawing operations are skipped.
     * This mode of operation is useful for testing purposes,
     * i.e., a dryrun of the game without the graphics part.
     * @param panel is part of the UI and visible on the screen, needed for drawing
     */
    public void start(MazePanel panel) {
        assert null != maze : "StatePlaying.start: maze must exist!";

        started = true;

        // keep the reference to the panel for drawing
        this.panel = panel;
        //
        // adjust visibility settings to default values
        showMaze = false ;
        mapMode = false;

        // adjust internal state of maze model
        // init data structure for visible walls
        seenCells = new Floorplan(maze.getWidth()+1,maze.getHeight()+1) ;
        // set the current position and direction consistently with the viewing direction
        setPositionDirectionViewingDirection();

        if (panel != null) {
            startDrawer();
        }
        else {
            // else: dry-run without graphics, most likely for testing purposes
            printWarning();
        }
        isPaused=false; //animation starts off not paused

        //start failure and repair process for relevant sensors
        startFailureRepairProcess(sensorState);


        startRobotDriver();
    }

    /**
     * starts solving maze animation
     */
    private void startRobotDriver() {
        Log.v(TAG+"startRobotDriver()", "inside startRobotDriver");
        speedMS=500; //default speed - 500 milliseconds
        threadHandler.postDelayed(robotDriverRunnable, speedMS);
    }

    /**
     * stops solving maze animation
     */
    private void stopRobotDriver(){
        Log.v(TAG+"stopRobotDriver()", "inside stopRobotDriver");
        threadHandler.removeCallbacks(robotDriverRunnable);
    }

    private Runnable robotDriverRunnable = new Runnable() {
        Boolean facingExit=false;
        @Override
        public void run() {
            Log.v(TAG, "starting run for animation");
            if (backIsPressed){
                return;
            }
            //if robot is facing the exit move 1 step forward and switch to winning screen
            if (facingExit){
                robot.move(1);
                switchToWinning();
                return;
            }
            //move 1 step towards the exit if not at the exit
            if(!robot.isAtExit()) {
                try {
                    robotDriver.drive1Step2Exit();
                    updateEnergyBar();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (robot.getBatteryLevel()<0)
                        switchToLosing("battery");
                    else{
                        switchToLosing("crash");
                    }
                    return;
                }
            }
            //if at exit, turn to face the exit
            else {
                try {
                    if (robotDriver.drive2Exit()) {
                        updateEnergyBar();
                        facingExit = true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (robot.getBatteryLevel()<0)
                        switchToLosing("battery");
                    else{
                        switchToLosing("crash");
                    }
                    return;
                }
            }
            Log.v(TAG, "starting next step in run for animation");
            threadHandler.postDelayed(this, speedMS);
        }
    };

    private void updateEnergyBar() {
        Log.v(TAG, "updateEnergyBar");
        Handler energyHandler=new Handler(Looper.getMainLooper());
        energyHandler.post(new Runnable() {
            @Override
            public void run() {
                int progress = (int) ((robot.getBatteryLevel()/3500)*100);
                energyBar.setProgress(progress);
            }
        });
    }

    /**
     * starts the failure and repair process for relevant sensors based on the robot configuration the user chose
     * @param sensorState
     */
    private void startFailureRepairProcess(String sensorState){
        switch (sensorState){
            case "Mediocre":
                robot.startFailureAndRepairProcess(Robot.Direction.LEFT, 4,2);
                //start visualization of the operational state of left sensor
                leftThread = new Thread(new SensorRunnable(LEFT));
                leftThread.start();
                SystemClock.sleep(1300);

                robot.startFailureAndRepairProcess(Robot.Direction.RIGHT, 4,2);
                //start visualization of the operational state of right sensor
                rightThread=new Thread(new SensorRunnable(RIGHT));
                rightThread.start();
                break;
            case "SoSo" :
                robot.startFailureAndRepairProcess(FORWARD, 4,2);
                //start visualization of the operational state of forward sensor
                forwardThread=new Thread(new SensorRunnable(FORWARD));
                forwardThread.start();
                SystemClock.sleep(1300);

                robot.startFailureAndRepairProcess(Robot.Direction.BACKWARD, 4,2);
                //start visualization of the operational state of forward sensor
                backwardThread=new Thread(new SensorRunnable(BACKWARD));
                backwardThread.start();
                break;
            case "Shaky":
                robot.startFailureAndRepairProcess(FORWARD, 4,2);
                //start visualization of the operational state of forward sensor
                forwardThread=new Thread(new SensorRunnable(FORWARD));
                forwardThread.start();
                SystemClock.sleep(1300);

                robot.startFailureAndRepairProcess(Robot.Direction.LEFT,4,2);
                //start visualization of the operational state of left sensor
                leftThread = new Thread(new SensorRunnable(LEFT));
                leftThread.start();
                SystemClock.sleep(1300);

                robot.startFailureAndRepairProcess(Robot.Direction.RIGHT, 4, 2);
                //start visualization of the operational state of right sensor
                rightThread=new Thread(new SensorRunnable(RIGHT));
                rightThread.start();
                SystemClock.sleep(1300);

                robot.startFailureAndRepairProcess(Robot.Direction.BACKWARD, 4,2);
                //start visualization of the operational state of forward sensor
                backwardThread=new Thread(new SensorRunnable(BACKWARD));
                backwardThread.start();
                break;
            default:
                Log.w(TAG+"setRobot()", "sensor state received is invalid");
        }
    }

    /**
     * stops the failure and repair process for relevant sensors based on the robot configuration the user chose
     * @param sensorState
     */
    private void stopFailureAndRepairProcess(String sensorState){
        switch (sensorState){
            case "Mediocre":
                robot.stopFailureAndRepairProcess(Robot.Direction.LEFT);
                leftThread.interrupt();
                robot.stopFailureAndRepairProcess(Robot.Direction.RIGHT);
                rightThread.interrupt();
                break;
            case "SoSo" :
                robot.stopFailureAndRepairProcess(FORWARD);
                forwardThread.interrupt();
                robot.stopFailureAndRepairProcess(Robot.Direction.BACKWARD);
                backwardThread.interrupt();
                break;
            case "Shaky":
                robot.stopFailureAndRepairProcess(FORWARD);
                forwardThread.interrupt();
                robot.stopFailureAndRepairProcess(Robot.Direction.LEFT);
                leftThread.interrupt();
                robot.stopFailureAndRepairProcess(Robot.Direction.RIGHT);
                rightThread.interrupt();
                robot.stopFailureAndRepairProcess(Robot.Direction.BACKWARD);
                backwardThread.interrupt();
                break;
            default:
                Log.w(TAG+"setRobot()", "sensor state received is invalid");
        }
    }

    class SensorRunnable implements Runnable{

        Robot.Direction sensorDirection;

        SensorRunnable(Robot.Direction direction){
            this.sensorDirection=direction;
        }

        @Override
        public void run() {
            while(true) {
                try {
                    Thread.sleep(4000);
                    makeSensorRed(sensorDirection);
                    Thread.sleep(2000);
                    makeSensorGreen(sensorDirection);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    makeSensorGreen(sensorDirection);
                    return;
                }
            }
        }

        /**
         * Change the image for the corresponding sensor to the green circle to indicate a working sensor
         * @param direction of sensor
         */
        private void makeSensorGreen(Robot.Direction direction) {
            switch (direction){
                case FORWARD:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            forwardSensorLight.setImageDrawable(getDrawable(R.drawable.green_circle));
                        }
                    });
                    break;
                case LEFT:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            leftSensorLight.setImageDrawable(getDrawable(R.drawable.green_circle));
                        }
                    });
                    break;
                case RIGHT:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            rightSensorLight.setImageDrawable(getDrawable(R.drawable.green_circle));
                        }
                    });
                    break;
                case BACKWARD:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            backwardSensorLight.setImageDrawable(getDrawable(R.drawable.green_circle));
                        }
                    });
                    break;
            }
        }

        /**
         * Change the image for the corresponding sensor to the red circle to indicate a failing sensor
         * @param direction of sensor
         */
        private void makeSensorRed(Robot.Direction direction) {
            switch (direction){
                case FORWARD:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            forwardSensorLight.setImageDrawable(getDrawable(R.drawable.red_circle));
                        }
                    });
                    break;
                case LEFT:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            leftSensorLight.setImageDrawable(getDrawable(R.drawable.red_circle));
                        }
                    });
                    break;
                case RIGHT:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            rightSensorLight.setImageDrawable(getDrawable(R.drawable.red_circle));
                        }
                    });
                    break;
                case BACKWARD:
                    threadHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            backwardSensorLight.setImageDrawable(getDrawable(R.drawable.red_circle));
                        }
                    });
                    break;
            }
        }
    }



    /**
     * Initializes the drawer for the first person view
     * and the map view and then draws the initial screen
     * for this state.
     */
    protected void startDrawer() {
        cr = new CompassRose();
        cr.setPositionAndSize(Constants.VIEW_WIDTH/2,
                (int)(0.1*Constants.VIEW_HEIGHT),35);

        firstPersonView = new FirstPersonView(Constants.VIEW_WIDTH,
                Constants.VIEW_HEIGHT, Constants.MAP_UNIT,
                Constants.STEP_SIZE, seenCells, maze.getRootnode()) ;
        mapView=new Map(seenCells, 15, maze);
        // draw the initial screen for this state
        draw(cd.angle(), 0);
    }

    /**
     * Internal method to set the current position, the direction
     * and the viewing direction to values consistent with the
     * given maze.
     */
    private void setPositionDirectionViewingDirection() {
        int[] start = maze.getStartingPosition() ;
        setCurrentPosition(start[0],start[1]) ;
        cd = CardinalDirection.East;
    }


    /**
     * The method provides an appropriate response to user keyboard input.
     * The control calls this method to communicate input and delegate its handling.
     * @param userInput provides the feature the user selected
     * @return false if not started yet otherwise true
     */
    public static boolean handleUserInput(Constants.UserInput userInput) {
        // user input too early, not sure how this could happen
        if (!started) {
            Log.v(TAG+"handleUserInput()","Premature keyboard input:" + userInput);
            return false;
        }

        // react to input for directions and interrupt signal (ESCAPE key)
        // react to input for displaying a map of the current path or of the overall maze (on/off toggle switch)
        // react to input to display solution (on/off toggle switch)
        // react to input to increase/reduce map scale
        switch (userInput) {
            case START: // misplaced, do nothing
                break;
            case UP: // move forward
                Log.v(TAG+"handleUserInput()","Move 1 step forward");
                walk(1);
                break;
            case LEFT: // turn left
                Log.v(TAG+"handleUserInput()","Turn left");
                rotate(1);
                break;
            case RIGHT: // turn right
                Log.v(TAG+"handleUserInput()","Turn right");
                rotate(-1);
                break;
            case RETURNTOTITLE: // escape to title screen
                //switchToTitle();
                break;
            case JUMP: // make a step forward even through a wall
                Log.v(TAG+"handleUserInput()","Jump 1 step forward");
                // go to position if within maze
                int[] tmpDxDy = cd.getDxDyDirection();
                if (maze.isValidPosition(px + tmpDxDy[0], py + tmpDxDy[1])) {
                    setCurrentPosition(px + tmpDxDy[0], py + tmpDxDy[1]) ;
                    draw(cd.angle(), 0) ;
                }
                break;
            case TOGGLELOCALMAP: // show local information: current position and visible walls
                // precondition for showMaze and showSolution to be effective
                // acts as a toggle switch
                mapMode = !mapMode;
                draw(cd.angle(), 0) ;
                break;
            case TOGGLEFULLMAP: // show the whole maze
                // acts as a toggle switch
                showMaze = !showMaze;
                draw(cd.angle(), 0) ;
                break;
            case ZOOMIN: // zoom into map
                mapView.incrementMapScale();
                draw(cd.angle(), 0) ;
                break ;
            case ZOOMOUT: // zoom out of map
                mapView.decrementMapScale();
                draw(cd.angle(), 0) ;
                break ;
        } // end of internal switch statement for playing state
        return true;
    }

    /**
     * Draws the current content on panel to show it on screen.
     * @param angle the current viewing angle, east == 0 degrees, south == 90, west == 180, north == 270
     * @param walkStep a counter for intermediate steps within a single step forward or backward
     */
    protected static void draw(int angle, int walkStep) {

        if (panel == null) {
            printWarning();
            return;
        }
        Log.v(TAG+"draw()", "in draw and panel is not null");
        // draw the first person view and the map view if wanted
        firstPersonView.draw(panel, px, py, walkStep, angle,
                maze.getPercentageForDistanceToExit(px, py)) ;
        if (isInMapMode()) {
            mapView.draw(panel, px, py, angle, walkStep,
                    isInShowMazeMode(),isInShowSolutionMode()) ;
        }
        // update the UI screen
        panel.commit();
    }

    /**
     * Prints the warning about a missing panel only once
     */
    static boolean printedWarning = false;
    protected static void printWarning() {
        if (printedWarning)
            return;
        Log.v(TAG+"printWarning()","No panel for drawing during executing, dry-run game without graphics!");
        printedWarning = true;
    }
    ////////////////////////////// set methods ///////////////////////////////////////////////////////////////
    ////////////////////////////// Actions that can be performed on the maze model ///////////////////////////
    protected static void setCurrentPosition(int x, int y) {
        px = x ;
        py = y ;
    }

    ////////////////////////////// get methods ///////////////////////////////////////////////////////////////
    protected static int[] getCurrentPosition() {
        int[] result = new int[2];
        result[0] = px;
        result[1] = py;
        return result;
    }
    protected static CardinalDirection getCurrentDirection() {
        return cd;
    }
    static boolean isInMapMode() {
        return mapMode ;
    }
    static boolean isInShowMazeMode() {
        return showMaze ;
    }
    static boolean isInShowSolutionMode() {
        return false;
    }
    public static Maze getMaze() {
        return maze ;
    }
    //////////////////////// Methods for move and rotate operations ///////////////

    /**
     * Determines if one can walk in the given direction
     * @param dir is the direction of interest, either 1 or -1
     * @return true if there is no wall in this direction, false otherwise
     */
    protected static boolean wayIsClear(int dir) {
        switch (dir) {
            case 1: // forward
                return !maze.hasWall(px, py, cd);
            case -1: // backward
                return !maze.hasWall(px, py, cd.oppositeDirection());
            default:
                throw new RuntimeException("Unexpected direction value: " + dir);
        }
    }
    /**
     * Draws and waits. Used to obtain a smooth appearance for rotate and move operations
     */
    private static void slowedDownRedraw(int angle, int walkStep) {
        //LOGGER.fine("Drawing intermediate figures: angle " + angle + ", walkStep " + walkStep);
        draw(angle, walkStep) ;
        try {
            Thread.sleep(25);
        } catch (Exception e) {
            // may happen if thread is interrupted
            // no reason to do anything about it, ignore exception
        }
    }

    /**
     * Performs a rotation with 4 intermediate views,
     * updates the screen and the internal direction
     * @param dir for current direction, values are either 1 or -1
     */
    private static synchronized void rotate(int dir) {
        final int originalAngle = cd.angle();//angle;
        final int steps = 4;
        int angle = originalAngle; // just in case for loop is skipped
        for (int i = 0; i != steps; i++) {
            // add 1/4 of 90 degrees per step
            // if dir is -1 then subtract instead of addition
            angle = originalAngle + dir*(90*(i+1))/steps;
            angle = (angle+1800) % 360;
            // draw method is called and uses angle field for direction
            // information.
            slowedDownRedraw(angle, 0);
        }
        // update maze direction only after intermediate steps are done
        // because choice of direction values are more limited.
        cd = CardinalDirection.getDirection(angle);
        logPosition(); // debugging
        //drawHintIfNecessary();

    }

    /**
     * Moves in the given direction with 4 intermediate steps,
     * updates the screen and the internal position
     * @param dir, only possible values are 1 (forward) and -1 (backward)
     */
    private static synchronized void walk(int dir) {
        // check if there is a wall in the way
        if (!wayIsClear(dir))
            return;
        int walkStep = 0;
        // walkStep is a parameter of FirstPersonView.draw()
        // it is used there for scaling steps
        // so walkStep is implicitly used in slowedDownRedraw
        // which triggers the draw operation in
        // FirstPersonView and Map
        for (int step = 0; step != 4; step++) {
            walkStep += dir;
            slowedDownRedraw(cd.angle(), walkStep);
        }
        // update position to neighbor
        int[] tmpDxDy = cd.getDxDyDirection();
        setCurrentPosition(px + dir*tmpDxDy[0], py + dir*tmpDxDy[1]) ;
        logPosition(); // debugging
        //drawHintIfNecessary();
    }

    /**
     * Checks if the given position is outside the maze
     * @param x coordinate of position
     * @param y coordinate of position
     * @return true if position is outside, false otherwise
     */
    private static boolean isOutside(int x, int y) {
        return !maze.isValidPosition(x, y) ;
    }

    /**
     * Draw a visual cue to help the user unless the
     * map is on display anyway.
     * This is the map if current position faces a dead end
     * otherwise it is a compass rose.
     */
    private static void drawHintIfNecessary() {
        if (isInMapMode())
            return; // no need for help
        // in testing environments, there is sometimes no panel to draw on
        // or the panel is unable to deliver a graphics object
        // check this and quietly move on if drawing is impossible
        if ((panel == null)) {
            printWarning();
            return;
        }
        // if current position faces a dead end, show map with solution
        // for guidance
        if (maze.isFacingDeadEnd(px, py, cd)) {
            //System.out.println("Facing deadend, help by showing solution");
            mapView.draw(panel, px, py, cd.angle(), 0, true, true) ;
        }
        else {
            // draw compass rose
            //cr.setCurrentDirection(cd);
            //cr.paintComponent(panel);
        }
        panel.commit();
    }

    /////////////////////// Methods for debugging ////////////////////////////////

    private void dbg(String str) {
        Log.v("PlayManually-dbg", str);
    }

    private static void logPosition() {
        int[] tmpDxDy = cd.getDxDyDirection();
        Log.v(TAG+"logPosition()","x="+px+",y="+py+",dx="+tmpDxDy[0]+",dy="+tmpDxDy[1]+",angle="+cd.angle()+", current direction: "+getCurrentDirection());
        //LOGGER.fine("x="+px+",y="+py+",dx="+dx+",dy="+dy+",angle="+angle);
    	/*
        if (!deepdebug)
            return;
        dbg("x="+viewx/Constants.MAP_UNIT+" ("+
                viewx+") y="+viewy/Constants.MAP_UNIT+" ("+viewy+") ang="+
                angle+" dx="+dx+" dy="+dy+" "+viewdx+" "+viewdy);
                */
    }

    @Override
    public void onBackPressed()
    {
        Log.v(TAG, "back pressed");
        backIsPressed=true;
        stopFailureAndRepairProcess(sensorState);
        Intent intent=new Intent(this, AMazeActivity.class);
        startActivity(intent);
    }


}