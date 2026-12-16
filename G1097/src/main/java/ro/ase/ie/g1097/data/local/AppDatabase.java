package ro.ase.ie.g1097.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import ro.ase.ie.g1097.model.Movie;

/**
 * The SQLite database of the app (file "movies.db" in the app's private storage).
 * <p>
 * entities: one table per class. version: increase it whenever a table changes.
 * Unlike a pure cache, this table holds the user's own movies, so a future change of the table
 * needs a Migration (addMigrations(...)) to keep them, not fallbackToDestructiveMigration.
 * <p>
 * TypeConverters: how to store the field types SQLite doesn't know (Date).
 */
@Database(entities = {Movie.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "movies.db";

    // Opening a database is expensive: one instance for the whole app
    private static volatile AppDatabase instance;

    public abstract MovieDao movieDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    // Application context: the database must not keep an Activity alive
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, DB_NAME)
                            .build();
                }
            }
        }
        return instance;
    }
}
