package ro.ase.ie.dma08.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ro.ase.ie.dma08.model.Todo;

/**
 * The SQLite database of the app (file "todos.db" in the app's private storage).
 * <p>
 * entities: one table per class. version: increase it whenever a table changes
 * (here the old cache is simply dropped, see fallbackToDestructiveMigration).
 */
@Database(entities = {Todo.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "todos.db";

    // Opening a database is expensive: one instance for the whole app
    private static volatile AppDatabase instance;

    public abstract TodoDao todoDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    // Application context: the database must not keep an Activity alive
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, DB_NAME)
                            // The table is only a cache of the server data, so losing it on a
                            // schema change is fine: the next download fills it again
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return instance;
    }
}
