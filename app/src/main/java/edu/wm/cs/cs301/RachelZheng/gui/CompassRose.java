package edu.wm.cs.cs301.RachelZheng.gui;

import edu.wm.cs.cs301.RachelZheng.generation.CardinalDirection;
import edu.wm.cs.cs301.RachelZheng.gui.ColorTheme.MazeColors;

/**
 * A component that draws a compass rose.
 *
 * @author Sampo Niskanen <sampo.niskanen@iki.fi>
 * Code copied from http://www.soupwizard.com/openrocket/code-coverage/eclemma-20121216/OpenRocket/src/net.sf.openrocket.gui.components.compass/CompassRose.java.html
 * adjusted for Maze setting by
 * @author Peter Kemper
 */
public class CompassRose {
	private static final long serialVersionUID = 1916497172430988388L;


	// fixed configuration for arms
    private static final float MAIN_LENGTH = 1.0f;
    private static final float MAIN_WIDTH = 0.2f;

    // fixed configuration for circle radius
    private static final int BACKGROUND_CIRCLE_RADIUS = 86;

	private static final int INNER_CIRCLE_RADIUS = 40;

    // (x,y) coordinates of center point on overall area
    private int centerX; // x coordinate of center point
    private int centerY; // y coordinate of center point
    private int size; // size of compass rose
    private CardinalDirection currentDir; // current direction in maze

    /**
     * Construct a compass rose with the default settings.
     */
    public CompassRose() {

    }

    /**
     * Sets the center position for the compass rose and its size
     * @param x The x coordinate of the center point
     * @param y The x coordinate of the center point
     */
    public void setPositionAndSize(int x, int y) {
    	centerX = x;
    	centerY = y;
    }
    /**
     * Set the current direction such that it can
     * be highlighted on the display
     * @param cd The current cardinal direction
     */
    public void setCurrentDirection(CardinalDirection cd) {
    	currentDir = cd;
    }

    /**
     * Paint a compass rose on the given graphics object.
     * For compatibility with the JComponent class, this
     * method's signature matches with the corresponding
     * one in JComponent.
     * @param panel to draw on
     */
    public void paintComponent(MazePanel panel) {
        /* Original code
        Dimension dimension = this.getSize();
        int width = Math.min(dimension.width, dimension.height);
        int mid = width / 2;
        width = (int) (scaler * width);
        */

        // Determine the dimensions for the visualization
        final int armLength = 40;
        final int armWidth = 8;

        /*
         * The compass rose is drawn from several components,
         * a filled white circle as the background,
         * one arm for each direction, starting at the center point
         * a circle connecting the end points of each arm
         * one letter to tell the direction, positioned at end of each arm
         */
        drawBackground(panel);
        drawArms(panel, armLength, armWidth);
        //drawBorderCircle(panel, width); // note: not currently visible due to color settings
        drawDirectionMarker(panel);
    }

    /**
     * Draw four arms. One in each direction.
     * An arm is visualized with 2 triangles.
     * @param panel The custom view object to draw on
     * @param length The length of an arm
     * @param width The width of an arm
     */
	private void drawArms(final MazePanel panel, final int length, final int width) {
		// Each arm of the compass rose is a symbol created
        // with 2 triangles, one filled, the other one not
        // The first point in the triangle is always the center point.
		// We share the int arrays for the 3 points among method calls for drawing.
		// The first entry, the starting point is set here and never changed.
		// Methods for drawing adjust the setting for the 2nd and 3rd point.
        final int[] x = new int[3];
        final int[] y = new int[3];
        x[0] = centerX;
        y[0] = centerY;
        // use the same color for all arms
        panel.setColor(ColorTheme.getColor(MazeColors.COMPASSROSE_MAIN_COLOR).toArgb());
        // draw each arm
        drawArmNorth(panel, length, width, x, y);
        drawArmEast(panel, length, width, x, y);
        drawArmSouth(panel, length, width, x, y);
        drawArmWest(panel, length, width, x, y);
	}

    /**
     * Draw the background, which is visualized as a filled white circle
     * at the current center x,y position and for the current size.
     * @param panel The custom view object to draw on
     */
	private void drawBackground(final MazePanel panel) {
		// color setting hard coded as white
		panel.setColor(ColorTheme.getColor(MazeColors.COMPASSROSE_BACKGROUND).toArgb());
		// determine x,y coordinates for oval
		final int x = centerX-BACKGROUND_CIRCLE_RADIUS;

		final int y = centerY-BACKGROUND_CIRCLE_RADIUS;
		// determine width and height of oval
		// for a circle both are same, so one variable suffices
		final int w = 2 * BACKGROUND_CIRCLE_RADIUS;// - 2 * CIRCLE_BORDER;
        panel.addFilledOval(x,y,w,w);
	}

	/**
	 * Draw an arm in west direction.
	 * @param panel The custom view object to draw on
	 * @param length The length of the arm
	 * @param width The width of the arm
	 * @param x For the x coordinates of the triangle points, first entry given and fixed
	 * @param y For the y coordinates of the triangle points, first entry given and fixed
	 */
	private void drawArmWest(MazePanel panel, int length, int width, int[] x, int[] y) {
		// x[0] and y[0] are already set to the coordinates of the center point
		// set coordinates for 2nd and 3rd point and draw filled triangle
		x[1] = centerX - length;
        y[1] = centerY;
        x[2] = centerX - width;
        y[2] = centerY + width;
        panel.addFilledPolygon(x, y, 3);
        // adjust coordinate for 2nd point and draw 2nd triangle
        y[2] = centerY - width;
        panel.addPolygon(x, y, 3);
	}
	/**
	 * Draw an arm in east direction.
	 * @param panel The custom view object to draw on
	 * @param length The length of the arm
	 * @param width The width of the arm
	 * @param x For the x coordinates of the triangle points, first entry given and fixed
	 * @param y For the y coordinates of the triangle points, first entry given and fixed
	 */
	private void drawArmEast(MazePanel panel, int length, int width, int[] x, int[] y) {
		// observation: the 2 triangles to the right are drawn the same
		// way as for the left if one inverts the sign for length and width
		// i.e., exchanges addition and subtraction
		drawArmWest(panel, -length, -width, x, y);
	}
	/**
	 * Draw an arm in south direction.
	 * @param panel The custom view object to draw on
	 * @param length The length of the arm
	 * @param width The width of the arm
	 * @param x For the x coordinates of the triangle points, first entry given and fixed
	 * @param y For the y coordinates of the triangle points, first entry given and fixed
	 */
	private void drawArmSouth(MazePanel panel, int length, int width, int[] x, int[] y) {
		// x[0] and y[0] are already set to the coordinates of the center point
		// set coordinates for 2nd and 3rd point and draw filled triangle
		x[1] = centerX;
        y[1] = centerY + length;
        x[2] = centerX + width;
        y[2] = centerY + width;
        panel.addFilledPolygon(x, y, 3);
        // adjust coordinate for 2nd point and draw 2nd triangle
        x[2] = centerX - width;
        panel.addPolygon(x, y, 3);
	}
	/**
	 * Draw an arm in north direction.
	 * @param panel The custom view object to draw on
	 * @param length The length of the arm
	 * @param width The width of the arm
	 * @param x For the x coordinates of the triangle points, first entry given and fixed
	 * @param y For the y coordinates of the triangle points, first entry given and fixed
	 */
	private void drawArmNorth(MazePanel panel, int length, int width, int[] x, int[] y) {
		// observation: the 2 triangles to the top are drawn the same
		// way as for the bottom if one inverts the sign for length and width
		// i.e., exchanges addition and subtraction
		drawArmSouth(panel, -length, -width, x, y);
	}

	/**
	 * Draw the letters N, E, S, W for directions on the compass rose.
	 * N is always towards the top. The current direction is highlighted
	 * by using a different color for that letter.
	 * @param panel The custom view object to draw on
	 */
	private void drawDirectionMarker(MazePanel panel) {

		/* version with color highlighting but stable orientation
		 * so North is always on top, highlight the current direction.
		 * Highlighting with MarkerColor
		 * use gold as color for others
		 */
		// WARNING: north south confusion
		// currendDir South is going upward on the map
		panel.setColor((CardinalDirection.South == currentDir) ?
				ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_CURRENTDIRECTION).toArgb() :
					ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_DEFAULT).toArgb());
		panel.addMarker(422,74,"N");

		panel.setColor((CardinalDirection.East == currentDir) ?
				ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_CURRENTDIRECTION).toArgb() :
					ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_DEFAULT).toArgb());
		panel.addMarker(489, 142, "E");

		// WARNING: north south confusion
		// currendDir North is going downwards on the map
		panel.setColor((CardinalDirection.North == currentDir) ?
				ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_CURRENTDIRECTION).toArgb() :
					ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_DEFAULT).toArgb());
		panel.addMarker(424, 206,"S");

		panel.setColor((CardinalDirection.West == currentDir) ?
				ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_CURRENTDIRECTION).toArgb() :
					ColorTheme.getColor(MazeColors.COMPASSROSE_MARKER_COLOR_DEFAULT).toArgb());
		panel.addMarker(349,144,"W");

	}
}
