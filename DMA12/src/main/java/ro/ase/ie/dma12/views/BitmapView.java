package ro.ase.ie.dma12.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.util.Locale;

import ro.ase.ie.dma12.R;

/**
 * Lecture: "Images" – Bitmap, Bitmap.Config, BitmapFactory, createScaledBitmap, compress.
 * Four bitmaps are prepared once (never in onDraw) and shown in a 2 x 2 grid.
 */
public class BitmapView extends View {

    private final Paint label;
    private final Paint info;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

    private final Bitmap decoded;   // BitmapFactory.decodeResource
    private final Bitmap sampled;   // decodeResource with inSampleSize = 4
    private final Bitmap scaled;    // Bitmap.createScaledBitmap
    private final Bitmap inMemory;  // Bitmap.createBitmap + Canvas(bitmap)

    private final int jpegBytes;
    private final int pngBytes;

    public BitmapView(Context context) {
        this(context, null);
    }

    public BitmapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        label = Ui.labelPaint(context);
        info = Ui.labelPaint(context);
        info.setColor(Ui.MUTED);
        info.setTextSize(Ui.sp(context, 10));

        // 1. From a resource (res/drawable-nodpi keeps the original 512 x 512 size)
        decoded = BitmapFactory.decodeResource(getResources(), R.drawable.dice);

        // 2. Same resource, decoded 4x smaller: 1/16 of the memory
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;
        sampled = BitmapFactory.decodeResource(getResources(), R.drawable.dice, options);

        // 3. A scaled copy (filter = true smooths the result)
        scaled = Bitmap.createScaledBitmap(decoded, 96, 96, true);

        // 4. An editable bitmap created in memory and drawn with its own Canvas
        inMemory = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
        Canvas offscreen = new Canvas(inMemory);
        offscreen.drawColor(Color.parseColor("#E8F5E9"));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Ui.ACCENT);
        offscreen.drawCircle(128, 110, 70, p);
        p.setColor(Ui.INK);
        p.setTextSize(30);
        p.setTextAlign(Paint.Align.CENTER);
        offscreen.drawText("in memory", 128, 225, p);

        // compress(): the same pixels, two file formats
        jpegBytes = compressedSize(decoded, Bitmap.CompressFormat.JPEG, 80);
        pngBytes = compressedSize(decoded, Bitmap.CompressFormat.PNG, 100);
    }

    private static int compressedSize(Bitmap bmp, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(format, quality, out);
        return out.size();
    }

    private static String describe(Bitmap b) {
        return String.format(Locale.US, "%d×%d · %s · %.1f KB",
                b.getWidth(), b.getHeight(), b.getConfig(), b.getByteCount() / 1024f);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Ui.BACKGROUND);

        float pad = Ui.dp(getContext(), 12);
        float labels = Ui.sp(getContext(), 34);
        Bitmap[] bitmaps = {decoded, sampled, scaled, inMemory};
        String[] titles = {"decodeResource()", "inSampleSize = 4",
                "createScaledBitmap(96, 96)", "createBitmap() + Canvas"};

        for (int i = 0; i < bitmaps.length; i++) {
            RectF cell = Ui.square(Ui.cell(getWidth(), getHeight(), 2, 2, i, pad, labels));
            // drawBitmap(bitmap, src, dst, paint): the bitmap is stretched into dst
            canvas.drawBitmap(bitmaps[i], null, cell, bitmapPaint);
            Ui.label(canvas, titles[i], cell, label);
            canvas.drawText(describe(bitmaps[i]), cell.centerX(),
                    cell.bottom + label.getTextSize() * 2.6f, info);
        }

        canvas.drawText(String.format(Locale.US, "compress(): JPEG 80 = %.1f KB · PNG = %.1f KB",
                        jpegBytes / 1024f, pngBytes / 1024f),
                getWidth() / 2f, getHeight() - pad / 2, info);
    }
}
