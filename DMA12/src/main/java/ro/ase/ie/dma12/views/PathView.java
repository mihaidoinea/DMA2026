package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Lecture: "Drawing shapes" and "Drawing a text over a path".
 * A Path is a vector shape: contours added with addXxx() or drawn with moveTo/lineTo/quadTo.
 * Paths are built in onSizeChanged(), when the size is known, and only drawn in onDraw().
 */
public class PathView extends View {

    private final Paint label;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path winding = new Path();
    private final Path evenOdd = new Path();
    private final Path arc = new Path();
    private final Path wave = new Path();
    private final Path circle = new Path();

    private RectF cWinding, cEvenOdd, cArc, cWave;

    public PathView(Context context) {
        this(context, null);
    }

    public PathView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        fill.setColor(Color.argb(220, 126, 87, 194));
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Ui.dp(context, 3));
        stroke.setColor(Ui.BLUE);
        text.setColor(Ui.INK);
        text.setTextSize(Ui.sp(context, 15));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float pad = Ui.dp(getContext(), 16);
        float labels = Ui.sp(getContext(), 22);
        cWinding = Ui.square(Ui.cell(w, h, 2, 2, 0, pad, labels));
        cEvenOdd = Ui.square(Ui.cell(w, h, 2, 2, 1, pad, labels));
        cArc = Ui.square(Ui.cell(w, h, 2, 2, 2, pad, labels));
        cWave = Ui.cell(w, h, 2, 2, 3, pad, labels);

        // Combining contours: a circle and a rectangle in the same Path
        buildCombined(winding, cWinding);
        winding.setFillType(Path.FillType.WINDING);       // overlap is filled
        buildCombined(evenOdd, cEvenOdd);
        evenOdd.setFillType(Path.FillType.EVEN_ODD);      // overlap becomes a hole

        // addArc(): an open contour used as the baseline for drawTextOnPath()
        arc.reset();
        RectF oval = new RectF(cArc);
        oval.inset(cArc.width() * 0.12f, cArc.height() * 0.12f);
        arc.addArc(oval, 180, 180);

        circle.reset();
        oval.inset(oval.width() * 0.2f, oval.height() * 0.2f);
        circle.addCircle(oval.centerX(), oval.centerY() + oval.height() * 0.15f,
                oval.width() / 3, Path.Direction.CW);

        // Free drawing: moveTo + quadTo (Bézier curves)
        wave.reset();
        wave.moveTo(cWave.left, cWave.centerY());
        float step = cWave.width() / 4;
        for (int i = 0; i < 4; i++) {
            float x = cWave.left + i * step;
            float peak = i % 2 == 0 ? cWave.top : cWave.bottom;
            wave.quadTo(x + step / 2, peak, x + step, cWave.centerY());
        }
    }

    private static void buildCombined(Path path, RectF r) {
        path.reset();
        float s = r.width();
        path.addCircle(r.left + s * 0.4f, r.top + s * 0.4f, s * 0.32f, Path.Direction.CW);
        Path square = new Path();
        square.addRect(r.left + s * 0.35f, r.top + s * 0.35f, r.right - s * 0.05f,
                r.bottom - s * 0.05f, Path.Direction.CW);
        path.addPath(square);   // addPath(): combine two shapes
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);

        canvas.drawPath(winding, fill);
        Ui.label(canvas, "addCircle + addRect · WINDING", cWinding, label);

        canvas.drawPath(evenOdd, fill);
        Ui.label(canvas, "FillType.EVEN_ODD", cEvenOdd, label);

        canvas.drawPath(arc, stroke);
        canvas.drawTextOnPath("Text that follows an arc contour", arc, 0, -12, text);
        canvas.drawTextOnPath("around a circle · around a circle ·", circle, 0, 0, text);
        Ui.label(canvas, "drawTextOnPath()", cArc, label);

        canvas.drawPath(wave, stroke);
        Ui.label(canvas, "moveTo() + quadTo()", cWave, label);
    }
}
