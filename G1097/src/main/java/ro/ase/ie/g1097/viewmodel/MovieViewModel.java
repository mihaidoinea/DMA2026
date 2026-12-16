package ro.ase.ie.g1097.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import ro.ase.ie.g1097.data.MovieRepository;
import ro.ase.ie.g1097.model.Movie;

/**
 * Keeps the list of movies and the state of the screen. The system keeps it alive when the
 * screen rotates, so the list is not lost and the download is not started again.
 * Every change creates a NEW list and a new UiState: the Activity never changes the list itself.
 * <p>
 * The movies are saved in a Room database (see MovieRepository). Every change is shown at once,
 * then saved; when the database answers, the screen shows the list exactly as it was saved.
 * <p>
 * AndroidViewModel instead of ViewModel: the database needs a Context. getApplication() is safe to
 * keep here, unlike an Activity, which is destroyed on every rotation.
 */
public class MovieViewModel extends AndroidViewModel {

    private final MovieRepository repository;

    // Private and writable here, public and read-only in getState()
    private final MutableLiveData<UiState> state = new MutableLiveData<>();

    /** Used after every database read or write: shows the saved list. */
    private final MovieRepository.Callback<List<Movie>> showSavedList =
            new MovieRepository.Callback<List<Movie>>() {
                @Override
                public void onSuccess(List<Movie> savedMovies) {
                    publish(savedMovies);
                }

                @Override
                public void onError(String message) {
                    // The change was refused: show why, and go back to what is really saved
                    showMessage(message);
                    repository.loadMovies(showSavedList);
                }
            };

    public MovieViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);
        state.setValue(new UiState(new ArrayList<>(), false, null, null));
        repository.loadMovies(showSavedList);   // what was saved last time: works without Internet
        loadRemoteMovies();                     // first download; rotating the screen does not repeat it
    }

    public LiveData<UiState> getState() {
        return state;
    }

    // ---------- Download ----------

    /** Also used by the swipe refresh and by the Retry button. */
    public void loadRemoteMovies() {
        UiState now = state.getValue();
        if (now.loading) {
            return;   // already downloading
        }
        state.setValue(new UiState(now.movies, true, null, null));

        repository.loadRemoteMovies(new MovieRepository.Callback<Integer>() {
            @Override
            public void onSuccess(Integer added) {
                // The new movies are in the database now: read the whole list again
                repository.loadMovies(new MovieRepository.Callback<List<Movie>>() {
                    @Override
                    public void onSuccess(List<Movie> savedMovies) {
                        String message = added == 0
                                ? "No new movies on the server"
                                : added + " movies downloaded";
                        state.setValue(new UiState(savedMovies, false, null, message));
                    }

                    @Override
                    public void onError(String message) {
                        state.setValue(new UiState(state.getValue().movies, false, null, message));
                    }
                });
            }

            @Override
            public void onError(String message) {
                // No Internet: the saved movies stay on screen, with the error and Retry
                state.setValue(new UiState(state.getValue().movies, false, message, null));
            }
        });
    }

    // ---------- Changes made by the user ----------

    public void addMovie(Movie movie) {
        List<Movie> movies = copyOfMovies();
        movies.add(movie);
        publish(movies);                                 // shown at once...
        repository.addMovie(movie, showSavedList);       // ...then saved
    }

    public void updateMovie(int position, Movie movie) {
        List<Movie> movies = copyOfMovies();
        // The form builds a new Movie: give it the id of the row it replaces
        movie.setId(movies.get(position).getId());
        movies.set(position, movie);
        publish(movies);
        repository.updateMovie(movie, showSavedList);
    }

    /** @return the removed movie, so the screen can offer Undo */
    public Movie deleteMovie(int position) {
        List<Movie> movies = copyOfMovies();
        Movie removed = movies.remove(position);
        publish(movies);
        repository.deleteMovie(removed, showSavedList);
        return removed;
    }

    /** Undo of a delete. @return the position where the movie was put back */
    public int restoreMovie(int position, Movie movie) {
        List<Movie> movies = copyOfMovies();
        int restoreAt = Math.min(position, movies.size());   // the list may have shrunk meanwhile
        movies.add(restoreAt, movie);
        publish(movies);
        repository.restoreMovie(movie, showSavedList);   // same id → same place after saving
        return restoreAt;
    }

    public Movie getMovie(int position) {
        return state.getValue().movies.get(position);
    }

    /** The Toast was shown: remove the message so it is not shown again. */
    public void messageShown() {
        UiState now = state.getValue();
        state.setValue(new UiState(now.movies, now.loading, now.error, null));
    }

    // ---------- helpers ----------

    private List<Movie> copyOfMovies() {
        return new ArrayList<>(state.getValue().movies);
    }

    private void publish(List<Movie> movies) {
        UiState now = state.getValue();
        state.setValue(new UiState(movies, now.loading, now.error, now.message));
    }

    private void showMessage(String message) {
        UiState now = state.getValue();
        state.setValue(new UiState(now.movies, now.loading, now.error, message));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.shutdown();   // the screen is gone for good: stop a running download
    }
}
