package id.jeonmarshallgarcia.projectakhir;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import id.jeonmarshallgarcia.projectakhir.model.Note;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class FragmentNotes extends Fragment implements NoteAdapter.OnTtsClick {

    private NoteAdapter adapter;
    private AppDatabase db;
    public static final int REQ_OCR = 701;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_notes, container, false);
        db = AppDatabase.getInstance(requireContext());

        RecyclerView rv = root.findViewById(R.id.rvNotes);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Fix delete crash: wajib pakai background thread untuk operasi Room
        adapter = new NoteAdapter(new ArrayList<>(), this, note -> {
            new Thread(() -> db.noteDao().delete(note)).start();
        });
        rv.setAdapter(adapter);

        db.noteDao().getAll().observe(getViewLifecycleOwner(), notes -> adapter.setData(notes));

        EditText etSearch = root.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    db.noteDao().getAll().observe(getViewLifecycleOwner(), notes -> adapter.setData(notes));
                } else {
                    db.noteDao().search(query).observe(getViewLifecycleOwner(), notes -> adapter.setData(notes));
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fabOcr = root.findViewById(R.id.fabCameraOcr);
        fabOcr.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), OcrActivity.class);
            startActivityForResult(intent, REQ_OCR);
        });

        FloatingActionButton fabAdd = root.findViewById(R.id.fabAddNote);
        fabAdd.setOnClickListener(v -> showAddNoteDialog(null));

        return root;
    }

    public void showAddNoteDialog(String prefillContent) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Tambah Catatan");
        View view = getLayoutInflater().inflate(R.layout.dialog_add_note, null);
        EditText etTitle = view.findViewById(R.id.etDialogTitle);
        EditText etContent = view.findViewById(R.id.etDialogContent);
        if (prefillContent != null) etContent.setText(prefillContent);
        builder.setView(view);
        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();
            if (title.isEmpty()) title = "Tanpa Judul";
            Note note = new Note(title, content, System.currentTimeMillis());
            new Thread(() -> db.noteDao().insert(note)).start();
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    public void onVoiceResult(String spokenText) {
        showAddNoteDialog(spokenText);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OCR && resultCode == android.app.Activity.RESULT_OK && data != null) {
            String scannedText = data.getStringExtra("scanned_text");
            if (scannedText != null) showAddNoteDialog(scannedText);
        }
    }

    @Override
    public void onTtsClick(String text) {
        MainActivity activity = (MainActivity) requireActivity();
        activity.speakText(text);
    }
}