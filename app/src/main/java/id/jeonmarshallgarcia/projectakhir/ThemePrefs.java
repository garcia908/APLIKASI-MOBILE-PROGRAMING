package id.jeonmarshallgarcia.projectakhir;

import android.content.Context;
import android.content.SharedPreferences;

public class ThemePrefs {
    private static final String PREF = "theme_pref";
    private static final String KEY_MODE = "display_mode";

    public static final int MODE_STANDARD = 0;
    public static final int MODE_HIGH_CONTRAST = 1;
    public static final int MODE_COLOR_BLIND = 2;

    public static int getMode(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getInt(KEY_MODE, MODE_STANDARD);
    }

    public static void setMode(Context ctx, int mode) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_MODE, mode).apply();
    }

    public static int getThemeRes(Context ctx) {
        int mode = getMode(ctx);
        if (mode == MODE_HIGH_CONTRAST) return R.style.AppTheme_HighContrast;
        if (mode == MODE_COLOR_BLIND) return R.style.AppTheme_ColorBlind;
        return R.style.AppTheme_Standard;
    }
}