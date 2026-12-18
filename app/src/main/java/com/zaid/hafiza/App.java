package com.zaid.hafiza;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.zaid.hafiza.data.Prefs;

import javax.inject.Inject;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class App extends Application {

    @Inject Prefs prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        applyTheme();
    }

    /** 0 = follow the system, 1 = light, 2 = dark. */
    public void applyTheme() {
        int mode = prefs.themeMode();
        AppCompatDelegate.setDefaultNightMode(mode == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                : mode == 2 ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }
}
