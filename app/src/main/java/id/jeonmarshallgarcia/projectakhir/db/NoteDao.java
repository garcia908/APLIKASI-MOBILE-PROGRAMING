package id.jeonmarshallgarcia.projectakhir.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import id.jeonmarshallgarcia.projectakhir.model.Note;
import java.util.List;

@Dao
public interface NoteDao {
    @Insert
    void insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    LiveData<List<Note>> getAll();

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    LiveData<List<Note>> search(String query);
}