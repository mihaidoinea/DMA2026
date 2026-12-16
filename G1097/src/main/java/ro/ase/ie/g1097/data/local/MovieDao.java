package ro.ase.ie.g1097.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import ro.ase.ie.g1097.model.Movie;

/**
 * DAO = Data Access Object: the SQL operations on the "movies" table.
 * Room generates the implementation (MovieDao_Impl) at build time and checks the SQL then,
 * so a typo in a table or column name is a compile error, not a crash.
 * <p>
 * These methods block, so they must NOT be called on the main thread
 * (Room throws IllegalStateException if you try).
 * <p>
 * IGNORE: when a row would break the unique (title, release) index, nothing is written and the
 * method reports it (-1 for an insert, 0 rows for an update) instead of throwing an exception.
 */
@Dao
public abstract class MovieDao {

    // ORDER BY id: the order in which the movies were added, so positions stay stable
    @Query("SELECT * from movies order by id")
    public abstract List<Movie> getAll();

    /** @return the new id, or -1 if a movie with the same title and release date exists */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public abstract long insert(Movie movie);

    /** @return one id per movie, -1 for the ones that were already in the table */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public abstract long[] insertAll(List<Movie> movies);

    /** Finds the row by its id. @return 1 if it was updated, 0 if the change was refused */
    @Update(onConflict = OnConflictStrategy.IGNORE)
    public abstract int update(Movie movie);

    /** Finds the row by its id. @return the number of deleted rows */
    @Delete
    public abstract int delete(Movie movie);
}
