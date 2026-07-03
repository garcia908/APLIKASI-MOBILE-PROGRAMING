package id.jeonmarshallgarcia.projectakhir;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.jeonmarshallgarcia.projectakhir.db.AppDatabase;
import id.jeonmarshallgarcia.projectakhir.model.Note;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final int REQ_STT_GLOBAL = 501;
    public static final int REQ_PERMISSIONS = 502;

    private TextToSpeech tts;
    public TextToSpeech getTts() { return tts; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(ThemePrefs.getThemeRes(this));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("id", "ID"));
            }
        });

        requestPermissionsIfNeeded();

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            if (item.getItemId() == R.id.menu_catatan) {
                fragment = new FragmentNotes();
            } else if (item.getItemId() == R.id.menu_pengingat) {
                fragment = new FragmentReminders();
            } else {
                fragment = new FragmentSettings();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        });
        nav.setSelectedItemId(R.id.menu_catatan);

        // FAB mic kiri bawah — input suara, cerdas sesuai menu aktif
        FloatingActionButton fabVoice = findViewById(R.id.fabGlobalVoice);
        fabVoice.setOnClickListener(v -> startGlobalVoiceCommand());

        // FAB speaker kanan atas — baca layar, ada di semua menu
        FloatingActionButton fabTts = findViewById(R.id.fabGlobalTts);
        fabTts.setOnClickListener(v -> readCurrentScreen());
    }

    private void requestPermissionsIfNeeded() {
        ArrayList<String> perms = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            perms.add(Manifest.permission.RECORD_AUDIO);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
            perms.add(Manifest.permission.CAMERA);
        if (!perms.isEmpty()) {
            ActivityCompat.requestPermissions(this, perms.toArray(new String[0]), REQ_PERMISSIONS);
        }
    }

    private void startGlobalVoiceCommand() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Ucapkan perintah Anda");
        try {
            startActivityForResult(intent, REQ_STT_GLOBAL);
        } catch (Exception e) {
            Toast.makeText(this, "Speech-to-Text tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show();
        }
    }

    // Baca isi layar sesuai menu yang aktif
    private void readCurrentScreen() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        String text;
        if (current instanceof FragmentNotes) {
            text = "Anda berada di menu Catatan. Tekan ikon speaker pada setiap catatan untuk mendengarkan isinya. Tekan tombol tambah di kanan bawah untuk catatan baru. Tekan ikon kamera untuk pindai teks dari gambar.";
        } else if (current instanceof FragmentReminders) {
            text = "Anda berada di menu Pengingat. Tekan tombol tambah di kanan bawah untuk membuat pengingat baru dengan tanggal dan jam. Gunakan saklar untuk mengaktifkan atau menonaktifkan pengingat. Tekan ikon tempat sampah untuk menghapus.";
        } else {
            int mode = ThemePrefs.getMode(this);
            String modeText = mode == ThemePrefs.MODE_HIGH_CONTRAST ? "Mode Kontras Tinggi untuk penglihatan lemah" :
                    mode == ThemePrefs.MODE_COLOR_BLIND ? "Mode Buta Warna dengan palet warna aman" :
                            "Mode Normal";
            text = "Menu Pengaturan Aksesibilitas. Mode tampilan saat ini adalah " + modeText + ". Pilih salah satu dari tiga pilihan yang tersedia.";
        }
        speakText(text);
    }

    public void speakText(String text) {
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "global_tts");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_STT_GLOBAL && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String spokenText = results.get(0);
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                if (current instanceof FragmentReminders) {
                    // Di menu Pengingat → buka dialog tambah pengingat dengan nama tugas dari suara
                    ((FragmentReminders) current).onVoiceResult(spokenText);
                } else if (current instanceof FragmentSettings) {
                    // Di menu Pengaturan → TTS kasih tau cara pakai pengaturan, jangan simpan catatan
                    speakText("Di menu pengaturan, silakan pilih mode tampilan menggunakan tombol pilihan yang tersedia. Anda mengucapkan: " + spokenText);
                } else {
                    // Di menu Catatan atau lainnya → simpan sebagai catatan suara
                    saveQuickVoiceNote(spokenText);
                }
            }
        }
    }

    private void saveQuickVoiceNote(String text) {
        Note note = new Note("Catatan Suara", text, System.currentTimeMillis());
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        new Thread(() -> db.noteDao().insert(note)).start();
        runOnUiThread(() -> {
            Toast.makeText(this, "Catatan suara tersimpan!", Toast.LENGTH_SHORT).show();
            speakText("Catatan suara berhasil disimpan");
        });
    }

    public void applyTheme(int mode) {
        ThemePrefs.setMode(this, mode);
        recreate();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}