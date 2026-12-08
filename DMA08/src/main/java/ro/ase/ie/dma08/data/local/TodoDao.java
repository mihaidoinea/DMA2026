package ro.ase.ie.dma08.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

import ro.ase.ie.dma08.model.Todo;

/**
 * DAO = Data Access Object: the SQL operations on the "todos" table.
 * Room generates the implementation (TodoDao_Impl) at build time and checks the SQL then,
 * so a typo in a table or column name is a compile error, not a crash.
 * <p>
 * These methods block, so they must NOT be called on the main thread
 * (Room throws IllegalStateException if you try).
 */
@Dao
public abstract class TodoDao {

    @Query("SELECT * FROM todos ORDER BY id")
    public abstract List<Todo> getAll();

    // REPLACE: a todo with an id that already exists overwrites the old row
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insertAll(List<Todo> todos);

    // Changes one column of one row (the checkbox)
    @Query("UPDATE todos SET completed = :completed WHERE id = :id")
    public abstract void setCompleted(int id, boolean completed);

    @Query("DELETE FROM todos")
    public abstract void deleteAll();

    /**
     * Makes the table an exact copy of the server list.
     * {@code @Transaction}: both statements succeed or neither does, so a crash in the middle
     * never leaves an empty table behind.
     */
    @Transaction
    public void replaceAll(List<Todo> todos) {
        deleteAll();
        insertAll(todos);
    }
}
