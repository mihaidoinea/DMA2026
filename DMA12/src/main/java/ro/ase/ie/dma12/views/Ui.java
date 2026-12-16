package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;

/**
 * Small helpers shared by the demo views: unit conversion, grid cells and labels.
 * Every demo draws in pixels, so sizes written in dp/sp are converted once.
 */
public final class Ui {

    public static final int BACKGROUND = Color.parseColor("#F6F7FB");
    public static final int INK = Color.parseColor("#1F2433");
    public static final int MUTED = Color.parseColor("#7A8094");
    public static final int ACCENT = Color.parseColor("#3DDC84");   // Android green
    public static final int BLUE = Color.parseColor("#4285F4");
    public static final int ORANGE = Color.parseColor("#FF9800");
    public static final int PURPLE = Color.parseColor("#7E57C2");

    private Ui() {
    }

    public static float dp(Context ctx, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                ctx.getResources().getDisplayMetrics());
    }

    public static float sp(Context ctx, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value,
                ctx.getResources().getDisplayMetrics());
    }

    /** Paint for the small captions written under each cell. */
    public static Paint labelPaint(Context ctx) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(INK);
        p.setTextSize(sp(ctx, 12));
        p.setTextAlign(Paint.Align.CENTER);
        return p;
    }

    /**
     * Cell number {@code index} of a cols x rows grid that fills width x height.
     * The bottom of each cell keeps {@code labelSpace} pixels free for the caption.
     */
    public static RectF cell(int width, int height, int cols, int rows, int index,
                             float pad, float labelSpace) {
        float cw = (float) width / cols;
        float ch = (float) height / rows;
        int col = index % cols;
        int row = index / cols;
        return new RectF(col * cw + pad, row * ch + pad,
                (col + 1) * cw - pad, (row + 1) * ch - pad - labelSpace);
    }

    /** Writes a caption centred under the cell. */
    public static void label(Canvas canvas, String text, RectF cell, Paint paint) {
        canvas.drawText(text, cell.centerX(), cell.bottom + paint.getTextSize() * 1.3f, paint);
    }

    /** Largest centred square inside a rectangle. */
    public static RectF square(RectF r) {
        float side = Math.min(r.width(), r.height());
        return new RectF(r.centerX() - side / 2, r.centerY() - side / 2,
                r.centerX() + side / 2, r.centerY() + side / 2);
    }
}
