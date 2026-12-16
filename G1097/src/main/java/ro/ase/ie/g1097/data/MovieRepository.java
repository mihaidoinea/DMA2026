package ro.ase.ie.g1097.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ro.ase.ie.g1097.data.local.AppDatabase;
import ro.ase.ie.g1097.data.local.MovieDao;
import ro.ase.ie.g1097.model.Movie;
import ro.ase.ie.g1097.network.NetworkService;

/**
 * The only class the ViewModel asks for movies. It knows where they come from:
 * <ul>
 *   <li>the Room database: the list the app shows, also without Internet;</li>
 *   <li>the JSON file on the server (through NetworkService): new movies are added to the database;</li>
 *   <li>the sample movies: put in the database once, on the first run.</li>
 * </ul>
 * The ViewModel does not know what a thread, a URL, a JSON or a SQL query is.
 */
public class MovieRepository {

    /** Result of any request. Exactly one method is called, always on the main thread. */
    public interface Callback<T> {
        void onSuccess(T result);

        void onError(String message);
    }

    private static final String DUPLICATE =
            "A movie with this title and release date is already in the list";

    // Remembers that the samples were inserted, so deleting every movie doesn't bring them back
    private static final String PREFS = "movie_repository";
    private static final String SAMPLES_ADDED = "samples_added";

    private final NetworkService networkService = new NetworkService();
    private final MovieDao dao;
    private final SharedPreferences prefs;

    // Room must not run on the main thread: one background thread for all database work.
    // A single thread also runs the writes in the order they were requested.
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    // Posts database results back to the main thread
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public MovieRepository(Context context) {
        dao = AppDatabase.getInstance(context).movieDao();
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- Reading ----------

    /** The movies saved in the database (the samples are added on the first run). */
    public void loadMovies(Callback<List<Movie>> callback) {
        runInBackground(() -> {
            if (!prefs.getBoolean(SAMPLES_ADDED, false)) {
                dao.insertAll(getSampleMovies());
                prefs.edit().putBoolean(SAMPLES_ADDED, true).apply();
            }
            postList(callback);
        });
    }

    /**
     * Downloads the movies from the server and saves the new ones in the database.
     * Movies already saved (same title and release date) are kept as they are,
     * so the user's edits are not overwritten.
     *
     * @param callback receives how many movies were added; onError if the download failed
     *                 (the saved movies are still there)
     */
    public void loadRemoteMovies(Callback<Integer> callback) {
        networkService.loadMovies(new NetworkService.MoviesCallback() {
            @Override
            public void onSuccess(List<Movie> movies) {
                runInBackground(() -> {
                    int added = 0;
                    for (long id : dao.insertAll(movies)) {
                        if (id != -1) {   // -1 = already in the table
                            added++;
                        }
                    }
                    int result = added;
                    mainHandler.post(() -> callback.onSuccess(result));
                });
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    // ---------- Writing ----------
    // Each method answers with the whole list as it is now in the database,
    // so the screen always shows what is really saved.

    /** The movie must be new (id 0): SQLite chooses its id. */
    public void addMovie(Movie movie, Callback<List<Movie>> callback) {
        runInBackground(() -> {
            if (dao.insert(movie) == -1) {
                postError(callback, DUPLICATE);
            } else {
                postList(callback);
            }
        });
    }

    /** The movie must have the id of the row to change. */
    public void updateMovie(Movie movie, Callback<List<Movie>> callback) {
        runInBackground(() -> {
            if (dao.update(movie) == 0) {
                postError(callback, DUPLICATE);
            } else {
                postList(callback);
            }
        });
    }

    public void deleteMovie(Movie movie, Callback<List<Movie>> callback) {
        runInBackground(() -> {
            dao.delete(movie);
            postList(callback);
        });
    }

    /** Undo of a delete: inserts the movie with its old id, so it goes back to the same place. */
    public void restoreMovie(Movie movie, Callback<List<Movie>> callback) {
        runInBackground(() -> {
            if (dao.insert(movie) == -1) {   // e.g. the same movie was added again meanwhile
                postError(callback, DUPLICATE);
            } else {
                postList(callback);
            }
        });
    }

    /** Stops a running download. Database writes already requested are still finished. */
    public void shutdown() {
        networkService.shutdown();
        dbExecutor.shutdown();   // not shutdownNow(): a delete just before closing must be saved
    }

    // ---------- helpers ----------

    /**
     * After shutdown() a late callback may still ask for database work (e.g. a download that
     * finished while the screen was closing): it is ignored instead of crashing the app.
     */
    private void runInBackground(Runnable task) {
        if (!dbExecutor.isShutdown()) {
            dbExecutor.execute(task);
        }
    }

    // The next helpers run on the background thread

    private void postList(Callback<List<Movie>> callback) {
        List<Movie> movies = dao.getAll();
        mainHandler.post(() -> callback.onSuccess(movies));
    }

    private void postError(Callback<?> callback, String message) {
        mainHandler.post(() -> callback.onError(message));
    }

    /** The movies the app starts with, before anything is downloaded. */
    private static List<Movie> getSampleMovies() {
        List<Movie> movies = new ArrayList<>();
        movies.add(new Movie(
                "Inception",
                new GregorianCalendar(2010, Calendar.JULY, 16).getTime(),
                "Sci-Fi",
                160000000,
                148,
                4.5f,
                true,
                "PG-13",
                false,
                "https://cdng.europosters.eu/pod_public/1300/263129.jpg"));

        movies.add(new Movie(
                "Toy Story",
                new GregorianCalendar(1995, Calendar.NOVEMBER, 22).getTime(),
                "Animation",
                30000000,
                81,
                4f,
                true,
                "G",
                false,
                "https://cdn.posteritati.com/posters/000/000/057/815/toy-story-4-md-web.jpg"));

        movies.add(new Movie(
                "The Matrix",
                new GregorianCalendar(1999, Calendar.MARCH, 31).getTime(),
                "Action",
                63000000,
                136,
                0f,          // not watched yet → not rated
                false,
                "R",
                true,
                "https://render.fineartamerica.com/images/rendered/default/poster/6/8/break/images/artworkimages/medium/3/the-matrix-bo-kev.jpg"));
        return movies;
    }
}
