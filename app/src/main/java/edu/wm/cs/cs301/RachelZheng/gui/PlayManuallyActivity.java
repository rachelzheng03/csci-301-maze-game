package edu.wm.cs.cs301.RachelZheng.gui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;


import edu.wm.cs.cs301.RachelZheng.R;
import edu.wm.cs.cs301.RachelZheng.generation.CardinalDirection;
import edu.wm.cs.cs301.RachelZheng.generation.Floorplan;
import edu.wm.cs.cs301.RachelZheng.generation.Maze;
import edu.wm.cs.cs301.RachelZheng.gui.Map;

public class PlayManuallyActivity extends AppCompatActivity {

    static final String TOTAL_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.TOTAL_PATH_LENGTH";
    static final String SHORTEST_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.SHORTEST_PATH_LENGTH" ;
    static final String ENERGY_CONSUMPTION = "edu.wm.cs.cs301.RachelZheng.ENERGY_CONSUMPTION";
    static final String REASON_FOR_LOSS="edu.wm.cs.cs301.RachelZheng.REASON_FOR_LOSS";
    int totalPathLength;
    int shortestPathLength;
    int energyConsumption;
    private int battery;
    private TextView remainingBattery;


    /**
     * The first person view determines what is seen on the screen with a first person perspective.
     * This includes the background of two rectangles that cover the whole area.
     * Drawing polygons for walls is the main contribution.
     */
    private FirstPersonView firstPersonView;

    /**
     * The view determines what is seen on the screen for a top view.
     * Drawing the maze from above as a lines for walls, the current position and direction,
     * and the solution as a yellow line is the man contribution.
     * The map is drawn on top of the first person view.
     */
    private Map mapView;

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
    private MazePanel panel;

    /**
     * Maze holds the main information on where walls are.
     */
    Maze maze ;

    private boolean showMaze;           // toggle switch to show overall maze on screen
    private boolean showSolution;       // toggle switch to show solution in overall maze on screen
    private boolean mapMode; // true: display map of maze, false: do not display map of maze
    // mapMode is toggled by user keyboard input, causes a call to drawMap during play mode

    // current position and direction with regard to MazeConfiguration
    int px, py ; // current position on maze grid (x,y)
    CardinalDirection cd;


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
    boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_manually);

        totalPathLength=0;
        energyConsumption=0;
        battery=3500;
        GeneratingActivity.Singleton mazeSingleton= GeneratingActivity.Singleton.getInstance();
        setMaze(mazeSingleton.maze);
        start((MazePanel) findViewById(R.id.mapView));
        remainingBattery=findViewById(R.id.remainingBattery);
        shortestPathLength=maze.getDistanceToExit(maze.getStartingPosition()[0], maze.getStartingPosition()[1]);
    }

    /**
     * Provides the maze to play.
     * @param maze a fully operational complete maze ready to play
     */
    public void setMaze(Maze maze) {
        this.maze = maze;
    }

    /**
     * switch to winning state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToWinning() {
        setEnergyConsumption();
        Intent intent=new Intent(this, WinningActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        startActivity(intent);
    }

    /**
     * switch to losing state and pass along info for total path length, shortest path length, and energy consumption
     */
    private void switchToLosing(String reasonForLoss){
        setEnergyConsumption();
        Intent intent=new Intent(this, LosingActivity.class);
        intent.putExtra(TOTAL_PATH_LENGTH, totalPathLength);
        intent.putExtra(SHORTEST_PATH_LENGTH, shortestPathLength);
        intent.putExtra(ENERGY_CONSUMPTION, energyConsumption);
        intent.putExtra(REASON_FOR_LOSS, reasonForLoss);
        startActivity(intent);
    }

    /**
     * calculate and set the energyConsumption
     */
    private void setEnergyConsumption() {
        energyConsumption=3500-battery;
    }

    /**
     * Jump when jump button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickJump(View view) {
        handleUserInput(Constants.UserInput.JUMP);
    }

    /**
     * rotate right when right button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickRight(View view) {
        handleUserInput(Constants.UserInput.RIGHT);
    }

    /**
     * move forward one when up button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickUp(View view) {
        handleUserInput(Constants.UserInput.UP);
    }

    /**
     * rotate left when left button is clicked. For P6, since there is no maze yet, it just sends a message to logcat
     * @param view
     */
    public void clickLeft(View view) {
        handleUserInput(Constants.UserInput.LEFT);
    }

    /**
     * show the currently visible walls when "Show Walls" is toggled on
     * @param view
     */
    public void clickShowWalls(View view) {
        handleUserInput(Constants.UserInput.TOGGLELOCALMAP);
    }

    /**
     * show the entire maze from above when "Show Full Maze" is toggled on
     * @param view
     */
    public void clickShowMap(View view){
        handleUserInput(Constants.UserInput.TOGGLEFULLMAP);
    }

    /**
     * show the solution when "Show Solution" is toggled on
     * @param view
     */
    public void clickShowSolution(View view){
        handleUserInput(Constants.UserInput.TOGGLESOLUTION);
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
        showSolution = false ;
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
    public boolean handleUserInput(Constants.UserInput userInput) {
        // user input too early, not sure how this could happen
        if (!started) {
            Log.v("PlayManually","Premature keyboard input:" + userInput);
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
                Log.v("PlayManually","Move 1 step forward");
                walk(1);
                //subtract energy needed for walk
                battery-=6;
                //increment path length by 1
                totalPathLength+=1;
                //check if robot has ran out of battery
                if (battery<=0)
                    switchToLosing("battery");
                //update battery displayed on screen
                updateBatteryText(battery);
                // check termination, did we leave the maze?
                if (isOutside(px,py)) {
                    // TODO: provide actual path length
                    switchToWinning();
                }
                break;
            case LEFT: // turn left
                Log.v("PlayManually","Turn left");
                rotate(1);
                //subtract energy needed for rotate
                battery-=3;
                //check if robot has ran out of battery
                if (battery<=0)
                    switchToLosing("battery");
                //update battery displayed on screen
                updateBatteryText(battery);
                break;
            case RIGHT: // turn right
                Log.v("PlayManually","Turn right");
                rotate(-1);
                //subtract energy needed for rotate
                battery-=3;
                //check if robot has ran out of battery
                if (battery<=0)
                    switchToLosing("battery");
                //update battery displayed on screen
                updateBatteryText(battery);
                break;
            case RETURNTOTITLE: // escape to title screen
                //switchToTitle();
                break;
            case JUMP: // make a step forward even through a wall
                Log.v("PlayManually","Jump 1 step forward");
                // go to position if within maze
                int[] tmpDxDy = cd.getDxDyDirection();
                if (maze.isValidPosition(px + tmpDxDy[0], py + tmpDxDy[1])) {
                    setCurrentPosition(px + tmpDxDy[0], py + tmpDxDy[1]) ;
                    draw(cd.angle(), 0) ;
                }
                //subtract energy needed for jump
                battery-=40;
                //increment path length by 1
                totalPathLength+=1;
                //check if robot is out of battery and switch to losing activity if no more battery
                if (battery<=0)
                    switchToLosing("battery");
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
            case TOGGLESOLUTION: // show the solution as a yellow line towards the exit
                // acts as a toggle switch
                showSolution = !showSolution;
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
     * Update the remaining battery on UI
     * @param battery
     */
    private void updateBatteryText(int battery) {
        remainingBattery.setText("REMAINING BATTERY: "+battery);
    }

    /**
     * Draws the current content on panel to show it on screen.
     * @param angle the current viewing angle, east == 0 degrees, south == 90, west == 180, north == 270
     * @param walkStep a counter for intermediate steps within a single step forward or backward
     */
    protected void draw(int angle, int walkStep) {

        if (panel == null) {
            printWarning();
            return;
        }
        Log.v("PlayManually", "in draw and panel is not null");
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
    boolean printedWarning = false;
    protected void printWarning() {
        if (printedWarning)
            return;
        Log.v("PlayManually","No panel for drawing during executing, dry-run game without graphics!");
        printedWarning = true;
    }
    ////////////////////////////// set methods ///////////////////////////////////////////////////////////////
    ////////////////////////////// Actions that can be performed on the maze model ///////////////////////////
    protected void setCurrentPosition(int x, int y) {
        px = x ;
        py = y ;
    }

    ////////////////////////////// get methods ///////////////////////////////////////////////////////////////
    protected int[] getCurrentPosition() {
        int[] result = new int[2];
        result[0] = px;
        result[1] = py;
        return result;
    }
    protected CardinalDirection getCurrentDirection() {
        return cd;
    }
    boolean isInMapMode() {
        return mapMode ;
    }
    boolean isInShowMazeMode() {
        return showMaze ;
    }
    boolean isInShowSolutionMode() {
        return showSolution ;
    }
    public Maze getMaze() {
        return maze ;
    }
    //////////////////////// Methods for move and rotate operations ///////////////

    /**
     * Determines if one can walk in the given direction
     * @param dir is the direction of interest, either 1 or -1
     * @return true if there is no wall in this direction, false otherwise
     */
    protected boolean wayIsClear(int dir) {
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
    private void slowedDownRedraw(int angle, int walkStep) {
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
    private synchronized void rotate(int dir) {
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
        drawHintIfNecessary();

    }

    /**
     * Moves in the given direction with 4 intermediate steps,
     * updates the screen and the internal position
     * @param dir, only possible values are 1 (forward) and -1 (backward)
     */
    private synchronized void walk(int dir) {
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
        drawHintIfNecessary();
    }

    /**
     * Checks if the given position is outside the maze
     * @param x coordinate of position
     * @param y coordinate of position
     * @return true if position is outside, false otherwise
     */
    private boolean isOutside(int x, int y) {
        return !maze.isValidPosition(x, y) ;
    }

    /**
     * Draw a visual cue to help the user unless the
     * map is on display anyway.
     * This is the map if current position faces a dead end
     * otherwise it is a compass rose.
     */
    private void drawHintIfNecessary() {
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

    private void logPosition() {
        int[] tmpDxDy = cd.getDxDyDirection();
        Log.v("PlayManually","x="+px+",y="+py+",dx="+tmpDxDy[0]+",dy="+tmpDxDy[1]+",angle="+cd.angle()+", current direction: "+getCurrentDirection());
        //LOGGER.fine("x="+px+",y="+py+",dx="+dx+",dy="+dy+",angle="+angle);
    	/*
        if (!deepdebug)
            return;
        dbg("x="+viewx/Constants.MAP_UNIT+" ("+
                viewx+") y="+viewy/Constants.MAP_UNIT+" ("+viewy+") ang="+
                angle+" dx="+dx+" dy="+dy+" "+viewdx+" "+viewdy);
                */
    }


}
