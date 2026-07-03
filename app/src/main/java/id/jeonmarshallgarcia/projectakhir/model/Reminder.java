package id.jeonmarshallgarcia.projectakhir.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminders")
public class Reminder {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String taskName;
    public long timeInMillis;
    public boolean isActive;

    public Reminder(String taskName, long timeInMillis, boolean isActive) {
        this.taskName = taskName;
        this.timeInMillis = timeInMillis;
        this.isActive = isActive;
    }
}