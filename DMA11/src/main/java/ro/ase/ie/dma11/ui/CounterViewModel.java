package ro.ase.ie.dma11.ui;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CounterViewModel extends ViewModel {

    private static final String TAG = "DMA11";

    // private + mutable: only the ViewModel can change the state
    private final MutableLiveData<CounterUiState> state =
            new MutableLiveData<>(CounterUiState.of(0));

    public CounterViewModel() {
        Log.d(TAG, "ViewModel created");     // once per screen, not per rotation
    }

    // public + read-only: the Activity can observe but not set
    public LiveData<CounterUiState> getState() {
        return state;
    }

    public void increment() { setCount(current() + 1); }

    public void decrement() { setCount(current() - 1); }

    public void reset()     { setCount(0); }

    private int current() {
        CounterUiState s = state.getValue();
        return s == null ? 0 : s.getCount();
    }

    private void setCount(int count) {
        state.setValue(CounterUiState.of(count));   // a NEW state replaces the old one
    }

    @Override
    protected void onCleared() {
        Log.d(TAG, "ViewModel cleared");     // the screen is really gone
    }
}
