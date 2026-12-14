package ro.ase.ie.g1097.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import ro.ase.ie.g1097.data.MovieRepository;
import ro.ase.ie.g1097.model.Movie;

/**
 * Keeps the list of movies and the state of the screen. The system keeps it alive when the
 * screen rotates, so the list is not lost and the download is not started again.
 * Every change creates a NEW list and a new UiState: the Activity never changes the list itself.
 */
public class MovieViewModel extends ViewModel {

    private final MovieRepository repository = new MovieRepository();

    // Private and writable here, public and read-only in getState()
    private final MutableLiveData<UiState> state = new MutableLiveData<>();

    public MovieViewModel() {
        state.setValue(new UiState(repository.getSampleMovies(), false, null, null));
        loadRemoteMovies();   // first download; rotating the screen does not repeat it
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

        repository.loadRemoteMovies(new MovieRepository.Callback() {
            @Override
            public void onSuccess(List<Movie> remoteMovies) {
                // Callbacks arrive on the main thread, so setValue() is allowed
                int initialSize = state.getValue().movies.size();
                List<Movie> merged = new ArrayList<>(state.getValue().movies);
                for (Movie movie : remoteMovies) {
                    if (!merged.contains(movie)) {   // Movie.equals(): same title and release date
                        merged.add(movie);
                    }
                }
                String message = remoteMovies.isEmpty()
                        ? "No movies on the server"
                        : merged.size() - initialSize + " movies downloaded";
                state.setValue(new UiState(merged, false, null, message));
            }

            @Override
            public void onError(String message) {
                state.setValue(new UiState(state.getValue().movies, false, message, null));
            }
        });
    }

    // ---------- Changes made by the user ----------

    public void addMovie(Movie movie) {
        List<Movie> movies = copyOfMovies();
        movies.add(movie);
        publish(movies);
    }

    public void updateMovie(int position, Movie movie) {
        List<Movie> movies = copyOfMovies();
        movies.set(position, movie);
        publish(movies);
    }

    /** @return the removed movie, so the screen can offer Undo */
    public Movie deleteMovie(int position) {
        List<Movie> movies = copyOfMovies();
        Movie removed = movies.remove(position);
        publish(movies);
        return removed;
    }

    /** Undo of a delete. @return the position where the movie was put back */
    public int restoreMovie(int position, Movie movie) {
        List<Movie> movies = copyOfMovies();
        int restoreAt = Math.min(position, movies.size());   // the list may have shrunk meanwhile
        movies.add(restoreAt, movie);
        publish(movies);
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

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.shutdown();   // the screen is gone for good: stop a running download
    }
}
