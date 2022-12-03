package edu.wm.cs.cs301.RachelZheng.gui;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import edu.wm.cs.cs301.RachelZheng.MazePanel;
import edu.wm.cs.cs301.RachelZheng.R;
import edu.wm.cs.cs301.RachelZheng.generation.CardinalDirection;
import edu.wm.cs.cs301.RachelZheng.generation.Floorplan;
import edu.wm.cs.cs301.RachelZheng.generation.Maze;

public class PlayManuallyActivity extends AppCompatActivity {

    static final String TOTAL_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.TOTAL_PATH_LENGTH";
    static final String SHORTEST_PATH_LENGTH = "edu.wm.cs.cs301.RachelZheng.SHORTEST_PATH_LENGTH" ;
    static final String ENERGY_CONSUMPTION = "edu.wm.cs.cs301.RachelZheng.ENERGY_CONSUMPTION";
    int totalPathLength;
    int shortestPathLength;
    int energyConsumption;

    /**
     * The first person view determines what is seen on the screen with a first person perspective.
     * This includes the background of two rectangles that cover the whole area.
     * Drawing polygons for walls is the main contribution.
     */
    //private FirstPersonView firstPersonView;

    /**
     * The view determines what is seen on the screen for a top view.
     * Drawing the maze from above as a lines for walls, the current position and direction,
     * and the solution as a yellow line is the man contribution.
     * The map is drawn on top of the first person view.
     */
    //private Map mapView;

    /**
     * The compass rose provides additional guidance on the current direction
     * and visualizes it with a compass rose. It draws on top of the
     * first person view. As map and compass rose compete for space on the
     * screen, one can show at most one of the two at any point in time.
     */
    //private CompassRose cr;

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