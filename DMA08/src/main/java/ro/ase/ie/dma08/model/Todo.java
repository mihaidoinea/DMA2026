package ro.ase.ie.dma08.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

/**
 * Model (POJO) for one item of https://jsonplaceholder.typicode.com/todos
 *
 * <pre>
 * { "userId": 1, "id": 1, "title": "delectus aut autem", "completed": false }
 * </pre>
 *
 * The same class is used twice:
 * <ul>
 *   <li>Gson fills the fields from the JSON (matching names with keys; @SerializedName
 *       is only needed when they differ, it is used here to show the syntax).</li>
 *   <li>Room stores it as one row of the "todos" table (@Entity). Each field is a column.</li>
 * </ul>
 * Room needs an empty constructor plus setters (or public fields) to rebuild objects from rows.
 */
@Entity(tableName = "todos")
public class Todo {

    // The id comes from the server, so Room must NOT generate it (no autoGenerate)
    @PrimaryKey
    private int id;

    @SerializedName("userId")
    @ColumnInfo(name = "user_id")   // column name in SQLite; optional, shown for the syntax
    private int userId;

    @NonNull
    private String title = "";
    private boolean completed;

    public Todo() {
        // Used by Gson and by Room
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    /**
     * @return a NEW todo with a different "completed" value. The old object is left alone, so
     * DiffUtil can compare old and new and see that this row changed.
     */
    public Todo withCompleted(boolean completed) {
        Todo copy = new Todo();
        copy.id = id;
        copy.userId = userId;
        copy.title = title;
        copy.completed = completed;
        return copy;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
