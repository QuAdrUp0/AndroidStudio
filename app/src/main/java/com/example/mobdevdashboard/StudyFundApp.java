package com.example.mobdevdashboard;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

/** Applies the saved Light / Dark / System appearance before any screen opens. */
public class StudyFundApp extends Application {

    private static final String PREFS = "settings";
    private static final String KEY_NIGHT_MODE = "night_mode";

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(getNightMode(this));
    }

    /** One of AppCompatDelegate.MODE_NIGHT_NO / _YES / _FOLLOW_SYSTEM; Light until changed. */
    public static int getNightMode(Context context) {
        return context.getSharedPreferences(PREFS, MODE_PRIVATE)
                .getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_NO);
    }

    /** Saves the choice and applies it; open AppCompat screens recreate in the new theme. */
    public static void setNightMode(Context context, int mode) {
        if (mode == AppCompatDelegate.getDefaultNightMode()) return; // no-op avoids a recreate
        context.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(KEY_NIGHT_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
