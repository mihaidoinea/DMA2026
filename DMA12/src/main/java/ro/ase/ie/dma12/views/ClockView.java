package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.time.LocalTime;

/**
 * Lecture: "Drawing inside controls" – invalidate() vs postInvalidate().
 *
 * Mode 1 (default): a background thread ticks every second and calls postInvalidate().
 *                   invalidate() is for the UI thread only.
 * Mode 2 (tap):     smooth second hand; onDraw() asks for the next frame with
 *                   postInvalidateOnAnimation(), on the UI thread.
 *
 * The hands are drawn with canvas.rotate() inside save()/restore().
 */
public class ClockView extends View {

    private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint second = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint caption;

    private volatile boolean running;
    private Thread ticker;
    private volatile boolean smooth = false;
    private int frames = 0;

    public ClockView(Context context) {
        this(context, null);
    }

    public ClockView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        face.setColor(0xFFFFFFFF);
        face.setShadowLayer(Ui.dp(context, 8), 0, Ui.dp(context, 3), 0x33000000);
        tick.setColor(Ui.INK);
        tick.setStrokeCap(Paint.Cap.ROUND);
        hand.setColor(Ui.INK);
        hand.setStrokeCap(Paint.Cap.ROUND);
        second.setColor(0xFFE53935);
        second.setStrokeWidth(Ui.dp(context, 2));
        caption = Ui.labelPaint(context);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        ticker = new Thread(() -> {
            while (running) {
                SystemClock.sleep(1000);
                if (running && !smooth) {
                    postInvalidate();   // any thread
                }
            }
        }, "clock-ticker");
        ticker.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;               // always stop your threads: the loop ends within 1 s
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            smooth = !smooth;
            invalidate();               // we are on the UI thread here
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);
        frames++;

        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float r = Math.min(cx, cy) * 0.8f;
        LocalTime now = LocalTime.now();
        float sec = now.getSecond() + (smooth ? now.getNano() / 1e9f : 0f);
        float min = now.getMinute() + sec / 60f;
        float hour = now.getHour() % 12 + min / 60f;

        canvas.save();
        canvas.translate(cx, cy);                 // (0, 0) = centre of the clock
        canvas.drawCircle(0, 0, r, face);

        // 60 ticks: draw the same short line, rotating the canvas 6° each time
        for (int i = 0; i < 60; i++) {
            boolean big = i % 5 == 0;
            tick.setStrokeWidth(big ? r * 0.035f : r * 0.012f);
            canvas.drawLine(0, -r * 0.92f, 0, -r * (big ? 0.78f : 0.86f), tick);
            canvas.rotate(6);
        }

        drawHand(canvas, hour * 30, r * 0.5f, r * 0.06f, hand);
        drawHand(canvas, min * 6, r * 0.75f, r * 0.04f, hand);
        drawHand(canvas, sec * 6, r * 0.85f, 0, second);
        canvas.drawCircle(0, 0, r * 0.04f, second);
        canvas.restore();

        String mode = smooth ? "UI thread · postInvalidateOnAnimation()"
                : "thread \"clock-ticker\" · postInvalidate()";
        canvas.drawText(mode, cx, getHeight() - caption.getTextSize() * 2.6f, caption);
        canvas.drawText("onDraw() calls: " + frames + "   (tap to switch)", cx,
                getHeight() - caption.getTextSize(), caption);

        if (smooth) {
            postInvalidateOnAnimation();          // next frame, ~60 per second
        }
    }

    private static void drawHand(Canvas canvas, float degrees, float length, float width,
                                 Paint paint) {
        canvas.save();
        canvas.rotate(degrees);                   // 0° = 12 o'clock, clockwise
        if (width > 0) {
            paint.setStrokeWidth(width);
        }
        canvas.drawLine(0, length * 0.15f, 0, -length, paint);
        canvas.restore();
    }
}
