package id.jeonmarshallgarcia.projectakhir;

import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AlarmPopupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(ThemePrefs.getThemeRes(this));
        super.onCreate(savedInstanceState);

        // Tampil di lock screen dan nyalakan layar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        setContentView(R.layout.activity_alarm_popup);

        String taskName = getIntent().getStringExtra("taskName");
        if (taskName == null) taskName = "Pengingat";

        TextView tv = findViewById(R.id.tvPopupTask);
        tv.setText("Saatnya: " + taskName);

        Button btnTutup = findViewById(R.id.btnTutupPopup);
        btnTutup.setOnClickListener(v -> dismissAlarm());
    }

    private void dismissAlarm() {
        AlarmReceiver.stopSound();
        try {
            Vibrator vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vib != null) vib.cancel();
        } catch (Exception ignored) {}
        finish();
    }

    @Override
    public void onBackPressed() {
        dismissAlarm();
        super.onBackPressed();
    }
}