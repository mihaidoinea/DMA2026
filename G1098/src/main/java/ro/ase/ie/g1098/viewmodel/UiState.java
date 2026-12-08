package ro.ase.ie.g1098.viewmodel;

import androidx.annotation.Nullable;

import java.util.List;

import ro.ase.ie.g1098.model.Movie;

/**
 * Everything the screen needs to draw itself, in one object.
 * The ViewModel creates a new UiState for every change; the Activity only reads it.
 * The list is never changed after the UiState is created.
 */
public final class UiState {

    /** The movies to show. They stay on screen while loading and after an error. */
    public final List<Movie> movies;

    /** True while a download is running (the swipe-refresh spinner). */
    public final boolean loading;

    /** Text of the last download error, or null when there is none. */
    @Nullable
    public final String error;

    /** A one-time message for a Toast, or null. The Activity asks the ViewModel to clear it. */
    @Nullable
    public final String message;

    public UiState(List<Movie> movies, boolean loading, @Nullable String error, @Nullable String message) {
        this.movies = movies;
        this.loading = loading;
        this.error = error;
        this.message = message;
    }
}
