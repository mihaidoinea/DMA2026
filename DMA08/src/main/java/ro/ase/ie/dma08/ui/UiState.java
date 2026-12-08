package ro.ase.ie.dma08.ui;

import java.util.List;

import ro.ase.ie.dma08.data.TodoRepository;
import ro.ase.ie.dma08.model.Todo;

/**
 * Everything the screen needs to draw itself, in one object.
 * The ViewModel creates it, the Activity only reads it.
 */
public final class UiState {

    public enum Status {LOADING, SUCCESS, ERROR}

    public final Status status;
    public final List<Todo> todos;                 // SUCCESS only
    public final TodoRepository.Source source;     // SUCCESS only
    public final int messageRes;                   // ERROR only
    public final Object[] messageArgs;             // ERROR only

    private UiState(Status status, List<Todo> todos, TodoRepository.Source source,
                    int messageRes, Object[] messageArgs) {
        this.status = status;
        this.todos = todos;
        this.source = source;
        this.messageRes = messageRes;
        this.messageArgs = messageArgs;
    }

    public static UiState loading() {
        return new UiState(Status.LOADING, null, null, 0, null);
    }

    public static UiState success(List<Todo> todos, TodoRepository.Source source) {
        return new UiState(Status.SUCCESS, todos, source, 0, null);
    }

    public static UiState error(int messageRes, Object... messageArgs) {
        return new UiState(Status.ERROR, null, null, messageRes, messageArgs);
    }
}
