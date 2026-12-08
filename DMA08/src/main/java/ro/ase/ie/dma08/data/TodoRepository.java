package ro.ase.ie.dma08.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ro.ase.ie.dma08.R;
import ro.ase.ie.dma08.data.firebase.TodoFirebaseSource;
import ro.ase.ie.dma08.data.local.AppDatabase;
import ro.ase.ie.dma08.data.local.TodoDao;
import ro.ase.ie.dma08.model.Todo;
import ro.ase.ie.dma08.network.ApiClient;
import ro.ase.ie.dma08.network.TodoApi;

/**
 * The only class that knows where the data comes from. Three sources, one rule each:
 *
 * <pre>
 *  1. Firebase has todos  -> use them, copy them to Room
 *  2. Firebase is empty   -> download from the REST API, copy to Firebase and to Room
 *  3. Nothing works       -> show whatever Room has (error only if Room is empty too)
 *
 *            Firebase ──has data──────────────────────────────► screen   (+ Room)
 *               │
 *               ├─ empty ──► REST API ──ok──────────────────► screen   (+ Firebase + Room)
 *               │               │
 *               └─ failed ─►    └─ failed ──► Room ───────────► screen
 * </pre>
 *
 * If Firebase cannot be reached (no connection, no setup, too slow) we skip it and ask the REST
 * API directly. The REST data is then saved in Room only, because Firebase is not answering.
 * <p>
 * The caller never sees Firebase, Retrofit, Room, HTTP codes or exceptions,
 * only {@link LoadCallback}.
 */
public class TodoRepository {

    private static final String TAG = "DMA08/REPO";

    // If Firebase does not answer in this time, we go on with the REST API
    private static final long FIREBASE_TIMEOUT_MS = 8000;

    /** Where the list shown on screen came from. */
    public enum Source {FIREBASE, NETWORK, ROOM}

    /** Result of a load. Exactly one of the two methods is called, on the main thread. */
    public interface LoadCallback {
        void onSuccess(List<Todo> todos, Source source);

        /** @param messageRes string resource with a user-friendly text */
        void onError(int messageRes, Object... formatArgs);
    }

    /** Result of a save. Exactly one of the two methods is called, on the main thread. */
    public interface SaveCallback {
        void onSuccess();

        void onError(int messageRes);
    }

    private final TodoApi api = ApiClient.getTodoApi();
    private final TodoDao dao;

    // null when Firebase is not set up
    @Nullable
    private final TodoFirebaseSource firebase = TodoFirebaseSource.createOrNull();

    // Room must not run on the main thread: one background thread for all database work
    private static final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    // Posts database results back to the main thread
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public TodoRepository(Context context) {
        dao = AppDatabase.getInstance(context).todoDao();
    }

    public void loadTodos(LoadCallback callback) {
        loadFromFirebase(callback);
    }

    /**
     * The checkbox was ticked: send the new value straight to Firebase, and keep Room in step.
     * Firebase is the master copy: if it refuses the change, Room goes back to the old value too.
     */
    public void setCompleted(Todo todo, boolean completed, SaveCallback callback) {
        if (firebase == null) {
            Log.w(TAG, "setCompleted: Firebase is not set up, nothing saved");
            callback.onError(R.string.error_no_firebase);
            return;
        }
        Log.d(TAG, "setCompleted: todo " + todo.getId() + " -> " + completed + " (Firebase + Room)");
        saveCompletedInRoom(todo.getId(), completed);

        firebase.setCompleted(todo.getId(), completed, new TodoFirebaseSource.SaveCallback() {
            @Override
            public void onSuccess() {
                callback.onSuccess();
            }

            @Override
            public void onError(@NonNull Exception e) {
                saveCompletedInRoom(todo.getId(), !completed);   // undo the local copy
                callback.onError(R.string.error_save_failed);
            }
        });
    }

    // ---------- Step 1: Firebase ----------

    private void loadFromFirebase(LoadCallback callback) {
        if (firebase == null) {
            Log.d(TAG, "step 1: Firebase not set up -> REST API");
            loadFromNetwork(callback, false);
            return;
        }
        Log.d(TAG, "step 1: asking Firebase");

        // Firebase can answer, fail or stay silent. Whatever happens first wins; the rest is ignored.
        AtomicBoolean answered = new AtomicBoolean(false);
        Runnable onTimeout = () -> {
            if (answered.compareAndSet(false, true)) {
                Log.w(TAG, "Firebase did not answer in " + FIREBASE_TIMEOUT_MS + " ms -> REST API");
                loadFromNetwork(callback, false);
            }
        };
        mainHandler.postDelayed(onTimeout, FIREBASE_TIMEOUT_MS);

        firebase.getAll(new TodoFirebaseSource.LoadCallback() {
            @Override
            public void onSuccess(List<Todo> todos) {
                if (!answered.compareAndSet(false, true)) {
                    return;   // too late, the timeout already moved on
                }
                mainHandler.removeCallbacks(onTimeout);
                if (todos.isEmpty()) {
                    Log.d(TAG, "Firebase is empty -> REST API, then save in Firebase and Room");
                    loadFromNetwork(callback, true);
                } else {
                    Log.d(TAG, "Firebase has " + todos.size() + " todos -> screen + Room");
                    saveToRoom(todos);
                    callback.onSuccess(todos, Source.FIREBASE);
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                if (!answered.compareAndSet(false, true)) {
                    return;
                }
                mainHandler.removeCallbacks(onTimeout);
                Log.w(TAG, "Firebase failed (" + e.getMessage() + ") -> REST API");
                loadFromNetwork(callback, false);
            }
        });
    }

    // ---------- Step 2: REST API ----------

    /** @param saveToFirebase true when Firebase answered but had no data */
    private void loadFromNetwork(LoadCallback callback, boolean saveToFirebase) {
        Log.d(TAG, "step 2: asking the REST API");

        // enqueue(): the request runs on OkHttp's threads, the callbacks come back on the main thread
        api.getTodos().enqueue(new Callback<List<Todo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Todo>> call,
                                   @NonNull Response<List<Todo>> response) {
                // onResponse is also called for 404 / 500: always check isSuccessful()
                if (response.isSuccessful() && response.body() != null) {
                    List<Todo> todos = response.body();
                    Log.d(TAG, "REST API returned " + todos.size() + " todos -> screen + Room"
                            + (saveToFirebase ? " + Firebase" : ""));
                    if (saveToFirebase && firebase != null) {
                        firebase.saveAll(todos);
                    }
                    saveToRoom(todos);
                    callback.onSuccess(todos, Source.NETWORK);
                } else {
                    Log.w(TAG, "REST API answered HTTP " + response.code() + " -> Room");
                    loadFromRoom(callback, R.string.error_server, response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Todo>> call, @NonNull Throwable t) {
                Log.w(TAG, "REST API failed (" + t + ") -> Room");
                if (t instanceof SocketTimeoutException) {
                    loadFromRoom(callback, R.string.error_timeout);
                } else if (t instanceof IOException) {
                    // no connection, DNS failure, connection lost
                    loadFromRoom(callback, R.string.error_no_connection);
                } else {
                    // anything else: usually the JSON does not match the model
                    loadFromRoom(callback, R.string.error_unexpected);
                }
            }
        });
    }

    // ---------- Step 3: Room ----------

    private void saveToRoom(List<Todo> todos) {
        dbExecutor.execute(() -> {
            dao.replaceAll(todos);   // background thread
            Log.d(TAG, "Room now holds " + todos.size() + " todos");
        });
    }

    private void saveCompletedInRoom(int id, boolean completed) {
        dbExecutor.execute(() -> dao.setCompleted(id, completed));   // background thread
    }

    /**
     * Nothing else worked: read the saved copy on the background thread.
     * Empty database (e.g. first start without Internet) -> report the error instead.
     */
    private void loadFromRoom(LoadCallback callback, int errorRes, Object... errorArgs) {
        dbExecutor.execute(() -> {
            List<Todo> saved = dao.getAll();   // background thread
            mainHandler.post(() -> {
                if (saved.isEmpty()) {
                    Log.w(TAG, "step 3: Room is empty -> error");
                    callback.onError(errorRes, errorArgs);
                } else {
                    Log.d(TAG, "step 3: showing " + saved.size() + " todos from Room");
                    callback.onSuccess(saved, Source.ROOM);
                }
            });
        });
    }
}
