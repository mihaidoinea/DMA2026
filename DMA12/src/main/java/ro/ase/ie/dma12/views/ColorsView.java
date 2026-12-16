package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.Locale;

import ro.ase.ie.dma12.R;

/**
 * Lecture: "Colors" – an Android color is one int in the 0xAARRGGBB format.
 * Top: five ways of obtaining a color. Bottom: what alpha does when shapes overlap.
 */
public class ColorsView extends View {

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label;
    private final Paint mono;

    private final int[] colors;
    private final String[] sources = {
            "Color.RED",
            "Color.argb(255, 66, 133, 244)",
            "Color.parseColor(\"#FF9800\")",
            "Color.parseColor(\"#803DDC84\")",
            "R.color.brand (resources)"
    };

    public ColorsView(Context context) {
        this(context, null);
    }

    public ColorsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        label.setTextAlign(Paint.Align.LEFT);
        mono = Ui.labelPaint(context);
        mono.setTextAlign(Paint.Align.RIGHT);
        mono.setColor(Ui.MUTED);
        mono.setTypeface(Typeface.MONOSPACE);

        colors = new int[]{
                Color.RED,                                   // constant
                Color.argb(255, 66, 133, 244),               // components
                Color.parseColor("#FF9800"),                 // #RRGGBB
                Color.parseColor("#803DDC84"),               // #AARRGGBB, 50% alpha
                ContextCompat.getColor(context, R.color.brand) // res/values/colors.xml
        };
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);
        float pad = Ui.dp(getContext(), 16);
        float row = Ui.dp(getContext(), 48);

        // 1. Swatches
        for (int i = 0; i < colors.length; i++) {
            float top = pad + i * row;
            RectF swatch = new RectF(pad, top, pad + row * 0.8f, top + row * 0.8f);
            fill.setColor(colors[i]);
            canvas.drawRoundRect(swatch, 12, 12, fill);
            float baseline = swatch.centerY() + label.getTextSize() / 3;
            canvas.drawText(sources[i], swatch.right + pad, baseline, label);
            canvas.drawText(String.format(Locale.US, "#%08X", colors[i]),
                    getWidth() - pad, baseline, mono);
        }

        // 2. Alpha: three half-transparent circles
        float cy = pad + colors.length * row + (getHeight() - pad - colors.length * row) / 2f;
        float r = Math.min(getWidth() / 5f, (getHeight() - cy) * 0.9f);
        float cx = getWidth() / 2f;
        int[] rgb = {Color.argb(128, 255, 0, 0), Color.argb(128, 0, 200, 0),
                Color.argb(128, 0, 0, 255)};
        float[][] centres = {{cx - r / 2, cy - r / 3}, {cx + r / 2, cy - r / 3}, {cx, cy + r / 2}};
        for (int i = 0; i < 3; i++) {
            fill.setColor(rgb[i]);
            canvas.drawCircle(centres[i][0], centres[i][1], r * 0.75f, fill);
        }

        label.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Color.argb(128, r, g, b): alpha 128 ≈ 50% opacity", cx,
                getHeight() - pad / 2, label);
        label.setTextAlign(Paint.Align.LEFT);
    }
}
