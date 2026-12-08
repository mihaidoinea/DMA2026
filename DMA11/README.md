# DMA11 – Counter with ViewModel, LiveData and UiState

The smallest example of the architecture from the lecture. One screen, three classes.

| Class | Job |
|---|---|
| `CounterUiState` | Immutable object with everything the screen shows: count, which buttons are enabled, message. |
| `CounterViewModel` | Holds `MutableLiveData<CounterUiState>` (private) and exposes it as `LiveData` (public). Methods: `increment()`, `decrement()`, `reset()`. |
| `MainActivity` | Forwards clicks to the ViewModel and draws the state in `render(state)`. No logic. |

## Demo script (2 minutes)
1. Press **+1** a few times and **+1 field** a few times.
2. Rotate the device. The ViewModel counter keeps its value, the Activity field goes back to 0.
3. Reach 10: the **+1** button is disabled and the message appears. Nobody wrote an `if` in the Activity for that: it is in the state.
4. Open Logcat, filter by tag `DMA11`:
   - `ViewModel created` appears once.
   - `Activity onCreate` and `render` appear again after each rotation.
   - `ViewModel cleared` appears only when the screen is really closed (Back).

## Ideas to extend (for students)
- Add a `step` (1, 2, 5) to the state.
- Save the count with `SavedStateHandle` so it survives process death.
- Move the counter into a `CounterRepository` (see DMA08).
