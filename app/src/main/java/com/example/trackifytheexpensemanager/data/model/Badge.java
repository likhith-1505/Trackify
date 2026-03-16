package com.example.trackifytheexpensemanager.data.model;

/**
 * Badge - Achievement model for gamification
 * 
 * @author Trackify Team
 */
public class Badge {
    
    private String id;
    private String title;
    private String description;
    private String icon; // Emoji or drawable name
    private boolean unlocked;
    private BadgeType type;
    
    public enum BadgeType {
        NOVICE,      // First transaction
        SAVER,       // Saved ₹1,000
        SNIPER,      // Hit budget exactly
        LEGEND       // 30 day streak
    }
    
    public Badge(String id, String title, String description, String icon, boolean unlocked, BadgeType type) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.unlocked = unlocked;
        this.type = type;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
    }
    
    public boolean isUnlocked() {
        return unlocked;
    }
    
    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }
    
    public BadgeType getType() {
        return type;
    }
    
    public void setType(BadgeType type) {
        this.type = type;
    }
}
