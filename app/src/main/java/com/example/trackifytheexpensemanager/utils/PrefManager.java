package com.example.trackifytheexpensemanager.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * PrefManager - SharedPreferences Manager for App Settings
 * 
 * Handles:
 * - First time launch detection
 * - User preferences
 * - App settings
 * 
 * @author Trackify Team
 */
public class PrefManager {

    private static final String PREF_NAME = "trackify_prefs";
    private static final String KEY_FIRST_TIME_LAUNCH = "is_first_time_launch";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public PrefManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Check if this is the first time the app is launched
     */
    public boolean isFirstTimeLaunch() {
        return pref.getBoolean(KEY_FIRST_TIME_LAUNCH, true);
    }

    /**
     * Set first time launch flag
     */
    public void setFirstTimeLaunch(boolean isFirstTime) {
        editor.putBoolean(KEY_FIRST_TIME_LAUNCH, isFirstTime);
        editor.commit();
    }
}
