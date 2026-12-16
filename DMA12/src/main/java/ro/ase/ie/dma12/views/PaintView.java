package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.CornerPathEffect;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Lecture: "Paint class" – the drawing tool. Same shapes, different Paint settings.
 * Row 1: Paint.Style   Row 2: Paint.Cap   Row 3: Paint.Join   Row 4: effects.
 * All Paint objects are created once, in the constructor (never inside onDraw).
 */
public class PaintView extends View {

    private final Paint label;
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noAntiAlias = new Paint();          // anti-alias OFF
    private final DashPathEffect dash = new DashPathEffect(new float[]{30, 15}, 0);
    private final CornerPathEffect corner = new CornerPathEffect(40);
    private final Path zigzag = new Path();
    private final Path vee = new Path();

    public PaintView(Context context) {
        this(context, null);
    }

    public PaintView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        guide.setColor(Color.RED);
        guide.setStrokeWidth(2);
        noAntiAlias.setColor(Ui.INK);
        noAntiAlias.setStyle(Paint.Style.STROKE);
        noAntiAlias.setStrokeWidth(3);
    }

    private void resetPen() {
        pen.reset();
        pen.setAntiAlias(true);
        pen.setColor(Ui.BLUE);
        pen.setStrokeWidth(Ui.dp(getContext(), 10));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);
        float pad = Ui.dp(getContext(), 10);
        float labels = Ui.sp(getContext(), 22);
        int w = getWidth(), h = getHeight();

        // Row 1 – Style
        Paint.Style[] styles = {Paint.Style.FILL, Paint.Style.STROKE, Paint.Style.FILL_AND_STROKE};
        for (int i = 0; i < 3; i++) {
            RectF c = Ui.cell(w, h, 3, 4, i, pad, labels);
            resetPen();
            pen.setStyle(styles[i]);
            pen.setColor(Color.argb(200, 66, 133, 244));
            float r = Math.min(c.width(), c.height()) / 2.6f;
            canvas.drawCircle(c.centerX(), c.centerY(), r, pen);
            Ui.label(canvas, styles[i].name(), c, label);
        }

        // Row 2 – Cap (red lines = where the line really starts and ends)
        Paint.Cap[] caps = {Paint.Cap.BUTT, Paint.Cap.ROUND, Paint.Cap.SQUARE};
        for (int i = 0; i < 3; i++) {
            RectF c = Ui.cell(w, h, 3, 4, 3 + i, pad, labels);
            resetPen();
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeWidth(Ui.dp(getContext(), 18));
            pen.setStrokeCap(caps[i]);
            float x1 = c.left + c.width() * 0.25f, x2 = c.right - c.width() * 0.25f;
            canvas.drawLine(x1, c.centerY(), x2, c.centerY(), pen);
            canvas.drawLine(x1, c.top, x1, c.bottom, guide);
            canvas.drawLine(x2, c.top, x2, c.bottom, guide);
            Ui.label(canvas, "Cap." + caps[i].name(), c, label);
        }

        // Row 3 – Join
        Paint.Join[] joins = {Paint.Join.MITER, Paint.Join.ROUND, Paint.Join.BEVEL};
        for (int i = 0; i < 3; i++) {
            RectF c = Ui.cell(w, h, 3, 4, 6 + i, pad, labels);
            resetPen();
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeWidth(Ui.dp(getContext(), 14));
            pen.setStrokeJoin(joins[i]);
            pen.setColor(Ui.PURPLE);
            vee.reset();
            vee.moveTo(c.left + c.width() * 0.2f, c.bottom - c.height() * 0.15f);
            vee.lineTo(c.centerX(), c.top + c.height() * 0.15f);
            vee.lineTo(c.right - c.width() * 0.2f, c.bottom - c.height() * 0.15f);
            canvas.drawPath(vee, pen);
            Ui.label(canvas, "Join." + joins[i].name(), c, label);
        }

        // Row 4 – effects
        RectF c1 = Ui.cell(w, h, 3, 4, 9, pad, labels);
        resetPen();
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(Ui.dp(getContext(), 4));
        pen.setColor(Ui.INK);
        pen.setPathEffect(dash);
        canvas.drawRect(c1.left + 10, c1.top + 10, c1.right - 10, c1.bottom - 10, pen);
        Ui.label(canvas, "DashPathEffect", c1, label);

        RectF c2 = Ui.cell(w, h, 3, 4, 10, pad, labels);
        pen.setPathEffect(corner);
        pen.setColor(Ui.ACCENT);
        pen.setStrokeWidth(Ui.dp(getContext(), 6));
        zigzag.reset();
        zigzag.moveTo(c2.left, c2.bottom);
        for (int k = 1; k <= 4; k++) {
            zigzag.lineTo(c2.left + k * c2.width() / 4, k % 2 == 1 ? c2.top : c2.bottom);
        }
        canvas.drawPath(zigzag, pen);
        Ui.label(canvas, "CornerPathEffect", c2, label);

        RectF c3 = Ui.cell(w, h, 3, 4, 11, pad, labels);
        float r = Math.min(c3.width(), c3.height()) / 3;
        canvas.drawCircle(c3.left + c3.width() * 0.28f, c3.centerY(), r, noAntiAlias);
        resetPen();
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(3);
        pen.setColor(Ui.INK);
        canvas.drawCircle(c3.right - c3.width() * 0.28f, c3.centerY(), r, pen);
        Ui.label(canvas, "antiAlias off / on", c3, label);
    }
}
