package id.jeonmarshallgarcia.projectakhir;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FragmentSettings extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);

        RadioGroup rgDisplayMode = root.findViewById(R.id.rgDisplayMode);
        RadioButton rbNormal = root.findViewById(R.id.rbNormal);
        RadioButton rbColorBlind = root.findViewById(R.id.rbColorBlind);
        RadioButton rbHighContrast = root.findViewById(R.id.rbHighContrast);

        int currentMode = ThemePrefs.getMode(requireContext());
        if (currentMode == ThemePrefs.MODE_COLOR_BLIND) {
            rbColorBlind.setChecked(true);
        } else if (currentMode == ThemePrefs.MODE_HIGH_CONTRAST) {
            rbHighContrast.setChecked(true);
        } else {
            rbNormal.setChecked(true);
        }

        rgDisplayMode.setOnCheckedChangeListener((group, checkedId) -> {
            int mode;
            if (checkedId == rbColorBlind.getId()) {
                mode = ThemePrefs.MODE_COLOR_BLIND;
            } else if (checkedId == rbHighContrast.getId()) {
                mode = ThemePrefs.MODE_HIGH_CONTRAST;
            } else {
                mode = ThemePrefs.MODE_STANDARD;
            }
            ((MainActivity) requireActivity()).applyTheme(mode);
        });

        return root;
    }
}