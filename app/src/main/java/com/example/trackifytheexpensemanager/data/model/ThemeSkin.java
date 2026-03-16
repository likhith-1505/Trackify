package com.example.trackifytheexpensemanager.data.model;

/**
 * ThemeSkin - Model for purchasable app themes
 * 
 * @author Trackify Team
 */
public class ThemeSkin {
    
    private String id;
    private String name;
    private String description;
    private int coinCost;
    private boolean isUnlocked;
    private String primaryColor;
    private String secondaryColor;
    private String backgroundColor;
    private String surfaceColor;
    private String accentColor;
    
    public ThemeSkin(String id, String name, String description, int coinCost, boolean isUnlocked,
                     String primaryColor, String secondaryColor, String backgroundColor, 
                     String surfaceColor, String accentColor) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.coinCost = coinCost;
        this.isUnlocked = isUnlocked;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.backgroundColor = backgroundColor;
        this.surfaceColor = surfaceColor;
        this.accentColor = accentColor;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getCoinCost() {
        return coinCost;
    }
    
    public void setCoinCost(int coinCost) {
        this.coinCost = coinCost;
    }
    
    public boolean isUnlocked() {
        return isUnlocked;
    }
    
    public void setUnlocked(boolean unlocked) {
        isUnlocked = unlocked;
    }
    
    public String getPrimaryColor() {
        return primaryColor;
    }
    
    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }
    
    public String getSecondaryColor() {
        return secondaryColor;
    }
    
    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }
    
    public String getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
    
    public String getSurfaceColor() {
        return surfaceColor;
    }
    
    public void setSurfaceColor(String surfaceColor) {
        this.surfaceColor = surfaceColor;
    }
    
    public String getAccentColor() {
        return accentColor;
    }
    
    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }
}
