package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Lecture: "Gradients" – the Shader subclasses and Shader.TileMode.
 * Tap the view to switch the tile mode: CLAMP → REPEAT → MIRROR.
 * The gradients are deliberately shorter than the cell, so the tile mode is visible.
 */
public class ShadersView extends View {

    private static final Shader.TileMode[] MODES = {
            Shader.TileMode.CLAMP, Shader.TileMode.REPEAT, Shader.TileMode.MIRROR};

    private final Paint label;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap tile;
    private final Shader[] shaders = new Shader[6];
    private final String[] names = {"BitmapShader", "LinearGradient", "RadialGradient",
            "SweepGradient", "ComposeShader", "Linear, 3 colors"};
    private int mode = 0;
    private float cellSide;

    public ShadersView(Context context) {
        this(context, null);
    }

    public ShadersView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        tile = createTile();
    }

    /** A 48 x 48 pattern created in memory, used by the BitmapShader. */
    private static Bitmap createTile() {
        Bitmap bmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        c.drawColor(Color.parseColor("#E3F2FD"));
        p.setColor(Ui.BLUE);
        c.drawCircle(14, 14, 10, p);
        p.setColor(Ui.ORANGE);
        c.drawRect(28, 28, 46, 46, p);
        return bmp;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        buildShaders();
    }

    private void buildShaders() {
        float pad = Ui.dp(getContext(), 12);
        RectF first = Ui.cell(getWidth(), getHeight(), 2, 3, 0, pad, Ui.sp(getContext(), 22));
        cellSide = Math.min(first.width(), first.height());
        float s = cellSide;
        Shader.TileMode tm = MODES[mode];

        shaders[0] = new BitmapShader(tile, tm, tm);
        shaders[1] = new LinearGradient(0, 0, s / 3, s / 3, Ui.BLUE, Ui.ACCENT, tm);
        shaders[2] = new RadialGradient(s / 2, s / 2, s / 6, Color.WHITE, Ui.PURPLE, tm);
        shaders[3] = new SweepGradient(s / 2, s / 2,
                new int[]{Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE,
                        Color.MAGENTA, Color.RED}, null);
        // ComposeShader: two shaders combined with a blend mode (API 29+)
        Shader stripes = new LinearGradient(0, 0, s / 4, 0, Color.WHITE, Ui.ORANGE, tm);
        Shader glow = new RadialGradient(s / 2, s / 2, s / 2, Color.WHITE, Ui.PURPLE,
                Shader.TileMode.CLAMP);
        shaders[4] = new ComposeShader(stripes, glow, BlendMode.MULTIPLY);
        shaders[5] = new LinearGradient(0, 0, s / 2, 0,
                new int[]{Color.RED, Color.WHITE, Ui.BLUE}, new float[]{0f, 0.5f, 1f}, tm);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            mode = (mode + 1) % MODES.length;
            buildShaders();
            invalidate();          // UI thread: ask for a new onDraw()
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
        float pad = Ui.dp(getContext(), 12);
        float labels = Ui.sp(getContext(), 22);

        for (int i = 0; i < shaders.length; i++) {
            RectF cell = Ui.square(Ui.cell(getWidth(), getHeight(), 2, 3, i, pad, labels));
            fill.setShader(shaders[i]);
            // shader coordinates start at (0, 0): move the origin to the cell
            canvas.save();
            canvas.translate(cell.left, cell.top);
            canvas.drawRoundRect(0, 0, cell.width(), cell.height(), 24, 24, fill);
            canvas.restore();
            Ui.label(canvas, names[i], cell, label);
        }
        fill.setShader(null);
        canvas.drawText("TileMode." + MODES[mode] + "   (tap to change)", getWidth() / 2f,
                getHeight() - pad / 2, label);
    }
}
