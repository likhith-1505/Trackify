package com.example.trackifytheexpensemanager.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * ProfileManager - Singleton manager for user profile data
 * 
 * Features:
 * - User name management
 * - Profile photo URI storage
 * - Setup completion tracking
 * 
 * @author Trackify Team
 */
public class ProfileManager {

    private static final String PREF_NAME = "user_profile";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_PROFILE_IMAGE_PATH = "profile_image_path";
    private static final String KEY_IS_SETUP_DONE = "is_setup_done";
    
    private static final String DEFAULT_USER_NAME = "User";

    private static ProfileManager instance;
    private final SharedPreferences preferences;

    private ProfileManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized ProfileManager getInstance(Context context) {
        if (instance == null) {
            instance = new ProfileManager(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Save user's name
     * @param name User's display name
     */
    public void saveName(String name) {
        preferences.edit()
            .putString(KEY_USER_NAME, name)
            .apply();
    }

    /**
     * Get user's name
     * @return User's name or default "User"
     */
    public String getName() {
        return preferences.getString(KEY_USER_NAME, DEFAULT_USER_NAME);
    }

    /**
     * Save profile image URI path
     * @param uriString URI string of the profile image
     */
    public void saveProfileImage(String uriString) {
        preferences.edit()
            .putString(KEY_PROFILE_IMAGE_PATH, uriString)
            .apply();
    }

    /**
     * Get profile image URI path
     * @return URI string or null if no image set
     */
    public String getProfileImage() {
        return preferences.getString(KEY_PROFILE_IMAGE_PATH, null);
    }

    /**
     * Check if initial profile setup is complete
     * @return true if setup done, false otherwise
     */
    public boolean isSetupDone() {
        return preferences.getBoolean(KEY_IS_SETUP_DONE, false);
    }

    /**
     * Mark profile setup as complete/incomplete
     * @param done Setup completion status
     */
    public void setSetupDone(boolean done) {
        preferences.edit()
            .putBoolean(KEY_IS_SETUP_DONE, done)
            .apply();
    }

    /**
     * Clear all profile data (useful for logout/reset)
     */
    public void clearProfile() {
        preferences.edit()
            .clear()
            .apply();
    }

    /**
     * Check if user has a custom profile image
     * @return true if image is set, false otherwise
     */
    public boolean hasProfileImage() {
        return getProfileImage() != null;
    }
}
