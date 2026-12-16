package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.ArcShape;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.PathShape;
import android.graphics.drawable.shapes.RectShape;
import android.graphics.drawable.shapes.RoundRectShape;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Lecture: "Geometrical figures – ShapeDrawable".
 * A ShapeDrawable = a Shape + its own Paint. Position it with setBounds(), then draw(canvas).
 */
public class ShapesView extends View {

    private final Paint label;
    private final ShapeDrawable[] drawables = new ShapeDrawable[6];
    private final String[] names = {"RectShape", "OvalShape", "ArcShape(0, 270)",
            "RoundRectShape", "PathShape (star)", "OvalShape + stroke"};

    public ShapesView(Context context) {
        this(context, null);
    }

    public ShapesView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);

        drawables[0] = new ShapeDrawable(new RectShape());
        drawables[0].getPaint().setColor(Ui.BLUE);

        drawables[1] = new ShapeDrawable(new OvalShape());
        drawables[1].getPaint().setColor(Ui.ACCENT);

        drawables[2] = new ShapeDrawable(new ArcShape(0, 270));
        drawables[2].getPaint().setColor(Ui.ORANGE);

        float[] outer = {60, 60, 60, 60, 60, 60, 60, 60};   // 4 corners × (rx, ry)
        RectF inset = new RectF(30, 30, 30, 30);
        float[] inner = {30, 30, 30, 30, 30, 30, 30, 30};
        drawables[3] = new ShapeDrawable(new RoundRectShape(outer, inset, inner));
        drawables[3].getPaint().setColor(Ui.PURPLE);

        // PathShape: the path is written in a 100 x 100 box, then scaled to the bounds
        drawables[4] = new ShapeDrawable(new PathShape(star(), 100, 100));
        drawables[4].getPaint().setColor(0xFFFFC107);

        drawables[5] = new ShapeDrawable(new OvalShape());
        Paint p = drawables[5].getPaint();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(context, 8));
        p.setShader(new LinearGradient(0, 0, 300, 300, Ui.BLUE, Ui.ACCENT,
                Shader.TileMode.MIRROR));
    }

    private static Path star() {
        Path path = new Path();
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(-90 + i * 36);
            float radius = i % 2 == 0 ? 50 : 20;
            float x = 50 + (float) (radius * Math.cos(angle));
            float y = 50 + (float) (radius * Math.sin(angle));
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        return path;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);
        float pad = Ui.dp(getContext(), 18);
        float labels = Ui.sp(getContext(), 22);

        for (int i = 0; i < drawables.length; i++) {
            RectF c = Ui.square(Ui.cell(getWidth(), getHeight(), 2, 3, i, pad, labels));
            drawables[i].setBounds((int) c.left, (int) c.top, (int) c.right, (int) c.bottom);
            drawables[i].draw(canvas);
            Ui.label(canvas, names[i], c, label);
        }
    }
}
