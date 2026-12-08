package ro.ase.ie.dma08.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

import ro.ase.ie.dma08.data.TodoRepository;
import ro.ase.ie.dma08.model.Todo;

/**
 * Holds the state of the screen. The system keeps it alive when the screen rotates, so the
 * data is not loaded again and a result that arrives during a rotation is not lost.
 * <p>
 * AndroidViewModel = ViewModel that receives the Application, which the repository needs for Room.
 * (Never keep an Activity in a ViewModel: it would leak.)
 */
public class TodoViewModel extends AndroidViewModel {

    private final TodoRepository repository;

    // Private and writable here, public and read-only in getState()
    private final MutableLiveData<UiState> state = new MutableLiveData<>();

    // Counts the loads. A slow answer to an old load must not replace the result of a newer one
    private int lastRequest = 0;

    public TodoViewModel(@NonNull Application application) {
        super(application);
        repository = new TodoRepository(application);
        loadTodos();   // first load; later the Activity just observes the same state
    }

    public LiveData<UiState> getState() {
        return state;
    }

    /** Also used by the Retry button. */
    public void loadTodos() {
        int request = ++lastRequest;
        state.setValue(UiState.loading());

        repository.loadTodos(new TodoRepository.LoadCallback() {
            @Override
            public void onSuccess(List<Todo> todos, TodoRepository.Source source) {
                if (request == lastRequest) {   // callbacks arrive on the main thread
                    state.setValue(UiState.success(todos, source));
                }
            }

            @Override
            public void onError(int messageRes, Object... formatArgs) {
                if (request == lastRequest) {
                    state.setValue(UiState.error(messageRes, formatArgs));
                }
            }
        });
    }
}
