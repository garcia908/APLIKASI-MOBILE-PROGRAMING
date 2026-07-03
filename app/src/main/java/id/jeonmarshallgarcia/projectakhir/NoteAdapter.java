package id.jeonmarshallgarcia.projectakhir;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import id.jeonmarshallgarcia.projectakhir.model.Note;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    public interface OnTtsClick { void onTtsClick(String text); }
    public interface OnDeleteClick { void onDelete(Note note); }

    private List<Note> notes;
    private final OnTtsClick ttsListener;
    private final OnDeleteClick deleteListener;

    public NoteAdapter(List<Note> notes, OnTtsClick ttsListener, OnDeleteClick deleteListener) {
        this.notes = notes;
        this.ttsListener = ttsListener;
        this.deleteListener = deleteListener;
    }

    public void setData(List<Note> newNotes) {
        this.notes = newNotes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.tvTitle.setText(note.title);
        holder.tvContent.setText(note.content);
        String time = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(note.timestamp);
        holder.tvTime.setText(time);

        holder.btnTts.setOnClickListener(v -> {
            String gabung = note.title + ". " + note.content;
            ttsListener.onTtsClick(gabung);
        });

        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(note));
    }

    @Override
    public int getItemCount() {
        return notes == null ? 0 : notes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvTime;
        ImageButton btnTts, btnDelete;
        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvContent = itemView.findViewById(R.id.tvItemContent);
            tvTime = itemView.findViewById(R.id.tvItemTime);
            btnTts = itemView.findViewById(R.id.btnItemTts);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}