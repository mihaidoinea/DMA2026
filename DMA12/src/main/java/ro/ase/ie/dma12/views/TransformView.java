package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import ro.ase.ie.dma12.R;

/**
 * Lecture: "Cutting" (clip) and "Transformations".
 * The same little house is drawn in every cell; only the Canvas matrix or clip changes.
 * Every change is wrapped in save() / restore(), so it does not leak into the next cell.
 */
public class TransformView extends View {

    private final Paint label;
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ghost = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path house = new Path();
    private final Path clipCircle = new Path();
    private final Bitmap dice;

    public TransformView(Context context) {
        this(context, null);
    }

    public TransformView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        body.setColor(Ui.BLUE);
        ghost.setStyle(Paint.Style.STROKE);
        ghost.setStrokeWidth(3);
        ghost.setColor(Color.LTGRAY);
        dice = BitmapFactory.decodeResource(getResources(), R.drawable.dice);
    }

    /** House of size s centred in (0, 0): a square body and a triangular roof. */
    private void buildHouse(float s) {
        house.reset();
        house.addRect(-s / 2, -s / 6, s / 2, s / 2, Path.Direction.CW);
        house.moveTo(-s / 2 - s / 10, -s / 6);
        house.lineTo(0, -s / 2);
        house.lineTo(s / 2 + s / 10, -s / 6);
        house.close();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);
        float pad = Ui.dp(getContext(), 14);
        float labels = Ui.sp(getContext(), 22);
        int w = getWidth(), h = getHeight();
        RectF first = Ui.cell(w, h, 2, 3, 0, pad, labels);
        float s = Math.min(first.width(), first.height()) * 0.5f;
        buildHouse(s);

        String[] names = {"original", "translate(dx, dy)", "rotate(30)",
                "scale(1.4f, 0.7f)", "skew(0.5f, 0f)", "clipPath(circle)"};

        for (int i = 0; i < names.length; i++) {
            RectF c = Ui.cell(w, h, 2, 3, i, pad, labels);
            canvas.save();
            canvas.translate(c.centerX(), c.centerY());    // origin = centre of the cell
            canvas.drawPath(house, ghost);                 // where it would be without changes

            switch (i) {
                case 1:
                    canvas.translate(s * 0.3f, s * 0.2f);
                    break;
                case 2:
                    canvas.rotate(30);
                    break;
                case 3:
                    canvas.scale(1.4f, 0.7f);
                    break;
                case 4:
                    canvas.skew(0.5f, 0f);
                    break;
                default:
                    break;
            }

            if (i == 5) {
                // clip: only the inside of the circle can be modified
                clipCircle.reset();
                clipCircle.addCircle(0, 0, s * 0.6f, Path.Direction.CW);
                canvas.clipPath(clipCircle);
                canvas.drawBitmap(dice, null, new RectF(-s, -s, s, s), bitmapPaint);
            } else {
                canvas.drawPath(house, body);
            }
            canvas.restore();                              // back to the saved matrix and clip
            Ui.label(canvas, names[i], c, label);
        }
    }
}
