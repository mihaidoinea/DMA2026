package ro.ase.ie.g1098.data;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import ro.ase.ie.g1098.model.Movie;
import ro.ase.ie.g1098.network.NetworkService;

/**
 * The only class the ViewModel asks for movies. It knows where they come from:
 * the sample movies in the app and the JSON file on the server (through NetworkService).
 * The ViewModel does not know what a thread, a URL or a JSON is.
 */
public class MovieRepository {

    /** Exactly one method is called, always on the main thread. */
    public interface Callback {
        void onSuccess(List<Movie> movies);

        void onError(String message);
    }

    private final NetworkService networkService = new NetworkService();

    /** The movies the app starts with, before anything is downloaded. */
    public List<Movie> getSampleMovies() {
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

    /** Downloads the movies from the server. */
    public void loadRemoteMovies(Callback callback) {
        networkService.loadMovies(new NetworkService.MoviesCallback() {
            @Override
            public void onSuccess(List<Movie> movies) {
                callback.onSuccess(movies);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /** Stops a running download. */
    public void shutdown() {
        networkService.shutdown();
    }
}
