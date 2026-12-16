package ro.ase.ie.dma12;

import android.graphics.Bitmap;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import ro.ase.ie.dma12.databinding.ActivityMainBinding;
import ro.ase.ie.dma12.databinding.DemoFingerPaintBinding;
import ro.ase.ie.dma12.databinding.DemoXmlShapesBinding;
import ro.ase.ie.dma12.views.BitmapView;
import ro.ase.ie.dma12.views.CanvasView;
import ro.ase.ie.dma12.views.ClockView;
import ro.ase.ie.dma12.views.ColorsView;
import ro.ase.ie.dma12.views.PaintView;
import ro.ase.ie.dma12.views.PathView;
import ro.ase.ie.dma12.views.ShadersView;
import ro.ase.ie.dma12.views.ShapesView;
import ro.ase.ie.dma12.views.TransformView;
import ro.ase.ie.dma12.views.Ui;

/**
 * One screen, one chip per lecture topic. Selecting a chip replaces the content of the
 * container with the demo view, created in code ({@code new XxxView(this)}) or inflated
 * from XML for the last two demos.
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_DEMO = "demo";

    /** A demo = chip title + the API it shows + how to build its view. */
    private static final class Demo {
        final int title;
        final int api;
        final Supplier<View> factory;

        Demo(@StringRes int title, @StringRes int api, Supplier<View> factory) {
            this.title = title;
            this.api = api;
            this.factory = factory;
        }
    }

    private ActivityMainBinding binding;
    private Demo[] demos;
    private int selected = 0;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // edge-to-edge: keep the content out of the status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        demos = new Demo[]{
                new Demo(R.string.demo_bitmap, R.string.api_bitmap, () -> new BitmapView(this)),
                new Demo(R.string.demo_colors, R.string.api_colors, () -> new ColorsView(this)),
                new Demo(R.string.demo_shaders, R.string.api_shaders, () -> new ShadersView(this)),
                new Demo(R.string.demo_paint, R.string.api_paint, () -> new PaintView(this)),
                new Demo(R.string.demo_canvas, R.string.api_canvas, () -> new CanvasView(this)),
                new Demo(R.string.demo_path, R.string.api_path, () -> new PathView(this)),
                new Demo(R.string.demo_transform, R.string.api_transform, () -> new TransformView(this)),
                new Demo(R.string.demo_clock, R.string.api_clock, () -> new ClockView(this)),
                new Demo(R.string.demo_shapes, R.string.api_shapes, () -> new ShapesView(this)),
                new Demo(R.string.demo_xml, R.string.api_xml, this::createXmlShapesDemo),
                new Demo(R.string.demo_sketch, R.string.api_sketch, this::createFingerPaintDemo)
        };

        if (savedInstanceState != null) {
            selected = savedInstanceState.getInt(KEY_DEMO, 0);
        }

        for (int i = 0; i < demos.length; i++) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, binding.chips, false);
            chip.setId(View.generateViewId());
            chip.setText(demos[i].title);
            final int index = i;
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    show(index);
                }
            });
            binding.chips.addView(chip);
            if (i == selected) {
                chip.setChecked(true);      // triggers show(selected)
            }
        }
    }

    private void show(int index) {
        selected = index;
        binding.tvApi.setText(demos[index].api);
        binding.container.removeAllViews();
        binding.container.addView(demos[index].factory.get());
    }

    // ---- demo 10: shapes and frame animation defined in res/drawable ----
    private View createXmlShapesDemo() {
        DemoXmlShapesBinding demo = DemoXmlShapesBinding.inflate(getLayoutInflater(),
                binding.container, false);

        // Java reference: R.drawable.file_name
        demo.javaShape.setBackground(ContextCompat.getDrawable(this, R.drawable.shape_oval));

        // Frame animation: the background is compiled into an AnimationDrawable
        demo.animationView.setBackgroundResource(R.drawable.anim_pulse);
        AnimationDrawable frames = (AnimationDrawable) demo.animationView.getBackground();
        frames.start();     // looped, because oneshot="false"

        demo.btnAnimation.setOnClickListener(v -> {
            if (frames.isRunning()) {
                frames.stop();
                demo.btnAnimation.setText(R.string.start);
            } else {
                frames.start();
                demo.btnAnimation.setText(R.string.stop);
            }
        });
        return demo.getRoot();
    }

    // ---- demo 11: touch drawing into a Bitmap, saved as PNG ----
    private View createFingerPaintDemo() {
        DemoFingerPaintBinding demo = DemoFingerPaintBinding.inflate(getLayoutInflater(),
                binding.container, false);
        int[] palette = {Ui.BLUE, Ui.ACCENT, Ui.ORANGE, Ui.PURPLE, Ui.INK};
        int[] next = {1};
        demo.btnColor.setOnClickListener(v -> {
            demo.sketch.setColor(palette[next[0]]);
            next[0] = (next[0] + 1) % palette.length;
        });
        demo.btnClear.setOnClickListener(v -> demo.sketch.clear());
        demo.btnSave.setOnClickListener(v -> save(demo.sketch.snapshot()));
        return demo.getRoot();
    }

    /** compress() writes to a file, so it runs off the UI thread. */
    private void save(Bitmap bitmap) {
        File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File file = new File(dir, "sketch_" + System.currentTimeMillis() + ".png");
        io.execute(() -> {
            boolean ok;
            try (FileOutputStream out = new FileOutputStream(file)) {
                ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            } catch (IOException e) {
                ok = false;
            }
            bitmap.recycle();
            boolean saved = ok;
            runOnUiThread(() -> Toast.makeText(this,
                    saved ? getString(R.string.saved_to, file.getName())
                            : getString(R.string.save_failed),
                    Toast.LENGTH_LONG).show());
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_DEMO, selected);
    }

    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
