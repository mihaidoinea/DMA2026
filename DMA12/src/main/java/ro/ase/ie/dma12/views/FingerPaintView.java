package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Everything together: touch events build a Path, finished strokes are drawn into an
 * off-screen Bitmap through its own Canvas, and onDraw() only copies that bitmap on screen.
 * The bitmap can then be saved with Bitmap.compress().
 */
public class FingerPaintView extends View {

    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.DITHER_FLAG);
    private final Path current = new Path();
    private Bitmap drawing;          // what has been drawn so far
    private Canvas drawingCanvas;    // Canvas(Bitmap): draws into the bitmap, not the screen
    private float lastX, lastY;

    public FingerPaintView(Context context) {
        this(context, null);
    }

    public FingerPaintView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeJoin(Paint.Join.ROUND);
        pen.setStrokeCap(Paint.Cap.ROUND);
        pen.setStrokeWidth(Ui.dp(context, 6));
        pen.setColor(Ui.BLUE);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        Bitmap old = drawing;
        drawing = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawingCanvas = new Canvas(drawing);
        drawingCanvas.drawColor(Color.WHITE);
        if (old != null) {
            drawingCanvas.drawBitmap(old, 0, 0, bitmapPaint);   // keep the sketch
            old.recycle();
        }
    }

    public void setColor(int color) {
        pen.setColor(color);
    }

    public void setStrokeWidthDp(float dp) {
        pen.setStrokeWidth(Ui.dp(getContext(), dp));
    }

    public void clear() {
        drawingCanvas.drawColor(Color.WHITE);
        invalidate();
    }

    /** An immutable copy, safe to compress on a background thread. */
    public Bitmap snapshot() {
        return drawing.copy(Bitmap.Config.ARGB_8888, false);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX(), y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                current.reset();
                current.moveTo(x, y);
                lastX = x;
                lastY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                // smooth curve through the midpoints
                current.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                lastX = x;
                lastY = y;
                break;
            case MotionEvent.ACTION_UP:
                current.lineTo(x, y);
                drawingCanvas.drawPath(current, pen);   // commit the stroke to the bitmap
                current.reset();
                performClick();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawBitmap(drawing, 0, 0, bitmapPaint);   // finished strokes
        canvas.drawPath(current, pen);                    // the stroke in progress
    }
}
