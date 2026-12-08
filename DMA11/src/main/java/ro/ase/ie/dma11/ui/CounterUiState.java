package ro.ase.ie.dma11.ui;

import androidx.annotation.StringRes;

import ro.ase.ie.dma11.R;

/**
 * Everything the screen needs to draw itself, in one immutable object.
 * The Activity never decides anything: it only shows what the state says.
 */
public final class CounterUiState {

    public static final int MAX = 10;

    private final int count;
    private final boolean canDecrement;
    private final boolean canIncrement;
    @StringRes private final int messageRes;   // 0 = no message

    private CounterUiState(int count) {
        this.count = count;
        this.canDecrement = count > 0;
        this.canIncrement = count < MAX;
        if (count >= MAX) {
            messageRes = R.string.msg_max;
        } else if (count == 0) {
            messageRes = R.string.msg_zero;
        } else {
            messageRes = 0;
        }
    }

    /** Builds a state; the value is kept between 0 and MAX. */
    public static CounterUiState of(int count) {
        return new CounterUiState(Math.max(0, Math.min(MAX, count)));
    }

    public int getCount() { return count; }
    public boolean canDecrement() { return canDecrement; }
    public boolean canIncrement() { return canIncrement; }
    @StringRes public int getMessageRes() { return messageRes; }
}
