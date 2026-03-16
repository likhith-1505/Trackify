package com.example.trackifytheexpensemanager.utils;

import com.example.trackifytheexpensemanager.R;

/**
 * SavingsHelper - Utility class for savings goals
 * 
 * Features:
 * - Motivational quotes based on category
 * - Icon mapping for goal categories
 * - Reminder frequency helpers
 * 
 * @author Trackify Team
 */
public class SavingsHelper {

    // Category constants
    public static final String CATEGORY_GADGET = "GADGET";
    public static final String CATEGORY_VEHICLE = "VEHICLE";
    public static final String CATEGORY_JEWELRY = "JEWELRY";
    public static final String CATEGORY_TRAVEL = "TRAVEL";
    public static final String CATEGORY_HOME = "HOME";
    public static final String CATEGORY_EMERGENCY = "EMERGENCY";

    // Reminder frequency constants
    public static final String REMINDER_WEEKLY = "WEEKLY";
    public static final String REMINDER_MONTHLY = "MONTHLY";
    public static final String REMINDER_NEVER = "NEVER";

    /**
     * Get motivational quote for a specific category
     * 
     * @param category The goal category
     * @return Motivational text with emoji
     */
    public static String getMotivationForCategory(String category) {
        if (category == null) {
            category = CATEGORY_HOME;
        }

        switch (category) {
            case CATEGORY_GADGET:
                return "That tech upgrade is going to change your game! 💻";
            
            case CATEGORY_VEHICLE:
                return "Imagine the wind in your hair. Keep saving! 🚗";
            
            case CATEGORY_JEWELRY:
                return "Shine bright like a diamond! 💎";
            
            case CATEGORY_TRAVEL:
                return "Adventure awaits. Don't stop now! ✈️";
            
            case CATEGORY_HOME:
                return "Building your dream sanctuary, one rupee at a time. 🏠";
            
            case CATEGORY_EMERGENCY:
                return "Peace of mind is priceless. 🛡️";
            
            default:
                return "Every rupee brings you closer to your dream! 💰";
        }
    }

    /**
     * Get icon resource ID for a specific category
     * 
     * @param category The goal category
     * @return Drawable resource ID
     */
    public static int getIconForCategory(String category) {
        if (category == null) {
            category = CATEGORY_HOME;
        }

        switch (category) {
            case CATEGORY_GADGET:
                return R.drawable.ic_cat_business; // Laptop/tech icon
            
            case CATEGORY_VEHICLE:
                return R.drawable.ic_cat_transport; // Car icon
            
            case CATEGORY_JEWELRY:
                return R.drawable.ic_cat_shopping; // Diamond/shopping icon
            
            case CATEGORY_TRAVEL:
                return R.drawable.ic_cat_entertainment; // Travel/entertainment icon
            
            case CATEGORY_HOME:
                return R.drawable.ic_cat_general; // Home icon
            
            case CATEGORY_EMERGENCY:
                return R.drawable.ic_cat_health; // Shield/health icon
            
            default:
                return R.drawable.ic_cat_general;
        }
    }

    /**
     * Get all available categories
     * 
     * @return Array of category names
     */
    public static String[] getCategories() {
        return new String[]{
            CATEGORY_GADGET,
            CATEGORY_VEHICLE,
            CATEGORY_JEWELRY,
            CATEGORY_TRAVEL,
            CATEGORY_HOME,
            CATEGORY_EMERGENCY
        };
    }

    /**
     * Get display name for category
     * 
     * @param category The goal category
     * @return Human-readable category name
     */
    public static String getCategoryDisplayName(String category) {
        if (category == null) {
            return "General";
        }

        switch (category) {
            case CATEGORY_GADGET:
                return "Gadgets & Tech";
            case CATEGORY_VEHICLE:
                return "Vehicle";
            case CATEGORY_JEWELRY:
                return "Jewelry";
            case CATEGORY_TRAVEL:
                return "Travel";
            case CATEGORY_HOME:
                return "Home & Property";
            case CATEGORY_EMERGENCY:
                return "Emergency Fund";
            default:
                return category;
        }
    }

    /**
     * Get all reminder frequencies
     * 
     * @return Array of reminder frequency options
     */
    public static String[] getReminderFrequencies() {
        return new String[]{
            REMINDER_NEVER,
            REMINDER_WEEKLY,
            REMINDER_MONTHLY
        };
    }

    /**
     * Get display name for reminder frequency
     * 
     * @param frequency The reminder frequency
     * @return Human-readable frequency name
     */
    public static String getReminderDisplayName(String frequency) {
        if (frequency == null) {
            return "No Reminder";
        }

        switch (frequency) {
            case REMINDER_WEEKLY:
                return "Weekly";
            case REMINDER_MONTHLY:
                return "Monthly";
            case REMINDER_NEVER:
                return "No Reminder";
            default:
                return frequency;
        }
    }

    /**
     * Calculate next reminder timestamp based on frequency
     * 
     * @param frequency The reminder frequency
     * @param currentTime Current timestamp in milliseconds
     * @return Next reminder timestamp
     */
    public static long calculateNextReminder(String frequency, long currentTime) {
        if (frequency == null || frequency.equals(REMINDER_NEVER)) {
            return 0;
        }

        long millisInDay = 24 * 60 * 60 * 1000L;
        
        switch (frequency) {
            case REMINDER_WEEKLY:
                return currentTime + (7 * millisInDay);
            
            case REMINDER_MONTHLY:
                return currentTime + (30 * millisInDay);
            
            default:
                return 0;
        }
    }

    /**
     * Check if reminder is due
     * 
     * @param nextReminderTimestamp The next reminder timestamp
     * @return True if reminder should be shown
     */
    public static boolean isReminderDue(long nextReminderTimestamp) {
        if (nextReminderTimestamp == 0) {
            return false;
        }
        return System.currentTimeMillis() >= nextReminderTimestamp;
    }

    /**
     * Get color for category
     * 
     * @param category The goal category
     * @return Hex color string
     */
    public static String getColorForCategory(String category) {
        if (category == null) {
            category = CATEGORY_HOME;
        }

        switch (category) {
            case CATEGORY_GADGET:
                return "#2196F3"; // Blue
            
            case CATEGORY_VEHICLE:
                return "#FF5722"; // Deep Orange
            
            case CATEGORY_JEWELRY:
                return "#E91E63"; // Pink
            
            case CATEGORY_TRAVEL:
                return "#00BCD4"; // Cyan
            
            case CATEGORY_HOME:
                return "#4CAF50"; // Green
            
            case CATEGORY_EMERGENCY:
                return "#FF9800"; // Orange
            
            default:
                return "#F2C94C"; // Gold
        }
    }
}
