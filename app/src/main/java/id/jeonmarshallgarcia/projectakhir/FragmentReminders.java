package id.jeonmarshallgarcia.projectakhir;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.jeonmarshallgarcia.projectakhir.db.AppDatabase;
import id.jeonmarshallgarcia.projectakhir.model.Reminder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Calendar;

public class FragmentReminders extends Fragment {

    private ReminderAdapter adapter;
    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_reminders, container, false);
        db = AppDatabase.getInstance(requireContext());

        RecyclerView rv = root.findViewById(R.id.rvReminders);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new ReminderAdapter(new ArrayList<>(),
                (reminder, isActive) -> {
                    reminder.isActive = isActive;
                    new Thread(() -> db.reminderDao().update(reminder)).start();
                    if (isActive) {
                        ReminderScheduler.schedule(requireContext(), reminder.id, reminder.taskName, reminder.timeInMillis);
                    } else {
                        ReminderScheduler.cancel(requireContext(), reminder.id);
                    }
                },
                reminder -> {
                    // Fix delete crash: cancel alarm dulu, lalu hapus di background thread
                    ReminderScheduler.cancel(requireContext(), reminder.id);
                    new Thread(() -> db.reminderDao().delete(reminder)).start();
                }
        );
        rv.setAdapter(adapter);

        db.reminderDao().getAll().observe(getViewLifecycleOwner(), reminders -> adapter.setData(reminders));

        FloatingActionButton fabAdd = root.findViewById(R.id.fabAddReminder);
        fabAdd.setOnClickListener(v -> showAddReminderDialog());

        return root;
    }

    private void showAddReminderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Tambah Pengingat");
        View view = getLayoutInflater().inflate(R.layout.dialog_add_reminder, null);
        EditText etTaskName = view.findViewById(R.id.etReminderTaskName);
        builder.setView(view);
        builder.setPositiveButton("Pilih Tanggal", (dialog, which) -> {
            String taskNameInput = etTaskName.getText().toString().trim();
            String taskName = taskNameInput.isEmpty() ? "Pengingat Tanpa Nama" : taskNameInput;
            showDateTimePicker(taskName);
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // Dipanggil dari MainActivity saat mic ditekan di menu Pengingat
    public void onVoiceResult(String spokenText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Tambah Pengingat dari Suara");
        View view = getLayoutInflater().inflate(R.layout.dialog_add_reminder, null);
        EditText etTaskName = view.findViewById(R.id.etReminderTaskName);
        etTaskName.setText(spokenText);
        builder.setView(view);
        builder.setPositiveButton("Pilih Tanggal", (dialog, which) -> {
            String taskNameInput = etTaskName.getText().toString().trim();
            String taskName = taskNameInput.isEmpty() ? "Pengingat Tanpa Nama" : taskNameInput;
            showDateTimePicker(taskName);
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void showDateTimePicker(String taskName) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = new DatePickerDialog(requireContext(),
                (dateView, year, month, dayOfMonth) -> {
                    TimePickerDialog tpd = new TimePickerDialog(requireContext(),
                            (timeView, hour, minute) -> {
                                Calendar c = Calendar.getInstance();
                                c.set(year, month, dayOfMonth, hour, minute, 0);
                                c.set(Calendar.MILLISECOND, 0);
                                Reminder reminder = new Reminder(taskName, c.getTimeInMillis(), true);
                                // Pakai applicationContext supaya aman di background thread
                                Context ctx = requireContext().getApplicationContext();
                                new Thread(() -> {
                                    long newId = db.reminderDao().insert(reminder);
                                    reminder.id = (int) newId;
                                    ReminderScheduler.schedule(ctx, reminder.id, reminder.taskName, reminder.timeInMillis);
                                }).start();
                            },
                            now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true);
                    tpd.show();
                },
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));

        // Batasi pilihan tanggal minimum hari ini
        dpd.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dpd.show();
    }
}