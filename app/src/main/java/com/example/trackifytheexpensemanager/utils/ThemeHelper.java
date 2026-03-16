package com.example.trackifytheexpensemanager.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;

import com.example.trackifytheexpensemanager.data.model.ThemeSkin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ThemeHelper - Manages theme unlocking and application
 * 
 * Features:
 * - Purchase themes with coins
 * - Save unlocked themes in SharedPreferences
 * - Apply themes dynamically to views
 * - Theme color management
 * 
 * @author Trackify Team
 */
public class ThemeHelper {

    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_UNLOCKED_THEMES = "unlocked_themes";
    private static final String KEY_ACTIVE_THEME = "active_theme";

    private final Context context;
    private final SharedPreferences prefs;

    public ThemeHelper(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Get all available themes
     */
    public List<ThemeSkin> getAllThemes() {
        List<ThemeSkin> themes = new ArrayList<>();
        Set<String> unlockedThemes = getUnlockedThemes();

        // Theme 1: Midnight Blue (Default - Free)
        themes.add(new ThemeSkin(
            "midnight_blue",
            "Midnight Blue",
            "The default elegant dark theme",
            0,
            true, // Always unlocked
            "#1A1A2E",
            "#16213E",
            "#0F0F1E",
            "#1F1F2F",
            "#F2C94C"
        ));

        // Theme 2: Cyberpunk (500 coins)
        themes.add(new ThemeSkin(
            "cyberpunk",
            "Neon Purple",
            "Futuristic cyberpunk vibes",
            500,
            unlockedThemes.contains("cyberpunk"),
            "#2D1B69",
            "#3D2C8D",
            "#1A0D40",
            "#2A1F5E",
            "#9D4EDD"
        ));

        // Theme 3: Royal (1000 coins)
        themes.add(new ThemeSkin(
            "royal",
            "Gold & Black",
            "Luxurious royal elegance",
            1000,
            unlockedThemes.contains("royal"),
            "#1C1C1C",
            "#2A2A2A",
            "#0D0D0D",
            "#1F1F1F",
            "#FFD700"
        ));

        // Theme 4: Eco (1500 coins)
        themes.add(new ThemeSkin(
            "eco",
            "Forest Green",
            "Nature-inspired eco theme",
            1500,
            unlockedThemes.contains("eco"),
            "#1B4332",
            "#2D6A4F",
            "#081C15",
            "#1F3A2E",
            "#52B788"
        ));

        return themes;
    }

    /**
     * Get unlocked themes from SharedPreferences
     */
    public Set<String> getUnlockedThemes() {
        return prefs.getStringSet(KEY_UNLOCKED_THEMES, new HashSet<>());
    }

    /**
     * Unlock a theme and save to preferences
     */
    public void unlockTheme(String themeId) {
        Set<String> unlocked = new HashSet<>(getUnlockedThemes());
        unlocked.add(themeId);
        prefs.edit().putStringSet(KEY_UNLOCKED_THEMES, unlocked).apply();
    }

    /**
     * Set active theme
     */
    public void setActiveTheme(String themeId) {
        prefs.edit().putString(KEY_ACTIVE_THEME, themeId).apply();
    }

    /**
     * Get active theme ID
     */
    public String getActiveThemeId() {
        return prefs.getString(KEY_ACTIVE_THEME, "midnight_blue");
    }

    /**
     * Get active theme object
     */
    public ThemeSkin getActiveTheme() {
        String activeId = getActiveThemeId();
        List<ThemeSkin> themes = getAllThemes();
        
        for (ThemeSkin theme : themes) {
            if (theme.getId().equals(activeId)) {
                return theme;
            }
        }
        
        return themes.get(0); // Return default if not found
    }

    /**
     * Apply theme to a view
     */
    public void applyTheme(View root) {
        ThemeSkin theme = getActiveTheme();
        
        try {
            // Apply background color
            root.setBackgroundColor(Color.parseColor(theme.getBackgroundColor()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Apply theme colors to MainActivity or fragments
     */
    public void applyThemeColors(View root, View surface, View accent) {
        ThemeSkin theme = getActiveTheme();
        
        try {
            if (root != null) {
                root.setBackgroundColor(Color.parseColor(theme.getBackgroundColor()));
            }
            
            if (surface != null) {
                surface.setBackgroundColor(Color.parseColor(theme.getSurfaceColor()));
            }
            
            if (accent != null) {
                accent.setBackgroundColor(Color.parseColor(theme.getAccentColor()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Get theme color as int
     */
    public int getThemeColor(String colorType) {
        ThemeSkin theme = getActiveTheme();
        
        try {
            switch (colorType) {
                case "primary":
                    return Color.parseColor(theme.getPrimaryColor());
                case "secondary":
                    return Color.parseColor(theme.getSecondaryColor());
                case "background":
                    return Color.parseColor(theme.getBackgroundColor());
                case "surface":
                    return Color.parseColor(theme.getSurfaceColor());
                case "accent":
                    return Color.parseColor(theme.getAccentColor());
                default:
                    return Color.parseColor(theme.getBackgroundColor());
            }
        } catch (Exception e) {
            return Color.parseColor("#0F0F1E");
        }
    }
}
