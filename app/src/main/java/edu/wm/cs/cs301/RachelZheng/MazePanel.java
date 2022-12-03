package edu.wm.cs.cs301.RachelZheng;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.shapes.OvalShape;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

public class MazePanel extends View implements P7PanelF22  {

    private Bitmap bitmap;
    private Canvas internalCanvas; //"the notepad" - canvas that keeps track of the changes until client class is ready to commit
    private Paint paint;
    private final int VIEW_WIDTH=866;
    private final int VIEW_HEIGHT=866;
    private int BACKGROUND_TOP; //argb value of color of the top rectangle of the background
    private int BACKGROUND_BOTTOM; //argb value of color of the bottom rectangle of the background

    public MazePanel(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint=new Paint();
        paint.setColor(Color.GRAY);
        BACKGROUND_TOP=paint.getColor();
        paint.setColor(Color.BLUE);
        BACKGROUND_BOTTOM=paint.getColor();
        bitmap=Bitmap.createBitmap(VIEW_WIDTH, VIEW_HEIGHT, Bitmap.Config.ARGB_8888);
        internalCanvas=new Canvas(bitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Log.v("mazepanel", "width="+String.valueOf(getWidth()));
        Log.v("mazepanel", "height="+String.valueOf(getHeight()));
        addBackground(56);
        assert(canvas!=null);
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
        paint.setColor(BACKGROUND_TOP);
        addFilledRectangle(0, 0, VIEW_WIDTH, VIEW_HEIGHT/2);
        paint.setColor(BACKGROUND_BOTTOM);
        addFilledRectangle(0, VIEW_HEIGHT/2, VIEW_WIDTH, VIEW_HEIGHT/2);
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
        internalCanvas.drawText(str, x, y, paint);
    }

    /**
     * Set the thickness of the lines drawn by the paint.
     * @param thickness The thickness of the line in pixels.
     */
    public void setLineThickness(int thickness) {
        paint.setStrokeWidth(thickness);
    }

    @Override
    public void setRenderingHint(P7RenderingHints hintKey, P7RenderingHints hintValue) {
    }
}
