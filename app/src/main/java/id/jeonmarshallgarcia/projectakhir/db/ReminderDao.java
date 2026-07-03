package id.jeonmarshallgarcia.projectakhir.db;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import id.jeonmarshallgarcia.projectakhir.model.Reminder;
import java.util.List;

@Dao
public interface ReminderDao {
    @Insert
    long insert(Reminder reminder);

    @Update
    void update(Reminder reminder);

    @Delete
    void delete(Reminder reminder);

    @Query("SELECT * FROM reminders ORDER BY timeInMillis ASC")
    LiveData<List<Reminder>> getAll();
}