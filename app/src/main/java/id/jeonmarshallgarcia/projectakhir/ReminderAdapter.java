package id.jeonmarshallgarcia.projectakhir;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import id.jeonmarshallgarcia.projectakhir.model.Reminder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ViewHolder> {

    public interface OnToggle { void onToggle(Reminder reminder, boolean isActive); }
    public interface OnDelete { void onDelete(Reminder reminder); }

    private List<Reminder> reminders;
    private final OnToggle toggleListener;
    private final OnDelete deleteListener;

    public ReminderAdapter(List<Reminder> reminders, OnToggle toggleListener, OnDelete deleteListener) {
        this.reminders = reminders;
        this.toggleListener = toggleListener;
        this.deleteListener = deleteListener;
    }

    public void setData(List<Reminder> newData) {
        this.reminders = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reminder reminder = reminders.get(position);
        holder.tvTaskName.setText(reminder.taskName);
        String time = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(reminder.timeInMillis);
        holder.tvTime.setText(time);
        holder.tvStatus.setText("Audio + Getar + Visual aktif");
        holder.switchActive.setOnCheckedChangeListener(null);
        holder.switchActive.setChecked(reminder.isActive);
        holder.switchActive.setOnCheckedChangeListener((buttonView, isChecked) -> toggleListener.onToggle(reminder, isChecked));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(reminder));
    }

    @Override
    public int getItemCount() {
        return reminders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvTime, tvStatus;
        SwitchMaterial switchActive;
        ImageButton btnDelete;
        ViewHolder(View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tvReminderTask);
            tvTime = itemView.findViewById(R.id.tvReminderTime);
            tvStatus = itemView.findViewById(R.id.tvReminderStatus);
            switchActive = itemView.findViewById(R.id.switchReminderActive);
            btnDelete = itemView.findViewById(R.id.btnReminderDelete);
        }
    }
}