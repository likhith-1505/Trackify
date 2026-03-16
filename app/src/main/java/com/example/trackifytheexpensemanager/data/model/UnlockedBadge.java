package com.example.trackifytheexpensemanager.data.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * UnlockedBadge - Entity to track which badges user has unlocked
 * 
 * @author Trackify Team
 */
@Entity(tableName = "unlocked_badges")
public class UnlockedBadge {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "badge_id")
    private String badgeId;

    @ColumnInfo(name = "unlocked_at")
    private long unlockedAt;

    @ColumnInfo(name = "is_notified")
    private boolean isNotified; // Whether user has been shown unlock notification

    public UnlockedBadge(String badgeId, long unlockedAt, boolean isNotified) {
        this.badgeId = badgeId;
        this.unlockedAt = unlockedAt;
        this.isNotified = isNotified;
    }

    // Getters and Setters
    public String getBadgeId() {
        return badgeId;
    }

    public void setBadgeId(String badgeId) {
        this.badgeId = badgeId;
    }

    public long getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(long unlockedAt) {
        this.unlockedAt = unlockedAt;
    }

    public boolean isNotified() {
        return isNotified;
    }

    public void setNotified(boolean notified) {
        isNotified = notified;
    }
}
