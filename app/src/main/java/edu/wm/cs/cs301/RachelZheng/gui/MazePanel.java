package edu.wm.cs.cs301.RachelZheng.gui;

import static edu.wm.cs.cs301.RachelZheng.gui.ColorTheme.CIRCLE_HIGHLIGHT;
import static edu.wm.cs.cs301.RachelZheng.gui.ColorTheme.greenWM;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import edu.wm.cs.cs301.RachelZheng.R;

public class MazePanel extends View implements P7PanelF22 {

    private Bitmap bitmap;
    private Canvas internalCanvas; //"the notepad" - canvas that keeps track of the changes until client class is ready to commit
    private Paint paint;

    public MazePanel(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint=new Paint();
        bitmap=Bitmap.createBitmap(Constants.VIEW_WIDTH, Constants.VIEW_HEIGHT, Bitmap.Config.ARGB_8888);
        internalCanvas=new Canvas(bitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Log.v("MazePanel-onDraw", "width="+String.valueOf(getWidth()));
        Log.v("MazePanel-onDraw", "height="+String.valueOf(getHeight()));
        assert(canvas!=null);

//        paint.setColor(Color.WHITE);
//        addFilledOval(347,46,172,172);
//        paint.setColor(Color.parseColor("#115740"));
//        //south arm
//        addFilledPolygon(new int[]{433,433,425}, new int[]{130,180,130}, 3);
//        addPolygon(new int[]{433,433,441}, new int[]{130,180,130}, 3);
//
//        //north arm
//        addFilledPolygon(new int[]{433,433,441}, new int[]{130,80,130}, 3);
//        addPolygon(new int[]{433,433,425}, new int[]{130,80,130}, 3);
//
//        //east arm
//        addFilledPolygon(new int[]{433,483,433}, new int[]{130,130,138}, 3);
//        addPolygon(new int[]{433,483,433}, new int[]{130,130,122}, 3);
//
//        addFilledPolygon(new int[]{433,383,433}, new int[]{130,130,122}, 3);
//        addPolygon(new int[]{433,383,433}, new int[]{130,130,138}, 3);
//        paint.setColor(Color.BLACK);
//        addMarker(422,70,"N");
//        addMarker(424, 210,"S");
//        addMarker(345,145,"W");
//        addMarker(493, 142, "E");

        canvas.drawBitmap(bitmap, 0, 0, paint);

    }

    @Override
    public void commit() {
        assert(isOperational());
        postInvalidate();
    }

    @Override
    public boolean isOperational() {
        return (internalCanvas!=null&&paint!=null&&bitmap!=null);
    }

    @Override
    public void setColor(int argb) {
        paint.setColor(argb);
    }

    @Override
    public int getColor() {
        return paint.getColor();
    }

    @Override
    public void addBackground(float percentToExit) {
        Log.v("MazePanel", "adding background");
        paint.setColor(ColorTheme.getColor(ColorTheme.MazeColors.BACKGROUND_TOP,percentToExit).toArgb());
        addFilledRectangle(0, 0, Constants.VIEW_WIDTH, Constants.VIEW_HEIGHT/2);
        paint.setColor(ColorTheme.getColor(ColorTheme.MazeColors.BACKGROUND_BOTTOM,percentToExit).toArgb());
        addFilledRectangle(0, Constants.VIEW_HEIGHT/2, Constants.VIEW_WIDTH, Constants.VIEW_HEIGHT/2);
    }

    @Override
    public void addFilledRectangle(int x, int y, int width, int height) {
        internalCanvas.drawRect(x, y, x + width, y + height, paint);
    }

    @Override
    public void addFilledPolygon(int[] xPoints, int[] yPoints, int nPoints) {
        Path polygonPath = new Path();
        polygonPath.reset();

        // First point
        polygonPath.moveTo(xPoints[0], yPoints[0]);

        // Draws lines from one point to the next
        for(int i=1; i<nPoints; i++) {
            polygonPath.lineTo(xPoints[i], yPoints[i]);
        }

        //close the polygon
        polygonPath.close();
        internalCanvas.drawPath(polygonPath, paint);
    }

    @Override
    public void addPolygon(int[] xPoints, int[] yPoints, int nPoints) {
        Path polygonPath = new Path();
        polygonPath.reset();

        // First point
        polygonPath.moveTo(xPoints[0], yPoints[0]);

        // Draws lines from one point to the next
        for(int i=1; i<nPoints; i++) {
            polygonPath.lineTo(xPoints[i], yPoints[i]);
        }

        //close the polygon
        polygonPath.close();
        paint.setStyle(Paint.Style.STROKE);
        internalCanvas.drawPath(polygonPath, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    public void addLine(int startX, int startY, int endX, int endY) {
        internalCanvas.drawLine(startX , startY , endX , endY, paint);
    }

    @Override
    public void addFilledOval(int x, int y, int width, int height) {
        RectF rectf = new RectF(x, y, x + width, y + height);
        internalCanvas.drawOval(rectf, paint);
    }

    @Override
    public void addArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        RectF oval = new RectF(x, y, x + width, y + height);
        internalCanvas.drawArc(oval, startAngle, arcAngle, false, new Paint());
    }

    @Override
    public void addMarker(float x, float y, String str) {
        paint.setTextSize(36);
        paint.setTypeface(Typeface.SERIF);
        internalCanvas.drawText(str, x, y, paint);
    }

    @Override
    public void setRenderingHint(P7RenderingHints hintKey, P7RenderingHints hintValue) {
    }

    /**
     * Set line thickness
     * @param thickness
     */
    public void setLineThickness(int thickness) {
        paint.setStrokeWidth(thickness);
    }
}
