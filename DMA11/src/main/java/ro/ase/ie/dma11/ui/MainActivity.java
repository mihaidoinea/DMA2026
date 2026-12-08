package ro.ase.ie.dma11.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ro.ase.ie.dma11.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "DMA11";

    private ActivityMainBinding binding;
    private CounterViewModel viewModel;

    // For comparison only: a plain field is lost when the Activity is recreated
    private int fieldCounter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Log.d(TAG, "Activity onCreate, savedInstanceState = " + savedInstanceState);

        // Same ViewModel instance after a rotation
        viewModel = new ViewModelProvider(this).get(CounterViewModel.class);

        // 1. Events go UP: the Activity only forwards the clicks
        binding.btnPlus.setOnClickListener(v -> viewModel.increment());
        binding.btnMinus.setOnClickListener(v -> viewModel.decrement());
        binding.btnReset.setOnClickListener(v -> viewModel.reset());
        binding.btnPlusField.setOnClickListener(v -> {
            fieldCounter++;
            binding.tvField.setText(String.valueOf(fieldCounter));
        });

        // 2. State comes DOWN: render() is called now and on every change
        viewModel.getState().observe(this, this::render);
    }

    private void render(CounterUiState state) {
        Log.d(TAG, "render " + state.getCount());
        binding.tvCount.setText(String.valueOf(state.getCount()));
        binding.btnPlus.setEnabled(state.canIncrement());
        binding.btnMinus.setEnabled(state.canDecrement());
        binding.btnReset.setEnabled(state.getCount() != 0);

        if (state.getMessageRes() == 0) {
            binding.tvMessage.setVisibility(View.INVISIBLE);
        } else {
            binding.tvMessage.setText(getString(state.getMessageRes(), CounterUiState.MAX));
            binding.tvMessage.setVisibility(View.VISIBLE);
        }
    }
}
