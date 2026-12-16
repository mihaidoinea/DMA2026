package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Picture;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Lecture: "Drawing surface – Canvas class" and "Drawing geometric figures".
 * One cell per Canvas.drawXxx() method. The Paint objects and the recorded Picture
 * are fields, created once: onDraw() runs often and must stay cheap.
 */
public class CanvasView extends View {

    private final Paint label;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cell = new RectF();
    private final Picture picture = new Picture();

    public CanvasView(Context context) {
        this(context, null);
    }

    public CanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Ui.dp(context, 4));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setColor(Ui.INK);

        fill.setColor(Ui.BLUE);

        text.setColor(Ui.PURPLE);
        text.setTextSize(Ui.sp(context, 22));
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);

        recordPicture();
    }

    /** A Picture records drawing commands once and replays them with drawPicture(). */
    private void recordPicture() {
        Canvas rec = picture.beginRecording(100, 100);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Ui.ORANGE);
        rec.drawCircle(50, 50, 45, p);
        p.setColor(Color.WHITE);
        rec.drawCircle(35, 40, 8, p);
        rec.drawCircle(65, 40, 8, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(6);
        rec.drawArc(28, 35, 72, 78, 20, 140, false, p);
        picture.endRecording();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        // changing the background: drawColor / drawRGB / drawARGB / drawPaint
        canvas.drawRGB(246, 247, 251);

        float pad = Ui.dp(getContext(), 14);
        float labels = Ui.sp(getContext(), 22);
        int w = getWidth(), h = getHeight();

        // 0 – points
        cell.set(Ui.cell(w, h, 3, 4, 0, pad, labels));
        stroke.setStrokeWidth(Ui.dp(getContext(), 10));
        float[] pts = {cell.left + 20, cell.bottom - 20, cell.centerX(), cell.top + 20,
                cell.right - 20, cell.bottom - 20, cell.centerX(), cell.centerY() + 10};
        canvas.drawPoints(pts, stroke);
        Ui.label(canvas, "drawPoints()", cell, label);
        stroke.setStrokeWidth(Ui.dp(getContext(), 4));

        // 1 – line
        cell.set(Ui.cell(w, h, 3, 4, 1, pad, labels));
        canvas.drawLine(cell.left, cell.bottom, cell.right, cell.top, stroke);
        Ui.label(canvas, "drawLine()", cell, label);

        // 2 – lines: every 4 numbers are one segment (x1, y1, x2, y2)
        cell.set(Ui.cell(w, h, 3, 4, 2, pad, labels));
        float[] segs = {cell.left, cell.top, cell.right, cell.top,
                cell.left, cell.centerY(), cell.right, cell.centerY(),
                cell.left, cell.bottom, cell.right, cell.bottom};
        canvas.drawLines(segs, stroke);
        Ui.label(canvas, "drawLines()", cell, label);

        // 3 – rect
        cell.set(Ui.cell(w, h, 3, 4, 3, pad, labels));
        canvas.drawRect(cell, fill);
        Ui.label(canvas, "drawRect()", cell, label);

        // 4 – round rect
        cell.set(Ui.cell(w, h, 3, 4, 4, pad, labels));
        canvas.drawRoundRect(cell, 40, 40, fill);
        Ui.label(canvas, "drawRoundRect()", cell, label);

        // 5 – circle
        cell.set(Ui.cell(w, h, 3, 4, 5, pad, labels));
        canvas.drawCircle(cell.centerX(), cell.centerY(),
                Math.min(cell.width(), cell.height()) / 2, fill);
        Ui.label(canvas, "drawCircle()", cell, label);

        // 6 – oval: the ellipse that fits the rectangle
        cell.set(Ui.cell(w, h, 3, 4, 6, pad, labels));
        canvas.drawOval(cell, fill);
        canvas.drawRect(cell, stroke);
        Ui.label(canvas, "drawOval(rect)", cell, label);

        // 7 – arc, useCenter = false
        cell.set(Ui.square(Ui.cell(w, h, 3, 4, 7, pad, labels)));
        canvas.drawArc(cell, 270, 90, false, fill);
        canvas.drawOval(cell, stroke);
        Ui.label(canvas, "drawArc(…, false)", cell, label);

        // 8 – arc, useCenter = true (a pie slice)
        cell.set(Ui.square(Ui.cell(w, h, 3, 4, 8, pad, labels)));
        canvas.drawArc(cell, 270, 90, true, fill);
        canvas.drawOval(cell, stroke);
        Ui.label(canvas, "drawArc(…, true)", cell, label);

        // 9 – text: (x, y) is the baseline, aligned according to Paint.Align
        cell.set(Ui.cell(w, h, 3, 4, 9, pad, labels));
        canvas.drawText("Android", cell.centerX(), cell.centerY(), text);
        canvas.drawLine(cell.left, cell.centerY(), cell.right, cell.centerY(), label);
        Ui.label(canvas, "drawText()", cell, label);

        // 10 – background of a region with drawARGB inside a clip
        cell.set(Ui.cell(w, h, 3, 4, 10, pad, labels));
        canvas.save();
        canvas.clipRect(cell);
        canvas.drawARGB(120, 61, 220, 132);
        canvas.restore();
        Ui.label(canvas, "drawARGB() + clip", cell, label);

        // 11 – picture recorded once, replayed scaled into a rectangle
        cell.set(Ui.square(Ui.cell(w, h, 3, 4, 11, pad, labels)));
        canvas.drawPicture(picture, cell);
        Ui.label(canvas, "drawPicture()", cell, label);
    }
}
