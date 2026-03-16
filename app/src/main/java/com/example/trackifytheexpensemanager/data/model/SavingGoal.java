package com.example.trackifytheexpensemanager.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * SavingGoal - Entity for tracking savings goals
 * 
 * @author Trackify Team
 */
@Entity(tableName = "saving_goals")
public class SavingGoal implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "target_amount")
    private double targetAmount;

    @ColumnInfo(name = "saved_amount")
    private double savedAmount;

    @ColumnInfo(name = "color")
    private String color;

    @ColumnInfo(name = "icon")
    private String icon;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "category_type")
    private String categoryType; // GADGET, VEHICLE, JEWELRY, TRAVEL, HOME, EMERGENCY

    @ColumnInfo(name = "reminder_frequency")
    private String reminderFrequency; // WEEKLY, MONTHLY, NEVER

    @ColumnInfo(name = "next_reminder_timestamp")
    private long nextReminderTimestamp;

    @ColumnInfo(name = "motivation_text")
    private String motivationText;

    // Constructor
    public SavingGoal(String name, double targetAmount, double savedAmount, String color, String icon) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.color = color;
        this.icon = icon;
        this.createdAt = System.currentTimeMillis();
        this.categoryType = "HOME"; // Default category
        this.reminderFrequency = "NEVER"; // Default no reminder
        this.nextReminderTimestamp = 0;
        this.motivationText = "";
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }

    public double getSavedAmount() {
        return savedAmount;
    }

    public void setSavedAmount(double savedAmount) {
        this.savedAmount = savedAmount;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getCategoryType() {
        return categoryType;
    }

    public void setCategoryType(String categoryType) {
        this.categoryType = categoryType;
    }

    public String getReminderFrequency() {
        return reminderFrequency;
    }

    public void setReminderFrequency(String reminderFrequency) {
        this.reminderFrequency = reminderFrequency;
    }

    public long getNextReminderTimestamp() {
        return nextReminderTimestamp;
    }

    public void setNextReminderTimestamp(long nextReminderTimestamp) {
        this.nextReminderTimestamp = nextReminderTimestamp;
    }

    public String getMotivationText() {
        return motivationText;
    }

    public void setMotivationText(String motivationText) {
        this.motivationText = motivationText;
    }

    /**
     * Calculate progress percentage (0-100)
     */
    public int getProgressPercentage() {
        if (targetAmount <= 0) return 0;
        int progress = (int) ((savedAmount / targetAmount) * 100);
        return Math.min(progress, 100); // Cap at 100%
    }

    /**
     * Check if goal is completed
     */
    public boolean isCompleted() {
        return savedAmount >= targetAmount;
    }

    /**
     * Get remaining amount to reach goal
     */
    public double getRemainingAmount() {
        return Math.max(0, targetAmount - savedAmount);
    }
}
