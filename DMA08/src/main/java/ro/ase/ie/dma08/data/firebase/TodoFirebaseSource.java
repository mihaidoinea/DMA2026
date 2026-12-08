package ro.ase.ie.dma08.data.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ro.ase.ie.dma08.model.Todo;

/**
 * All the Firebase Realtime Database code of the app.
 * <p>
 * The database is a big JSON tree. Our data lives under the node "todos", one child per todo,
 * and the child key is the todo id:
 *
 * <pre>
 * todos
 *   1: { id: 1, userId: 1, title: "delectus aut autem", completed: false }
 *   2: { id: 2, userId: 1, title: "quis ut nam facilis...", completed: false }
 *   ...
 * </pre>
 *
 * The Firebase library turns a Todo into JSON and back by itself, using the public getters
 * and setters (the same class that Gson and Room use). The listeners run on the main thread.
 */
public class TodoFirebaseSource {

    private static final String TAG = "DMA08/FIREBASE";

    public interface LoadCallback {
        void onSuccess(List<Todo> todos);   // an empty list means "nothing saved yet"

        void onError(@NonNull Exception e);
    }

    public interface SaveCallback {
        void onSuccess();

        void onError(@NonNull Exception e);
    }

    private final DatabaseReference todosRef;

    private TodoFirebaseSource(DatabaseReference todosRef) {
        this.todosRef = todosRef;
    }

    /**
     * @return the source, or null when Firebase is not set up
     * (no google-services.json, or no Realtime Database created in the project)
     */
    @Nullable
    public static TodoFirebaseSource createOrNull() {
        try {
            return new TodoFirebaseSource(FirebaseDatabase.getInstance().getReference("todos"));
        } catch (RuntimeException e) {
            Log.w(TAG, "Firebase is not available: " + e.getMessage());
            return null;
        }
    }

    /** Reads the whole "todos" node once. */
    public void getAll(LoadCallback callback) {
        Log.d(TAG, "reading node 'todos'");
        todosRef.get()
                .addOnSuccessListener(snapshot -> {
                    try {
                        List<Todo> todos = toList(snapshot);
                        Log.d(TAG, "read " + todos.size() + " todo(s)");
                        callback.onSuccess(todos);
                    } catch (RuntimeException e) {
                        // the data in the database does not look like a Todo
                        Log.e(TAG, "cannot convert the data", e);
                        callback.onError(e);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "read failed", e);
                    callback.onError(e);
                });
    }

    /** Replaces the whole "todos" node with this list. The screen does not wait for it. */
    public void saveAll(List<Todo> todos) {
        Map<String, Todo> tree = new LinkedHashMap<>();
        for (Todo todo : todos) {
            tree.put(String.valueOf(todo.getId()), todo);
        }
        Log.d(TAG, "writing " + tree.size() + " todo(s)");
        todosRef.setValue(tree)
                .addOnSuccessListener(v -> Log.i(TAG, "write OK"))
                .addOnFailureListener(e -> Log.e(TAG, "write failed", e));
    }

    /**
     * Sends ONE value to Firebase: todos/{id}/completed. Nothing else in the tree is touched.
     * <p>
     * Offline, Firebase keeps the change in memory and sends it when the connection returns;
     * the success listener runs only after the server has confirmed it.
     */
    public void setCompleted(int id, boolean completed, SaveCallback callback) {
        Log.d(TAG, "writing todos/" + id + "/completed = " + completed);
        todosRef.child(String.valueOf(id)).child("completed").setValue(completed)
                .addOnSuccessListener(v -> {
                    Log.i(TAG, "todos/" + id + "/completed saved");
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "writing todos/" + id + "/completed failed", e);
                    callback.onError(e);
                });
    }

    private static List<Todo> toList(DataSnapshot snapshot) {
        List<Todo> todos = new ArrayList<>();
        for (DataSnapshot child : snapshot.getChildren()) {
            Todo todo = child.getValue(Todo.class);   // JSON -> Todo
            if (todo != null) {
                todos.add(todo);
            }
        }
        // keys are text ("1", "10", "2"...), so sort by the real id
        todos.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return todos;
    }
}
