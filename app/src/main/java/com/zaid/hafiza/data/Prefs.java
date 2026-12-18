package com.zaid.hafiza.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class Prefs {
    private static final String FILE = "hafiza_prefs";
    private final SharedPreferences sp;

    @Inject
    public Prefs(@ApplicationContext @NonNull Context context) {
        sp = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean autoSave() { return sp.getBoolean("auto_save", true); }
    public void setAutoSave(boolean v) { sp.edit().putBoolean("auto_save", v).apply(); }

    public int minLength() { return sp.getInt("min_length", 3); }
    public void setMinLength(int v) { sp.edit().putInt("min_length", v).apply(); }

    public boolean hideSensitive() { return sp.getBoolean("hide_sensitive", true); }
    public void setHideSensitive(boolean v) { sp.edit().putBoolean("hide_sensitive", v).apply(); }

    public int themeMode() { return sp.getInt("theme_mode", 0); }
    public void setThemeMode(int v) { sp.edit().putInt("theme_mode", v).apply(); }

    public boolean onboardingDone() { return sp.getBoolean("onboarding_done", false); }
    public void setOnboardingDone(boolean v) { sp.edit().putBoolean("onboarding_done", v).apply(); }

    public boolean isExcluded(String pkg) {
        return pkg != null && sp.getBoolean("excluded:" + pkg, false);
    }

    public void setExcluded(String pkg, boolean excluded) {
        if (pkg == null) return;
        sp.edit().putBoolean("excluded:" + pkg, excluded).apply();
    }
}
